package com.uav.uav_management.controller;

import com.uav.uav_management.common.BusinessException;
import com.uav.uav_management.common.ErrorCode;
import com.uav.uav_management.common.Result;
import com.uav.uav_management.dto.LoginDTO;
import com.uav.uav_management.dto.LoginResultDTO;
import com.uav.uav_management.dto.RegisterDTO;
import com.uav.uav_management.entity.SysUser;
import com.uav.uav_management.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @GetMapping
    public Result<List<SysUser>> findAll() {
        List<SysUser> list = sysUserService.findAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<SysUser> findById(@PathVariable Long id) {
        SysUser user = sysUserService.findById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return Result.success(user);
    }

    @GetMapping("/username/{username}")
    public Result<SysUser> findByUsername(@PathVariable String username) {
        SysUser user = sysUserService.findByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return Result.success(user);
    }

    @PostMapping
    public Result<Boolean> insert(@RequestBody SysUser sysUser) {
        boolean result = sysUserService.insert(sysUser);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "新增用户失败");
        }
        return Result.success(true);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody SysUser sysUser) {
        boolean result = sysUserService.update(sysUser);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "更新用户失败");
        }
        return Result.success(true);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean result = sysUserService.deleteById(id);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_DELETE_FAILED, "删除用户失败");
        }
        return Result.success(true);
    }

    @PostMapping("/login")
    public Result<LoginResultDTO> login(@RequestBody LoginDTO loginDTO) {
        LoginResultDTO result = sysUserService.login(loginDTO);
        return Result.success("登录成功", result);
    }

    @PostMapping("/register")
    public Result<Boolean> register(@RequestBody RegisterDTO registerDTO) {
        sysUserService.register(registerDTO);
        return Result.success("注册成功", true);
    }
}