package com.hotel_booking_application.repository;

import com.hotel_booking_application.entity.Guest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestRepository extends JpaRepository<Guest, Long> {
    boolean existsByEmail(@NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email);
}
