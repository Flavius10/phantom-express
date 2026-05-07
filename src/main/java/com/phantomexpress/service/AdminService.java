package com.phantomexpress.service;

import com.phantomexpress.model.*;
import com.phantomexpress.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final ScheduleRepository scheduleRepository;
    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    @Transactional
    public Schedule setDelay(Long scheduleId, int delayMinutes) {
        if (delayMinutes < 0) {
            throw new IllegalArgumentException("Delay cannot be negative.");
        }

        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found: " + scheduleId));

        schedule.setDelayed(delayMinutes > 0);
        schedule.setDelayMinutes(delayMinutes);
        schedule = scheduleRepository.save(schedule);

        if (delayMinutes > 0) {
            String trainName = schedule.getRoute().getTrain().getName();
            List<Booking> affected = bookingRepository.findBySchedule(schedule);
            for (Booking booking : affected) {
                emailService.sendDelayNotification(booking, delayMinutes, trainName);
            }
        }

        return schedule;
    }

    public List<Booking> getAllBookingsForTrain(Long trainId) {
        return scheduleRepository.findAll().stream()
                .filter(s -> s.getRoute().getTrain().getId().equals(trainId))
                .flatMap(s -> bookingRepository.findBySchedule(s).stream())
                .toList();
    }

    public List<Schedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }
}
