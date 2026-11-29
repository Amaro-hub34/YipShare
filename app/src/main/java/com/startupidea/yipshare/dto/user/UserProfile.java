package com.startupidea.yipshare.dto.user;

import java.util.Objects;

public class UserProfile {

    private static final float RATING_SCALE = 10f;

    private String id;
    private String username;
    private String firstNames;
    private String paternalLastName;
    private String maternalLastName;
    private String phoneNumber;
    private String email;
    private int computedRating;
    private String profilePictureUri;

    public UserProfile(String id, String username, String firstNames, String paternalLastName, String maternalLastName, String phoneNumber, String email, int computedRating, String profilePictureUri) {
        this.id = id;
        this.username = username;
        this.firstNames = firstNames;
        this.paternalLastName = paternalLastName;
        this.maternalLastName = maternalLastName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.computedRating = computedRating;
        this.profilePictureUri = profilePictureUri;
    }

    public float getRating() {
        return computedRating / RATING_SCALE;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public int getComputedRating() {
        return computedRating;
    }

    public void setComputedRating(int computedRating) {
        this.computedRating = computedRating;
    }

    public String getProfilePictureUri() {
        return profilePictureUri;
    }

    public void setProfilePictureUri(String profilePictureUri) {
        this.profilePictureUri = profilePictureUri;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserProfile)) return false;
        UserProfile that = (UserProfile) o;
        return Objects.equals(id, that.id)
                && Objects.equals(username, that.username)
                && Objects.equals(firstNames, that.firstNames)
                && Objects.equals(paternalLastName, that.paternalLastName)
                && Objects.equals(maternalLastName, that.maternalLastName)
                && Objects.equals(phoneNumber, that.phoneNumber)
                && Objects.equals(email, that.email)
                && computedRating == that.computedRating
                && Objects.equals(profilePictureUri, that.profilePictureUri);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, firstNames, paternalLastName, maternalLastName, phoneNumber, email, computedRating, profilePictureUri);
    }
}
