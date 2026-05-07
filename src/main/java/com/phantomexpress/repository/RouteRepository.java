package com.phantomexpress.repository;

import com.phantomexpress.model.Route;
import com.phantomexpress.model.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RouteRepository extends JpaRepository<Route, Long> {
    List<Route> findByTrain(Train train);
}
