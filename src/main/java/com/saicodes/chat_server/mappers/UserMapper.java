package com.saicodes.chat_server.mappers;

import com.saicodes.chat_server.dto.UserDto;
import com.saicodes.chat_server.entities.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toUserDto(User user);
    List<UserDto> toUserDtos(List<User> users);
}
