package com.uav.uav_management.controller;

import com.uav.uav_management.common.BusinessException;
import com.uav.uav_management.common.ErrorCode;
import com.uav.uav_management.common.Result;
import com.uav.uav_management.entity.FlightSchedule;
import com.uav.uav_management.service.FlightScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
public class FlightScheduleController {

    @Autowired
    private FlightScheduleService flightScheduleService;

    @GetMapping
    public Result<List<FlightSchedule>> findAll() {
        List<FlightSchedule> list = flightScheduleService.findAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<FlightSchedule> findById(@PathVariable Long id) {
        FlightSchedule schedule = flightScheduleService.findById(id);
        if (schedule == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "飞行计划不存在");
        }
        return Result.success(schedule);
    }

    @GetMapping("/mission/{missionId}")
    public Result<List<FlightSchedule>> findByMissionId(@PathVariable Long missionId) {
        List<FlightSchedule> list = flightScheduleService.findByMissionId(missionId);
        return Result.success(list);
    }

    @GetMapping("/uav/{uavId}")
    public Result<List<FlightSchedule>> findByUavId(@PathVariable Long uavId) {
        List<FlightSchedule> list = flightScheduleService.findByUavId(uavId);
        return Result.success(list);
    }

    @GetMapping("/pilot/{pilotId}")
    public Result<List<FlightSchedule>> findByPilotId(@PathVariable Long pilotId) {
        List<FlightSchedule> list = flightScheduleService.findByPilotId(pilotId);
        return Result.success(list);
    }

    @PostMapping
    public Result<Boolean> insert(@RequestBody FlightSchedule flightSchedule) {
        boolean result = flightScheduleService.insert(flightSchedule);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "新增飞行计划失败");
        }
        return Result.success(true);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody FlightSchedule flightSchedule) {
        boolean result = flightScheduleService.update(flightSchedule);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_UPDATE_FAILED, "更新飞行计划失败");
        }
        return Result.success(true);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean result = flightScheduleService.deleteById(id);
        if (!result) {
            throw new BusinessException(ErrorCode.DATA_DELETE_FAILED, "删除飞行计划失败");
        }
        return Result.success(true);
    }
}