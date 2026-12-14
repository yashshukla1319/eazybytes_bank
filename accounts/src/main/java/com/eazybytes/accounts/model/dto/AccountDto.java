package com.eazybytes.accounts.model.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AccountDto {
    @NotEmpty
    @Pattern(regexp = "(^$|[0-9]{10})", message ="Account number")
    private Long accountNumber;
    @NotEmpty
    private String accountType;
    @NotEmpty
    private String branchAddress;
}
