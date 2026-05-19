package com.uav.uav_management.service;

import com.uav.uav_management.entity.FlightStatistics;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface FlightStatisticsService {
    List<FlightStatistics> findAll();

    FlightStatistics findById(Long id);

    FlightStatistics findByDateAndType(LocalDate statDate, String statType);

    List<FlightStatistics> findByType(String statType);

    List<FlightStatistics> findByDateRange(LocalDate startDate, LocalDate endDate, String statType);

    boolean insert(FlightStatistics statistics);

    boolean update(FlightStatistics statistics);

    boolean deleteById(Long id);

    Map<String, Object> getDashboardData();

    void generateDailyStatistics(LocalDate date);
}
