package com.hotel_booking_application.dto;

import com.hotel_booking_application.entity.Payment;
import com.hotel_booking_application.enums.PaymentMethod;
import com.hotel_booking_application.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(

        Long id,
        Long bookingId,
        BigDecimal amount,
        PaymentMethod method,
        PaymentStatus status,
        String transactionId,
        LocalDateTime paidAt

) {

    public  static PaymentResponse from(Payment payment){
        return new PaymentResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getTransactionId(),
                payment.getPaidAt()
        );
    }
}
