package com.phantomexpress.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StationRequest {

    @NotBlank(message = "Station name is required")
    private String name;

    @NotBlank(message = "Station code is required")
    @Size(min = 2, max = 5, message = "Station code must be 2-5 characters")
    private String code;

    private String description;
}
