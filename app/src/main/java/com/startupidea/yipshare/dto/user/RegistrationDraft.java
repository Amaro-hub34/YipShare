package com.startupidea.yipshare.dto.user;

import com.startupidea.yipshare.util.UserRules;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.core.content.IntentCompat;
import androidx.core.os.BundleCompat;

import java.util.Objects;

public class RegistrationDraft implements Parcelable {

    private static final String KEY_DRAFT = "com.startupidea.yipshare.extra.REGISTRATION_DRAFT";
    public static final RegistrationDraft EMPTY = new RegistrationDraft("", "", "", "", "", "", "", "");

    private String paternalLastName;
    private String maternalLastName;
    private String firstNames;
    private String username;
    private String password;
    private String passwordConfirmation;
    private String phoneNumber;
    private String email;

    public RegistrationDraft(String paternalLastName, String maternalLastName, String firstNames, String username, String password, String passwordConfirmation, String phoneNumber, String email) {
        this.paternalLastName = paternalLastName;
        this.maternalLastName = maternalLastName;
        this.firstNames = firstNames;
        this.username = username;
        this.password = password;
        this.passwordConfirmation = passwordConfirmation;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    public static final Creator<RegistrationDraft> CREATOR = new Creator<RegistrationDraft>() {
        @Override
        public RegistrationDraft createFromParcel(Parcel source) {
            return new RegistrationDraft(
                    source.readString(),
                    source.readString(),
                    source.readString(),
                    source.readString(),
                    source.readString(),
                    source.readString(),
                    source.readString(),
                    source.readString());
        }

        @Override
        public RegistrationDraft[] newArray(int size) {
            return new RegistrationDraft[size];
        }
    };

    public static RegistrationDraft fromIntent(Intent intent) {
        return IntentCompat.getParcelableExtra(intent, KEY_DRAFT, RegistrationDraft.class);
    }

    public static RegistrationDraft fromBundle(Bundle bundle) {
        return BundleCompat.getParcelable(bundle, KEY_DRAFT, RegistrationDraft.class);
    }

    public void putInto(Intent intent) {
        intent.putExtra(KEY_DRAFT, this);
    }

    public void putInto(Bundle bundle) {
        bundle.putParcelable(KEY_DRAFT, this);
    }

    public RegistrationDraft withNames(String paternalLastName, String maternalLastName, String firstNames) {
        return new RegistrationDraft(
                paternalLastName,
                maternalLastName,
                firstNames,
                username,
                password,
                passwordConfirmation,
                phoneNumber,
                email);
    }

    public RegistrationDraft withCredentials(String username, String password, String passwordConfirmation, String phoneNumber,
                                             String email) {
        return new RegistrationDraft(
                paternalLastName,
                maternalLastName,
                firstNames,
                username,
                password,
                passwordConfirmation,
                phoneNumber,
                email);
    }

    public RegistrationPayload toPayload() {
        return new RegistrationPayload(
                paternalLastName.trim(),
                maternalLastName.trim(),
                firstNames.trim(),
                username.trim(),
                password,
                UserRules.normalizePhoneNumber(phoneNumber).orElse(null),
                email.trim());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(paternalLastName);
        dest.writeString(maternalLastName);
        dest.writeString(firstNames);
        dest.writeString(username);
        dest.writeString(password);
        dest.writeString(passwordConfirmation);
        dest.writeString(phoneNumber);
        dest.writeString(email);
    }

    public String getPaternalLastName() {
        return paternalLastName;
    }

    public void setPaternalLastName(String paternalLastName) {
        this.paternalLastName = paternalLastName;
    }

    public String getMaternalLastName() {
        return maternalLastName;
    }

    public void setMaternalLastName(String maternalLastName) {
        this.maternalLastName = maternalLastName;
    }

    public String getFirstNames() {
        return firstNames;
    }

    public void setFirstNames(String firstNames) {
        this.firstNames = firstNames;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordConfirmation() {
        return passwordConfirmation;
    }

    public void setPasswordConfirmation(String passwordConfirmation) {
        this.passwordConfirmation = passwordConfirmation;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RegistrationDraft)) return false;
        RegistrationDraft that = (RegistrationDraft) o;
        return Objects.equals(paternalLastName, that.paternalLastName)
                && Objects.equals(maternalLastName, that.maternalLastName)
                && Objects.equals(firstNames, that.firstNames)
                && Objects.equals(username, that.username)
                && Objects.equals(password, that.password)
                && Objects.equals(passwordConfirmation, that.passwordConfirmation)
                && Objects.equals(phoneNumber, that.phoneNumber)
                && Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paternalLastName, maternalLastName, firstNames, username, password, passwordConfirmation, phoneNumber, email);
    }
}
