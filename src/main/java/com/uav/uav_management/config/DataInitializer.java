package com.uav.uav_management.config;

import com.uav.uav_management.entity.SysUser;
import com.uav.uav_management.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        SysUser admin = sysUserMapper.findByUsername("admin");
        if (admin != null) {
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@example.com");
            admin.setRole("ADMIN");
            admin.setCreateTime(LocalDateTime.now());
            sysUserMapper.update(admin);
        } else {
            admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@example.com");
            admin.setRole("ADMIN");
            admin.setCreateTime(LocalDateTime.now());
            sysUserMapper.insert(admin);
        }

        SysUser user1 = sysUserMapper.findByUsername("user");
        if (user1 != null) {
            user1.setPassword(passwordEncoder.encode("user123"));
            user1.setEmail("user@example.com");
            user1.setRole("ENTERPRISE");
            user1.setCreateTime(LocalDateTime.now());
            sysUserMapper.update(user1);
        } else {
            user1 = new SysUser();
            user1.setUsername("user");
            user1.setPassword(passwordEncoder.encode("user123"));
            user1.setEmail("user@example.com");
            user1.setRole("ENTERPRISE");
            user1.setCreateTime(LocalDateTime.now());
            sysUserMapper.insert(user1);
        }
    }
}