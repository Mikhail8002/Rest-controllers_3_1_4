package ru.kata.spring.boot_security.demo.Exception;

public class UserAlreadyExistsException extends RuntimeException{
    public UserAlreadyExistsException(String message) { super(message); }
}

