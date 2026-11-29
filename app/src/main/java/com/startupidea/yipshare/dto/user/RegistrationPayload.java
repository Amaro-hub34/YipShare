package com.startupidea.yipshare.dto.user;

import java.io.Serializable;

import java.util.Objects;

public class RegistrationPayload implements Serializable {

    private static final long serialVersionUID = 1L;

    private String paternalLastName;
    private String maternalLastName;
    private String firstNames;
    private String username;
    private String password;
    private String phoneNumber;
    private String email;

    public RegistrationPayload(String paternalLastName, String maternalLastName, String firstNames, String username, String password, String phoneNumber, String email) {
        this.paternalLastName = paternalLastName;
        this.maternalLastName = maternalLastName;
        this.firstNames = firstNames;
        this.username = username;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.email = email;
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
        if (!(o instanceof RegistrationPayload)) return false;
        RegistrationPayload that = (RegistrationPayload) o;
        return Objects.equals(paternalLastName, that.paternalLastName)
                && Objects.equals(maternalLastName, that.maternalLastName)
                && Objects.equals(firstNames, that.firstNames)
                && Objects.equals(username, that.username)
                && Objects.equals(password, that.password)
                && Objects.equals(phoneNumber, that.phoneNumber)
                && Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paternalLastName, maternalLastName, firstNames, username, password, phoneNumber, email);
    }
}
