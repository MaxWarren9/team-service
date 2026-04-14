package com.example.team_service.exceptions;

import com.example.team_service.model.ApiError;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ExceptionController {

    @ExceptionHandler(TeamException.class)
    public ResponseEntity<ApiError> handleTeamException(TeamException e) {
        return ResponseEntity
                .status(e.getStatus())
                .body(new ApiError(false, e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception e) {
        return ResponseEntity
                .internalServerError()
                .body(new ApiError(false, "Internal server error"));
    }
}
