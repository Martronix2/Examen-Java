package com.example.printlab.exception;

import java.sql.SQLException;

public class ValidacionException extends RuntimeException {
    public ValidacionException(String message) {
        super(message);
    }

}
