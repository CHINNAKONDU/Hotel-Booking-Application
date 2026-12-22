package com.hotel_booking_application.repository;

import com.hotel_booking_application.entity.Booking;
import com.hotel_booking_application.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {


        List<Booking> findByGuestId(Long guestId);

        @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.room.id = :roomId
        AND b.status IN (com.hotel_booking_application.enums.BookingStatus.PENDING,
                         com.hotel_booking_application.enums.BookingStatus.CONFIRMED,
                         com.hotel_booking_application.enums.BookingStatus.CHECKED_IN)
        AND b.checkInDate < :checkOut
        AND b.checkOutDate > :checkIn
        """)
        boolean existsOverlappingBooking(@Param("roomId") Long roomId,
                                         @Param("checkIn") LocalDate checkIn,
                                         @Param("checkOut") LocalDate checkOut);



    @Query("""
        SELECT b FROM Booking b
        WHERE (:status IS NULL OR b.status = :status)
        AND (:name IS NULL OR LOWER(b.guest.fullName) LIKE LOWER(CONCAT('%', :name, '%')))
        """)
    Page<Booking> searchBookings(@Param("status") BookingStatus status,
                                 @Param("name") String name,
                                 Pageable pageable);
    }




