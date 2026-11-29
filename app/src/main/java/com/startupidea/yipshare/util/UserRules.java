package com.startupidea.yipshare.util;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;

import java.util.Optional;
import java.util.regex.Pattern;

public final class UserRules {

    public static final int USERNAME_MIN_LENGTH = 6;
    public static final int NAME_MAX_LENGTH = 150;
    public static final int USERNAME_MAX_LENGTH = 50;
    public static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_-]+");
    public static final Pattern NAME = Pattern.compile("[A-Za-zÁÉÍÓÚáéíóúÑñ]+( [A-Za-zÁÉÍÓÚáéíóúÑñ]+)*");
    public static final Pattern PASSWORD = Pattern.compile("(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\W_])[!-~]{8,255}");
    public static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    public static Optional<String> normalizePhoneNumber(String phoneNumber) {
        PhoneNumberUtil util = PhoneNumberUtil.getInstance();
        try {
            Phonenumber.PhoneNumber number = util.parse(phoneNumber, null);
            return util.isValidNumber(number)
                    ? Optional.of(util.format(number, PhoneNumberUtil.PhoneNumberFormat.E164))
                    : Optional.empty();
        } catch (NumberParseException e) {
            return Optional.empty();
        }
    }

    private UserRules() {
    }
}
