package tn.insurebridge.ms2_policy.exception;

public class PolicyConflictException extends RuntimeException {

    public PolicyConflictException(String message) {
        super(message);
    }
}