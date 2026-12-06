package com.gaurikumari.marketplace.exception;

public class UnauthorizedOperationException extends RuntimeException{
    public UnauthorizedOperationException(long id){
        super("Unauthorized operation have been found"+ id);
    }
}
