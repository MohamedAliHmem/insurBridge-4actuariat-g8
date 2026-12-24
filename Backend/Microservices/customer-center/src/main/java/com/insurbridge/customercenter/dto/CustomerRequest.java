package com.insurbridge.customercenter.dto;

import com.insurbridge.customercenter.entity.Address;
import com.insurbridge.customercenter.entity.ProfessionCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

/** Données envoyées par le client pour créer ou modifier un client (POST / PUT). */
public record CustomerRequest(

        @NotBlank(message = "Le numéro d'identité nationale est obligatoire")
        String nationalId,

        @NotBlank(message = "Le prénom est obligatoire")
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        String lastName,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email,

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
}