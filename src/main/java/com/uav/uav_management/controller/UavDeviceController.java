package com.uav.uav_management.controller;

import com.uav.uav_management.common.BusinessException;
import com.uav.uav_management.common.ErrorCode;
import com.uav.uav_management.common.Result;
import com.uav.uav_management.entity.TrajectoryPoint;
import com.uav.uav_management.entity.UavDevice;
import com.uav.uav_management.service.UavDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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

    @GetMapping("/{id}/trajectory")
    public Result<List<TrajectoryPoint>> getTrajectory(
            @PathVariable Long id,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end) {
        
        UavDevice device = uavDeviceService.findById(id);
        if (device == null) {
            throw new BusinessException(ErrorCode.DEVICE_NOT_FOUND);
        }
        
        List<TrajectoryPoint> points = generateMockTrajectory();
        return Result.success(points);
    }

    private List<TrajectoryPoint> generateMockTrajectory() {
        List<TrajectoryPoint> points = new ArrayList<>();
        Random random = new Random();
        LocalDateTime now = LocalDateTime.now();
        
        double baseLat = 39.9042;
        double baseLng = 116.4074;
        
        for (int i = 0; i < 10; i++) {
            TrajectoryPoint point = new TrajectoryPoint();
            point.setTime(now.minusMinutes(i * 5).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            point.setLatitude(baseLat + (random.nextDouble() - 0.5) * 0.01);
            point.setLongitude(baseLng + (random.nextDouble() - 0.5) * 0.01);
            point.setAltitude(50 + random.nextDouble() * 150);
            point.setSpeed(5 + random.nextDouble() * 15);
            points.add(point);
        }
        
        return points;
    }

    @PostMapping
    public Result<Boolean> insert(@RequestBody UavDevice uavDevice) {
        boolean result = uavDeviceService.insert(uavDevice);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "新增设备失败");
        }
        return Result.success(true);
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody UavDevice uavDevice) {
        uavDevice.setId(id);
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