package org.amro.gift.auth.exception;

public class InvalidBootstrapCredentialsException extends RuntimeException{
    public InvalidBootstrapCredentialsException(String message) {
        super(message);
    }
}
