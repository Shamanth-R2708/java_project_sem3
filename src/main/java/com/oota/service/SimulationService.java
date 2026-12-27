package com.oota.service;

import com.oota.dto.Simulation;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Produces the guided simulation. Each call plays the story afresh, in memory. */
@Service
public class SimulationService {
    private final ZoneId zone;

    public SimulationService(@Value("${oota.zone}") String zone) { this.zone = ZoneId.of(zone); }

    public Simulation run() { return new SimulationStory(zone).play(); }
}
