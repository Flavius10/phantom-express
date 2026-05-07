package com.phantomexpress.config;

import com.phantomexpress.model.*;
import com.phantomexpress.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Seeds the in-memory database with gothic-themed stations, locomotives,
 * routes, and 7-day rolling schedules on application startup.
 *
 * Network topology (transfer journeys are possible via Blackmoor and Mournington):
 *
 *   Ravensworth ──[MP-001]──► Grimhaven ──► Blackmoor ──► Thornfield
 *                                               │
 *                      [IS-002]                 ▼
 *              Blackmoor ──► Ashgate ──► Duskvale ──► Wraith's End
 *
 *   Ravensworth ──[SF-003]──► Mournington ──► Duskvale
 *
 *   Mournington ──[CL-004]──► Thornfield ──► Wraith's End
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;
    private final RouteRepository routeRepository;
    private final RouteStopRepository routeStopRepository;
    private final ScheduleRepository scheduleRepository;

    @Override
    public void run(String... args) {
        log.info("Summoning the Phantom Express Railway network...");

        // ── Stations ─────────────────────────────────────────────────────────
        Station ravensworth = save(Station.builder().name("Ravensworth").code("RVW")
                .description("The city where ravens never sleep and clocks tick backwards").build());
        Station grimhaven = save(Station.builder().name("Grimhaven").code("GHV")
                .description("A port town shrouded in perpetual fog; fishermen dare not speak its name").build());
        Station blackmoor = save(Station.builder().name("Blackmoor").code("BLM")
                .description("The crossroads of shadow and light — the great junction of the gothic provinces").build());
        Station thornfield = save(Station.builder().name("Thornfield").code("THF")
                .description("Where the thorns grow tallest at midnight and the church bells sound at noon").build());
        Station ashgate = save(Station.builder().name("Ashgate").code("ASH")
                .description("Built upon the ruins of the old empire; its cobblestones are charcoal grey").build());
        Station duskvale = save(Station.builder().name("Duskvale").code("DSV")
                .description("A valley where dusk never fully yields to night; time moves strangely here").build());
        Station wraithsEnd = save(Station.builder().name("Wraith's End").code("WRE")
                .description("The final station... or so they say. Passengers have been known to disembark twice").build());
        Station mournington = save(Station.builder().name("Mournington").code("MRN")
                .description("Where mourning bells echo through cobblestone streets at every quarter hour").build());

        log.info("8 stations materialised from the mist.");

        // ── Trains ────────────────────────────────────────────────────────────
        Train midnightPhantom = save(Train.builder()
                .name("The Midnight Phantom").code("MP-001").totalSeats(80)
                .description("A coal-black locomotive that arrives only at the witching hour").build());
        Train ironSpecter = save(Train.builder()
                .name("The Iron Spectre").code("IS-002").totalSeats(120)
                .description("Forged from iron salvaged from sunken warships; passengers report spectral whispers").build());
        Train shadowFlyer = save(Train.builder()
                .name("The Shadow Flyer").code("SF-003").totalSeats(60)
                .description("The fastest train in the gothic provinces — none know the source of its speed").build());
        Train cursedLocomotive = save(Train.builder()
                .name("The Cursed Locomotive").code("CL-004").totalSeats(100)
                .description("Some say it runs on the last wishes of the departed; always on time").build());

        log.info("4 locomotives emerged from the dark forge.");

        // ── Route 1: The Northern Shadow Run ─────────────────────────────────
        // Ravensworth -> Grimhaven -> Blackmoor -> Thornfield  (MP-001)
        Route northernShadow = saveRoute("The Northern Shadow Run", midnightPhantom);
        saveStops(northernShadow,
                stop(ravensworth,  0, null,                 LocalTime.of(7, 0)),
                stop(grimhaven,    1, LocalTime.of(8, 30),  LocalTime.of(8, 45)),
                stop(blackmoor,    2, LocalTime.of(10, 15), LocalTime.of(10, 30)),
                stop(thornfield,   3, LocalTime.of(12, 0),  LocalTime.of(12, 0)));

        // ── Route 2: The Southern Spectre ─────────────────────────────────────
        // Blackmoor -> Ashgate -> Duskvale -> Wraith's End  (IS-002)
        Route southernSpecter = saveRoute("The Southern Spectre", ironSpecter);
        saveStops(southernSpecter,
                stop(blackmoor,   0, null,                 LocalTime.of(11, 0)),
                stop(ashgate,     1, LocalTime.of(12, 30), LocalTime.of(12, 45)),
                stop(duskvale,    2, LocalTime.of(14, 0),  LocalTime.of(14, 15)),
                stop(wraithsEnd,  3, LocalTime.of(16, 0),  LocalTime.of(16, 0)));

        // ── Route 3: The Midnight Express ────────────────────────────────────
        // Ravensworth -> Mournington -> Duskvale  (SF-003)
        Route midnightExpress = saveRoute("The Midnight Express", shadowFlyer);
        saveStops(midnightExpress,
                stop(ravensworth,  0, null,                 LocalTime.of(9, 0)),
                stop(mournington,  1, LocalTime.of(10, 30), LocalTime.of(10, 45)),
                stop(duskvale,     2, LocalTime.of(13, 0),  LocalTime.of(13, 0)));

        // ── Route 4: The Cursed Circuit ──────────────────────────────────────
        // Mournington -> Thornfield -> Wraith's End  (CL-004)
        Route cursedCircuit = saveRoute("The Cursed Circuit", cursedLocomotive);
        saveStops(cursedCircuit,
                stop(mournington, 0, null,                 LocalTime.of(13, 0)),
                stop(thornfield,  1, LocalTime.of(14, 30), LocalTime.of(14, 45)),
                stop(wraithsEnd,  2, LocalTime.of(16, 30), LocalTime.of(16, 30)));

        log.info("4 routes carved through the darkness.");

        // ── Schedules: 7-day rolling window ──────────────────────────────────
        LocalDate today = LocalDate.now();
        for (int d = 0; d < 7; d++) {
            LocalDate date = today.plusDays(d);
            scheduleRepository.save(schedule(northernShadow, date));
            scheduleRepository.save(schedule(southernSpecter, date));
            scheduleRepository.save(schedule(midnightExpress, date));
            scheduleRepository.save(schedule(cursedCircuit, date));
        }

        log.info("28 schedules conjured (7 days x 4 routes).");
        log.info("");
        log.info("Station codes: RVW, GHV, BLM, THF, ASH, DSV, WRE, MRN");
        log.info("Example journey search: GET /api/journeys/search?from=RVW&to=WRE&date={}", today);
        log.info("The Phantom Express Railway is open for passengers.");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Station save(Station s) { return stationRepository.save(s); }
    private Train save(Train t)     { return trainRepository.save(t); }

    private Route saveRoute(String name, Train train) {
        return routeRepository.save(Route.builder().name(name).train(train).stops(List.of()).build());
    }

    private void saveStops(Route route, RouteStop... stops) {
        for (RouteStop stop : stops) stop.setRoute(route);
        routeStopRepository.saveAll(List.of(stops));
    }

    private RouteStop stop(Station station, int order, LocalTime arrival, LocalTime departure) {
        return RouteStop.builder()
                .station(station).stopOrder(order)
                .arrivalTime(arrival).departureTime(departure)
                .build();
    }

    private Schedule schedule(Route route, LocalDate date) {
        return Schedule.builder().route(route).date(date).delayed(false).delayMinutes(0).build();
    }
}
