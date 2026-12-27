package com.oota.service;

import com.oota.dto.Inputs.Register;
import com.oota.model.*;

/** Creates the right User subclass for an account type. The rest of the code works with User. */
public final class UserFactory {
    private UserFactory() { }

    public static User create(Register in, String passwordHash) {
        User user = switch (in.accountType()) {
            case RESTAURANT -> new Restaurant(in.name(), in.email(), passwordHash, in.phone(), licence(in));
            case HOTEL -> new Hotel(in.name(), in.email(), passwordHash, in.phone(), licence(in));
            case INDIVIDUAL_DONOR -> new IndividualDonor(in.name(), in.email(), passwordHash, in.phone());
            case NGO -> new Ngo(in.name(), in.email(), passwordHash, in.phone(), registration(in), people(in));
            case INDIVIDUAL_RECIPIENT -> {
                if (people(in) > 20) throw new BusinessException("A household can have up to 20 people.");
                yield new IndividualRecipient(in.name(), in.email(), passwordHash, in.phone(), people(in));
            }
            case ADMIN -> throw BusinessException.forbidden("Admin accounts can't be created here.");
        };
        user.updateContact(in.name(), in.phone(), in.address(), in.area(), in.city());
        return user;
    }

    private static String licence(Register in) {
        String number = in.registrationNumber() == null ? "" : in.registrationNumber().trim();
        if (!number.matches("\\d{14}")) throw new BusinessException("Enter the 14-digit FSSAI licence number.");
        return number;
    }

    private static String registration(Register in) {
        if (in.registrationNumber() == null || in.registrationNumber().isBlank()) {
            throw new BusinessException("Enter the NGO registration number.");
        }
        return in.registrationNumber().trim();
    }

    private static int people(Register in) {
        if (in.peopleServed() == null) throw new BusinessException("Enter how many people you feed.");
        return in.peopleServed();
    }
}
