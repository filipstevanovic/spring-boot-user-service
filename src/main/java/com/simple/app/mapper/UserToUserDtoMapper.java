package com.simple.app.mapper;

import com.simple.app.dto.UserDto;
import com.simple.app.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserToUserDtoMapper {

    UserToUserDtoMapper MAPPER = Mappers.getMapper(UserToUserDtoMapper.class);

    User toUser(UserDto userDto);

    UserDto toUserDto(User user);
}
