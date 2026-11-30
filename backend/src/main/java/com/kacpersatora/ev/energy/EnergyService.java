package com.kacpersatora.ev.energy;

import com.kacpersatora.ev.energy.dto.CarbonApiResponse;
import com.kacpersatora.ev.energy.dto.DailyEnergyMixResponse;
import com.kacpersatora.ev.energy.dto.OptimalWindowResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cglib.core.Local;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EnergyService {

    private static final Set<String> CLEAN_FUELS = Set.of("biomass", "nuclear", "hydro", "wind", "solar");

    private static final int FULL_DAY_INTERVALS = 48;

    private final CarbonIntensityClient carbonIntensityClient;
    private final Clock clock;

    public List<DailyEnergyMixResponse> getThreeDayEnergyMix() {
        LocalDate today = LocalDate.now(clock);
        List<LocalDate> targetDays = List.of(today, today.plusDays(1L), today.plusDays(2L));

        Instant from = today.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = today.plusDays(3L).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<CarbonApiResponse.Interval> intervals = carbonIntensityClient.fetchGenerationMix(from, to);

        Map<LocalDate, List<CarbonApiResponse.Interval>> byDate = new HashMap<>();
        for (CarbonApiResponse.Interval interval : intervals) {
            if (interval.from() == null || interval.generationmix() == null) {
                continue;
            }
            LocalDate date = interval.from().withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
            if (targetDays.contains(date)) {
                byDate.computeIfAbsent(date, d -> new ArrayList<>()).add(interval);
            }
        }

        List<DailyEnergyMixResponse> result = new ArrayList<>();
        for (LocalDate day : targetDays) {
            List<CarbonApiResponse.Interval> dayIntervals = byDate.getOrDefault(day, List.of());
            result.add(calculateDailySummary(day, dayIntervals));
        }
        return result;
    }

    public OptimalWindowResponse getOptimalChargingWindow(int hours) {
        if (hours < 1 || hours > 6) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Charging duration must be between 1 and 6 hours"
            );
        }

        Instant now = clock.instant();
        Instant horizonEnd = now.plus(48L, ChronoUnit.HOURS);

        List<CarbonApiResponse.Interval> rawIntervals =
                carbonIntensityClient.fetchGenerationMix(now, horizonEnd);

        List<CarbonApiResponse.Interval> upcoming = rawIntervals.stream()
                .filter(i -> i.from() != null && i.to() != null && i.generationmix() != null)
                .filter(i -> !i.from().toInstant().isBefore(now))
                .sorted(Comparator.comparing(CarbonApiResponse.Interval::from))
                .toList();

        int requiredSlots = hours * 2;
        if (upcoming.size() < requiredSlots) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Not enough forecast data available to calculate a " + hours + "-hour charging window"
            );
        }

        OptimalWindowResponse bestWindow = null;

        for (int i = 0; i <= upcoming.size() - requiredSlots; i++) {
            List<CarbonApiResponse.Interval> window = upcoming.subList(i, i + requiredSlots);

            if (!isContiguous(window)) {
                continue;
            }

            double avgClean = window.stream()
                    .mapToDouble(this::calculateCleanShare)
                    .average()
                    .orElse(0.0d);

            if (bestWindow == null || avgClean > bestWindow.cleanEnergyPercentage()) {
                bestWindow = new OptimalWindowResponse(
                        window.getFirst().from().toInstant(),
                        window.getLast().to().toInstant(),
                        round(avgClean)
                );
            }
        }

        if (bestWindow == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No continuous " + hours + "-hour forecast window is currently available"
            );
        }

        return bestWindow;
    }

    private DailyEnergyMixResponse calculateDailySummary(
            LocalDate day,
            List<CarbonApiResponse.Interval> dayIntervals
    ) {
        if (dayIntervals.isEmpty()) {
            return new DailyEnergyMixResponse(day, Map.of(), 0.0, 0, true);
        }

        Map<String, Double> fuelTotals = new TreeMap<>();
        for (CarbonApiResponse.Interval interval : dayIntervals) {
            for (CarbonApiResponse.FuelMix mix : interval.generationmix()) {
                fuelTotals.merge(mix.fuel().toLowerCase(), mix.perc(), Double::sum);
            }
        }

        int count = dayIntervals.size();
        Map<String, Double> averageMix = new LinkedHashMap<>();
        double cleanSum = 0.0;

        for (Map.Entry<String, Double> entry : fuelTotals.entrySet()) {
            double avg = entry.getValue() / count;
            averageMix.put(entry.getKey(), round(avg));
            if (CLEAN_FUELS.contains(entry.getKey())) {
                cleanSum += avg;
            }
        }

        return new DailyEnergyMixResponse(
                day,
                averageMix,
                round(cleanSum),
                count,
                count < FULL_DAY_INTERVALS
        );
    }

    private double calculateCleanShare(CarbonApiResponse.Interval interval) {
        return interval.generationmix().stream()
                .filter(mix -> CLEAN_FUELS.contains(mix.fuel().toLowerCase()))
                .mapToDouble(CarbonApiResponse.FuelMix::perc)
                .sum();
    }

    private boolean isContiguous(List<CarbonApiResponse.Interval> window) {
        for (int i = 1; i < window.size(); i++) {
            Instant prevEnd = window.get(i - 1).to().toInstant();
            Instant currStart = window.get(i).from().toInstant();
            if (!prevEnd.equals(currStart)) {
                return false;
            }
        }
        return true;
    }

    private double round(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}