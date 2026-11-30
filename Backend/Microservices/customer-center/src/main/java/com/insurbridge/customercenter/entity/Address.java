package com.insurbridge.customercenter.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;

/**
 * Objet valeur intégré à Customer (@Embeddable) :
 * ses champs sont stockés dans la même table "customers".
 */
@Embeddable
public class Address {

    @Column(length = 150)
    private String street;

    @NotBlank(message = "La ville est obligatoire")
    @Column(length = 80)
    private String city;

    @Column(length = 10)
    private String postalCode;

    public Address() {
    }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
}