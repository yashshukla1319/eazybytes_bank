package com.eazybank.card.controller;

import com.eazybank.card.dto.CardsDto;
import com.eazybank.card.dto.ResponseDto;
import com.eazybank.card.service.ICardsService;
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
public class CardsController {

    private final ICardsService cardsService;

    public CardsController(ICardsService cardsService) {
        this.cardsService = cardsService;
    }

    @PostMapping("/create")
    public ResponseEntity<ResponseDto> createCard(
            @RequestParam
            @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
            String mobileNumber) {
        cardsService.createCard(mobileNumber);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResponseDto(HttpStatus.CREATED, "Card created successfully", LocalDateTime.now()));
    }

    @GetMapping("/fetch")
    public ResponseEntity<CardsDto> fetchCard(
            @RequestParam
            @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
            String mobileNumber) {
        return ResponseEntity.ok(cardsService.fetchCard(mobileNumber));
    }

    @PutMapping("/update")
    public ResponseEntity<ResponseDto> updateCard(@Valid @RequestBody CardsDto cardsDto) {
        boolean updated = cardsService.updateCard(cardsDto);
        HttpStatus status = updated ? HttpStatus.OK : HttpStatus.EXPECTATION_FAILED;
        String message = updated ? "Card updated successfully" : "Card update failed";
        return ResponseEntity.status(status)
                .body(new ResponseDto(status, message, LocalDateTime.now()));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ResponseDto> deleteCard(
            @RequestParam
            @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
            String mobileNumber) {
        boolean deleted = cardsService.deleteCard(mobileNumber);
        HttpStatus status = deleted ? HttpStatus.OK : HttpStatus.EXPECTATION_FAILED;
        String message = deleted ? "Card deleted successfully" : "Card deletion failed";
        return ResponseEntity.status(status)
                .body(new ResponseDto(status, message, LocalDateTime.now()));
    }
}
