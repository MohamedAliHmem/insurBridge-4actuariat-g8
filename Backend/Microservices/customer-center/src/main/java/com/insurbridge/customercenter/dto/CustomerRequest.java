package com.insurbridge.customercenter.dto;

import com.insurbridge.customercenter.entity.Address;
import com.insurbridge.customercenter.entity.ProfessionCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Données envoyées par le client pour créer ou modifier un client (POST / PUT). */
public record CustomerRequest(

        @NotBlank(message = "Le numéro d'identité nationale est obligatoire")
        @Pattern(regexp = "^(\\d{8}|[A-Za-z][A-Za-z0-9]{5,8})$",
                message = "CIN : 8 chiffres. Passeport : une lettre puis 5 à 8 caractères")
        String nationalId,

        @NotBlank(message = "Le prénom est obligatoire")
        @Pattern(regexp = CustomerRequest.NAME, message = "2 à 50 lettres (espace, tiret et apostrophe autorisés)")
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        @Pattern(regexp = CustomerRequest.NAME, message = "2 à 50 lettres (espace, tiret et apostrophe autorisés)")
        String lastName,

        @NotBlank(message = "L'email est obligatoire")
        @Email(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$", message = "Format d'email invalide")
        @Size(max = 120, message = "120 caractères maximum")
        String email,

        // Facultatif : 8 chiffres, ou format international commençant par +
        @Pattern(regexp = "^$|^\\d{8}$|^\\+\\d{8,15}$",
                message = "8 chiffres, ou format international (+216...)")
        String phone,

        @NotNull(message = "La date de naissance est obligatoire")
        @Past(message = "La date de naissance doit être dans le passé")
        LocalDate birthDate,

        @NotNull(message = "La catégorie professionnelle est obligatoire")
        ProfessionCategory profession,

        @NotNull(message = "L'adresse est obligatoire")
        @Valid
        Address address
) {
    static final String NAME = "^\\p{L}[\\p{L} '’-]{1,49}$";
}