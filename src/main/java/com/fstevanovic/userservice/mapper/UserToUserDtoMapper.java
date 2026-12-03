package com.fstevanovic.userservice.mapper;

import com.fstevanovic.userservice.dto.UserRequest;
import com.fstevanovic.userservice.dto.UserResponse;
import com.fstevanovic.userservice.entity.User;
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
