package com.hotel_booking_application.dto;

import ch.qos.logback.core.status.Status;
import com.hotel_booking_application.entity.Room;
import com.hotel_booking_application.enums.RoomStatus;
import com.hotel_booking_application.enums.RoomType;

import java.math.BigDecimal;

public record RoomResponse (

    Long id,
    String roomNumber,
    RoomType roomType,
    BigDecimal pricePerNight,
    Integer capacity,
    RoomStatus status,
    String description


){

    public static RoomResponse from(Room room){
       return new RoomResponse(
               room.getId(),
               room.getRoomNumber(),
               room.getRoomType(),
               room.getPricePerNight(),
               room.getCapacity(),
               room.getStatus(),
               room.getDescription()

       );

    }

}
