package com.kacpersatora.ev.energy;

import com.kacpersatora.ev.energy.dto.DailyEnergyMixResponse;
import com.kacpersatora.ev.energy.dto.OptimalWindowResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/energy")
@RequiredArgsConstructor
public class EnergyController {

    private final EnergyService energyService;

    @GetMapping("/mix")
    public List<DailyEnergyMixResponse> getThreeDayEnergyMix() {
        return energyService.getThreeDayEnergyMix();
    }

    @GetMapping("/optimal-window")
    public OptimalWindowResponse getOptimalChargingWindow(@RequestParam int hours) {
        return energyService.getOptimalChargingWindow(hours);
    }
}
