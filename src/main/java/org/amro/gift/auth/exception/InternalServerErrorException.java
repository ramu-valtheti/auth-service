package org.amro.gift.auth.exception;

public class InternalServerErrorException extends RuntimeException {

    public InternalServerErrorException (String message){
        super(message);
    }
}
