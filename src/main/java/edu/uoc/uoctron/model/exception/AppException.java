package edu.uoc.uoctron.model.exception;

public abstract class AppException extends Exception {
    public AppException(String message) {

        super("[ERROR] " + message);
    }
}