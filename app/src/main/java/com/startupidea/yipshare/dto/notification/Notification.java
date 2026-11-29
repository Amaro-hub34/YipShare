package com.startupidea.yipshare.dto.notification;

import java.util.Objects;

public class Notification {

    private String id;
    private String header;
    private String body;
    private boolean read;

    public Notification(String id, String header, String body, boolean read) {
        this.id = id;
        this.header = header;
        this.body = body;
        this.read = read;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHeader() {
        return header;
    }

    public void setHeader(String header) {
        this.header = header;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Notification)) return false;
        Notification that = (Notification) o;
        return Objects.equals(id, that.id)
                && Objects.equals(header, that.header)
                && Objects.equals(body, that.body)
                && read == that.read;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, header, body, read);
    }
}
