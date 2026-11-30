package com.kacpersatora.ev.energy;

import com.kacpersatora.ev.energy.dto.CarbonApiResponse;
import com.kacpersatora.ev.energy.dto.CarbonApiResponse.FuelMix;
import com.kacpersatora.ev.energy.dto.CarbonApiResponse.Interval;
import com.kacpersatora.ev.energy.dto.DailyEnergyMixResponse;
import com.kacpersatora.ev.energy.dto.OptimalWindowResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnergyServiceTest {

    @Mock
    private CarbonIntensityClient carbonIntensityClient;

    private EnergyService energyService;

    @BeforeEach
    void setUp() {
        // Freeze time at 2026-12-01 10:00 UTC so tests are 100% repeatable
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);
        energyService = new EnergyService(carbonIntensityClient, fixedClock);
    }

    @Test
    void shouldCalculateThreeDayMixAndIgnoreOutOfRangeAndPartialDaysGracefully() {
        List<CarbonApiResponse.Interval> mockIntervals = List.of(
                // Boundary bleed from yesterday - should be ignored
                interval("2026-11-30T23:30Z", "2026-12-01T00:00Z", 100.0, 0.0, 0.0),
                // Day 1 (today): 2 intervals -> avg wind 40, solar 15, gas 45 => clean 55%
                interval("2026-12-01T00:00Z", "2026-12-01T00:30Z", 50.0, 10.0, 40.0),
                interval("2026-12-01T00:30Z", "2026-12-01T01:00Z", 30.0, 20.0, 50.0)
                // Day 2 & Day 3 missing -> should return 0 intervals & partial=true instead of crashing
        );

        when(carbonIntensityClient.fetchGenerationMix(any(), any())).thenReturn(mockIntervals);

        List<DailyEnergyMixResponse> result = energyService.getThreeDayEnergyMix();

        assertThat(result).hasSize(3);

        DailyEnergyMixResponse day1 = result.get(0);
        assertThat(day1.date()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(day1.averageMix().get("wind")).isEqualTo(40.0);
        assertThat(day1.averageMix().get("solar")).isEqualTo(15.0);
        assertThat(day1.averageMix().get("gas")).isEqualTo(45.0);
        assertThat(day1.cleanEnergyPercentage()).isEqualTo(55.0);
        assertThat(day1.intervalsCount()).isEqualTo(2);
        assertThat(day1.partial()).isTrue();

        DailyEnergyMixResponse day3 = result.get(2);
        assertThat(day3.date()).isEqualTo(LocalDate.of(2026, 12, 3));
        assertThat(day3.intervalsCount()).isZero();
        assertThat(day3.partial()).isTrue();
    }

    @Test
    void shouldFindOptimalWindowCrossingMidnight() {
        // 2-hour window requires 4 consecutive 30-min slots.
        // Best 4 slots: 23:00 -> 01:00 with clean energy (80 + 90 + 70 + 80) / 4 = 80.0%
        List<CarbonApiResponse.Interval> mockIntervals = List.of(
                interval("2026-12-01T22:30Z", "2026-12-01T23:00Z", 20.0, 0.0, 80.0),
                interval("2026-12-01T23:00Z", "2026-12-01T23:30Z", 80.0, 0.0, 20.0),
                interval("2026-12-01T23:30Z", "2026-12-02T00:00Z", 90.0, 0.0, 10.0),
                interval("2026-12-02T00:00Z", "2026-12-02T00:30Z", 70.0, 0.0, 30.0),
                interval("2026-12-02T00:30Z", "2026-12-02T01:00Z", 80.0, 0.0, 20.0),
                interval("2026-12-02T01:00Z", "2026-12-02T01:30Z", 10.0, 0.0, 90.0)
        );

        when(carbonIntensityClient.fetchGenerationMix(any(), any())).thenReturn(mockIntervals);

        OptimalWindowResponse result = energyService.getOptimalChargingWindow(2);

        assertThat(result.startTime()).isEqualTo(Instant.parse("2026-12-01T23:00:00Z"));
        assertThat(result.endTime()).isEqualTo(Instant.parse("2026-12-02T01:00:00Z"));
        assertThat(result.cleanEnergyPercentage()).isEqualTo(80.0);
    }

    @Test
    void shouldRejectNonContiguousForecastWhenApiHasGaps() {
        // 4 intervals exist, but there is a 1-hour gap between 11:00 and 12:00
        List<CarbonApiResponse.Interval> gappedIntervals = List.of(
                interval("2026-12-01T10:00Z", "2026-12-01T10:30Z", 80.0, 0.0, 20.0),
                interval("2026-12-01T10:30Z", "2026-12-01T11:00Z", 80.0, 0.0, 20.0),
                interval("2026-12-01T12:00Z", "2026-12-01T12:30Z", 80.0, 0.0, 20.0),
                interval("2026-12-01T12:30Z", "2026-12-01T13:00Z", 80.0, 0.0, 20.0)
        );

        when(carbonIntensityClient.fetchGenerationMix(any(), any())).thenReturn(gappedIntervals);

        assertThatThrownBy(() -> energyService.getOptimalChargingWindow(2))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void shouldRejectInvalidChargingDuration() {
        assertThatThrownBy(() -> energyService.getOptimalChargingWindow(0))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThatThrownBy(() -> energyService.getOptimalChargingWindow(7))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private CarbonApiResponse.Interval interval(String from, String to, double wind, double solar, double gas) {
        return new CarbonApiResponse.Interval(
                OffsetDateTime.parse(from),
                OffsetDateTime.parse(to),
                List.of(
                        new CarbonApiResponse.FuelMix("wind", wind),
                        new CarbonApiResponse.FuelMix("solar", solar),
                        new CarbonApiResponse.FuelMix("gas", gas)
                )
        );
    }
}
