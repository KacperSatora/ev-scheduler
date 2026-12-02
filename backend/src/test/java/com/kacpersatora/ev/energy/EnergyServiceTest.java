package com.kacpersatora.ev.energy;

import com.kacpersatora.ev.energy.dto.CarbonApiResponse;
import com.kacpersatora.ev.energy.dto.DailyEnergyMixResponse;
import com.kacpersatora.ev.energy.dto.OptimalWindowResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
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
        energyService = new EnergyService(carbonIntensityClient);
    }

    @Test
    void shouldCalculateThreeDayMixAndHandleMissingDays() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        OffsetDateTime dayStart = today.atStartOfDay().atOffset(ZoneOffset.UTC);

        List<CarbonApiResponse.Interval> mockIntervals = List.of(
                interval(dayStart.minusMinutes(30), dayStart, 100.0, 0.0, 0.0),
                interval(dayStart, dayStart.plusMinutes(30), 50.0, 10.0, 40.0),
                interval(dayStart.plusMinutes(30), dayStart.plusMinutes(60), 30.0, 20.0, 50.0)
        );

        when(carbonIntensityClient.fetchGenerationMix(any(), any())).thenReturn(mockIntervals);

        List<DailyEnergyMixResponse> result = energyService.getThreeDayEnergyMix();

        assertThat(result).hasSize(3);

        DailyEnergyMixResponse day1 = result.get(0);
        assertThat(day1.date()).isEqualTo(today);
        assertThat(day1.averageMix().get("wind")).isEqualTo(40.0);
        assertThat(day1.averageMix().get("solar")).isEqualTo(15.0);
        assertThat(day1.averageMix().get("gas")).isEqualTo(45.0);
        assertThat(day1.cleanEnergyPercentage()).isEqualTo(55.0);

        DailyEnergyMixResponse day3 = result.get(2);
        assertThat(day3.date()).isEqualTo(today.plusDays(2));
        assertThat(day3.averageMix()).isEmpty();
        assertThat(day3.cleanEnergyPercentage()).isZero();
    }

    @Test
    void shouldFindOptimalWindowCrossingMidnight() {
        OffsetDateTime base = LocalDate.now(ZoneOffset.UTC)
                .plusDays(1)
                .atTime(22, 30)
                .atOffset(ZoneOffset.UTC);

        List<CarbonApiResponse.Interval> mockIntervals = List.of(
                interval(base, base.plusMinutes(30), 20.0, 0.0, 80.0),
                interval(base.plusMinutes(30), base.plusMinutes(60), 80.0, 0.0, 20.0),
                interval(base.plusMinutes(60), base.plusMinutes(90), 90.0, 0.0, 10.0),
                interval(base.plusMinutes(90), base.plusMinutes(120), 70.0, 0.0, 30.0),
                interval(base.plusMinutes(120), base.plusMinutes(150), 80.0, 0.0, 20.0),
                interval(base.plusMinutes(150), base.plusMinutes(180), 10.0, 0.0, 90.0)
        );

        when(carbonIntensityClient.fetchGenerationMix(any(), any())).thenReturn(mockIntervals);

        OptimalWindowResponse result = energyService.getOptimalChargingWindow(2);

        assertThat(result.startTime()).isEqualTo(base.plusMinutes(30).toInstant());
        assertThat(result.endTime()).isEqualTo(base.plusMinutes(150).toInstant());
        assertThat(result.cleanEnergyPercentage()).isEqualTo(80.0);
    }

    @Test
    void shouldRejectNonContiguousForecastWhenApiHasGaps() {
        OffsetDateTime start = OffsetDateTime.now(ZoneOffset.UTC)
                .plusHours(2)
                .truncatedTo(ChronoUnit.HOURS);

        List<CarbonApiResponse.Interval> gappedIntervals = List.of(
                interval(start, start.plusMinutes(30), 80.0, 0.0, 20.0),
                interval(start.plusMinutes(30), start.plusMinutes(60), 80.0, 0.0, 20.0),
                interval(start.plusMinutes(120), start.plusMinutes(150), 80.0, 0.0, 20.0),
                interval(start.plusMinutes(150), start.plusMinutes(180), 80.0, 0.0, 20.0)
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

    private CarbonApiResponse.Interval interval(OffsetDateTime from, OffsetDateTime to, double wind, double solar, double gas) {
        return new CarbonApiResponse.Interval(
                from,
                to,
                List.of(
                        new CarbonApiResponse.FuelMix("wind", wind),
                        new CarbonApiResponse.FuelMix("solar", solar),
                        new CarbonApiResponse.FuelMix("gas", gas)
                )
        );
    }
}
