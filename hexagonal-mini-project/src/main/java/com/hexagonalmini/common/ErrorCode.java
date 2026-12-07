package com.hexagonalmini.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi hệ thống không xác định.", HttpStatus.INTERNAL_SERVER_ERROR),

    // REQUEST / VALIDATION
    INVALID_PARAMETER(
            400,
            "Invalid parameter value",
            HttpStatus.BAD_REQUEST
    ),

    INVALID_REQUEST_BODY(
            400,
            "Invalid request body",
            HttpStatus.BAD_REQUEST
    ),

    PRODUCT_NOT_FOUND(
            404,
            "Product Not Found",
            HttpStatus.NOT_FOUND
    );

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;


    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
