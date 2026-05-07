package com.phantomexpress.repository;

import com.phantomexpress.model.RouteStop;
import com.phantomexpress.model.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RouteStopRepository extends JpaRepository<RouteStop, Long> {
    List<RouteStop> findByStation(Station station);
}
