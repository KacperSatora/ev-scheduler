package com.kacpersatora.ev.energy.dto;

import java.time.OffsetDateTime;
import java.util.List;

// Typos follow api response key names

public record CarbonApiResponse(List<Interval> data) {
    public record Interval(
            OffsetDateTime from,
            OffsetDateTime to,
            List<FuelMix> generationmix
    ) {
    }

    public record FuelMix(
            String fuel,
            double perc
    ) {
    }
}
