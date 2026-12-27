package com.oota.service;

import com.oota.dto.Views.UserView;
import com.oota.model.*;
import com.oota.repository.UserRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AdminService {
    private final UserRepository users;
    private final DonationService donations;
    private final NotificationService notifications;

    public AdminService(UserRepository users, DonationService donations, NotificationService notifications) {
        this.users = users;
        this.donations = donations;
        this.notifications = notifications;
    }

    @Transactional(readOnly = true)
    public List<UserView> listUsers() {
        return users.findAll().stream().sorted(Comparator.comparing(User::getId).reversed()).map(UserView::of).toList();
    }

    public UserView verify(Long id, boolean verified) {
        User user = find(id);
        if (!(user instanceof Verifiable organisation)) {
            throw new BusinessException("Only organisations need to be verified.");
        }
        organisation.setVerified(verified);
        if (!verified) donations.closeAllFor(user);
        notifications.send(user, verified ? "Your organisation is verified. You can start now."
                : "Your verification was withdrawn. Contact an admin for details.");
        return UserView.of(user);
    }

    public UserView setActive(Long id, boolean active) {
        User user = find(id);
        if (user instanceof Admin) throw new BusinessException("Admin accounts can't be suspended.");
        user.setActive(active);
        if (!active) donations.closeAllFor(user);
        return UserView.of(user);
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(() -> BusinessException.notFound("This user"));
    }
}
