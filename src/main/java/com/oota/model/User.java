package com.oota.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Locale;

/**
 * ABSTRACTION: the common part of every account. It cannot be instantiated;
 * the abstract methods force each concrete account type to define its own behaviour.
 *
 * ENCAPSULATION: all state is private and is changed only through methods
 * that keep it valid.
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", length = 40)
public abstract class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String phone;

    private String address;
    private String area;
    private String city;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    /** Needed by JPA. */
    protected User() { }

    protected User(String name, String email, String passwordHash, String phone) {
        this.name = name.trim();
        this.email = normaliseEmail(email);
        this.passwordHash = passwordHash;
        this.phone = phone.trim();
    }

    public abstract Role getRole();

    public abstract AccountType getAccountType();

    /**
     * Whether the account may list or request food.
     * Overridden by organisations, which must also be verified.
     */
    public boolean canTransact() { return active; }

    public final void updateContact(String name, String phone) {
        this.name = name.trim();
        this.phone = phone.trim();
    }

    /** METHOD OVERLOADING: same name, more parameters. */
    public final void updateContact(String name, String phone, String address, String area, String city) {
        updateContact(name, phone);
        this.address = address.trim();
        this.area = area.trim();
        this.city = city.trim();
    }

    public static String normaliseEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getArea() { return area; }
    public String getCity() { return city; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
}
