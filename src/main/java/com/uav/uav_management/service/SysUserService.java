package com.uav.uav_management.service;

import com.uav.uav_management.dto.LoginDTO;
import com.uav.uav_management.dto.LoginResultDTO;
import com.uav.uav_management.dto.RegisterDTO;
import com.uav.uav_management.entity.SysUser;

import java.util.List;

public interface SysUserService {
    List<SysUser> findAll();

    SysUser findById(Long id);

    SysUser findByUsername(String username);

    boolean insert(SysUser sysUser);

    boolean update(SysUser sysUser);

    boolean deleteById(Long id);

    LoginResultDTO login(LoginDTO loginDTO);

    void register(RegisterDTO registerDTO);
}