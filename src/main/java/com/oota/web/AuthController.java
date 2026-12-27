package com.oota.web;

import com.oota.dto.Inputs.*;
import com.oota.dto.Views.*;
import com.oota.model.User;
import com.oota.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authentication;
    private final SecurityContextRepository contexts;
    private final AccountService accounts;
    private final NotificationService notifications;
    private final LoginAttempts attempts;
    private final boolean demo;

    public AuthController(AuthenticationManager authentication, SecurityContextRepository contexts,
                          AccountService accounts, NotificationService notifications, LoginAttempts attempts,
                          @Value("${oota.demo-data}") boolean demo) {
        this.authentication = authentication;
        this.contexts = contexts;
        this.accounts = accounts;
        this.notifications = notifications;
        this.attempts = attempts;
        this.demo = demo;
    }

    /** Who is signed in, if anyone. The page calls this first; it also sets the CSRF cookie. */
    @GetMapping("/session")
    public Session session(Principal principal) {
        if (principal == null) return new Session(null, 0, demo);
        try {
            return sessionFor(accounts.current(principal.getName()));
        } catch (BusinessException suspended) {
            return new Session(null, 0, demo);
        }
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Session register(@Valid @RequestBody Register in, HttpServletRequest request, HttpServletResponse response) {
        User user = accounts.register(in);
        signIn(user.getEmail(), in.password(), request, response);
        return sessionFor(user);
    }

    @PostMapping("/login")
    public Session login(@Valid @RequestBody Login in, HttpServletRequest request, HttpServletResponse response) {
        String email = User.normaliseEmail(in.email());
        String key = email + "|" + request.getRemoteAddr();
        attempts.check(key);
        try {
            signIn(email, in.password(), request, response);
        } catch (DisabledException e) {
            throw BusinessException.forbidden("This account is suspended. Contact an admin.");
        } catch (AuthenticationException e) {
            attempts.failed(key);
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "The email or password is incorrect.");
        }
        attempts.succeeded(key);
        return sessionFor(accounts.current(email));
    }

    private Session sessionFor(User user) {
        return new Session(UserView.of(user), notifications.unread(user), demo);
    }

    private void signIn(String email, String password, HttpServletRequest request, HttpServletResponse response) {
        Authentication result = authentication.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, password));
        request.getSession(true);
        request.changeSessionId(); // prevents session fixation
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(result);
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
    }
}
