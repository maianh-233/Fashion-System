package com.fashionsystem.fashion_system.identity;

import com.fashionsystem.fashion_system.identity.UserDto;
import com.fashionsystem.fashion_system.identity.User;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * Mapper chuyển đổi hai chiều giữa {@link User} và {@link UserDto}.
 */
@Component
public class UserMapper {
    public UserDto toDto(User entity) {
        if (entity == null) {
            return null;
        }
        UserDto dto = new UserDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    public User toEntity(UserDto dto) {
        if (dto == null) {
            return null;
        }
        User entity = new User();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }
}

