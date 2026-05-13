package com.uav.uav_management.mapper;

import com.uav.uav_management.entity.UavDevice;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface UavDeviceMapper {
    List<UavDevice> findAll();

    UavDevice findById(Long id);

    UavDevice findByUavSn(String uavSn);

    List<UavDevice> findByOwnerId(Long ownerId);

    int insert(UavDevice uavDevice);

    int update(UavDevice uavDevice);

    int deleteById(Long id);
}