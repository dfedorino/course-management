package com.dfedorino.coursemanagement.repository.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}