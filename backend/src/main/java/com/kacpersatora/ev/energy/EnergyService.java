package com.kacpersatora.ev.energy;

import com.kacpersatora.ev.energy.dto.CarbonApiResponse;
import com.kacpersatora.ev.energy.dto.DailyEnergyMixResponse;
import com.kacpersatora.ev.energy.dto.OptimalWindowResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EnergyService {

    private static final Set<String> CLEAN_FUELS = Set.of(
            "biomass", "nuclear", "hydro", "wind", "solar"
    );
    private static final long MAX_FORECAST_HOURS = 46;

    private final CarbonIntensityClient carbonIntensityClient;

    public List<DailyEnergyMixResponse> getThreeDayEnergyMix() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        Instant from = today.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = Instant.now().plus(MAX_FORECAST_HOURS, ChronoUnit.HOURS);

        List<CarbonApiResponse.Interval> fetched = carbonIntensityClient.fetchGenerationMix(from, to);

        Map<LocalDate, List<CarbonApiResponse.Interval>> intervalsByDay = new HashMap<>();
        for (CarbonApiResponse.Interval interval : fetched) {
            if (interval.from() == null || interval.generationmix() == null) {
                continue;
            }
            LocalDate date = interval.from().withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
            intervalsByDay.computeIfAbsent(date, k -> new ArrayList<>()).add(interval);
        }

        List<DailyEnergyMixResponse> result = new ArrayList<>();
        for (int offset = 0; offset < 3; offset++) {
            LocalDate day = today.plusDays(offset);
            List<CarbonApiResponse.Interval> dayIntervals = intervalsByDay.getOrDefault(day, List.of());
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

        Instant now = Instant.now();
        Instant horizonEnd = now.plus(MAX_FORECAST_HOURS, ChronoUnit.HOURS);

        List<CarbonApiResponse.Interval> rawIntervals =
                carbonIntensityClient.fetchGenerationMix(now, horizonEnd);

        List<CarbonApiResponse.Interval> upcoming = new ArrayList<>();
        for (CarbonApiResponse.Interval interval : rawIntervals) {
            if (interval.from() != null && interval.to() != null && interval.generationmix() != null) {
                if (!interval.from().toInstant().isBefore(now)) {
                    upcoming.add(interval);
                }
            }
        }
        upcoming.sort(Comparator.comparing(CarbonApiResponse.Interval::from));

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

            double cleanSum = 0.0;
            for (CarbonApiResponse.Interval slot : window) {
                cleanSum += calculateCleanShare(slot);
            }
            double avgClean = round(cleanSum / requiredSlots);

            if (bestWindow == null || avgClean > bestWindow.cleanEnergyPercentage()) {
                bestWindow = new OptimalWindowResponse(
                        window.getFirst().from().toInstant(),
                        window.getLast().to().toInstant(),
                        avgClean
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
            return new DailyEnergyMixResponse(day, Map.of(), 0.0);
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

        return new DailyEnergyMixResponse(day, averageMix, round(cleanSum));
    }

    private double calculateCleanShare(CarbonApiResponse.Interval interval) {
        double sum = 0.0;
        for (CarbonApiResponse.FuelMix mix : interval.generationmix()) {
            if (CLEAN_FUELS.contains(mix.fuel().toLowerCase())) {
                sum += mix.perc();
            }
        }
        return sum;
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
        return Math.round(value * 100.0) / 100.0;
    }
}
