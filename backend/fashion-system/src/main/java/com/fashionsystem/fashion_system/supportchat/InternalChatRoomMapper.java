package com.fashionsystem.fashion_system.supportchat;

import com.fashionsystem.fashion_system.supportchat.InternalChatRoomDto;
import com.fashionsystem.fashion_system.supportchat.InternalChatRoom;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * Mapper chuyển đổi hai chiều giữa {@link InternalChatRoom} và {@link InternalChatRoomDto}.
 */
@Component
public class InternalChatRoomMapper {
    public InternalChatRoomDto toDto(InternalChatRoom entity) {
        if (entity == null) {
            return null;
        }
        InternalChatRoomDto dto = new InternalChatRoomDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    public InternalChatRoom toEntity(InternalChatRoomDto dto) {
        if (dto == null) {
            return null;
        }
        InternalChatRoom entity = new InternalChatRoom();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }
}

