package com.eazybytes.accounts.service;

import com.eazybytes.accounts.exception.CustomerAlreadyExistsException;
import com.eazybytes.accounts.exception.ResourceNotFoundException;
import com.eazybytes.accounts.mapper.AccountMapper;
import com.eazybytes.accounts.mapper.CustomerMapper;
import com.eazybytes.accounts.model.Account;
import com.eazybytes.accounts.model.Customer;
import com.eazybytes.accounts.model.dto.AccountDto;
import com.eazybytes.accounts.model.dto.CustomerDto;
import com.eazybytes.accounts.repo.AccountRepo;
import com.eazybytes.accounts.repo.CustomerRepo;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class AccountsService {

    private final AccountRepo accountRepo;
    private final CustomerRepo customerRepo;
    public AccountsService(AccountRepo accountRepo, CustomerRepo customerRepo) {
        this.accountRepo = accountRepo;
        this.customerRepo = customerRepo;
    }

    /**
     *
     * @param customerDto
     * @return
     */
    public void createAccount(CustomerDto customerDto) {
        Optional<Customer> byMobile = customerRepo.findByMobile(customerDto.getMobile());
        if (byMobile.isPresent()) {
            throw new CustomerAlreadyExistsException("Customer with mobile number " + customerDto.getMobile() + " already exists");
        }
        Customer customer = CustomerMapper.mapToCustomer(customerDto, new Customer());
        customer.setCreatedAt(LocalDateTime.now());
        customer.setCreatedBy("Web API");
        Customer persistedCustomer = customerRepo.save(customer);
        accountRepo.save(createCustomerAccount(persistedCustomer));
    }

    private Account createCustomerAccount(Customer customer) {
        Account account = new Account();
        long accNum = 10000000000L + new Random().nextInt(900000000);
        account.setAccountNumber(accNum);
        account.setCustomerId(customer.getCustomerId());
        account.setAccountType("Savings");
        account.setBranchAddress("Address");
        account.setCreatedAt(LocalDateTime.now());
        account.setCreatedBy("Web API");
        return account;
    }

    public CustomerDto fetchAccountDetails(String mobile) {
        Customer customer = customerRepo.findByMobile(mobile).orElseThrow(() ->
                new ResourceNotFoundException("Customer", "mobile", mobile));

        Account account = accountRepo.findByCustomerId(customer.getCustomerId()).orElseThrow(
                () ->  new ResourceNotFoundException("Account", "customerId", customer.getCustomerId().toString()));

        CustomerDto customerDto = CustomerMapper.mapToCustomerDto(customer, new CustomerDto());
        customerDto.setAccountDto(AccountMapper.mapToAccountDto(account, new AccountDto()));

        return customerDto;
    }

    public boolean updateDetails(CustomerDto customerDto) {
        boolean isUpdated = false;
        AccountDto accountDto = customerDto.getAccountDto();
        Account account = accountRepo.findById(accountDto.getAccountNumber()).orElseThrow(
                () -> new ResourceNotFoundException("Account", "AccountNumber", accountDto.getAccountNumber().toString()));
        AccountMapper.mapToAccount(accountDto, account);
        account = accountRepo.save(account);

        var customerID = account.getCustomerId();
        Customer customer = customerRepo.findById(customerID).orElseThrow(
                () ->  new ResourceNotFoundException("Customer", "CustomerID", customerID.toString())
        );
        CustomerMapper.mapToCustomer(customerDto, customer);
        customerRepo.save(customer);
        isUpdated = true;

        return isUpdated;
    }

    public void removeAccount(String mobile) {
        Customer customer = customerRepo.findByMobile(mobile).orElseThrow(
                () -> new ResourceNotFoundException("Customer", "mobile", mobile)
        );
        customerRepo.delete(customer);
        accountRepo.deleteByCustomerId(customer.getCustomerId());

    }
}
