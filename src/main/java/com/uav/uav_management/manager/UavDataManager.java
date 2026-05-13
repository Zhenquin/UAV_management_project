package com.uav.uav_management.manager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class UavDataManager {

    private static final long heartbeatTimeoutMs = 2 * 60 * 1000;

    private final Map<String, String> latestData = new ConcurrentHashMap<>();
    private final Map<String, Long> lastHeartbeat = new ConcurrentHashMap<>();
    private final Set<String> onlineDrones = ConcurrentHashMap.newKeySet();

    public void updateUavData(String uavSn, String json) {
        log.info("[Manager] 更新无人机数据 - SN: {}, 数据长度: {} 字符", uavSn, json.length());
        latestData.put(uavSn, json);
        lastHeartbeat.put(uavSn, System.currentTimeMillis());
        
        boolean wasOffline = !onlineDrones.contains(uavSn);
        onlineDrones.add(uavSn);
        
        if (wasOffline) {
            log.info("[Manager] 无人机上线 - SN: {}", uavSn);
        }
        
        log.debug("[Manager] 当前在线无人机数量: {}", onlineDrones.size());
    }

    @org.springframework.scheduling.annotation.Scheduled(fixedRate = 30000)
    public void cleanTimeoutDrones() {
        log.debug("[Manager] 检查超时无人机...");
        long currentTime = System.currentTimeMillis();
        final int[] removedCount = {0};
        
        lastHeartbeat.forEach((uavSn, lastTime) -> {
            if (currentTime - lastTime > heartbeatTimeoutMs) {
                log.warn("[Manager] 无人机超时离线 - SN: {}, 最后心跳: {}s 前", uavSn, (currentTime - lastTime) / 1000);
                onlineDrones.remove(uavSn);
                latestData.remove(uavSn);
                lastHeartbeat.remove(uavSn);
                removedCount[0]++;
            }
        });
        
        if (removedCount[0] > 0) {
            log.info("[Manager] 清理完成 - 移除 {} 台超时无人机", removedCount[0]);
        }
    }
}
