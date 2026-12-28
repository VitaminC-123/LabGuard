package com.labguard.device.infrastructure;

import com.labguard.device.domain.Room;
import com.labguard.device.domain.RoomRepository;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface RoomMapper extends RoomRepository {
    @Override
    @Select("SELECT id, name, location FROM rooms ORDER BY id")
    List<Room> findAll();

    @Override
    @Insert("INSERT INTO rooms(name, location) VALUES(#{name}, #{location})")
    void add(@Param("name") String name, @Param("location") String location);

    @Override
    @Update("UPDATE rooms SET name = #{name}, location = #{location} WHERE id = #{id}")
    int update(@Param("id") Long id, @Param("name") String name, @Param("location") String location);

    @Override
    @Delete("DELETE FROM rooms WHERE id = #{id}")
    int delete(Long id);
}
