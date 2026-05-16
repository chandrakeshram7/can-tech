package com.etharaAI.team_task_manager.advices;

import com.etharaAI.team_task_manager.exception.*;
import io.jsonwebtoken.JwtException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<APIResponse<?>> handleUserNotFoundException(UsernameNotFoundException exception){
        return new ResponseEntity<>(new APIResponse<>(APIError.builder().message(exception.getMessage()).status(HttpStatus.NOT_FOUND).build()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<APIResponse<?>> handleJwtException(JwtException exception){
        return new ResponseEntity<>(new APIResponse<>(APIError.builder().message(exception.getMessage()).status(HttpStatus.BAD_REQUEST).build()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<APIResponse<?>> handleAccessDeniedException(AccessDeniedException exception){
        return new ResponseEntity<>(new APIResponse<>(APIError.builder().message(exception.getMessage()).status(HttpStatus.FORBIDDEN).build()), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(AccessDeniedException2.class)
    public ResponseEntity<APIResponse<?>> handleAccessDeniedException(AccessDeniedException2 exception){
        return new ResponseEntity<>(new APIResponse<>(APIError.builder().message(exception.getMessage()).status(HttpStatus.FORBIDDEN).build()), HttpStatus.FORBIDDEN);
    }


    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<APIResponse<?>> handleUserAlreadyExistsException(UserAlreadyExistsException exception){
        return new ResponseEntity<>(new APIResponse<>(APIError.builder().message(exception.getMessage()).status(HttpStatus.BAD_REQUEST).build()),HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UnAuthorisedException.class)
    public ResponseEntity<?> handleUnAuthorisedException(UnAuthorisedException exception){
        APIError apiError = APIError.builder().message(exception.getMessage()).status(HttpStatus.UNAUTHORIZED).build();
        return new ResponseEntity<>(new APIResponse<>(apiError), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<APIResponse<?>> handleAuthException(AuthenticationException ex) {
        APIError apiError = APIError.builder().message(ex.getMessage()).status(HttpStatus.UNAUTHORIZED).build();
        return new ResponseEntity<>(new APIResponse<>(apiError), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(ProjectNotFoundException.class)
    public ResponseEntity<APIResponse<?>> handleProjectNotFoundException(ProjectNotFoundException ex){
        return new ResponseEntity<>(new APIResponse<>(APIError.builder().message(ex.getMessage()).status(HttpStatus.NOT_FOUND).build()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MessagingException.class)
    public ResponseEntity<APIResponse<?>> handleMessagingException(MessagingException ex){
        return new ResponseEntity<>(new APIResponse<>(APIError.builder().message(ex.getMessage()).status(HttpStatus.INTERNAL_SERVER_ERROR).build()), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<APIResponse<?>> handleDataAccessException(DataAccessException ex){
        return new ResponseEntity<>(new APIResponse<>(APIError.builder().message(ex.getMessage()).status(HttpStatus.EXPECTATION_FAILED).build()), HttpStatus.EXPECTATION_FAILED);
    }

    @ExceptionHandler(InvalidManagerAssignmentException.class)
    public ResponseEntity<APIResponse<?>> handleInvalidManagerAssignmentException(InvalidManagerAssignmentException ex){
        return new ResponseEntity<>(new APIResponse<>(APIError.builder().message(ex.getMessage()).status(HttpStatus.BAD_REQUEST).build()), HttpStatus.BAD_REQUEST);
    }


}
