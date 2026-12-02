package com.kacpersatora.ev.energy.dto;

import java.time.Instant;

public record OptimalWindowResponse(
        Instant startTime,
        Instant endTime,
        double cleanEnergyPercentage
) {
}
