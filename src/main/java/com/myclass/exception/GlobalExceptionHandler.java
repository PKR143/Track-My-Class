package com.myclass.exception;

import com.myclass.dto.GeneralResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

import static com.myclass.util.Util.mapToGeneralResponse;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    

    @ExceptionHandler(StudentException.class)
    public ResponseEntity<GeneralResponse> handleStudentException(StudentException e){
        log.error("student exception due to: {}",e.getMessage());
        GeneralResponse response = new GeneralResponse();
        response.setStatus(e.getStatus());
        response.setMessage(e.getStatusDesc());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<GeneralResponse> handleUsernameNotFoundException(UsernameNotFoundException e){
        log.error("Username not found exception due to: {}",e.getMessage());
        GeneralResponse response = new GeneralResponse();
        response.setStatus("400");
        response.setMessage(e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GeneralResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.warn("Method argument not valid exception arised, due to: {}",e.getMessage());
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        GeneralResponse response = new GeneralResponse();
        response.setStatus("-1");
        response.setMessage(errors.values().toString());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<?> handleAuthorizationDeniedException(AuthorizationDeniedException e){
        log.info("Handling AuthorizationDeniedException, due to: {}",e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(mapToGeneralResponse(null,"UNAUTHORIZED","Access Denied!"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<?> handleAuthenticationException(AuthenticationException e){
        log.info("Handling AuthenticationException, due to: {}",e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(mapToGeneralResponse(null,"UNAUTHENTICATED","Invalid Credentials!"));
    }

    @ExceptionHandler(NumberFormatException.class)
    public ResponseEntity<GeneralResponse> handleNumberFormatException(NumberFormatException e) {
        log.warn("number format exception due to: {}",e.getMessage());
        GeneralResponse response = new GeneralResponse();
        response.setStatus("-1");
        response.setMessage("Invalid input detected!");
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException e){
        log.warn("IllegalArgumentException due to: {}",e.getMessage());
        GeneralResponse response = new GeneralResponse();
        response.setStatus("-1");
        response.setMessage(e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GeneralResponse> handleException(Exception e) {
        log.warn("exception due to: {}",e.getMessage());
        e.printStackTrace();
        GeneralResponse response = new GeneralResponse();
        response.setStatus("-1");
        response.setMessage(e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRunTimeException(RuntimeException e){
        log.warn("run time exception due to: {}",e.getMessage());
        GeneralResponse response = new GeneralResponse();
        response.setStatus("-1");
        response.setMessage(e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

}