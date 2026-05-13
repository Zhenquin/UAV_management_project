package com.uav.uav_management.mapper;

import com.uav.uav_management.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface SysUserMapper {
    List<SysUser> findAll();

    SysUser findById(Long id);

    SysUser findByUsername(String username);

    int insert(SysUser sysUser);

    int update(SysUser sysUser);

    int deleteById(Long id);

    long count();
}