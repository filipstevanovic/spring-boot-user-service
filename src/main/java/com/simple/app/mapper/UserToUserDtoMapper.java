package com.simple.app.mapper;

import com.simple.app.dto.UserDto;
import com.simple.app.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UserToUserDtoMapper {

    UserToUserDtoMapper MAPPER = Mappers.getMapper(UserToUserDtoMapper.class);

    User toUser(UserDto userDto);

    @Mapping(target = "password", ignore = true)
    UserDto toUserDto(User user);

    List<UserDto> usersToUserDtoList(List<User> users);
}
