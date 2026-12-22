package com.hotel_booking_application.service;

import com.hotel_booking_application.dto.PaymentRequest;
import com.hotel_booking_application.dto.PaymentResponse;
import com.hotel_booking_application.entity.Booking;
import com.hotel_booking_application.entity.Payment;
import com.hotel_booking_application.enums.BookingStatus;
import com.hotel_booking_application.enums.PaymentStatus;
import com.hotel_booking_application.exception.DuplicateResourceException;
import com.hotel_booking_application.exception.InvalidBookingException;
import com.hotel_booking_application.exception.ResourceNotFoundException;
import com.hotel_booking_application.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

        private final PaymentRepository paymentRepository;
        private final BookingService bookingService;

        @Transactional
        public PaymentResponse createPayment(PaymentRequest request) {
            Booking booking = bookingService.findBooking(request.bookingId());

            if (paymentRepository.existsByBookingId(booking.getId())) {
                throw new DuplicateResourceException("Payment already done for booking: " + booking.getId());
            }
            if (booking.getStatus() != BookingStatus.PENDING) {
                throw new InvalidBookingException("Only a PENDING booking can be paid");
            }

            Payment payment = new Payment();
            payment.setBooking(booking);
            payment.setAmount(booking.getTotalAmount());
            payment.setTransactionId(request.transactionId());
            payment.setPaymentMethod(request.method());
            payment.setPaymentStatus(PaymentStatus.PAID);
            payment.setPaidAt(LocalDateTime.now());

            Payment saved = paymentRepository.save(payment);
            bookingService.confirmBooking(booking.getId());

            return PaymentResponse.from(saved);
        }

        @Transactional(readOnly = true)
        public PaymentResponse getPaymentByBookingId(Long bookingId) {
            Payment payment = paymentRepository.findByBookingId(bookingId)
                    .orElseThrow(() -> new ResourceNotFoundException("Payment not found for booking: " + bookingId));
            return PaymentResponse.from(payment);
        }
    }



