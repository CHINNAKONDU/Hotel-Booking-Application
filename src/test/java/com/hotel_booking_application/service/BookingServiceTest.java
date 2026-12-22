package com.hotel_booking_application.service;

import com.hotel_booking_application.config.AccessCheck;
import com.hotel_booking_application.dto.BookingRequest;
import com.hotel_booking_application.entity.Booking;
import com.hotel_booking_application.entity.Guest;
import com.hotel_booking_application.entity.Payment;
import com.hotel_booking_application.entity.Room;
import com.hotel_booking_application.enums.BookingStatus;
import com.hotel_booking_application.enums.PaymentStatus;
import com.hotel_booking_application.exception.InvalidBookingException;
import com.hotel_booking_application.exception.RoomNotAvailableException;
import com.hotel_booking_application.repository.BookingRepository;
import com.hotel_booking_application.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock BookingRepository bookingRepository;
    @Mock PaymentRepository paymentRepository;
    @Mock RoomService roomService;
    @Mock GuestService guestService;
    @Mock AccessCheck accessCheck;

    @InjectMocks BookingService bookingService;

    @Test
    void shouldFailWhenCheckOutIsNotAfterCheckIn() {
        LocalDate date = LocalDate.now().plusDays(1);
        BookingRequest request = new BookingRequest(1L, 1L, date, date, 1);

        assertThrows(InvalidBookingException.class,
                () -> bookingService.createdBooking(request));
    }

    @Test
    void shouldFailWhenRoomIsAlreadyBooked() {
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(2);
        BookingRequest request = new BookingRequest(1L, 1L, checkIn, checkOut, 1);

        Room room = new Room();
        room.setId(1L);
        room.setCapacity(2);

        when(guestService.findGuest(1L)).thenReturn(new Guest());
        when(roomService.findRoom(1L)).thenReturn(room);
        when(bookingRepository.existsOverlappingBooking(1L, checkIn, checkOut)).thenReturn(true);

        assertThrows(RoomNotAvailableException.class,
                () -> bookingService.createdBooking(request));
    }
    @Test
    void shouldRefundPaymentWhenBookingIsCancelled() {
        Booking booking = new Booking();
        booking.setGuest(new Guest());
        booking.setRoom(new Room());
        booking.setStatus(BookingStatus.CONFIRMED);

        Payment payment = new Payment();
        payment.setPaymentStatus(PaymentStatus.PAID);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(paymentRepository.findByBookingId(1L)).thenReturn(Optional.of(payment));
        when(bookingRepository.save(booking)).thenReturn(booking);

        bookingService.guestBookingCancel(1L);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(PaymentStatus.REFUNDED, payment.getPaymentStatus());
    }
}