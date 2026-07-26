package org.acme.exception;

import lombok.Data;

@Data
public class ErrorResponse {
    private int statusCode;
    private int code;
    private String title;
    private String detail;
}
