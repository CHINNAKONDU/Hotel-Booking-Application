package com.hotel_booking_application.dto;

import com.hotel_booking_application.enums.Role;

public record AuthResponse(
        String token,
        String email,
        Role role
) {}