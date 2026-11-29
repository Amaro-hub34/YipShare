package com.startupidea.yipshare.dto.feedback;

import java.util.Objects;

public class Report {

    private String id;
    private String text;
    private ReportState state;

    public Report(String id, String text, ReportState state) {
        this.id = id;
        this.text = text;
        this.state = state;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public ReportState getState() {
        return state;
    }

    public void setState(ReportState state) {
        this.state = state;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Report)) return false;
        Report that = (Report) o;
        return Objects.equals(id, that.id)
                && Objects.equals(text, that.text)
                && Objects.equals(state, that.state);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, text, state);
    }
}
