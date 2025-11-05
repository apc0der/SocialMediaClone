package com.fasttrack.socialmedia.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.fasttrack.socialmedia.dtos.UserRequestDTO;
import com.fasttrack.socialmedia.dtos.UserResponseDTO;
import com.fasttrack.socialmedia.entities.User;

@Mapper(componentModel = "spring", uses = { CredentialsMapper.class, ProfileMapper.class })
public interface UserMapper {

  @Mapping(target = "username", source = "credentials.username")
  @Mapping(target = "joined", source = "joined", dateFormat = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
  @Mapping(target = "profile", source = "profile")
  UserResponseDTO entityToDto(User entity);

  List<UserResponseDTO> entitiesToDtos(List<User> entities);

  User dtoToEntity(UserRequestDTO userRequestDto);

  List<User> dtosToEntities(List<UserRequestDTO> userRequestDtos);

}
