package com.uav.uav_management.controller;

import com.uav.uav_management.common.BusinessException;
import com.uav.uav_management.common.ErrorCode;
import com.uav.uav_management.common.Result;
import com.uav.uav_management.dto.AirspaceZoneDTO;
import com.uav.uav_management.entity.AirspaceZone;
import com.uav.uav_management.service.AirspaceZoneService;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/airspace")
public class AirspaceZoneController {

    @Autowired
    private AirspaceZoneService airspaceZoneService;

    @GetMapping
    public Result<List<AirspaceZoneDTO>> findAll() {
        List<AirspaceZoneDTO> list = airspaceZoneService.findAllWithGeoJson();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<AirspaceZoneDTO> findById(@PathVariable Long id) {
        AirspaceZoneDTO airspace = airspaceZoneService.findByIdWithGeoJson(id);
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
    public Result<Boolean> insert(@RequestBody AirspaceZoneDTO dto) {
        AirspaceZone airspaceZone = new AirspaceZone();
        airspaceZone.setName(dto.getName());
        airspaceZone.setMinAlt(dto.getMinAlt());
        airspaceZone.setMaxAlt(dto.getMaxAlt());
        airspaceZone.setApplicationStatus(AirspaceZone.ApplicationStatus.valueOf(dto.getApplicationStatus()));
        
        if (dto.getGeojson() != null && !dto.getGeojson().isEmpty()) {
            try {
                GeoJsonReader reader = new GeoJsonReader();
                airspaceZone.setGeom((MultiPolygon) reader.read(dto.getGeojson()));
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "GeoJSON格式错误");
            }
        }
        
        boolean result = airspaceZoneService.insert(airspaceZone);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "新增空域区域失败");
        }
        return Result.success(true);
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody AirspaceZoneDTO dto) {
        AirspaceZone airspaceZone = airspaceZoneService.findById(id);
        if (airspaceZone == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "空域区域不存在");
        }
        
        airspaceZone.setName(dto.getName());
        airspaceZone.setMinAlt(dto.getMinAlt());
        airspaceZone.setMaxAlt(dto.getMaxAlt());
        airspaceZone.setApplicationStatus(AirspaceZone.ApplicationStatus.valueOf(dto.getApplicationStatus()));
        
        if (dto.getGeojson() != null && !dto.getGeojson().isEmpty()) {
            try {
                GeoJsonReader reader = new GeoJsonReader();
                airspaceZone.setGeom((MultiPolygon) reader.read(dto.getGeojson()));
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "GeoJSON格式错误");
            }
        }
        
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