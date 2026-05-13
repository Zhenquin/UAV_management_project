package com.uav.uav_management.service;

import com.uav.uav_management.entity.UavDevice;
import java.util.List;

public interface UavDeviceService {
    List<UavDevice> findAll();

    UavDevice findById(Long id);

    UavDevice findByUavSn(String uavSn);

    List<UavDevice> findByOwnerId(Long ownerId);

    boolean insert(UavDevice uavDevice);

    boolean update(UavDevice uavDevice);

    boolean deleteById(Long id);
}