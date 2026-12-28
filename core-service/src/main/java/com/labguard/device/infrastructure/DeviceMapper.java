package com.labguard.device.infrastructure;

import com.labguard.device.domain.Device;
import com.labguard.device.domain.DeviceRepository;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface DeviceMapper extends DeviceRepository {
    @Override
    @Select("SELECT id, room_id, code, type, status, last_seen_at FROM devices ORDER BY id")
    List<Device> findAll();

    @Override
    @Insert("INSERT INTO devices(room_id, code, type, token_hash) VALUES(#{roomId}, #{code}, #{type}, #{tokenHash})")
    void add(@Param("roomId") Long roomId, @Param("code") String code,
             @Param("type") String type, @Param("tokenHash") String tokenHash);

    @Override
    @Update("UPDATE devices SET room_id = #{roomId}, type = #{type} WHERE id = #{id}")
    int update(@Param("id") Long id, @Param("roomId") Long roomId, @Param("type") String type);

    @Override
    @Update("UPDATE devices SET token_hash = #{tokenHash} WHERE id = #{id}")
    int updateToken(@Param("id") Long id, @Param("tokenHash") String tokenHash);

    @Override
    @Delete("DELETE FROM devices WHERE id = #{id}")
    int delete(Long id);
}
