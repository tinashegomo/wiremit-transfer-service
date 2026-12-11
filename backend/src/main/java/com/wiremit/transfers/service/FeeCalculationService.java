package com.wiremit.transfers.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class FeeCalculationService {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.03");

    private static final BigDecimal MINIMUM_FEE = new BigDecimal("2.00");

    public BigDecimal calculateFee(BigDecimal amount) {

        BigDecimal percentageFee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);

        return percentageFee.max(MINIMUM_FEE);
    }

}
