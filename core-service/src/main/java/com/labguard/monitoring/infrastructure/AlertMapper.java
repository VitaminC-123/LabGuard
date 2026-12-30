package com.labguard.monitoring.infrastructure;

import com.labguard.monitoring.domain.*;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface AlertMapper extends AlertRepository {
    @Override
    @Select("SELECT COUNT(*) FROM alerts WHERE device_id = #{deviceId} AND type = #{type} AND status <> 'RESOLVED'")
    int countOpen(@Param("deviceId") Long deviceId, @Param("type") String type);

    @Override
    @Insert("INSERT INTO alerts(device_id, type, level, value, created_at) VALUES(#{deviceId}, #{type}, #{level}, #{value}, #{at})")
    void add(@Param("deviceId") Long deviceId, @Param("type") String type, @Param("level") String level,
             @Param("value") Double value, @Param("at") LocalDateTime at);

    @Override
    @Select("SELECT a.id, a.device_id, d.code, a.type, a.level, a.status, a.value, a.created_at, a.resolved_at "
            + "FROM alerts a JOIN devices d ON d.id = a.device_id ORDER BY a.id DESC LIMIT 100")
    List<Alert> latest();

    @Override
    @Update("UPDATE alerts SET status = #{to}, resolved_at = #{resolvedAt} WHERE id = #{id} AND status = #{from}")
    int changeStatus(@Param("id") Long id, @Param("from") String from, @Param("to") String to,
                     @Param("resolvedAt") LocalDateTime resolvedAt);

    @Override
    @Select("SELECT room_id, metric, min_value, max_value FROM threshold_rules ORDER BY room_id, metric")
    List<ThresholdRule> rules();

    @Override
    @Select("SELECT r.room_id, r.metric, r.min_value, r.max_value FROM threshold_rules r "
            + "JOIN devices d ON d.room_id = r.room_id WHERE d.id = #{deviceId} AND r.metric = #{metric}")
    ThresholdRule ruleFor(@Param("deviceId") Long deviceId, @Param("metric") String metric);

    @Override
    @Insert("INSERT INTO threshold_rules(room_id, metric, min_value, max_value) "
            + "VALUES(#{roomId}, #{metric}, #{minValue}, #{maxValue}) "
            + "ON DUPLICATE KEY UPDATE min_value = #{minValue}, max_value = #{maxValue}")
    void saveRule(ThresholdRule rule);
}
