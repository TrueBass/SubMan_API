package com.yurtar.utils;

import com.yurtar.features.user.dto.UserAuthDto;
import com.yurtar.features.user.dto.UserDto;
import com.yurtar.features.user.entity.User;

import java.util.HashSet;

public final class Mapper {
  public static User MapToUser(UserDto userDto){
    return User.builder()
            .id(userDto.getId())
            .username(userDto.getUsername())
            .email(userDto.getEmail())
            .build();
  }

  public static User MapToUser(UserAuthDto userAuthDto){
    return User.builder()
            .username(userAuthDto.getUsername())
            .email(userAuthDto.getEmail())
            .password(userAuthDto.getPassword())
            .build();
  }
}
