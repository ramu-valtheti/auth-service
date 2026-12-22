package org.amro.gift.auth.exception;

public class ResourceExistsException extends ConflictException{

    public ResourceExistsException(String message){
        super(message);
    }
}
