package com.eazybank.loan.controller;

import com.eazybank.loan.dto.LoansDto;
import com.eazybank.loan.dto.ResponseDto;
import com.eazybank.loan.service.ILoansService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class LoansController {

    private final ILoansService loansService;

    public LoansController(ILoansService loansService) {
        this.loansService = loansService;
    }

    @PostMapping("/create")
    public ResponseEntity<ResponseDto> createLoan(
            @RequestParam
            @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
            String mobileNumber) {
        loansService.createLoan(mobileNumber);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResponseDto(HttpStatus.CREATED, "Loan created successfully", LocalDateTime.now()));
    }

    @GetMapping("/fetch")
    public ResponseEntity<LoansDto> fetchLoan(
            @RequestParam
            @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
            String mobileNumber) {
        return ResponseEntity.ok(loansService.fetchLoan(mobileNumber));
    }

    @PutMapping("/update")
    public ResponseEntity<ResponseDto> updateLoan(@Valid @RequestBody LoansDto loansDto) {
        boolean updated = loansService.updateLoan(loansDto);
        HttpStatus status = updated ? HttpStatus.OK : HttpStatus.EXPECTATION_FAILED;
        String message = updated ? "Loan updated successfully" : "Loan update failed";
        return ResponseEntity.status(status)
                .body(new ResponseDto(status, message, LocalDateTime.now()));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ResponseDto> deleteLoan(
            @RequestParam
            @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
            String mobileNumber) {
        boolean deleted = loansService.deleteLoan(mobileNumber);
        HttpStatus status = deleted ? HttpStatus.OK : HttpStatus.EXPECTATION_FAILED;
        String message = deleted ? "Loan deleted successfully" : "Loan deletion failed";
        return ResponseEntity.status(status)
                .body(new ResponseDto(status, message, LocalDateTime.now()));
    }
}
