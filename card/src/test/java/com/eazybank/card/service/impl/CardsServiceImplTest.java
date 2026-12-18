package com.eazybank.card.service.impl;

import com.eazybank.card.constants.CardsConstants;
import com.eazybank.card.dto.CardsDto;
import com.eazybank.card.entity.Cards;
import com.eazybank.card.exception.CardAlreadyExistsException;
import com.eazybank.card.exception.ResourceNotFoundException;
import com.eazybank.card.repository.CardsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardsServiceImplTest {

    @Mock
    private CardsRepository cardsRepository;

    @InjectMocks
    private CardsServiceImpl cardsService;

    @Test
    void createsCardWithDefaultsAndRejectsDuplicateMobileNumber() {
        String mobileNumber = "1234567890";
        when(cardsRepository.findByMobileNumber(mobileNumber)).thenReturn(Optional.empty());

        cardsService.createCard(mobileNumber);

        ArgumentCaptor<Cards> cardCaptor = ArgumentCaptor.forClass(Cards.class);
        verify(cardsRepository).save(cardCaptor.capture());
        Cards createdCard = cardCaptor.getValue();
        assertEquals(mobileNumber, createdCard.getMobileNumber());
        assertEquals(CardsConstants.CREDIT_CARD, createdCard.getCardType());
        assertEquals(CardsConstants.NEW_CARD_LIMIT, createdCard.getTotalLimit());
        assertEquals(0, createdCard.getAmountUsed());
        assertEquals(CardsConstants.NEW_CARD_LIMIT, createdCard.getAvailableAmount());
        assertEquals(12, createdCard.getCardNumber().length());

        when(cardsRepository.findByMobileNumber(mobileNumber)).thenReturn(Optional.of(createdCard));
        assertThrows(CardAlreadyExistsException.class, () -> cardsService.createCard(mobileNumber));
    }

    @Test
    void fetchesUpdatesAndDeletesCard() {
        Cards card = new Cards();
        card.setCardId(42L);
        card.setMobileNumber("1234567890");
        card.setCardNumber("123456789012");
        when(cardsRepository.findByMobileNumber(card.getMobileNumber())).thenReturn(Optional.of(card));
        when(cardsRepository.findByCardNumber(card.getCardNumber())).thenReturn(Optional.of(card));

        CardsDto fetched = cardsService.fetchCard(card.getMobileNumber());
        assertEquals(card.getCardNumber(), fetched.getCardNumber());

        CardsDto update = new CardsDto();
        update.setMobileNumber(card.getMobileNumber());
        update.setCardNumber(card.getCardNumber());
        update.setCardType("Platinum");
        update.setTotalLimit(200_000);
        update.setAmountUsed(10_000);
        update.setAvailableAmount(190_000);
        cardsService.updateCard(update);
        verify(cardsRepository).save(card);
        assertEquals("Platinum", card.getCardType());
        assertEquals(190_000, card.getAvailableAmount());

        cardsService.deleteCard(card.getMobileNumber());
        verify(cardsRepository).deleteById(42L);
    }

    @Test
    void missingCardCannotBeFetchedOrUpdatedOrDeleted() {
        when(cardsRepository.findByMobileNumber("1234567890")).thenReturn(Optional.empty());
        when(cardsRepository.findByCardNumber("123456789012")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cardsService.fetchCard("1234567890"));

        CardsDto update = new CardsDto();
        update.setCardNumber("123456789012");
        assertThrows(ResourceNotFoundException.class, () -> cardsService.updateCard(update));
        assertThrows(ResourceNotFoundException.class,
                () -> cardsService.deleteCard("1234567890"));
        verify(cardsRepository, never()).deleteById(any());
    }
}
