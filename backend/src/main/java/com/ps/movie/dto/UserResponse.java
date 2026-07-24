package com.ps.movie.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
@AllArgsConstructor
public class UserResponse {
    private String id;
    private String email;
    private String phone;
    private String firstName;
    private String lastName;
    private String city;
    private Set<String> preferredLanguages;
}
