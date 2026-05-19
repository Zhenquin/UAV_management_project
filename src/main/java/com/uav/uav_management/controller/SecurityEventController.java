package com.uav.uav_management.controller;

import com.uav.uav_management.common.Result;
import com.uav.uav_management.entity.SecurityEvent;
import com.uav.uav_management.service.SecurityEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
public class SecurityEventController {

    @Autowired
    private SecurityEventService securityEventService;

    @GetMapping
    public Result<List<SecurityEvent>> findAll() {
        List<SecurityEvent> list = securityEventService.findAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<SecurityEvent> findById(@PathVariable Long id) {
        SecurityEvent event = securityEventService.findById(id);
        return Result.success(event);
    }

    @GetMapping("/schedule/{scheduleId}")
    public Result<List<SecurityEvent>> findByScheduleId(@PathVariable Long scheduleId) {
        List<SecurityEvent> list = securityEventService.findByScheduleId(scheduleId);
        return Result.success(list);
    }

    @GetMapping("/uav/{uavSn}")
    public Result<List<SecurityEvent>> findByUavSn(@PathVariable String uavSn) {
        List<SecurityEvent> list = securityEventService.findByUavSn(uavSn);
        return Result.success(list);
    }

    @GetMapping("/type/{eventType}")
    public Result<List<SecurityEvent>> findByEventType(@PathVariable String eventType) {
        List<SecurityEvent> list = securityEventService.findByEventType(eventType);
        return Result.success(list);
    }

    @GetMapping("/handled/{handled}")
    public Result<List<SecurityEvent>> findByHandled(@PathVariable Boolean handled) {
        List<SecurityEvent> list = securityEventService.findByHandled(handled);
        return Result.success(list);
    }

    @GetMapping("/timerange")
    public Result<List<SecurityEvent>> findByTimeRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        List<SecurityEvent> list = securityEventService.findByTimeRange(startTime, endTime);
        return Result.success(list);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getEventStatistics() {
        Map<String, Object> stats = securityEventService.getEventStatistics();
        return Result.success(stats);
    }

    @PostMapping
    public Result<Boolean> insert(@RequestBody SecurityEvent event) {
        boolean result = securityEventService.insert(event);
        return Result.success(result);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody SecurityEvent event) {
        boolean result = securityEventService.update(event);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean result = securityEventService.deleteById(id);
        return Result.success(result);
    }
}
