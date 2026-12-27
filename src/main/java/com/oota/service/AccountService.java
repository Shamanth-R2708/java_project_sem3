package com.oota.service;

import com.oota.dto.Inputs.*;
import com.oota.model.User;
import com.oota.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AccountService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public User register(Register in) {
        if (users.existsByEmail(User.normaliseEmail(in.email()))) {
            throw new BusinessException(HttpStatus.CONFLICT, "An account with this email already exists. Sign in instead.");
        }
        return users.save(UserFactory.create(in, encoder.encode(in.password())));
    }

    /** Loads the signed-in user fresh each time, so a suspension takes effect at once. */
    @Transactional(readOnly = true)
    public User current(String email) {
        return users.findByEmail(email).filter(User::isActive)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Please sign in again."));
    }

    /** METHOD OVERLOADING: also checks that the account is of the expected type. */
    public <T extends User> T current(String email, Class<T> type) {
        User user = current(email);
        if (!type.isInstance(user)) throw BusinessException.forbidden("Your account can't do this.");
        return type.cast(user);
    }

    /** As current(), but the account must also be cleared to give or receive food. */
    public <T extends User> T cleared(String email, Class<T> type) {
        T user = current(email, type);
        if (!user.canTransact()) {
            throw BusinessException.forbidden("An admin needs to verify your organisation before you can do this.");
        }
        return user;
    }

    public User updateContact(String email, Contact in) {
        User user = current(email);
        user.updateContact(in.name(), in.phone(), in.address(), in.area(), in.city());
        return user;
    }

    public void changePassword(String email, PasswordChange in) {
        User user = current(email);
        if (!encoder.matches(in.currentPassword(), user.getPasswordHash())) {
            throw new BusinessException("Your current password is incorrect.");
        }
        user.setPasswordHash(encoder.encode(in.newPassword()));
    }
}
