package com.eazybank.loan.service.impl;

import com.eazybank.loan.constants.LoansConstants;
import com.eazybank.loan.dto.LoansDto;
import com.eazybank.loan.entity.Loans;
import com.eazybank.loan.exception.LoanAlreadyExistsException;
import com.eazybank.loan.exception.ResourceNotFoundException;
import com.eazybank.loan.mapper.LoansMapper;
import com.eazybank.loan.repository.LoansRepository;
import com.eazybank.loan.service.ILoansService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional
public class LoansServiceImpl implements ILoansService {

    private final LoansRepository loansRepository;

    public LoansServiceImpl(LoansRepository loansRepository) {
        this.loansRepository = loansRepository;
    }

    @Override
    public void createLoan(String mobileNumber) {
        if (loansRepository.findByMobileNumber(mobileNumber).isPresent()) {
            throw new LoanAlreadyExistsException(
                    "Loan already registered for mobile number " + mobileNumber);
        }
        loansRepository.save(createNewLoan(mobileNumber));
    }

    private Loans createNewLoan(String mobileNumber) {
        Loans loan = new Loans();
        long loanNumber = ThreadLocalRandom.current()
                .nextLong(100_000_000_000L, 1_000_000_000_000L);
        loan.setMobileNumber(mobileNumber);
        loan.setLoanNumber(Long.toString(loanNumber));
        loan.setLoanType(LoansConstants.HOME_LOAN);
        loan.setTotalLoan(LoansConstants.NEW_LOAN_LIMIT);
        loan.setAmountPaid(0);
        loan.setOutstandingAmount(LoansConstants.NEW_LOAN_LIMIT);
        return loan;
    }

    @Override
    @Transactional(readOnly = true)
    public LoansDto fetchLoan(String mobileNumber) {
        Loans loan = loansRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Loan", "mobileNumber", mobileNumber));
        return LoansMapper.mapToLoansDto(loan);
    }

    @Override
    public boolean updateLoan(LoansDto loansDto) {
        Loans loan = loansRepository.findByLoanNumber(loansDto.getLoanNumber()).orElseThrow(
                () -> new ResourceNotFoundException("Loan", "loanNumber", loansDto.getLoanNumber()));
        LoansMapper.mapToLoans(loansDto, loan);
        loansRepository.save(loan);
        return true;
    }

    @Override
    public boolean deleteLoan(String mobileNumber) {
        Loans loan = loansRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Loan", "mobileNumber", mobileNumber));
        loansRepository.deleteById(loan.getLoanId());
        return true;
    }
}
