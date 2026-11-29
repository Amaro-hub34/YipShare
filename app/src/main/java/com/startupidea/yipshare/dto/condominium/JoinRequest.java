package com.startupidea.yipshare.dto.condominium;

import java.util.Objects;

public class JoinRequest {

    private static final float RATING_SCALE = 10f;

    private String userId;
    private String username;
    private String fullName;
    private String phoneNumber;
    private String condominiumId;
    private String condominiumName;
    private String unit;
    private String suggestedUnitId;
    private int computedRating;

    public JoinRequest(String userId, String username, String fullName, String phoneNumber, String condominiumId, String condominiumName, String unit, String suggestedUnitId, int computedRating) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.condominiumId = condominiumId;
        this.condominiumName = condominiumName;
        this.unit = unit;
        this.suggestedUnitId = suggestedUnitId;
        this.computedRating = computedRating;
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

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCondominiumId() {
        return condominiumId;
    }

    public void setCondominiumId(String condominiumId) {
        this.condominiumId = condominiumId;
    }

    public String getCondominiumName() {
        return condominiumName;
    }

    public void setCondominiumName(String condominiumName) {
        this.condominiumName = condominiumName;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getSuggestedUnitId() {
        return suggestedUnitId;
    }

    public void setSuggestedUnitId(String suggestedUnitId) {
        this.suggestedUnitId = suggestedUnitId;
    }

    public int getComputedRating() {
        return computedRating;
    }

    public void setComputedRating(int computedRating) {
        this.computedRating = computedRating;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JoinRequest)) return false;
        JoinRequest that = (JoinRequest) o;
        return Objects.equals(userId, that.userId)
                && Objects.equals(username, that.username)
                && Objects.equals(fullName, that.fullName)
                && Objects.equals(phoneNumber, that.phoneNumber)
                && Objects.equals(condominiumId, that.condominiumId)
                && Objects.equals(condominiumName, that.condominiumName)
                && Objects.equals(unit, that.unit)
                && Objects.equals(suggestedUnitId, that.suggestedUnitId)
                && computedRating == that.computedRating;
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, username, fullName, phoneNumber, condominiumId, condominiumName, unit, suggestedUnitId, computedRating);
    }
}
