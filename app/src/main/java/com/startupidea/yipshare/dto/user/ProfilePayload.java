package com.startupidea.yipshare.dto.user;

import java.util.Objects;

public class ProfilePayload {

    private String username;
    private String firstNames;
    private String paternalLastName;
    private String maternalLastName;
    private String phoneNumber;
    private String email;

    public ProfilePayload(String username, String firstNames, String paternalLastName, String maternalLastName, String phoneNumber, String email) {
        this.username = username;
        this.firstNames = firstNames;
        this.paternalLastName = paternalLastName;
        this.maternalLastName = maternalLastName;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFirstNames() {
        return firstNames;
    }

    public void setFirstNames(String firstNames) {
        this.firstNames = firstNames;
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
        if (!(o instanceof ProfilePayload)) return false;
        ProfilePayload that = (ProfilePayload) o;
        return Objects.equals(username, that.username)
                && Objects.equals(firstNames, that.firstNames)
                && Objects.equals(paternalLastName, that.paternalLastName)
                && Objects.equals(maternalLastName, that.maternalLastName)
                && Objects.equals(phoneNumber, that.phoneNumber)
                && Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, firstNames, paternalLastName, maternalLastName, phoneNumber, email);
    }
}
