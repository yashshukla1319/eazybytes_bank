package com.eazybytes.accounts.controller;

import com.eazybytes.accounts.model.dto.CustomerDto;
import com.eazybytes.accounts.model.dto.ResponseDto;
import com.eazybytes.accounts.service.AccountsService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
public class AccountController {
    private final AccountsService accountsService;

    public AccountController(AccountsService accountsService) {
        this.accountsService = accountsService;
    }

    @PostMapping(path = "/create")
    public ResponseEntity<ResponseDto> createAccount(@RequestBody @Valid CustomerDto customerDto) {
        accountsService.createAccount(customerDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ResponseDto(HttpStatus.CREATED, "New account created", LocalDateTime.now()));
    }

    @GetMapping(path = "/details")
    public ResponseEntity<CustomerDto> fetchAccountDetails(@RequestParam @Pattern(regexp = "(^$|[0-9]{10})", message ="Mobile not valid") String mobile) {
        CustomerDto customerDto = accountsService.fetchAccountDetails(mobile);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(customerDto);
    }

    @PutMapping(path = "/update")
    public ResponseEntity<ResponseDto> updateAccount(@RequestBody @Valid CustomerDto customerDto) {
        if (accountsService.updateDetails(customerDto)){
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ResponseDto(HttpStatus.OK, "Success", LocalDateTime.now()));
        } else {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseDto(HttpStatus.INTERNAL_SERVER_ERROR, "Error", LocalDateTime.now()));
        }
    }

    @DeleteMapping(path = "/remove")
    public ResponseEntity<Boolean> removeAccount(@RequestParam @Pattern(regexp = "(^$|[0-9]{10})", message ="Mobile not valid") String mobile) {
        accountsService.removeAccount(mobile);
        return ResponseEntity.status(HttpStatus.OK).body(true);
    }
}
