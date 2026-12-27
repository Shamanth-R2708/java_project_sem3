package com.oota.service;

import com.oota.dto.Views.*;
import com.oota.model.*;
import com.oota.repository.NotificationRepository;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) { this.notifications = notifications; }

    /** METHOD OVERLOADING: a plain message, one about a listing, or one sent to many people. */
    public void send(User to, String message) {
        notifications.save(new Notification(to, message, null));
    }

    public void send(User to, String message, Donation about) {
        notifications.save(new Notification(to, message, about.getId()));
    }

    public void send(Collection<? extends User> to, String message, Donation about) {
        notifications.saveAll(to.stream().map(u -> new Notification(u, message, about.getId())).toList());
    }

    @Transactional(readOnly = true)
    public Notifications list(User user) {
        return new Notifications(unread(user), notifications.findTop50ByRecipientOrderByIdDesc(user).stream()
                .map(NotificationView::of).toList());
    }

    @Transactional(readOnly = true)
    public long unread(User user) { return notifications.countByRecipientAndReadFalse(user); }

    public void markAllRead(User user) { notifications.markAllRead(user); }
}
