package com.phantomexpress.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteRequest {

    @NotBlank(message = "Route name is required")
    private String name;

    @NotNull(message = "Train ID is required")
    private Long trainId;

    @NotEmpty(message = "Route must have at least two stops")
    @Size(min = 2, message = "Route must have at least two stops")
    private List<StopRequest> stops;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StopRequest {
        @NotBlank(message = "Station code is required")
        private String stationCode;

        @NotNull(message = "Departure time is required")
        private LocalTime departureTime;

        private LocalTime arrivalTime;
    }
}
