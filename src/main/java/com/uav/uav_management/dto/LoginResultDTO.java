package com.uav.uav_management.dto;

import lombok.Data;

@Data
public class LoginResultDTO {
    private Long id;
    private String username;
    private String email;
    private String role;
    private String token;
}