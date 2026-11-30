package com.kacpersatora.ev.charger;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ChargerSeed implements CommandLineRunner {
    private final ChargerRepository chargerRepository;

    @Override
    public void run(String... args) {
        if (chargerRepository.count() == 0) {
            List<Charger> defaultChargers = List.of(
                    new Charger("Charger 1", "King's Cross St. Pancras", 200),
                    new Charger("Charger 2", "Waterloo", 250),
                    new Charger("Charger 3", "Liverpool Street", 150),
                    new Charger("Charger 4", "Paddington", 100),
                    new Charger("Charger 5", "Oxford Circus", 125)
            );

            chargerRepository.saveAll(defaultChargers);
        }
    }
}
