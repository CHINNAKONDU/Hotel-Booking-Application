package com.hotel_booking_application.repository;

import com.hotel_booking_application.entity.Room;
import com.hotel_booking_application.enums.RoomType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByRoomNumber(String roomNumber);

    @Query("""
            SELECT r FROM Room r
            WHERE r.status <> com.hotel_booking_application.enums.RoomStatus.MAINTENANCE
            AND r.id NOT IN (
                SELECT b.room.id FROM Booking b
                WHERE b.status IN (com.hotel_booking_application.enums.BookingStatus.PENDING,
                                   com.hotel_booking_application.enums.BookingStatus.CONFIRMED,
                                   com.hotel_booking_application.enums.BookingStatus.CHECKED_IN)
                AND b.checkInDate < :checkOut
                AND b.checkOutDate > :checkIn
            )
            """)
    List<Room> findAvailableRooms(@Param("checkIn") LocalDate checkIn,
                                  @Param("checkOut") LocalDate checkOut);

    @Query("""
            SELECT r FROM Room r
            WHERE (:type IS NULL OR r.roomType = :type)
            AND (:maxPrice IS NULL OR r.pricePerNight <= :maxPrice)
            """)
    Page<Room> searchRooms(@Param("type") RoomType type,
                           @Param("maxPrice") BigDecimal maxPrice,
                           Pageable pageable);
}