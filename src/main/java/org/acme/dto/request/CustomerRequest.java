package org.acme.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CustomerRequest {
    @NotBlank
    private String name;
    @NotBlank
    @Pattern(regexp = "[A-Z][0-9]{8}", message = "Invalid passport format")
    private String passportNumber;
    @NotBlank
    @Email
    private String email;
    @Pattern(regexp = "[0-9]{9}", message = "Invalid phone format")
    private String phone;
}
