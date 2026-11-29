package com.startupidea.yipshare.dto.loan;

import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.core.content.IntentCompat;

import java.util.Objects;

public class Loan implements Parcelable {

    private static final String EXTRA_LOAN = "com.startupidea.yipshare.extra.LOAN";

    private String id;
    private String itemName;
    private String description;
    private String imageUri;
    private String otherUserId;
    private String otherUsername;
    private boolean lentByMe;
    private String startDate;
    private String endDate;
    private LoanStatus status;
    private String otherPhoneNumber;

    public Loan(String id, String itemName, String description, String imageUri, String otherUserId, String otherUsername, boolean lentByMe, String startDate, String endDate, LoanStatus status, String otherPhoneNumber) {
        this.id = id;
        this.itemName = itemName;
        this.description = description;
        this.imageUri = imageUri;
        this.otherUserId = otherUserId;
        this.otherUsername = otherUsername;
        this.lentByMe = lentByMe;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.otherPhoneNumber = otherPhoneNumber;
    }

    public static final Creator<Loan> CREATOR = new Creator<Loan>() {
        @Override
        public Loan createFromParcel(Parcel source) {
            return new Loan(
                    source.readString(),
                    source.readString(),
                    source.readString(),
                    source.readString(),
                    source.readString(),
                    source.readString(),
                    source.readInt() == 1,
                    source.readString(),
                    source.readString(),
                    LoanStatus.valueOf(source.readString()),
                    source.readString());
        }

        @Override
        public Loan[] newArray(int size) {
            return new Loan[size];
        }
    };

    public static Loan fromIntent(Intent intent) {
        return IntentCompat.getParcelableExtra(intent, EXTRA_LOAN, Loan.class);
    }

    public void putInto(Intent intent) {
        intent.putExtra(EXTRA_LOAN, this);
    }

    @Override
    public int describeContents() {

        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(itemName);
        dest.writeString(description);
        dest.writeString(imageUri);
        dest.writeString(otherUserId);
        dest.writeString(otherUsername);
        dest.writeInt(lentByMe ? 1 : 0);
        dest.writeString(startDate);
        dest.writeString(endDate);
        dest.writeString(status.name());
        dest.writeString(otherPhoneNumber);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public String getOtherUserId() {
        return otherUserId;
    }

    public void setOtherUserId(String otherUserId) {
        this.otherUserId = otherUserId;
    }

    public String getOtherUsername() {
        return otherUsername;
    }

    public void setOtherUsername(String otherUsername) {
        this.otherUsername = otherUsername;
    }

    public boolean isLentByMe() {
        return lentByMe;
    }

    public void setLentByMe(boolean lentByMe) {
        this.lentByMe = lentByMe;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    public String getOtherPhoneNumber() {
        return otherPhoneNumber;
    }

    public void setOtherPhoneNumber(String otherPhoneNumber) {
        this.otherPhoneNumber = otherPhoneNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Loan)) return false;
        Loan that = (Loan) o;
        return Objects.equals(id, that.id)
                && Objects.equals(itemName, that.itemName)
                && Objects.equals(description, that.description)
                && Objects.equals(imageUri, that.imageUri)
                && Objects.equals(otherUserId, that.otherUserId)
                && Objects.equals(otherUsername, that.otherUsername)
                && lentByMe == that.lentByMe
                && Objects.equals(startDate, that.startDate)
                && Objects.equals(endDate, that.endDate)
                && Objects.equals(status, that.status)
                && Objects.equals(otherPhoneNumber, that.otherPhoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, itemName, description, imageUri, otherUserId, otherUsername, lentByMe, startDate, endDate, status, otherPhoneNumber);
    }
}
