package com.oota.dto;

import com.oota.model.*;
import jakarta.validation.constraints.*;
import java.time.Instant;

/** Request bodies sent by the front end, with their validation rules. */
public final class Inputs {
    private static final String PHONE = "^\\+?[0-9 ]{10,15}$";
    private static final String PHONE_MESSAGE = "Enter a phone number with 10 to 15 digits.";

    private Inputs() { }

    public record Login(@NotBlank String email, @NotBlank String password) { }

    public record Register(
            @NotNull(message = "Choose an account type.") AccountType accountType,
            @NotBlank(message = "Enter a name.") @Size(max = 100) String name,
            @NotBlank(message = "Enter an email address.") @Email(message = "Enter a valid email address.")
            @Size(max = 200) String email,
            @NotNull(message = "Enter a password.")
            @Size(min = 8, max = 64, message = "Use 8 to 64 characters.") String password,
            @NotNull(message = PHONE_MESSAGE) @Pattern(regexp = PHONE, message = PHONE_MESSAGE) String phone,
            @NotBlank(message = "Enter an address.") @Size(max = 200) String address,
            @NotBlank(message = "Enter an area.") @Size(max = 80) String area,
            @NotBlank(message = "Enter a city.") @Size(max = 80) String city,
            @Size(max = 40) String registrationNumber,
            @Min(value = 1, message = "Enter at least 1.") @Max(value = 100000, message = "Enter 100000 or less.")
            Integer peopleServed) { }

    public record Contact(
            @NotBlank(message = "Enter a name.") @Size(max = 100) String name,
            @NotNull(message = PHONE_MESSAGE) @Pattern(regexp = PHONE, message = PHONE_MESSAGE) String phone,
            @NotBlank(message = "Enter an address.") @Size(max = 200) String address,
            @NotBlank(message = "Enter an area.") @Size(max = 80) String area,
            @NotBlank(message = "Enter a city.") @Size(max = 80) String city) { }

    public record PasswordChange(
            @NotBlank(message = "Enter your current password.") String currentPassword,
            @NotNull @Size(min = 8, max = 64, message = "Use 8 to 64 characters.") String newPassword) { }

    public record NewDonation(
            @NotNull(message = "Choose a food type.") FoodType foodType,
            @NotBlank(message = "Say what the food is.") @Size(max = 100) String title,
            @Size(max = 500) String description,
            @NotNull(message = "Choose a diet type.") Diet diet,
            @Size(max = 200) String allergens,
            @NotNull(message = "Enter the number of servings.") @Min(value = 1, message = "Enter at least 1.")
            Integer servings,
            Storage storage,
            Instant preparedAt,
            Instant bestBefore,
            @NotNull(message = "Choose a pickup deadline.") Instant pickupBy,
            @NotBlank(message = "Enter a pickup address.") @Size(max = 200) String address,
            @NotBlank(message = "Enter an area.") @Size(max = 80) String area,
            @NotBlank(message = "Enter a city.") @Size(max = 80) String city) { }

    public record NewRequest(
            @NotNull(message = "Enter the number of servings.") @Min(value = 1, message = "Enter at least 1.")
            Integer servings,
            @Size(max = 300) String message) { }

    public record Collect(@NotBlank(message = "Enter the pickup code.") String code) { }

    public record Rating(
            @NotNull(message = "Choose a rating.") @Min(1) @Max(5) Integer rating,
            @Size(max = 300) String feedback) { }

    public record Toggle(@NotNull Boolean value) { }
}
