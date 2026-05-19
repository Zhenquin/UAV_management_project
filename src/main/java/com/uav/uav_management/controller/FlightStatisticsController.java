package com.uav.uav_management.controller;

import com.uav.uav_management.common.Result;
import com.uav.uav_management.entity.FlightStatistics;
import com.uav.uav_management.service.FlightStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class FlightStatisticsController {

    @Autowired
    private FlightStatisticsService flightStatisticsService;

    @GetMapping
    public Result<List<FlightStatistics>> findAll() {
        List<FlightStatistics> list = flightStatisticsService.findAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<FlightStatistics> findById(@PathVariable Long id) {
        FlightStatistics statistics = flightStatisticsService.findById(id);
        return Result.success(statistics);
    }

    @GetMapping("/type/{statType}")
    public Result<List<FlightStatistics>> findByType(@PathVariable String statType) {
        List<FlightStatistics> list = flightStatisticsService.findByType(statType);
        return Result.success(list);
    }

    @GetMapping("/daterange")
    public Result<List<FlightStatistics>> findByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam String statType) {
        List<FlightStatistics> list = flightStatisticsService.findByDateRange(startDate, endDate, statType);
        return Result.success(list);
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardData() {
        Map<String, Object> data = flightStatisticsService.getDashboardData();
        return Result.success(data);
    }

    @PostMapping
    public Result<Boolean> insert(@RequestBody FlightStatistics statistics) {
        boolean result = flightStatisticsService.insert(statistics);
        return Result.success(result);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody FlightStatistics statistics) {
        boolean result = flightStatisticsService.update(statistics);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean result = flightStatisticsService.deleteById(id);
        return Result.success(result);
    }
}
