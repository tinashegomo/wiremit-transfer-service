package com.wiremit.transfers;

import com.wiremit.transfers.service.FeeCalculationService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeeCalculationServiceTest {

    private final FeeCalculationService feeCalculationService =
            new FeeCalculationService();

    @Test
    void shouldCalculateMinimumFeeForSmallTransfers() {

        BigDecimal fee = feeCalculationService.calculateFee(
                new BigDecimal("10.00")
        );

        assertEquals(0, fee.compareTo(new BigDecimal("2.00")));
    }

    @Test
    void shouldCalculateMinimumFeeFor50DollarTransfer() {

        BigDecimal fee = feeCalculationService.calculateFee(
                new BigDecimal("50.00")
        );

        assertEquals(0, fee.compareTo(new BigDecimal("2.00")));
    }

    @Test
    void shouldCalculateCorrectFeeFor100DollarTransfer() {

        BigDecimal fee = feeCalculationService.calculateFee(
                new BigDecimal("100.00")
        );

        assertEquals(0, fee.compareTo(new BigDecimal("3.00")));
    }

    @Test
    void shouldCalculateCorrectFeeFor1000DollarTransfer() {

        BigDecimal fee = feeCalculationService.calculateFee(
                new BigDecimal("1000.00")
        );

        assertEquals(0, fee.compareTo(new BigDecimal("30.00")));
    }

    @Test
    void shouldRoundFeeToTwoDecimalPlaces() {

        BigDecimal fee = feeCalculationService.calculateFee(
                new BigDecimal("66.67")
        );

        assertEquals(0, fee.compareTo(new BigDecimal("2.00")));
    }
}
