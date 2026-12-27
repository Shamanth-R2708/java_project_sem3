package com.oota.web;

import com.oota.config.DataSeeder;
import com.oota.dto.Simulation;
import com.oota.dto.Views.*;
import com.oota.service.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final StatsService stats;
    private final DonationService donations;
    private final SimulationService simulation;
    private final DataSeeder seeder;

    public PublicController(StatsService stats, DonationService donations, SimulationService simulation,
                            DataSeeder seeder) {
        this.stats = stats;
        this.donations = donations;
        this.simulation = simulation;
        this.seeder = seeder;
    }

    @GetMapping("/stats")
    public PublicStats stats() { return stats.publicStats(); }

    @GetMapping("/donations")
    public List<DonationView> donations() { return donations.preview(); }

    /** For demonstrations, so no sign-in is needed. DataSeeder refuses it when sample data is off. */
    @PostMapping("/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() { seeder.reset(); }

    @GetMapping("/simulation")
    public Simulation simulation() { return simulation.run(); }
}
