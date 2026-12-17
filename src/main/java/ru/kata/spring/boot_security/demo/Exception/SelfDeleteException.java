package ru.kata.spring.boot_security.demo.Exception;

public class SelfDeleteException extends RuntimeException {
    public SelfDeleteException(String message) {
        super(message);
    }
}
