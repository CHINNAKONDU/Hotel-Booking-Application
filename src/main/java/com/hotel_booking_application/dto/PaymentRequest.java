package com.hotel_booking_application.dto;

import com.hotel_booking_application.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(

        @NotNull(message = "Booking id is required")
        Long bookingId,

        @NotNull(message = "Payment method is required")
        PaymentMethod method,

        String transactionId
) {}