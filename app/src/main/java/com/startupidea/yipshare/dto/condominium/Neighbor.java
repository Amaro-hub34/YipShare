package com.startupidea.yipshare.dto.condominium;

import java.util.Objects;

public class Neighbor {

    private static final float RATING_SCALE = 10f;

    private String userId;
    private String username;
    private String unit;
    private String phoneNumber;
    private int computedRating;
    private boolean admin;
    private boolean canRequestLoans;

    public Neighbor(String userId, String username, String unit, String phoneNumber, int computedRating, boolean admin, boolean canRequestLoans) {
        this.userId = userId;
        this.username = username;
        this.unit = unit;
        this.phoneNumber = phoneNumber;
        this.computedRating = computedRating;
        this.admin = admin;
        this.canRequestLoans = canRequestLoans;
    }

    public float getRating() {
        return computedRating / RATING_SCALE;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public int getComputedRating() {
        return computedRating;
    }

    public void setComputedRating(int computedRating) {
        this.computedRating = computedRating;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public boolean canRequestLoans() {
        return canRequestLoans;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Neighbor)) return false;
        Neighbor that = (Neighbor) o;
        return Objects.equals(userId, that.userId)
                && Objects.equals(username, that.username)
                && Objects.equals(unit, that.unit)
                && Objects.equals(phoneNumber, that.phoneNumber)
                && computedRating == that.computedRating
                && admin == that.admin
                && canRequestLoans == that.canRequestLoans;
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, username, unit, phoneNumber, computedRating, admin, canRequestLoans);
    }

    public void setCanRequestLoans(boolean canRequestLoans) {
        this.canRequestLoans = canRequestLoans;
    }
}
