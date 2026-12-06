package com.gaurikumari.marketplace.exception;

public class UserNotFoundException extends RuntimeException{
    public UserNotFoundException(String user){
        super("This user already exist" + user);
    }
}
