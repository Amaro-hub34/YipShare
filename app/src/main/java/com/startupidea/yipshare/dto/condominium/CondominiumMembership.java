package com.startupidea.yipshare.dto.condominium;

import java.util.Objects;

public class CondominiumMembership {

    private String condominiumId;
    private String name;
    private boolean admin;
    private int pendingNotifications;
    private String code;

    public CondominiumMembership(String condominiumId, String name, boolean admin, int pendingNotifications, String code) {
        this.condominiumId = condominiumId;
        this.name = name;
        this.admin = admin;
        this.pendingNotifications = pendingNotifications;
        this.code = code;
    }

    public String getCondominiumId() {
        return condominiumId;
    }

    public void setCondominiumId(String condominiumId) {
        this.condominiumId = condominiumId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public int getPendingNotifications() {
        return pendingNotifications;
    }

    public void setPendingNotifications(int pendingNotifications) {
        this.pendingNotifications = pendingNotifications;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CondominiumMembership)) return false;
        CondominiumMembership that = (CondominiumMembership) o;
        return Objects.equals(condominiumId, that.condominiumId)
                && Objects.equals(name, that.name)
                && admin == that.admin
                && pendingNotifications == that.pendingNotifications
                && Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(condominiumId, name, admin, pendingNotifications, code);
    }
}
