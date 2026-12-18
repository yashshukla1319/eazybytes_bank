package com.eazybank.loan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class LoansDto {

    @NotBlank(message = "Mobile number cannot be empty")
    @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
    private String mobileNumber;

    @NotBlank(message = "Loan number cannot be empty")
    @Pattern(regexp = "[0-9]{12}", message = "Loan number must be 12 digits")
    private String loanNumber;

    @NotBlank(message = "Loan type cannot be empty")
    private String loanType;

    @Positive(message = "Total loan amount must be greater than zero")
    private int totalLoan;

    @PositiveOrZero(message = "Amount paid must be zero or greater")
    private int amountPaid;

    @PositiveOrZero(message = "Outstanding amount must be zero or greater")
    private int outstandingAmount;
}
