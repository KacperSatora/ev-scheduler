package com.kacpersatora.ev.energy.dto;

import java.time.LocalDate;
import java.util.Map;

public record DailyEnergyMixResponse(
        LocalDate date,
        Map<String, Double> averageMix,
        double cleanEnergyPercentage,
        int intervalsCount,
        boolean partial
) {
}
