package com.eazybank.card.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class CardsDto {

    @NotBlank(message = "Mobile number cannot be empty")
    @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
    private String mobileNumber;

    @NotBlank(message = "Card number cannot be empty")
    @Pattern(regexp = "[0-9]{12}", message = "Card number must be 12 digits")
    private String cardNumber;

    @NotBlank(message = "Card type cannot be empty")
    private String cardType;

    @Positive(message = "Total card limit must be greater than zero")
    private int totalLimit;

    @PositiveOrZero(message = "Amount used must be zero or greater")
    private int amountUsed;

    @PositiveOrZero(message = "Available amount must be zero or greater")
    private int availableAmount;
}
