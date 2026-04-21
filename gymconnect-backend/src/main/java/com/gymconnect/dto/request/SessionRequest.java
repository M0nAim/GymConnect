package com.gymconnect.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class SessionRequest {

    @NotNull(message = "Date is required")
    private LocalDate date;

    private Integer durationMinutes;

    private String notes;
}