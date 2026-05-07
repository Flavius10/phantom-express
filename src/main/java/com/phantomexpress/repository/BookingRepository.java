package com.phantomexpress.repository;

import com.phantomexpress.model.Booking;
import com.phantomexpress.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findBySchedule(Schedule schedule);
    Optional<Booking> findByConfirmationCode(String confirmationCode);

    @Query("SELECT COALESCE(SUM(b.seats), 0) FROM Booking b WHERE b.schedule = :schedule")
    int countBookedSeatsForSchedule(@Param("schedule") Schedule schedule);
}
