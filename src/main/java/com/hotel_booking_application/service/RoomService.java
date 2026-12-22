package com.hotel_booking_application.service;

import com.hotel_booking_application.dto.RoomRequest;
import com.hotel_booking_application.dto.RoomResponse;
import com.hotel_booking_application.entity.Room;
import com.hotel_booking_application.enums.RoomType;
import com.hotel_booking_application.exception.DuplicateResourceException;
import com.hotel_booking_application.exception.InvalidBookingException;
import com.hotel_booking_application.exception.ResourceNotFoundException;
import com.hotel_booking_application.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {
    private final RoomRepository roomRepository;

    private static final int MAX_ROOMS = 10;

    @Transactional
    public RoomResponse createRoom(RoomRequest roomRequest) {
        if (roomRepository.count() >= MAX_ROOMS) {
            throw new InvalidBookingException("Hotel has only " + MAX_ROOMS + " rooms. Cannot add more");
        }
        if (roomRepository.existsByRoomNumber(roomRequest.roomNumber())) {
            throw new DuplicateResourceException(
                    "Room already exists with number: " + roomRequest.roomNumber());
        }
        Room room = new Room();
        room.setRoomNumber(roomRequest.roomNumber());
        room.setRoomType(roomRequest.roomType());
        room.setCapacity(roomRequest.capacity());
        room.setPricePerNight(roomRequest.pricePerNight());
        room.setDescription(roomRequest.description());

        Room savedRoom = roomRepository.save(room);
        return RoomResponse.from(savedRoom);
    }

@Transactional(readOnly = true)
public RoomResponse getRoomById (Long id){
   Room room = roomRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Room not found with id: " + id));
   return RoomResponse.from(room);
}
@Transactional(readOnly = true)
public List<RoomResponse> getAllRooms(){
      return roomRepository.findAll().stream()
            .map(RoomResponse::from)
            .toList();

}
@Transactional
    public void deleteRoom(Long id){
     Room room =  roomRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Room not found with id: " + id));
         roomRepository.delete(room);
    }
    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = findRoom(id);

        if (!room.getRoomNumber().equals(request.roomNumber())
                && roomRepository.existsByRoomNumber(request.roomNumber())) {
            throw new DuplicateResourceException(
                    "Room already exists with number: " + request.roomNumber());
        }

        room.setRoomNumber(request.roomNumber());
        room.setRoomType(request.roomType());
        room.setCapacity(request.capacity());
        room.setPricePerNight(request.pricePerNight());
        room.setDescription(request.description());

        return RoomResponse.from(roomRepository.save(room));
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> getAvailableRooms(LocalDate checkIn, LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidBookingException("Check-out must be after check-in");
        }
        return roomRepository.findAvailableRooms(checkIn, checkOut).stream()
                .map(RoomResponse::from)
                .toList();
    }
    public Room findRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<RoomResponse> searchRooms(RoomType type, BigDecimal maxPrice, Pageable pageable) {
        return roomRepository.searchRooms(type, maxPrice, pageable)
                .map(RoomResponse::from);
    }


}
