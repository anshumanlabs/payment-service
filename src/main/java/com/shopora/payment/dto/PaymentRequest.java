package com.shopora.payment.dto;

import java.math.BigDecimal;

public record PaymentRequest(
        String orderId,
        BigDecimal amount,
        String currency,
        String paymentMethodToken,
        String provider
) {}
