package com.uav.uav_management.service.impl;

import com.uav.uav_management.entity.FlightTrajectory;
import com.uav.uav_management.entity.UavData;
import com.uav.uav_management.manager.UavDataManager;
import com.uav.uav_management.service.FlightTrajectoryService;
import com.uav.uav_management.service.UavDataService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@SuppressWarnings("null")
public class UavDataServiceImpl implements UavDataService {

    @Autowired
    private UavDataManager uavDataManager;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FlightTrajectoryService flightTrajectoryService;

    @Override
    public void processUavData(UavData uavData) {
        log.info("[Service] 开始处理无人机数据 - SN: {}", uavData.getUavSn());
        
        try {
            log.info("[Service] 序列化 UavData 对象...");
            String json = objectMapper.writeValueAsString(uavData);
            log.debug("[Service] 序列化结果: {}", json);
            
            log.info("[Service] 调用 UavDataManager.updateUavData() - SN: {}", uavData.getUavSn());
            uavDataManager.updateUavData(uavData.getUavSn(), json);
            log.info("[Service] 实时数据存储成功 - SN: {}", uavData.getUavSn());
            
            log.info("[Service] 持久化轨迹数据 - SN: {}", uavData.getUavSn());
            saveTrajectory(uavData);
            
            log.info("[Service] 数据处理完成 - SN: {}", uavData.getUavSn());
        } catch (JsonProcessingException e) {
            log.error("[Service] JSON 序列化失败 - SN: {}, 错误: {}", uavData.getUavSn(), e.getMessage(), e);
            throw new RuntimeException("Failed to convert UavData to JSON", e);
        } catch (Exception e) {
            log.error("[Service] 数据处理异常 - SN: {}, 错误: {}", uavData.getUavSn(), e.getMessage(), e);
            throw e;
        }
    }

    private void saveTrajectory(UavData uavData) {
        FlightTrajectory trajectory = new FlightTrajectory();
        trajectory.setUavSn(uavData.getUavSn());
        trajectory.setRecordTime(uavData.getUpdateTime());
        trajectory.setLatitude(uavData.getLatitude());
        trajectory.setLongitude(uavData.getLongitude());
        trajectory.setAltitude(uavData.getAltitude());
        trajectory.setSpeed(uavData.getFlightSpeed());
        trajectory.setBattery(uavData.getBattery());
        trajectory.setFlightStatus("NORMAL");
        
        boolean saved = flightTrajectoryService.insert(trajectory);
        if (saved) {
            log.debug("[Service] 轨迹数据保存成功 - SN: {}", uavData.getUavSn());
        } else {
            log.warn("[Service] 轨迹数据保存失败 - SN: {}", uavData.getUavSn());
        }
    }

}