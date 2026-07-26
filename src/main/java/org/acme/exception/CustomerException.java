package org.acme.exception;

import lombok.Getter;

@Getter
public class CustomerException extends RuntimeException {
    private final int status;
    private final String description;

    public CustomerException(int status, String description) {
        super(description);
        this.status = status;
        this.description = description;
    }

    public CustomerException(int status, String description, Throwable cause) {
        super(description, cause);
        this.status = status;
        this.description = description;
    }
}
