package com.eazybank.loan.service.impl;

import com.eazybank.loan.constants.LoansConstants;
import com.eazybank.loan.dto.LoansDto;
import com.eazybank.loan.entity.Loans;
import com.eazybank.loan.exception.LoanAlreadyExistsException;
import com.eazybank.loan.exception.ResourceNotFoundException;
import com.eazybank.loan.repository.LoansRepository;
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
class LoansServiceImplTest {

    @Mock
    private LoansRepository loansRepository;

    @InjectMocks
    private LoansServiceImpl loansService;

    @Test
    void createsLoanWithDefaultsAndRejectsDuplicateMobileNumber() {
        String mobileNumber = "1234567890";
        when(loansRepository.findByMobileNumber(mobileNumber)).thenReturn(Optional.empty());

        loansService.createLoan(mobileNumber);

        ArgumentCaptor<Loans> loanCaptor = ArgumentCaptor.forClass(Loans.class);
        verify(loansRepository).save(loanCaptor.capture());
        Loans createdLoan = loanCaptor.getValue();
        assertEquals(mobileNumber, createdLoan.getMobileNumber());
        assertEquals(LoansConstants.HOME_LOAN, createdLoan.getLoanType());
        assertEquals(LoansConstants.NEW_LOAN_LIMIT, createdLoan.getTotalLoan());
        assertEquals(0, createdLoan.getAmountPaid());
        assertEquals(LoansConstants.NEW_LOAN_LIMIT, createdLoan.getOutstandingAmount());
        assertEquals(12, createdLoan.getLoanNumber().length());

        when(loansRepository.findByMobileNumber(mobileNumber)).thenReturn(Optional.of(createdLoan));
        assertThrows(LoanAlreadyExistsException.class, () -> loansService.createLoan(mobileNumber));
    }

    @Test
    void fetchesUpdatesAndDeletesLoan() {
        Loans loan = new Loans();
        loan.setLoanId(42L);
        loan.setMobileNumber("1234567890");
        loan.setLoanNumber("123456789012");
        when(loansRepository.findByMobileNumber(loan.getMobileNumber())).thenReturn(Optional.of(loan));
        when(loansRepository.findByLoanNumber(loan.getLoanNumber())).thenReturn(Optional.of(loan));

        LoansDto fetched = loansService.fetchLoan(loan.getMobileNumber());
        assertEquals(loan.getLoanNumber(), fetched.getLoanNumber());

        LoansDto update = new LoansDto();
        update.setMobileNumber(loan.getMobileNumber());
        update.setLoanNumber(loan.getLoanNumber());
        update.setLoanType("Personal Loan");
        update.setTotalLoan(200_000);
        update.setAmountPaid(10_000);
        update.setOutstandingAmount(190_000);
        loansService.updateLoan(update);
        verify(loansRepository).save(loan);
        assertEquals("Personal Loan", loan.getLoanType());
        assertEquals(190_000, loan.getOutstandingAmount());

        loansService.deleteLoan(loan.getMobileNumber());
        verify(loansRepository).deleteById(42L);
    }

    @Test
    void missingLoanCannotBeFetchedOrUpdatedOrDeleted() {
        when(loansRepository.findByMobileNumber("1234567890")).thenReturn(Optional.empty());
        when(loansRepository.findByLoanNumber("123456789012")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> loansService.fetchLoan("1234567890"));

        LoansDto update = new LoansDto();
        update.setLoanNumber("123456789012");
        assertThrows(ResourceNotFoundException.class, () -> loansService.updateLoan(update));
        assertThrows(ResourceNotFoundException.class,
                () -> loansService.deleteLoan("1234567890"));
        verify(loansRepository, never()).deleteById(any());
    }
}
