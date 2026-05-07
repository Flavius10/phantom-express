package com.phantomexpress.service;

import com.phantomexpress.dto.JourneyOption;
import com.phantomexpress.model.*;
import com.phantomexpress.repository.ScheduleRepository;
import com.phantomexpress.repository.StationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JourneyService {

    private final StationRepository stationRepository;
    private final ScheduleRepository scheduleRepository;

    /**
     * Finds all direct and single-transfer journeys between two stations on a given date.
     * Uses a BFS-inspired approach scanning all available schedules.
     */
    public List<JourneyOption> findJourneys(String fromCode, String toCode, LocalDate date) {
        Station from = stationRepository.findByCode(fromCode.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown station code: '" + fromCode + "'. Check GET /api/stations for valid codes."));
        Station to = stationRepository.findByCode(toCode.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown station code: '" + toCode + "'. Check GET /api/stations for valid codes."));

        if (from.getId().equals(to.getId())) {
            throw new IllegalArgumentException("Departure and arrival station cannot be the same.");
        }

        List<Schedule> daySchedules = scheduleRepository.findByDate(date);
        List<JourneyOption> options = new ArrayList<>();

        // --- Direct journeys ---
        for (Schedule s : daySchedules) {
            List<RouteStop> stops = s.getRoute().getStops();
            Integer fi = indexOf(stops, from);
            Integer ti = indexOf(stops, to);
            if (fi != null && ti != null && fi < ti) {
                options.add(buildDirectOption(s, stops, fi, ti));
            }
        }

        // --- Single-transfer journeys ---
        for (Schedule s1 : daySchedules) {
            List<RouteStop> stops1 = s1.getRoute().getStops();
            Integer fi = indexOf(stops1, from);
            if (fi == null) continue;

            for (int ti = fi + 1; ti < stops1.size(); ti++) {
                Station transfer = stops1.get(ti).getStation();
                if (transfer.getId().equals(to.getId())) break; // direct, already found

                LocalTime arrivalAtTransfer = effectiveArrival(stops1.get(ti), s1.getDelayMinutes());

                for (Schedule s2 : daySchedules) {
                    if (s2.getId().equals(s1.getId())) continue;
                    List<RouteStop> stops2 = s2.getRoute().getStops();
                    Integer xi = indexOf(stops2, transfer);
                    Integer yi = indexOf(stops2, to);
                    if (xi == null || yi == null || xi >= yi) continue;

                    LocalTime depFromTransfer = stops2.get(xi).getDepartureTime()
                            .plusMinutes(s2.getDelayMinutes());

                    // At least 10 min connection time
                    if (!depFromTransfer.isAfter(arrivalAtTransfer.plusMinutes(10))) continue;

                    options.add(buildTransferOption(s1, stops1, fi, ti, s2, stops2, xi, yi, transfer));
                }
            }
        }

        if (options.isEmpty()) {
            throw new IllegalStateException(
                    "No journeys found between " + from.getName() + " and " + to.getName()
                    + " on " + date + ". The shadows offer no passage this day.");
        }

        options.sort(Comparator.comparing(o -> o.getSegments().get(0).getDepartureTime()));
        return options;
    }

    private JourneyOption buildDirectOption(Schedule s, List<RouteStop> stops, int fi, int ti) {
        RouteStop fromStop = stops.get(fi);
        RouteStop toStop = stops.get(ti);
        int delay = s.getDelayMinutes();

        return JourneyOption.builder()
                .type("DIRECT")
                .segments(List.of(JourneyOption.Segment.builder()
                        .trainName(s.getRoute().getTrain().getName())
                        .trainCode(s.getRoute().getTrain().getCode())
                        .routeName(s.getRoute().getName())
                        .scheduleId(s.getId())
                        .fromStation(fromStop.getStation().getName())
                        .toStation(toStop.getStation().getName())
                        .departureTime(fromStop.getDepartureTime().plusMinutes(delay))
                        .arrivalTime(effectiveArrival(toStop, delay))
                        .delayed(s.isDelayed())
                        .delayMinutes(delay)
                        .build()))
                .build();
    }

    private JourneyOption buildTransferOption(
            Schedule s1, List<RouteStop> stops1, int fi, int ti,
            Schedule s2, List<RouteStop> stops2, int xi, int yi,
            Station transfer) {

        int d1 = s1.getDelayMinutes();
        int d2 = s2.getDelayMinutes();

        JourneyOption.Segment leg1 = JourneyOption.Segment.builder()
                .trainName(s1.getRoute().getTrain().getName())
                .trainCode(s1.getRoute().getTrain().getCode())
                .routeName(s1.getRoute().getName())
                .scheduleId(s1.getId())
                .fromStation(stops1.get(fi).getStation().getName())
                .toStation(transfer.getName())
                .departureTime(stops1.get(fi).getDepartureTime().plusMinutes(d1))
                .arrivalTime(effectiveArrival(stops1.get(ti), d1))
                .delayed(s1.isDelayed())
                .delayMinutes(d1)
                .build();

        JourneyOption.Segment leg2 = JourneyOption.Segment.builder()
                .trainName(s2.getRoute().getTrain().getName())
                .trainCode(s2.getRoute().getTrain().getCode())
                .routeName(s2.getRoute().getName())
                .scheduleId(s2.getId())
                .fromStation(transfer.getName())
                .toStation(stops2.get(yi).getStation().getName())
                .departureTime(stops2.get(xi).getDepartureTime().plusMinutes(d2))
                .arrivalTime(effectiveArrival(stops2.get(yi), d2))
                .delayed(s2.isDelayed())
                .delayMinutes(d2)
                .build();

        return JourneyOption.builder()
                .type("TRANSFER at " + transfer.getName())
                .segments(List.of(leg1, leg2))
                .build();
    }

    private Integer indexOf(List<RouteStop> stops, Station station) {
        for (int i = 0; i < stops.size(); i++) {
            if (stops.get(i).getStation().getId().equals(station.getId())) return i;
        }
        return null;
    }

    private LocalTime effectiveArrival(RouteStop stop, int delayMinutes) {
        LocalTime base = stop.getArrivalTime() != null ? stop.getArrivalTime() : stop.getDepartureTime();
        return base.plusMinutes(delayMinutes);
    }
}
