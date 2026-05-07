package com.phantomexpress.controller;

import com.phantomexpress.dto.ApiResponse;
import com.phantomexpress.dto.JourneyOption;
import com.phantomexpress.service.JourneyService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/journeys")
@RequiredArgsConstructor
public class JourneyController {

    private final JourneyService journeyService;

    /**
     * Search for journeys between two stations on a given date.
     *
     * Example: GET /api/journeys/search?from=RVW&to=WRE&date=2026-05-08
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<JourneyOption>>> search(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<JourneyOption> options = journeyService.findJourneys(from, to, date);
        return ResponseEntity.ok(ApiResponse.ok(
                "Found " + options.size() + " journey option(s) through the shadows.", options));
    }
}
