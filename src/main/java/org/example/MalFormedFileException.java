package org.example;

public class MalFormedFileException extends RuntimeException {
    public MalFormedFileException(String message) {
        super(message);
    }
}
