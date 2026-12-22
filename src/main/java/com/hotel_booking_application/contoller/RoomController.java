package com.hotel_booking_application.contoller;

import com.hotel_booking_application.dto.RoomRequest;
import com.hotel_booking_application.dto.RoomResponse;
import com.hotel_booking_application.entity.Room;
import com.hotel_booking_application.enums.RoomType;
import com.hotel_booking_application.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/room")
public class RoomController {

    private final RoomService roomService;

    @PostMapping("/create")
    public ResponseEntity<RoomResponse> createdRoom( @Valid @RequestBody RoomRequest roomRequest) {
        return  ResponseEntity.status(HttpStatus.CREATED).body(roomService.createRoom(roomRequest));
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<RoomResponse> getRoom(@PathVariable Long id) {
        return ResponseEntity.ok(roomService.getRoomById(id));
    }

    @GetMapping("/get/All")
    public ResponseEntity<List<RoomResponse>> getAllRooms() {
        return ResponseEntity .ok(roomService.getAllRooms());
    }
    @DeleteMapping("/{id}")
    public  ResponseEntity<String> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok("Deleted succesfully :" +id);
    }

    @PutMapping("/{id}")
    public RoomResponse updateRoom(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return roomService.updateRoom(id, request);
    }

    @GetMapping("/available")
    public List<RoomResponse> getAvailableRooms(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        return roomService.getAvailableRooms(checkIn, checkOut);
    }

    @GetMapping("/search")
    public Page<RoomResponse> searchRooms(
            @RequestParam(required = false) RoomType type,
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 5, sort = "id") Pageable pageable) {
        return roomService.searchRooms(type, maxPrice, pageable);
    }

}
