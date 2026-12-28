package com.labguard.device.domain;

import java.util.List;

public interface DeviceRepository {
    List<Device> findAll();
    void add(Long roomId, String code, String type, String tokenHash);
    int update(Long id, Long roomId, String type);
    int updateToken(Long id, String tokenHash);
    int delete(Long id);
}
