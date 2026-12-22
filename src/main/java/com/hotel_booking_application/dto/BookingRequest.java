package com.hotel_booking_application.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BookingRequest(

        @NotNull(message = "Guest id is required")
        Long guestId,

        @NotNull(message = "Room id is required")
        Long roomId,

        @NotNull(message = "Check-in date is required")
        @FutureOrPresent(message = "Check-in cannot be in the past")
        LocalDate checkInDate,

        @NotNull(message = "Check-out date is required")
        @Future(message = "Check-out must be a future date")
        LocalDate checkOutDate,

        @Min(value = 1, message = "At least 1 guest is required")
        Integer numberOfGuests


) {}