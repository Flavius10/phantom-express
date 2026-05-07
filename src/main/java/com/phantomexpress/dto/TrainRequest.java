package com.phantomexpress.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainRequest {

    @NotBlank(message = "Train name is required")
    private String name;

    @NotBlank(message = "Train code is required")
    private String code;

    @Min(value = 1, message = "Train must have at least 1 seat")
    private int totalSeats;

    private String description;
}
