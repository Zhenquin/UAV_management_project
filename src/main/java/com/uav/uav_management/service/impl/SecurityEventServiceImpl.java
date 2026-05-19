package com.uav.uav_management.service.impl;

import com.uav.uav_management.entity.SecurityEvent;
import com.uav.uav_management.mapper.SecurityEventMapper;
import com.uav.uav_management.service.SecurityEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SecurityEventServiceImpl implements SecurityEventService {

    @Autowired
    private SecurityEventMapper securityEventMapper;

    @Override
    public List<SecurityEvent> findAll() {
        return securityEventMapper.findAll();
    }

    @Override
    public SecurityEvent findById(Long id) {
        return securityEventMapper.findById(id);
    }

    @Override
    public List<SecurityEvent> findByScheduleId(Long scheduleId) {
        return securityEventMapper.findByScheduleId(scheduleId);
    }

    @Override
    public List<SecurityEvent> findByUavSn(String uavSn) {
        return securityEventMapper.findByUavSn(uavSn);
    }

    @Override
    public List<SecurityEvent> findByEventType(String eventType) {
        return securityEventMapper.findByEventType(eventType);
    }

    @Override
    public List<SecurityEvent> findByHandled(Boolean handled) {
        return securityEventMapper.findByHandled(handled);
    }

    @Override
    public List<SecurityEvent> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return securityEventMapper.findByTimeRange(startTime, endTime);
    }

    @Override
    public boolean insert(SecurityEvent event) {
        return securityEventMapper.insert(event) > 0;
    }

    @Override
    public boolean update(SecurityEvent event) {
        return securityEventMapper.update(event) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return securityEventMapper.deleteById(id) > 0;
    }

    @Override
    public Map<String, Object> getEventStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        List<SecurityEvent> allEvents = findAll();
        List<SecurityEvent> unhandledEvents = findByHandled(false);
        
        stats.put("totalEvents", allEvents.size());
        stats.put("unhandledEvents", unhandledEvents.size());
        
        return stats;
    }
}
