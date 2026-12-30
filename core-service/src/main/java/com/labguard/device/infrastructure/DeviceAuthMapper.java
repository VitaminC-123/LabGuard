package com.labguard.device.infrastructure;

import com.labguard.device.domain.DeviceAuthRepository;
import com.labguard.device.domain.DeviceCredential;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface DeviceAuthMapper extends DeviceAuthRepository {
    @Override
    @Select("SELECT id, type, token_hash FROM devices WHERE code = #{code}")
    DeviceCredential findCredential(String code);

    @Override
    @Update("UPDATE devices SET status = 'ONLINE', last_seen_at = #{seenAt} WHERE id = #{id}")
    void markOnline(@Param("id") Long id, @Param("seenAt") LocalDateTime seenAt);

    @Override
    @Select("SELECT id FROM devices WHERE status = 'ONLINE' AND last_seen_at < #{cutoff}")
    List<Long> findStale(LocalDateTime cutoff);

    @Override
    @Update("UPDATE devices SET status = 'OFFLINE' WHERE status = 'ONLINE' AND last_seen_at < #{cutoff}")
    int markOffline(LocalDateTime cutoff);
}
