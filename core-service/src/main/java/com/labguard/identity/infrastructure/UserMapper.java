package com.labguard.identity.infrastructure;

import com.labguard.identity.domain.User;
import com.labguard.identity.domain.UserRepository;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper extends UserRepository {
    @Override
    @Select("SELECT id, username, password_hash, role FROM users WHERE username = #{username}")
    User findByUsername(String username);

    @Override
    @Insert("INSERT INTO users(username, password_hash, role) VALUES(#{username}, #{passwordHash}, #{role})")
    void save(@Param("username") String username,
              @Param("passwordHash") String passwordHash,
              @Param("role") String role);
}
