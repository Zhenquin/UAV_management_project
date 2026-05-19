package com.uav.uav_management.mapper;

import com.uav.uav_management.entity.SecurityEvent;
import org.apache.ibatis.annotations.Mapper;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SecurityEventMapper {
    List<SecurityEvent> findAll();

    SecurityEvent findById(Long id);

    List<SecurityEvent> findByScheduleId(Long scheduleId);

    List<SecurityEvent> findByUavSn(String uavSn);

    List<SecurityEvent> findByEventType(String eventType);

    List<SecurityEvent> findByHandled(Boolean handled);

    List<SecurityEvent> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    int insert(SecurityEvent event);

    int update(SecurityEvent event);

    int deleteById(Long id);
}
