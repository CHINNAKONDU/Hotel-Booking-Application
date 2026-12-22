package com.hotel_booking_application.service;

import com.hotel_booking_application.dto.GuestRequest;
import com.hotel_booking_application.dto.GuestResponse;
import com.hotel_booking_application.entity.Guest;
import com.hotel_booking_application.exception.DuplicateResourceException;
import com.hotel_booking_application.exception.ResourceNotFoundException;
import com.hotel_booking_application.repository.GuestRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;



@Service
@RequiredArgsConstructor
public class GuestService {
    private final GuestRepository guestRepository;

    @Transactional
    public GuestResponse createguest(@Valid @RequestBody GuestRequest guestRequest) {
        if(guestRepository.existsByEmail(guestRequest.email())){
            throw new DuplicateResourceException("Email already exists" + guestRequest.email());
        }

        Guest guest = new Guest();
        guest.setFullName(guestRequest.fullName());
        guest.setEmail(guestRequest.email());
        guest.setAddress(guestRequest.address());
        guest.setPhoneNumber(guestRequest.phone());
        guest.setIdProofType(guestRequest.idProofType());
        guest.setIdProofNumber(guestRequest.idProofNumber());
        guestRepository.save(guest);

        Guest Saved = guestRepository.save(guest);
        return GuestResponse.from(Saved);
    }
    @Transactional(readOnly = true)
    public GuestResponse getById(Long id) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + id));
        return GuestResponse.from(guest);
    }
    @Transactional(readOnly = true)
    public List<GuestResponse> getByAll() {
        return guestRepository.findAll().stream()
                .map(GuestResponse::from)
                .toList();
    }
    @Transactional
    public GuestResponse updatedById(Long id, GuestRequest guestRequest) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + id));

        if (guestRequest.fullName() != null) {
            guest.setFullName(guestRequest.fullName());
        }

        if (guestRequest.email() != null && !guestRequest.email().equals(guest.getEmail())) {
            if (guestRepository.existsByEmail(guestRequest.email())) {
                throw new DuplicateResourceException("Email already exists: " + guestRequest.email());
            }
            guest.setEmail(guestRequest.email());
        }

        Guest saved = guestRepository.save(guest);
        return GuestResponse.from(saved);
    }

    @Transactional
    public void deleteById(Long id) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + id));
        guestRepository.delete(guest);
    }

    public Guest findGuest(Long id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + id));
    }


    }


