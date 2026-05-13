package com.uav.uav_management.controller;

import com.uav.uav_management.common.BusinessException;
import com.uav.uav_management.common.ErrorCode;
import com.uav.uav_management.common.Result;
import com.uav.uav_management.entity.UavDevice;
import com.uav.uav_management.service.UavDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/uavs")
public class UavDeviceController {

    @Autowired
    private UavDeviceService uavDeviceService;

    @GetMapping
    public Result<List<UavDevice>> findAll() {
        List<UavDevice> list = uavDeviceService.findAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<UavDevice> findById(@PathVariable Long id) {
        UavDevice device = uavDeviceService.findById(id);
        if (device == null) {
            throw new BusinessException(ErrorCode.DEVICE_NOT_FOUND);
        }
        return Result.success(device);
    }

    @GetMapping("/sn/{uavSn}")
    public Result<UavDevice> findByUavSn(@PathVariable String uavSn) {
        UavDevice device = uavDeviceService.findByUavSn(uavSn);
        if (device == null) {
            throw new BusinessException(ErrorCode.DEVICE_NOT_FOUND);
        }
        return Result.success(device);
    }

    @GetMapping("/owner/{ownerId}")
    public Result<List<UavDevice>> findByOwnerId(@PathVariable Long ownerId) {
        List<UavDevice> list = uavDeviceService.findByOwnerId(ownerId);
        return Result.success(list);
    }

    @PostMapping
    public Result<Boolean> insert(@RequestBody UavDevice uavDevice) {
        boolean result = uavDeviceService.insert(uavDevice);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "新增设备失败");
        }
        return Result.success(true);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody UavDevice uavDevice) {
        boolean result = uavDeviceService.update(uavDevice);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "更新设备失败");
        }
        return Result.success(true);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean result = uavDeviceService.deleteById(id);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_DELETE_FAILED, "删除设备失败");
        }
        return Result.success(true);
    }
}