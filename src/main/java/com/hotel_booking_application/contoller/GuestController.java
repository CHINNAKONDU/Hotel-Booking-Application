package com.hotel_booking_application.contoller;

import com.hotel_booking_application.dto.GuestRequest;
import com.hotel_booking_application.dto.GuestResponse;
import com.hotel_booking_application.service.GuestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/guest")
@RequiredArgsConstructor
public class GuestController {
    private final GuestService guestService;

    @PostMapping("/create")
    public ResponseEntity<GuestResponse> createguest( @Valid @RequestBody GuestRequest guestRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(guestService.createguest(guestRequest));
    }
    @GetMapping("/get/{id}")
    public ResponseEntity<GuestResponse> getguest(@PathVariable Long id) {
        return  ResponseEntity.ok(guestService.getById(id));
    }
    @GetMapping("/get/All")
    public ResponseEntity<List<GuestResponse>> getAllguest() {
        return ResponseEntity.ok(guestService.getByAll());
    }
    @PatchMapping("update/{id}")
    public ResponseEntity<GuestResponse> updateguest(@PathVariable Long id,@RequestBody GuestRequest guestRequest) {
        return ResponseEntity.ok(guestService.updatedById(id,guestRequest));
    }
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteguest(@PathVariable Long id) {
     guestService.deleteById(id);
     return ResponseEntity.ok().body("Delete guest successfully");
    }



}
