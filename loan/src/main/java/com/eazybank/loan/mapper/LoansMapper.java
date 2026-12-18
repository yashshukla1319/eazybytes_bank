package com.eazybank.loan.mapper;

import com.eazybank.loan.dto.LoansDto;
import com.eazybank.loan.entity.Loans;

public final class LoansMapper {

    private LoansMapper() {
    }

    public static LoansDto mapToLoansDto(Loans loan) {
        LoansDto loansDto = new LoansDto();
        loansDto.setMobileNumber(loan.getMobileNumber());
        loansDto.setLoanNumber(loan.getLoanNumber());
        loansDto.setLoanType(loan.getLoanType());
        loansDto.setTotalLoan(loan.getTotalLoan());
        loansDto.setAmountPaid(loan.getAmountPaid());
        loansDto.setOutstandingAmount(loan.getOutstandingAmount());
        return loansDto;
    }

    public static void mapToLoans(LoansDto loansDto, Loans loan) {
        loan.setMobileNumber(loansDto.getMobileNumber());
        loan.setLoanNumber(loansDto.getLoanNumber());
        loan.setLoanType(loansDto.getLoanType());
        loan.setTotalLoan(loansDto.getTotalLoan());
        loan.setAmountPaid(loansDto.getAmountPaid());
        loan.setOutstandingAmount(loansDto.getOutstandingAmount());
    }
}
