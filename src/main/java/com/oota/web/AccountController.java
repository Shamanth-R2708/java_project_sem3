package com.oota.web;

import com.oota.dto.Inputs.*;
import com.oota.dto.Views.*;
import com.oota.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Things every signed-in user can do. */
@RestController
@RequestMapping("/api")
public class AccountController {
    private final AccountService accounts;
    private final NotificationService notifications;
    private final DonationService donations;

    public AccountController(AccountService accounts, NotificationService notifications, DonationService donations) {
        this.accounts = accounts;
        this.notifications = notifications;
        this.donations = donations;
    }

    @PutMapping("/account")
    public UserView update(Principal me, @Valid @RequestBody Contact in) {
        return UserView.of(accounts.updateContact(me.getName(), in));
    }

    @PostMapping("/account/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void password(Principal me, @Valid @RequestBody PasswordChange in) {
        accounts.changePassword(me.getName(), in);
    }

    @GetMapping("/notifications")
    public Notifications notifications(Principal me) {
        return notifications.list(accounts.current(me.getName()));
    }

    @PostMapping("/notifications/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(Principal me) { notifications.markAllRead(accounts.current(me.getName())); }

    @GetMapping("/donations/{id}")
    public DonationView donation(Principal me, @PathVariable Long id) { return donations.get(me.getName(), id); }
}
