package com.phantomexpress.service;

import com.phantomexpress.dto.RouteRequest;
import com.phantomexpress.model.*;
import com.phantomexpress.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final TrainRepository trainRepository;
    private final StationRepository stationRepository;
    private final RouteStopRepository routeStopRepository;
    private final ScheduleRepository scheduleRepository;

    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

    public Route getById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Route not found with id: " + id));
    }

    @Transactional
    public Route createRoute(RouteRequest request) {
        Train train = trainRepository.findById(request.getTrainId())
                .orElseThrow(() -> new IllegalArgumentException("Train not found: " + request.getTrainId()));

        Route route = Route.builder()
                .name(request.getName())
                .train(train)
                .stops(new ArrayList<>())
                .build();
        route = routeRepository.save(route);

        List<RouteStop> stops = new ArrayList<>();
        for (int i = 0; i < request.getStops().size(); i++) {
            RouteRequest.StopRequest sr = request.getStops().get(i);
            Station station = stationRepository.findByCode(sr.getStationCode().toUpperCase())
                    .orElseThrow(() -> new IllegalArgumentException("Station not found: " + sr.getStationCode()));

            stops.add(RouteStop.builder()
                    .route(route)
                    .station(station)
                    .stopOrder(i)
                    .departureTime(sr.getDepartureTime())
                    .arrivalTime(sr.getArrivalTime())
                    .build());
        }
        routeStopRepository.saveAll(stops);
        route.setStops(stops);
        return route;
    }

    @Transactional
    public Route updateRouteName(Long id, String newName) {
        Route route = getById(id);
        route.setName(newName);
        return routeRepository.save(route);
    }

    @Transactional
    public void deleteRoute(Long id) {
        Route route = getById(id);
        routeRepository.delete(route);
    }

    public Schedule createSchedule(Long routeId, LocalDate date) {
        Route route = getById(routeId);
        if (!scheduleRepository.findByRouteAndDate(route, date).isEmpty()) {
            throw new IllegalArgumentException("A schedule for this route on " + date + " already exists.");
        }
        Schedule schedule = Schedule.builder()
                .route(route)
                .date(date)
                .delayed(false)
                .delayMinutes(0)
                .build();
        return scheduleRepository.save(schedule);
    }

    public List<Schedule> getSchedulesForRoute(Long routeId) {
        Route route = getById(routeId);
        return scheduleRepository.findByRoute(route);
    }
}
