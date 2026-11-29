package com.startupidea.yipshare.dto.item;

import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.core.content.IntentCompat;

import java.util.Objects;

public class Item implements Parcelable {

    private static final String EXTRA_ITEM = "com.startupidea.yipshare.extra.ITEM";

    private String id;
    private String ownerId;
    private String condominiumId;
    private ItemAvailability availability;
    private ItemPayload payload;

    public Item(String id, String ownerId, String condominiumId, ItemAvailability availability, ItemPayload payload) {
        this.id = id;
        this.ownerId = ownerId;
        this.condominiumId = condominiumId;
        this.availability = availability;
        this.payload = payload;
    }

    public static final Creator<Item> CREATOR = new Creator<Item>() {
        @Override
        public Item createFromParcel(Parcel source) {
            return new Item(
                    source.readString(),
                    source.readString(),
                    source.readString(),
                    ItemAvailability.valueOf(source.readString()),
                    new ItemPayload(
                            source.readString(),
                            source.readString(),
                            source.readString(),
                            source.readString(),
                            source.readString(),
                            source.createStringArrayList()));
        }

        @Override
        public Item[] newArray(int size) {
            return new Item[size];
        }
    };

    public static Item fromIntent(Intent intent) {
        return IntentCompat.getParcelableExtra(intent, EXTRA_ITEM, Item.class);
    }

    public void putInto(Intent intent) {
        intent.putExtra(EXTRA_ITEM, this);
    }

    public boolean isOwnedBy(String userId) {
        return ownerId != null && ownerId.equals(userId);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(ownerId);
        dest.writeString(condominiumId);
        dest.writeString(availability.name());
        dest.writeString(payload.getName());
        dest.writeString(payload.getCategory());
        dest.writeString(payload.getDescription());
        dest.writeString(payload.getPhysicalCondition());
        dest.writeString(payload.getImageUri());
        dest.writeStringList(payload.getLoanDurations());
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getCondominiumId() {
        return condominiumId;
    }

    public void setCondominiumId(String condominiumId) {
        this.condominiumId = condominiumId;
    }

    public ItemAvailability getAvailability() {
        return availability;
    }

    public void setAvailability(ItemAvailability availability) {
        this.availability = availability;
    }

    public ItemPayload getPayload() {
        return payload;
    }

    public void setPayload(ItemPayload payload) {
        this.payload = payload;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Item)) return false;
        Item that = (Item) o;
        return Objects.equals(id, that.id)
                && Objects.equals(ownerId, that.ownerId)
                && Objects.equals(condominiumId, that.condominiumId)
                && Objects.equals(availability, that.availability)
                && Objects.equals(payload, that.payload);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, ownerId, condominiumId, availability, payload);
    }
}
