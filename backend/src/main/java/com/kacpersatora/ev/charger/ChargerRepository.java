package com.kacpersatora.ev.charger;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChargerRepository extends JpaRepository<Charger, UUID> {
}
