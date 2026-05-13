package com.uav.uav_management.service.impl;

import com.uav.uav_management.common.BusinessException;
import com.uav.uav_management.common.ErrorCode;
import com.uav.uav_management.dto.LoginDTO;
import com.uav.uav_management.dto.LoginResultDTO;
import com.uav.uav_management.dto.RegisterDTO;
import com.uav.uav_management.entity.SysUser;
import com.uav.uav_management.mapper.SysUserMapper;
import com.uav.uav_management.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public List<SysUser> findAll() {
        return sysUserMapper.findAll();
    }

    @Override
    public SysUser findById(Long id) {
        return sysUserMapper.findById(id);
    }

    @Override
    public SysUser findByUsername(String username) {
        return sysUserMapper.findByUsername(username);
    }

    @Override
    public boolean insert(SysUser sysUser) {
        return sysUserMapper.insert(sysUser) > 0;
    }

    @Override
    public boolean update(SysUser sysUser) {
        return sysUserMapper.update(sysUser) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return sysUserMapper.deleteById(id) > 0;
    }

    @Override
    public LoginResultDTO login(LoginDTO loginDTO) {
        SysUser user = sysUserMapper.findByUsername(loginDTO.getUsername());
        
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR, "密码错误");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        
        LoginResultDTO result = new LoginResultDTO();
        result.setId(user.getId());
        result.setUsername(user.getUsername());
        result.setEmail(user.getEmail());
        result.setRole(user.getRole());
        result.setToken(token);

        return result;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        SysUser existingUser = sysUserMapper.findByUsername(registerDTO.getUsername());
        if (existingUser != null) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS, "用户名已存在");
        }

        SysUser newUser = new SysUser();
        newUser.setUsername(registerDTO.getUsername());
        newUser.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        newUser.setEmail(registerDTO.getEmail());
        newUser.setRole("ENTERPRISE");
        newUser.setCreateTime(LocalDateTime.now());

        int result = sysUserMapper.insert(newUser);
        if (result <= 0) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "注册失败");
        }
    }
}