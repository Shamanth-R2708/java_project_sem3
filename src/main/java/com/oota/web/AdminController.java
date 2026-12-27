package com.oota.web;

import com.oota.dto.Inputs.Toggle;
import com.oota.dto.Views.*;
import com.oota.service.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService admin;
    private final DonationService donations;
    private final StatsService stats;

    public AdminController(AdminService admin, DonationService donations, StatsService stats) {
        this.admin = admin;
        this.donations = donations;
        this.stats = stats;
    }

    @GetMapping("/summary")
    public AdminSummary summary() { return stats.adminSummary(); }

    @GetMapping("/users")
    public List<UserView> users() { return admin.listUsers(); }

    @PostMapping("/users/{id}/verified")
    public UserView verify(@PathVariable Long id, @Valid @RequestBody Toggle in) { return admin.verify(id, in.value()); }

    @PostMapping("/users/{id}/active")
    public UserView active(@PathVariable Long id, @Valid @RequestBody Toggle in) {
        return admin.setActive(id, in.value());
    }

    @GetMapping("/donations")
    public List<DonationView> donations() { return donations.listAll(); }

    @PostMapping("/donations/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id) { donations.cancelByAdmin(id); }
}
