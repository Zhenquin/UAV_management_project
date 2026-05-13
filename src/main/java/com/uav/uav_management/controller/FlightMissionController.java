package com.uav.uav_management.controller;

import com.uav.uav_management.common.BusinessException;
import com.uav.uav_management.common.ErrorCode;
import com.uav.uav_management.common.Result;
import com.uav.uav_management.entity.FlightMission;
import com.uav.uav_management.service.FlightMissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/missions")
public class FlightMissionController {

    @Autowired
    private FlightMissionService flightMissionService;

    @GetMapping
    public Result<List<FlightMission>> findAll() {
        List<FlightMission> list = flightMissionService.findAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<FlightMission> findById(@PathVariable Long id) {
        FlightMission mission = flightMissionService.findById(id);
        if (mission == null) {
            throw new BusinessException(ErrorCode.MISSION_NOT_FOUND);
        }
        return Result.success(mission);
    }

    @GetMapping("/creator/{creatorId}")
    public Result<List<FlightMission>> findByCreatorId(@PathVariable Long creatorId) {
        List<FlightMission> list = flightMissionService.findByCreatorId(creatorId);
        return Result.success(list);
    }

    @GetMapping("/name/{missionName}")
    public Result<List<FlightMission>> findByMissionName(@PathVariable String missionName) {
        List<FlightMission> list = flightMissionService.findByMissionName(missionName);
        return Result.success(list);
    }

    @PostMapping
    public Result<Boolean> insert(@RequestBody FlightMission flightMission) {
        boolean result = flightMissionService.insert(flightMission);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "新增飞行任务失败");
        }
        return Result.success(true);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody FlightMission flightMission) {
        boolean result = flightMissionService.update(flightMission);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "更新飞行任务失败");
        }
        return Result.success(true);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean result = flightMissionService.deleteById(id);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_DELETE_FAILED, "删除飞行任务失败");
        }
        return Result.success(true);
    }
}