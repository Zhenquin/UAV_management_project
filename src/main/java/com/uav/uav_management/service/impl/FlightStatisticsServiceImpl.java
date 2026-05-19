package com.uav.uav_management.service.impl;

import com.uav.uav_management.entity.FlightStatistics;
import com.uav.uav_management.mapper.FlightScheduleMapper;
import com.uav.uav_management.mapper.FlightStatisticsMapper;
import com.uav.uav_management.service.FlightStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FlightStatisticsServiceImpl implements FlightStatisticsService {

    @Autowired
    private FlightStatisticsMapper flightStatisticsMapper;

    @Autowired
    private FlightScheduleMapper flightScheduleMapper;

    @Override
    public List<FlightStatistics> findAll() {
        return flightStatisticsMapper.findAll();
    }

    @Override
    public FlightStatistics findById(Long id) {
        return flightStatisticsMapper.findById(id);
    }

    @Override
    public FlightStatistics findByDateAndType(LocalDate statDate, String statType) {
        return flightStatisticsMapper.findByDateAndType(statDate, statType);
    }

    @Override
    public List<FlightStatistics> findByType(String statType) {
        return flightStatisticsMapper.findByType(statType);
    }

    @Override
    public List<FlightStatistics> findByDateRange(LocalDate startDate, LocalDate endDate, String statType) {
        return flightStatisticsMapper.findByDateRange(startDate, endDate, statType);
    }

    @Override
    public boolean insert(FlightStatistics statistics) {
        return flightStatisticsMapper.insert(statistics) > 0;
    }

    @Override
    public boolean update(FlightStatistics statistics) {
        return flightStatisticsMapper.update(statistics) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return flightStatisticsMapper.deleteById(id) > 0;
    }

    @Override
    public Map<String, Object> getDashboardData() {
        Map<String, Object> data = new HashMap<>();
        
        List<FlightStatistics> dailyStats = findByType("DAILY");
        if (!dailyStats.isEmpty()) {
            FlightStatistics latest = dailyStats.get(0);
            data.put("totalFlights", latest.getTotalFlights());
            data.put("totalFlightTime", latest.getTotalFlightTime());
            data.put("completedMissions", latest.getCompletedMissions());
            data.put("cancelledMissions", latest.getCancelledMissions());
        } else {
            data.put("totalFlights", 0);
            data.put("totalFlightTime", 0);
            data.put("completedMissions", 0);
            data.put("cancelledMissions", 0);
        }
        
        return data;
    }

    @Override
    public void generateDailyStatistics(LocalDate date) {
        FlightStatistics existing = findByDateAndType(date, "DAILY");
        if (existing != null) {
            return;
        }
        
        FlightStatistics stats = new FlightStatistics();
        stats.setStatDate(date);
        stats.setStatType("DAILY");
        stats.setTotalFlights(0);
        stats.setTotalFlightTime(0);
        stats.setCompletedMissions(0);
        stats.setCancelledMissions(0);
        stats.setAvgBatteryUsage(BigDecimal.ZERO);
        stats.setTotalUavsUsed(0);
        stats.setTotalPilotsActive(0);
        
        insert(stats);
    }
}
