package com.phantomexpress.repository;

import com.phantomexpress.model.Route;
import com.phantomexpress.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByRoute(Route route);
    List<Schedule> findByDate(LocalDate date);
    List<Schedule> findByRouteAndDate(Route route, LocalDate date);
}
