package com.gaurikumari.marketplace.exception;

public class UnauthorizedOperationException extends RuntimeException{
    public UnauthorizedOperationException(String id){
        super("Unauthorized operation have been found"+ id);
    }
}
