package com.gaurikumari.marketplace.exception;

public class MilestoneNotFoundException extends RuntimeException{
    public MilestoneNotFoundException(Long id){
        super("Milestone not found with id: "+ id);
    }
}
