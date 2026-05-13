package com.uav.uav_management.controller;

import com.uav.uav_management.common.BusinessException;
import com.uav.uav_management.common.ErrorCode;
import com.uav.uav_management.common.Result;
import com.uav.uav_management.entity.AirspaceZone;
import com.uav.uav_management.service.AirspaceZoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/airspace")
public class AirspaceZoneController {

    @Autowired
    private AirspaceZoneService airspaceZoneService;

    @GetMapping
    public Result<List<AirspaceZone>> findAll() {
        List<AirspaceZone> list = airspaceZoneService.findAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<AirspaceZone> findById(@PathVariable Long id) {
        AirspaceZone airspace = airspaceZoneService.findById(id);
        if (airspace == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "空域区域不存在");
        }
        return Result.success(airspace);
    }

    @GetMapping("/name/{name}")
    public Result<List<AirspaceZone>> findByName(@PathVariable String name) {
        List<AirspaceZone> list = airspaceZoneService.findByName(name);
        return Result.success(list);
    }

    @GetMapping("/status/{status}")
    public Result<List<AirspaceZone>> findByApplicationStatus(@PathVariable String status) {
        try {
            AirspaceZone.ApplicationStatus appStatus = AirspaceZone.ApplicationStatus.valueOf(status.toUpperCase());
            List<AirspaceZone> list = airspaceZoneService.findByApplicationStatus(appStatus);
            return Result.success(list);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "无效的状态值: " + status);
        }
    }

    @PostMapping
    public Result<Boolean> insert(@RequestBody AirspaceZone airspaceZone) {
        boolean result = airspaceZoneService.insert(airspaceZone);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "新增空域区域失败");
        }
        return Result.success(true);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody AirspaceZone airspaceZone) {
        boolean result = airspaceZoneService.update(airspaceZone);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "更新空域区域失败");
        }
        return Result.success(true);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean result = airspaceZoneService.deleteById(id);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_DELETE_FAILED, "删除空域区域失败");
        }
        return Result.success(true);
    }
}