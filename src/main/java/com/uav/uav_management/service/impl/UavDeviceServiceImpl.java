package com.uav.uav_management.service.impl;

import com.uav.uav_management.entity.UavDevice;
import com.uav.uav_management.mapper.UavDeviceMapper;
import com.uav.uav_management.service.UavDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UavDeviceServiceImpl implements UavDeviceService {

    @Autowired
    private UavDeviceMapper uavDeviceMapper;

    @Override
    public List<UavDevice> findAll() {
        return uavDeviceMapper.findAll();
    }

    @Override
    public UavDevice findById(Long id) {
        return uavDeviceMapper.findById(id);
    }

    @Override
    public UavDevice findByUavSn(String uavSn) {
        return uavDeviceMapper.findByUavSn(uavSn);
    }

    @Override
    public List<UavDevice> findByOwnerId(Long ownerId) {
        return uavDeviceMapper.findByOwnerId(ownerId);
    }

    @Override
    public boolean insert(UavDevice uavDevice) {
        return uavDeviceMapper.insert(uavDevice) > 0;
    }

    @Override
    public boolean update(UavDevice uavDevice) {
        return uavDeviceMapper.update(uavDevice) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return uavDeviceMapper.deleteById(id) > 0;
    }
}