package com.startupidea.yipshare.dto.feedback;

import java.util.Objects;

public class Review {

    private static final float RATING_SCALE = 10f;

    private String authorUsername;
    private String text;
    private int computedRating;

    public Review(String authorUsername, String text, int computedRating) {
        this.authorUsername = authorUsername;
        this.text = text;
        this.computedRating = computedRating;
    }

    public float getRating() {
        return computedRating / RATING_SCALE;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public void setAuthorUsername(String authorUsername) {
        this.authorUsername = authorUsername;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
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
        if (!(o instanceof Review)) return false;
        Review that = (Review) o;
        return Objects.equals(authorUsername, that.authorUsername)
                && Objects.equals(text, that.text)
                && computedRating == that.computedRating;
    }

    @Override
    public int hashCode() {
        return Objects.hash(authorUsername, text, computedRating);
    }
}
