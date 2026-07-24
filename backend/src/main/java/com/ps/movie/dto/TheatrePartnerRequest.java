package com.ps.movie.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class TheatrePartnerRequest {

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Contact person is required")
    private String contactPerson;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number")
    private String phone;

    private String businessLicense;

    private String gstNumber;

    @NotBlank(message = "Password is required")
    private String password;
}
