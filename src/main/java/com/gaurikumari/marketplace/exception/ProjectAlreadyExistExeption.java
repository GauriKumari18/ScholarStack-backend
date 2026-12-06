package com.gaurikumari.marketplace.exception;

public class ProjectAlreadyExistExeption extends RuntimeException {
    public ProjectAlreadyExistExeption(Long id) {
        super("This project is not found: " + id);
    }
}
