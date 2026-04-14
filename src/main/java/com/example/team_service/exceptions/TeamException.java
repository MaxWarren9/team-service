package com.example.team_service.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class TeamException extends RuntimeException {

    private final HttpStatus status;

    public TeamException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}