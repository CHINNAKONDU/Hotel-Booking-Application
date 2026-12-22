package com.hotel_booking_application.service;

import com.hotel_booking_application.config.AccessCheck;
import com.hotel_booking_application.dto.BookingRequest;
import com.hotel_booking_application.dto.BookingResponse;
import com.hotel_booking_application.entity.Booking;
import com.hotel_booking_application.entity.Guest;
import com.hotel_booking_application.entity.Room;
import com.hotel_booking_application.enums.BookingStatus;
import com.hotel_booking_application.enums.PaymentStatus;
import com.hotel_booking_application.enums.RoomStatus;
import com.hotel_booking_application.exception.InvalidBookingException;
import com.hotel_booking_application.exception.ResourceNotFoundException;
import com.hotel_booking_application.exception.RoomNotAvailableException;
import com.hotel_booking_application.repository.BookingRepository;
import com.hotel_booking_application.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final RoomService roomService;
    private final GuestService guestService;
    private final AccessCheck accessCheck; // NEW

    @Transactional
    public BookingResponse createdBooking(BookingRequest request) {
        if (!request.checkOutDate().isAfter(request.checkInDate())) {
            throw new InvalidBookingException("Check-out must be after check-in");
        }

        Guest guest = guestService.findGuest(request.guestId());
        Room room = roomService.findRoom(request.roomId());

        if (request.numberOfGuests() > room.getCapacity()) {
            throw new InvalidBookingException("Room allows maximum " + room.getCapacity() + " guests");
        }
        if (bookingRepository.existsOverlappingBooking(
                room.getId(), request.checkInDate(), request.checkOutDate())) {
            throw new RoomNotAvailableException("Room " + room.getRoomNumber() + " is already booked for these dates");
        }

        long nights = ChronoUnit.DAYS.between(request.checkInDate(), request.checkOutDate());

        Booking booking = new Booking();
        booking.setGuest(guest);
        booking.setRoom(room);
        booking.setCheckInDate(request.checkInDate());
        booking.setCheckOutDate(request.checkOutDate());
        booking.setNumberOfGuests(request.numberOfGuests());
        booking.setTotalAmount(room.getPricePerNight().multiply(BigDecimal.valueOf(nights)));

        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public BookingResponse getById(Long id) {
        return BookingResponse.from(findBooking(id));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional
    public BookingResponse guestCheckIn(Long id) {
        Booking booking = findBooking(id);

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new InvalidBookingException("Only a CONFIRMED booking can be checked in");
        }
        booking.setStatus(BookingStatus.CHECKED_IN);
        booking.getRoom().setStatus(RoomStatus.OCCUPIED);

        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse guestCheckOut(Long id) {
        Booking booking = findBooking(id);

        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new InvalidBookingException("Only a CHECKED_IN booking can be checked out");
        }
        booking.setStatus(BookingStatus.CHECKED_OUT);
        booking.getRoom().setStatus(RoomStatus.AVAILABLE);

        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse guestBookingCancel(Long id) {
        Booking booking = findBooking(id);

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new InvalidBookingException("Cannot cancel a booking with status " + booking.getStatus());
        }
        booking.setStatus(BookingStatus.CANCELLED);
        paymentRepository.findByBookingId(id)
                .ifPresent(p -> p.setPaymentStatus(PaymentStatus.REFUNDED));

        return BookingResponse.from(bookingRepository.save(booking));
    }

    public Booking findBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        accessCheck.ownerOrAdmin(booking.getGuest().getOwnerEmail()); // NEW
        return booking;
    }

    @Transactional
    public Booking confirmBooking(Long id) {
        Booking booking = findBooking(id);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new InvalidBookingException("Only a PENDING booking can be paid");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> searchBookings(BookingStatus status, String name, Pageable pageable) {
        return bookingRepository.searchBookings(status, name, pageable)
                .map(BookingResponse::from);
    }
}