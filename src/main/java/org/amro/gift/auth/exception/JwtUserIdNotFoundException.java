package org.amro.gift.auth.exception;

public class JwtUserIdNotFoundException extends UnauthorizedException{

    public JwtUserIdNotFoundException(String message){
        super(message);
    }
}
