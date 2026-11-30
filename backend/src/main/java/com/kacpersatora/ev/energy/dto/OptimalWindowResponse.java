package com.kacpersatora.ev.energy.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

public record OptimalWindowResponse(
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm'Z'", timezone = "UTC")
        Instant startTime,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm'Z'", timezone = "UTC")
        Instant endTime,
        double cleanEnergyPercentage
) {
}
