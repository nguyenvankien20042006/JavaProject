package com.example.project.model.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BookingRequest {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @NotNull(message = "startTime is required")
    @FutureOrPresent(message = "startTime must be in the future or present")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @NotNull(message = "endTime is required")
    @FutureOrPresent(message = "endTime must be in the future or present")
    private LocalDateTime endTime;
}
