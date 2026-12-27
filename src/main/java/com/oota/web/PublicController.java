package com.oota.web;

import com.oota.dto.Simulation;
import com.oota.dto.Views.*;
import com.oota.service.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final StatsService stats;
    private final DonationService donations;
    private final SimulationService simulation;

    public PublicController(StatsService stats, DonationService donations, SimulationService simulation) {
        this.stats = stats;
        this.donations = donations;
        this.simulation = simulation;
    }

    @GetMapping("/stats")
    public PublicStats stats() { return stats.publicStats(); }

    @GetMapping("/donations")
    public List<DonationView> donations() { return donations.preview(); }

    @GetMapping("/simulation")
    public Simulation simulation() { return simulation.run(); }
}
