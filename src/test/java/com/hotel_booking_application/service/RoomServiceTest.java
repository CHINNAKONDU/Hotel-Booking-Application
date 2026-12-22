package com.hotel_booking_application.service;

import com.hotel_booking_application.dto.RoomRequest;
import com.hotel_booking_application.enums.RoomType;
import com.hotel_booking_application.exception.InvalidBookingException;
import com.hotel_booking_application.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock RoomRepository roomRepository;

    @InjectMocks RoomService roomService;

    @Test
    void shouldFailWhenHotelAlreadyHasTenRooms() {
        RoomRequest request = new RoomRequest(
                "111", RoomType.DELUXE, BigDecimal.valueOf(3000), 2, "Deluxe room");

        when(roomRepository.count()).thenReturn(10L);

        assertThrows(InvalidBookingException.class,
                () -> roomService.createRoom(request));

        verify(roomRepository, never()).save(any());
    }
}