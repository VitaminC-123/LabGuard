package com.labguard.device.domain;

import java.util.List;

public interface RoomRepository {
    List<Room> findAll();
    void add(String name, String location);
    int update(Long id, String name, String location);
    int delete(Long id);
}
