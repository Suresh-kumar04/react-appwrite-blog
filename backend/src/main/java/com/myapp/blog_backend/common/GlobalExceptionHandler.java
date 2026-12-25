package com.myapp.blog_backend.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler  {
    @ExceptionHandler(EmailAlreadyExistException.class)
    public ProblemDetail handleEmailExist(EmailAlreadyExistException ex){
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
        problemDetail.setProperty("errorCode" , "email_already_exist");
        return problemDetail;
    }
    // thrown by @Valid in controller
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception){
        FieldError error = exception.getBindingResult().getFieldErrors().getFirst();
        String msg = error.getField() + " " + error.getDefaultMessage();
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                msg
        );
        problemDetail.setProperty("errorCode" , "validation_failed");
        return problemDetail;
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException exception){
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "malformed request body or invalid value"
        );
        problemDetail.setProperty("errorCode", "invalid_request_body");
        return problemDetail;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException exception){
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );
        problemDetail.setProperty("errorCode","invalid_credentials");
        return problemDetail;
    }

    @ExceptionHandler(InvalidPostException.class)
    public ProblemDetail handleInvalidPostContent(InvalidPostException ex){
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setProperty("errorCode","invalid_post_content");
        return problemDetail;
    }
    @ExceptionHandler(PostNotFoundException.class)
    public ProblemDetail handlePostNotFound(PostNotFoundException ex){
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problemDetail.setProperty("errorCode","post_not_found");
        return problemDetail;
    }
    @ExceptionHandler(PostAccessDeniedException.class)
    public ProblemDetail handlePostAccessDenied(PostAccessDeniedException ex){
        ProblemDetail problemDetail =  ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                ex.getMessage()
        );
        problemDetail.setProperty("errorCode","post_access_denied");
        return problemDetail;
    }
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ProblemDetail handleRefresh(InvalidRefreshTokenException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                ex.getMessage());
        problem.setProperty("errorCode", "invalid_refresh_token");
        return problem;
    }
    
}
