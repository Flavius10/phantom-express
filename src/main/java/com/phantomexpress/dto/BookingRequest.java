package com.phantomexpress.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {

    @NotNull(message = "Schedule ID is required")
    private Long scheduleId;

    @NotBlank(message = "Customer name is required")
    private String customerName;

    @NotBlank(message = "Customer email is required")
    @Email(message = "Must be a valid email address")
    private String customerEmail;

    @Min(value = 1, message = "Must book at least 1 seat")
    @Max(value = 20, message = "Cannot book more than 20 seats at once")
    private int seats;

    @NotBlank(message = "Departure station code is required")
    private String fromStationCode;

    @NotBlank(message = "Arrival station code is required")
    private String toStationCode;
}
