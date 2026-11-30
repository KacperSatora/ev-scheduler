package com.kacpersatora.ev.charger;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "chargers")
@Getter
@Setter
@NoArgsConstructor
public class Charger {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false, name = "charger_power_kw")
    private int chargerPower;

    public Charger(String name, String location, int chargerPower) {
        this.name = name;
        this.location = location;
        this.chargerPower = chargerPower;
    }
}
