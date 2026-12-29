package com.labguard.monitoring.infrastructure;

import com.labguard.monitoring.domain.*;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface MonitoringMapper extends MonitoringRepository {
    @Override
    @Insert("INSERT INTO readings(device_id, metric, value, recorded_at) VALUES(#{deviceId}, #{metric}, #{value}, #{at})")
    void addReading(@Param("deviceId") Long deviceId, @Param("metric") String metric,
                    @Param("value") double value, @Param("at") LocalDateTime at);

    @Override
    @Select("SELECT id, device_id, metric, value, recorded_at FROM readings "
            + "WHERE device_id = #{deviceId} ORDER BY id DESC LIMIT #{limit}")
    List<Reading> latestReadings(@Param("deviceId") Long deviceId, @Param("limit") int limit);

    @Override
    @Insert("INSERT INTO security_events(device_code, type, detail, created_at) VALUES(#{code}, #{type}, #{detail}, #{at})")
    void addSecurityEvent(@Param("code") String deviceCode, @Param("type") String type,
                          @Param("detail") String detail, @Param("at") LocalDateTime at);

    @Override
    @Select("SELECT id, device_code, type, detail, created_at FROM security_events ORDER BY id DESC LIMIT 100")
    List<SecurityEvent> latestSecurityEvents();
}
