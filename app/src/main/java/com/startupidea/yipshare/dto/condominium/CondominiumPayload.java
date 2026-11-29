package com.startupidea.yipshare.dto.condominium;

import java.io.Serializable;

import java.util.Objects;

public class CondominiumPayload implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private String street;
    private String neighborhood;
    private String zipCode;
    private String municipality;
    private String city;
    private String state;
    private int units;
    private String deedUri;
    private String minutesUri;
    private String taxIdUri;
    private String identificationUri;

    public CondominiumPayload(String name, String street, String neighborhood, String zipCode, String municipality, String city, String state, int units, String deedUri, String minutesUri, String taxIdUri, String identificationUri) {
        this.name = name;
        this.street = street;
        this.neighborhood = neighborhood;
        this.zipCode = zipCode;
        this.municipality = municipality;
        this.city = city;
        this.state = state;
        this.units = units;
        this.deedUri = deedUri;
        this.minutesUri = minutesUri;
        this.taxIdUri = taxIdUri;
        this.identificationUri = identificationUri;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public void setNeighborhood(String neighborhood) {
        this.neighborhood = neighborhood;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getMunicipality() {
        return municipality;
    }

    public void setMunicipality(String municipality) {
        this.municipality = municipality;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public int getUnits() {
        return units;
    }

    public void setUnits(int units) {
        this.units = units;
    }

    public String getDeedUri() {
        return deedUri;
    }

    public void setDeedUri(String deedUri) {
        this.deedUri = deedUri;
    }

    public String getMinutesUri() {
        return minutesUri;
    }

    public void setMinutesUri(String minutesUri) {
        this.minutesUri = minutesUri;
    }

    public String getTaxIdUri() {
        return taxIdUri;
    }

    public void setTaxIdUri(String taxIdUri) {
        this.taxIdUri = taxIdUri;
    }

    public String getIdentificationUri() {
        return identificationUri;
    }

    public void setIdentificationUri(String identificationUri) {
        this.identificationUri = identificationUri;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CondominiumPayload)) return false;
        CondominiumPayload that = (CondominiumPayload) o;
        return Objects.equals(name, that.name)
                && Objects.equals(street, that.street)
                && Objects.equals(neighborhood, that.neighborhood)
                && Objects.equals(zipCode, that.zipCode)
                && Objects.equals(municipality, that.municipality)
                && Objects.equals(city, that.city)
                && Objects.equals(state, that.state)
                && units == that.units
                && Objects.equals(deedUri, that.deedUri)
                && Objects.equals(minutesUri, that.minutesUri)
                && Objects.equals(taxIdUri, that.taxIdUri)
                && Objects.equals(identificationUri, that.identificationUri);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, street, neighborhood, zipCode, municipality, city, state, units, deedUri, minutesUri, taxIdUri, identificationUri);
    }
}
