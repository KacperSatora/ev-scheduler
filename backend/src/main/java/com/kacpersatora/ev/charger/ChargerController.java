package com.kacpersatora.ev.charger;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chargers")
@RequiredArgsConstructor
public class ChargerController {
    private final ChargerRepository chargerRepository;

    @GetMapping
    public List<Charger> getChargers() {
        return chargerRepository.findAll();
    }
}
