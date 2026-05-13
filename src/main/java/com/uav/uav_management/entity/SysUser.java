package com.uav.uav_management.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class SysUser {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String role;
    private LocalDateTime createTime;
}
