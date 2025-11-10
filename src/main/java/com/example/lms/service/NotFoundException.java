package com.example.lms.service;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}