package com.phantomexpress.dto;

import lombok.*;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JourneyOption {

    private String type; // "DIRECT" or "TRANSFER"
    private List<Segment> segments;

    public LocalTime overallDeparture() {
        return segments.isEmpty() ? null : segments.get(0).getDepartureTime();
    }

    public LocalTime overallArrival() {
        return segments.isEmpty() ? null : segments.get(segments.size() - 1).getArrivalTime();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Segment {
        private String trainName;
        private String trainCode;
        private String routeName;
        private Long scheduleId;
        private String fromStation;
        private String toStation;
        private LocalTime departureTime;
        private LocalTime arrivalTime;
        private boolean delayed;
        private int delayMinutes;
    }
}
