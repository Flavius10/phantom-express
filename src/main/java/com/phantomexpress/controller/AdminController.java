package com.phantomexpress.controller;

import com.phantomexpress.dto.*;
import com.phantomexpress.model.*;
import com.phantomexpress.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Admin-only operations. In a production app these would be protected by JWT / role checks.
 * For this demo, all /api/admin/** endpoints are unrestricted.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TrainService trainService;
    private final StationService stationService;
    private final RouteService routeService;
    private final AdminService adminService;

    // ── Stations ─────────────────────────────────────────────────────────────

    @GetMapping("/stations")
    public ResponseEntity<ApiResponse<List<Station>>> listStations() {
        return ResponseEntity.ok(ApiResponse.ok(stationService.getAllStations()));
    }

    @PostMapping("/stations")
    public ResponseEntity<ApiResponse<Station>> createStation(@Valid @RequestBody StationRequest req) {
        Station s = stationService.createStation(req.getName(), req.getCode(), req.getDescription());
        return ResponseEntity.ok(ApiResponse.ok("Station materialised from the mist.", s));
    }

    @PutMapping("/stations/{id}")
    public ResponseEntity<ApiResponse<Station>> updateStation(
            @PathVariable Long id, @Valid @RequestBody StationRequest req) {
        Station s = stationService.updateStation(id, req.getName(), req.getCode(), req.getDescription());
        return ResponseEntity.ok(ApiResponse.ok("Station reshaped by shadow.", s));
    }

    @DeleteMapping("/stations/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStation(@PathVariable Long id) {
        stationService.deleteStation(id);
        return ResponseEntity.ok(ApiResponse.ok("Station dissolved into fog.", null));
    }

    // ── Trains ────────────────────────────────────────────────────────────────

    @GetMapping("/trains")
    public ResponseEntity<ApiResponse<List<Train>>> listTrains() {
        return ResponseEntity.ok(ApiResponse.ok(trainService.getAllTrains()));
    }

    @PostMapping("/trains")
    public ResponseEntity<ApiResponse<Train>> createTrain(@Valid @RequestBody TrainRequest req) {
        Train t = trainService.createTrain(req.getName(), req.getCode(), req.getTotalSeats(), req.getDescription());
        return ResponseEntity.ok(ApiResponse.ok("A new locomotive emerges from the dark forge.", t));
    }

    @PutMapping("/trains/{id}")
    public ResponseEntity<ApiResponse<Train>> updateTrain(
            @PathVariable Long id, @Valid @RequestBody TrainRequest req) {
        Train t = trainService.updateTrain(id, req.getName(), req.getCode(), req.getTotalSeats(), req.getDescription());
        return ResponseEntity.ok(ApiResponse.ok("Train refitted in the shadow workshop.", t));
    }

    @DeleteMapping("/trains/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTrain(@PathVariable Long id) {
        trainService.deleteTrain(id);
        return ResponseEntity.ok(ApiResponse.ok("Train vanished into the abyss.", null));
    }

    // ── Routes ────────────────────────────────────────────────────────────────

    @GetMapping("/routes")
    public ResponseEntity<ApiResponse<List<Route>>> listRoutes() {
        return ResponseEntity.ok(ApiResponse.ok(routeService.getAllRoutes()));
    }

    @PostMapping("/routes")
    public ResponseEntity<ApiResponse<Route>> createRoute(@Valid @RequestBody RouteRequest req) {
        Route r = routeService.createRoute(req);
        return ResponseEntity.ok(ApiResponse.ok("New path carved through the darkness.", r));
    }

    @PutMapping("/routes/{id}/name")
    public ResponseEntity<ApiResponse<Route>> renameRoute(
            @PathVariable Long id, @RequestParam String name) {
        Route r = routeService.updateRouteName(id, name);
        return ResponseEntity.ok(ApiResponse.ok("Route name altered by the chronicler.", r));
    }

    @DeleteMapping("/routes/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRoute(@PathVariable Long id) {
        routeService.deleteRoute(id);
        return ResponseEntity.ok(ApiResponse.ok("Route swallowed by the void.", null));
    }

    @GetMapping("/routes/{id}/schedules")
    public ResponseEntity<ApiResponse<List<Schedule>>> routeSchedules(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(routeService.getSchedulesForRoute(id)));
    }

    // ── Schedules ─────────────────────────────────────────────────────────────

    @GetMapping("/schedules")
    public ResponseEntity<ApiResponse<List<Schedule>>> listSchedules() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllSchedules()));
    }

    @PostMapping("/schedules")
    public ResponseEntity<ApiResponse<Schedule>> createSchedule(
            @RequestParam Long routeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Schedule s = routeService.createSchedule(routeId, date);
        return ResponseEntity.ok(ApiResponse.ok("Schedule conjured from the calendar of shadows.", s));
    }

    // ── Delays ────────────────────────────────────────────────────────────────

    /**
     * Set a delay (in minutes) on a schedule.
     * All passengers will receive a delay notification telegram automatically.
     * Set minutes=0 to clear the delay.
     */
    @PostMapping("/schedules/{scheduleId}/delay")
    public ResponseEntity<ApiResponse<Schedule>> setDelay(
            @PathVariable Long scheduleId,
            @RequestParam int minutes) {
        Schedule s = adminService.setDelay(scheduleId, minutes);
        String msg = minutes > 0
                ? "Delay set to " + minutes + " min. Passenger telegrams dispatched."
                : "Delay cleared. The locomotive runs on time once more.";
        return ResponseEntity.ok(ApiResponse.ok(msg, s));
    }

    // ── Booking oversight ─────────────────────────────────────────────────────

    @GetMapping("/trains/{trainId}/bookings")
    public ResponseEntity<ApiResponse<List<Booking>>> trainBookings(@PathVariable Long trainId) {
        List<Booking> bookings = adminService.getAllBookingsForTrain(trainId);
        return ResponseEntity.ok(ApiResponse.ok(
                "Found " + bookings.size() + " booking(s) for this locomotive.", bookings));
    }
}
