package com.phantomexpress.service;

import com.phantomexpress.model.*;
import com.phantomexpress.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ScheduleRepository scheduleRepository;
    private final StationRepository stationRepository;
    private final EmailService emailService;

    @Transactional
    public Booking bookTickets(Long scheduleId, String customerName, String customerEmail,
                               int seats, String fromCode, String toCode) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found: " + scheduleId));

        Station from = stationRepository.findByCode(fromCode.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Unknown departure station: " + fromCode));
        Station to = stationRepository.findByCode(toCode.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Unknown arrival station: " + toCode));

        int booked = bookingRepository.countBookedSeatsForSchedule(schedule);
        int capacity = schedule.getRoute().getTrain().getTotalSeats();
        int remaining = capacity - booked;

        if (seats > remaining) {
            throw new IllegalStateException(
                    String.format(
                            "Overbooking prevented. Requested %d seat(s) but only %d remain on this service.",
                            seats, remaining));
        }

        String code = "PHX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Booking booking = Booking.builder()
                .schedule(schedule)
                .customerName(customerName)
                .customerEmail(customerEmail)
                .seats(seats)
                .confirmationCode(code)
                .bookedAt(LocalDateTime.now())
                .fromStation(from.getName())
                .toStation(to.getName())
                .build();

        Booking saved = bookingRepository.save(booking);
        emailService.sendBookingConfirmation(saved);
        return saved;
    }

    public List<Booking> getBookingsForSchedule(Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found: " + scheduleId));
        return bookingRepository.findBySchedule(schedule);
    }

    public Booking getByConfirmationCode(String code) {
        return bookingRepository.findByConfirmationCode(code)
                .orElseThrow(() -> new IllegalArgumentException("No booking found for code: " + code));
    }

    public int getAvailableSeats(Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found: " + scheduleId));
        int booked = bookingRepository.countBookedSeatsForSchedule(schedule);
        return schedule.getRoute().getTrain().getTotalSeats() - booked;
    }
}
