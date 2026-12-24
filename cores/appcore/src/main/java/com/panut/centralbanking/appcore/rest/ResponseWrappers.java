package com.panut.centralbanking.appcore.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ResponseWrappers {

    public static <T> ResponseEntity<T> wrapResponseEntity(final T body) {
        return new ResponseEntity<>(body, HttpStatus.OK);
    }

    public static <T> ResponseEntity<T> wrapResponseEntity(final T body,
                                                           final HttpStatus httpStatus) {
        return new ResponseEntity<>(body, httpStatus);
    }
}
