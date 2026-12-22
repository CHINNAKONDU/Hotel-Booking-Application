package com.hotel_booking_application.dto;

import com.hotel_booking_application.entity.Guest;

public record GuestResponse(
        Long id,
        String fullName,
        String email,
        String phoneNumber,
        String address,
        String idProofType,
        String idProofNumber


) {
    public static  GuestResponse from(Guest guest){
        return new GuestResponse(
                guest.getId(),
                guest.getFullName(),
                guest.getEmail(),
                guest.getPhoneNumber(),
                guest.getAddress(),
                guest.getIdProofType(),
                guest.getIdProofNumber()
        );
    }
}
