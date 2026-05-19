package com.uav.uav_management.service;

import com.uav.uav_management.entity.SecurityEvent;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SecurityEventService {
    List<SecurityEvent> findAll();

    SecurityEvent findById(Long id);

    List<SecurityEvent> findByScheduleId(Long scheduleId);

    List<SecurityEvent> findByUavSn(String uavSn);

    List<SecurityEvent> findByEventType(String eventType);

    List<SecurityEvent> findByHandled(Boolean handled);

    List<SecurityEvent> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    boolean insert(SecurityEvent event);

    boolean update(SecurityEvent event);

    boolean deleteById(Long id);

    Map<String, Object> getEventStatistics();
}
