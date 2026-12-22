package com.hotel_booking_application.repository;

import com.hotel_booking_application.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}