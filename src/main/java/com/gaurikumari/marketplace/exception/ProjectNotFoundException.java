package com.gaurikumari.marketplace.exception;

public class ProjectNotFoundException extends RuntimeException {
    public ProjectNotFoundException(Long id) {
        super("This project is not found: " + id);
    }
}
