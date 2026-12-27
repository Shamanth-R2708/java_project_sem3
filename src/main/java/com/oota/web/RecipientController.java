package com.oota.web;

import com.oota.dto.Inputs.*;
import com.oota.dto.Views.*;
import com.oota.model.Diet;
import com.oota.model.FoodType;
import com.oota.model.Recipient;
import com.oota.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipient")
public class RecipientController {
    private final DonationService donations;
    private final RequestService requests;
    private final StatsService stats;
    private final AccountService accounts;

    public RecipientController(DonationService donations, RequestService requests, StatsService stats,
                               AccountService accounts) {
        this.donations = donations;
        this.requests = requests;
        this.stats = stats;
        this.accounts = accounts;
    }

    @GetMapping("/impact")
    public Impact impact(Principal me) { return stats.impact(accounts.current(me.getName(), Recipient.class)); }

    @GetMapping("/donations")
    public List<DonationView> browse(Principal me, @RequestParam(required = false) String search,
                                     @RequestParam(required = false) String city,
                                     @RequestParam(required = false) FoodType type,
                                     @RequestParam(required = false) Diet diet,
                                     @RequestParam(defaultValue = "best") String sort) {
        return donations.browse(me.getName(), search, city, type, diet, sort);
    }

    @PostMapping("/donations/{id}/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public RequestView request(Principal me, @PathVariable Long id, @Valid @RequestBody NewRequest in) {
        return requests.create(me.getName(), id, in);
    }

    @GetMapping("/requests")
    public List<RequestView> requests(Principal me) { return requests.listForRecipient(me.getName()); }

    @PostMapping("/requests/{id}/cancel")
    public RequestView cancel(Principal me, @PathVariable Long id) { return requests.cancel(me.getName(), id); }

    @PostMapping("/requests/{id}/rating")
    public RequestView rate(Principal me, @PathVariable Long id, @Valid @RequestBody Rating in) {
        return requests.rate(me.getName(), id, in);
    }
}
