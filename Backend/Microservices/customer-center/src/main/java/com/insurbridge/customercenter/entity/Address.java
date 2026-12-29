package com.insurbridge.customercenter.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Objet valeur intégré à Customer (@Embeddable) :
 * ses champs sont stockés dans la même table "customers".
 */
@Embeddable
public class Address {

    @Size(max = 150, message = "150 caractères maximum")
    @Column(length = 150)
    @Schema(example = "12 rue de la Liberté")
    private String street;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    @Column(length = 80)
    @Schema(example = "Tunis")
    private String city;

    @Pattern(regexp = "^$|^\\d{4}$", message = "Le code postal contient 4 chiffres")
    @Column(length = 10)
    @Schema(example = "1002")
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