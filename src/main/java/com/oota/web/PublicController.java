package com.oota.web;

import com.oota.dto.Views.*;
import com.oota.service.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final StatsService stats;
    private final DonationService donations;

    public PublicController(StatsService stats, DonationService donations) {
        this.stats = stats;
        this.donations = donations;
    }

    @GetMapping("/stats")
    public PublicStats stats() { return stats.publicStats(); }

    @GetMapping("/donations")
    public List<DonationView> donations() { return donations.preview(); }
}
