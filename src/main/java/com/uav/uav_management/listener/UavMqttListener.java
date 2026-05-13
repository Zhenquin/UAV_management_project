package com.uav.uav_management.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tocrhz.mqtt.annotation.MqttSubscribe;
import com.github.tocrhz.mqtt.annotation.Payload;
import com.uav.uav_management.entity.UavData;
import com.uav.uav_management.service.UavDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class UavMqttListener {

    @Autowired
    private UavDataService uavDataService;

    @Autowired
    private ObjectMapper objectMapper;

    @MqttSubscribe("uav/+/data")
    public void handleUavData(String topic, @Payload String jsonPayload) {
        log.info("[MQTT] 收到消息 - 主题: {}, 消息长度: {} 字符", topic, jsonPayload.length());
        log.debug("[MQTT] 原始消息内容: {}", jsonPayload);
        
        try {
            log.info("[MQTT] 开始解析 JSON...");
            UavData telemetry = objectMapper.readValue(jsonPayload, UavData.class);
            log.info("[MQTT] JSON 解析成功 - 无人机SN: {}, 纬度: {}, 经度: {}, 高度: {}", 
                    telemetry.getUavSn(), telemetry.getLatitude(), telemetry.getLongitude(), telemetry.getAltitude());
            
            telemetry.setUpdateTime(LocalDateTime.now());
            log.info("[MQTT] 调用 UavDataService.processUavData()...");
            uavDataService.processUavData(telemetry);
            
            log.info("[MQTT] 数据处理完成 - 无人机SN: {}", telemetry.getUavSn());
        } catch (Exception e) {
            log.error("[MQTT] 处理无人机数据失败 - 主题: {}, 原始JSON: {}, 错误: {}", topic, jsonPayload, e.getMessage(), e);
        }
    }
}
