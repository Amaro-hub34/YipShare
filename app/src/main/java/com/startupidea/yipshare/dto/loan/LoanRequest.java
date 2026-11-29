package com.startupidea.yipshare.dto.loan;

import java.util.Objects;

public class LoanRequest {

    private static final float RATING_SCALE = 10f;

    private String loanId;
    private String itemName;
    private String requesterId;
    private String requesterUsername;
    private int requesterComputedRating;
    private String requestText;

    public LoanRequest(String loanId, String itemName, String requesterId, String requesterUsername, int requesterComputedRating, String requestText) {
        this.loanId = loanId;
        this.itemName = itemName;
        this.requesterId = requesterId;
        this.requesterUsername = requesterUsername;
        this.requesterComputedRating = requesterComputedRating;
        this.requestText = requestText;
    }

    public float getRequesterRating() {
        return requesterComputedRating / RATING_SCALE;
    }

    public String getLoanId() {
        return loanId;
    }

    public void setLoanId(String loanId) {
        this.loanId = loanId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(String requesterId) {
        this.requesterId = requesterId;
    }

    public String getRequesterUsername() {
        return requesterUsername;
    }

    public void setRequesterUsername(String requesterUsername) {
        this.requesterUsername = requesterUsername;
    }

    public int getRequesterComputedRating() {
        return requesterComputedRating;
    }

    public void setRequesterComputedRating(int requesterComputedRating) {
        this.requesterComputedRating = requesterComputedRating;
    }

    public String getRequestText() {
        return requestText;
    }

    public void setRequestText(String requestText) {
        this.requestText = requestText;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LoanRequest)) return false;
        LoanRequest that = (LoanRequest) o;
        return Objects.equals(loanId, that.loanId)
                && Objects.equals(itemName, that.itemName)
                && Objects.equals(requesterId, that.requesterId)
                && Objects.equals(requesterUsername, that.requesterUsername)
                && requesterComputedRating == that.requesterComputedRating
                && Objects.equals(requestText, that.requestText);
    }

    @Override
    public int hashCode() {
        return Objects.hash(loanId, itemName, requesterId, requesterUsername, requesterComputedRating, requestText);
    }
}
