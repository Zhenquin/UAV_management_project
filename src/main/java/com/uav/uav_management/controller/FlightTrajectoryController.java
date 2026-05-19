package com.uav.uav_management.controller;

import com.uav.uav_management.common.Result;
import com.uav.uav_management.entity.FlightTrajectory;
import com.uav.uav_management.service.FlightTrajectoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/trajectories")
public class FlightTrajectoryController {

    @Autowired
    private FlightTrajectoryService flightTrajectoryService;

    @GetMapping
    public Result<List<FlightTrajectory>> findAll() {
        List<FlightTrajectory> list = flightTrajectoryService.findAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<FlightTrajectory> findById(@PathVariable Long id) {
        FlightTrajectory trajectory = flightTrajectoryService.findById(id);
        return Result.success(trajectory);
    }

    @GetMapping("/schedule/{scheduleId}")
    public Result<List<FlightTrajectory>> findByScheduleId(@PathVariable Long scheduleId) {
        List<FlightTrajectory> list = flightTrajectoryService.findByScheduleId(scheduleId);
        return Result.success(list);
    }

    @GetMapping("/uav/{uavSn}")
    public Result<List<FlightTrajectory>> findByUavSn(@PathVariable String uavSn) {
        List<FlightTrajectory> list = flightTrajectoryService.findByUavSn(uavSn);
        return Result.success(list);
    }

    @GetMapping("/timerange")
    public Result<List<FlightTrajectory>> findByTimeRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        List<FlightTrajectory> list = flightTrajectoryService.findByTimeRange(startTime, endTime);
        return Result.success(list);
    }

    @GetMapping("/uav/timerange")
    public Result<List<FlightTrajectory>> findByUavSnAndTimeRange(
            @RequestParam String uavSn,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        List<FlightTrajectory> list = flightTrajectoryService.findByUavSnAndTimeRange(uavSn, startTime, endTime);
        return Result.success(list);
    }

    @PostMapping
    public Result<Boolean> insert(@RequestBody FlightTrajectory trajectory) {
        boolean result = flightTrajectoryService.insert(trajectory);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean result = flightTrajectoryService.deleteById(id);
        return Result.success(result);
    }
}
