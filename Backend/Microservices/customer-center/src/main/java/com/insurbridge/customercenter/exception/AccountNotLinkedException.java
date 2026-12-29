package com.insurbridge.customercenter.exception;

/** Le compte connecté ne correspond à aucune fiche client. */
public class AccountNotLinkedException extends RuntimeException {

    public AccountNotLinkedException(String message) {
        super(message);
    }
}
