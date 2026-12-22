package com.hotel_booking_application.service;

import com.hotel_booking_application.config.AccessCheck;
import com.hotel_booking_application.dto.GuestRequest;
import com.hotel_booking_application.dto.GuestResponse;
import com.hotel_booking_application.entity.Guest;
import com.hotel_booking_application.exception.DuplicateResourceException;
import com.hotel_booking_application.exception.ResourceNotFoundException;
import com.hotel_booking_application.repository.GuestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GuestService {
    private final GuestRepository guestRepository;
    private final AccessCheck accessCheck; // NEW

    @Transactional
    public GuestResponse createguest(GuestRequest guestRequest) {
        if (guestRepository.existsByEmail(guestRequest.email())) {
            throw new DuplicateResourceException("Email already exists: " + guestRequest.email());
        }

        Guest guest = new Guest();
        guest.setFullName(guestRequest.fullName());
        guest.setEmail(guestRequest.email());
        guest.setAddress(guestRequest.address());
        guest.setPhoneNumber(guestRequest.phone());
        guest.setIdProofType(guestRequest.idProofType());
        guest.setIdProofNumber(guestRequest.idProofNumber());
        guest.setOwnerEmail(SecurityContextHolder.getContext().getAuthentication().getName());

        return GuestResponse.from(guestRepository.save(guest));
    }

    @Transactional(readOnly = true)
    public GuestResponse getById(Long id) {
        return GuestResponse.from(findGuest(id));
    }

    @Transactional(readOnly = true)
    public List<GuestResponse> getByAll() {
        return guestRepository.findAll().stream()
                .map(GuestResponse::from)
                .toList();
    }

    @Transactional
    public GuestResponse updatedById(Long id, GuestRequest guestRequest) {
        Guest guest = findGuest(id);

        if (guestRequest.fullName() != null) {
            guest.setFullName(guestRequest.fullName());
        }
        if (guestRequest.email() != null && !guestRequest.email().equals(guest.getEmail())) {
            if (guestRepository.existsByEmail(guestRequest.email())) {
                throw new DuplicateResourceException("Email already exists: " + guestRequest.email());
            }
            guest.setEmail(guestRequest.email());
        }
        if (guestRequest.phone() != null) {
            guest.setPhoneNumber(guestRequest.phone());
        }
        if (guestRequest.address() != null) {
            guest.setAddress(guestRequest.address());
        }
        if (guestRequest.idProofType() != null) {
            guest.setIdProofType(guestRequest.idProofType());
        }
        if (guestRequest.idProofNumber() != null) {
            guest.setIdProofNumber(guestRequest.idProofNumber());
        }

        return GuestResponse.from(guestRepository.save(guest));
    }

    @Transactional
    public void deleteById(Long id) {
        guestRepository.delete(findGuest(id));
    }

    public Guest findGuest(Long id) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + id));
        accessCheck.ownerOrAdmin(guest.getOwnerEmail()); // NEW
        return guest;
    }
}