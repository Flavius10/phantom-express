package com.phantomexpress.controller;

import com.phantomexpress.dto.ApiResponse;
import com.phantomexpress.dto.BookingRequest;
import com.phantomexpress.model.Booking;
import com.phantomexpress.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    /**
     * Book one or more seats on a specific schedule.
     *
     * POST /api/bookings
     * Body: { "scheduleId": 1, "customerName": "...", "customerEmail": "...",
     *         "seats": 2, "fromStationCode": "RVW", "toStationCode": "WRE" }
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Booking>> book(@Valid @RequestBody BookingRequest request) {
        Booking booking = bookingService.bookTickets(
                request.getScheduleId(),
                request.getCustomerName(),
                request.getCustomerEmail(),
                request.getSeats(),
                request.getFromStationCode(),
                request.getToStationCode()
        );
        return ResponseEntity.ok(ApiResponse.ok(
                "Booking confirmed! Your confirmation code: " + booking.getConfirmationCode(),
                booking));
    }

    /** Look up a booking by its confirmation code. */
    @GetMapping("/{confirmationCode}")
    public ResponseEntity<ApiResponse<Booking>> getByCode(@PathVariable String confirmationCode) {
        Booking booking = bookingService.getByConfirmationCode(confirmationCode);
        return ResponseEntity.ok(ApiResponse.ok(booking));
    }

    /** List all bookings for a specific schedule. */
    @GetMapping("/schedule/{scheduleId}")
    public ResponseEntity<ApiResponse<List<Booking>>> getBySchedule(@PathVariable Long scheduleId) {
        List<Booking> bookings = bookingService.getBookingsForSchedule(scheduleId);
        return ResponseEntity.ok(ApiResponse.ok(bookings));
    }

    /** Check how many seats remain on a schedule. */
    @GetMapping("/schedule/{scheduleId}/availability")
    public ResponseEntity<ApiResponse<Integer>> availability(@PathVariable Long scheduleId) {
        int seats = bookingService.getAvailableSeats(scheduleId);
        return ResponseEntity.ok(ApiResponse.ok("Available seats: " + seats, seats));
    }
}
