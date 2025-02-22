package com.simple.app.mapper;

import com.simple.app.dto.UserRequest;
import com.simple.app.dto.UserResponse;
import com.simple.app.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UserToUserDtoMapper {

    UserToUserDtoMapper MAPPER = Mappers.getMapper(UserToUserDtoMapper.class);

    User toUser(UserRequest userRequest);

    UserResponse toUserResponse(User user);

    List<UserResponse> toUserRepsonseList(List<User> users);
}
