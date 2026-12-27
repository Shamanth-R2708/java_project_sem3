package com.oota.web;

import com.oota.dto.Inputs.*;
import com.oota.dto.Views.*;
import com.oota.model.Donor;
import com.oota.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/donor")
public class DonorController {
    private final DonationService donations;
    private final RequestService requests;
    private final StatsService stats;
    private final AccountService accounts;

    public DonorController(DonationService donations, RequestService requests, StatsService stats,
                           AccountService accounts) {
        this.donations = donations;
        this.requests = requests;
        this.stats = stats;
        this.accounts = accounts;
    }

    @GetMapping("/impact")
    public Impact impact(Principal me) { return stats.impact(accounts.current(me.getName(), Donor.class)); }

    @GetMapping("/donations")
    public List<DonationView> list(Principal me) { return donations.listOwn(me.getName()); }

    @PostMapping("/donations")
    @ResponseStatus(HttpStatus.CREATED)
    public DonationView create(Principal me, @Valid @RequestBody NewDonation in) {
        return donations.create(me.getName(), in);
    }

    @PostMapping("/donations/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(Principal me, @PathVariable Long id) { donations.cancelOwn(me.getName(), id); }

    @GetMapping("/requests")
    public List<RequestView> requests(Principal me) { return requests.listForDonor(me.getName()); }

    @PostMapping("/requests/{id}/accept")
    public RequestView accept(Principal me, @PathVariable Long id) { return requests.accept(me.getName(), id); }

    @PostMapping("/requests/{id}/decline")
    public RequestView decline(Principal me, @PathVariable Long id) { return requests.decline(me.getName(), id); }

    @PostMapping("/requests/{id}/collect")
    public RequestView collect(Principal me, @PathVariable Long id, @Valid @RequestBody Collect in) {
        return requests.collect(me.getName(), id, in);
    }
}
