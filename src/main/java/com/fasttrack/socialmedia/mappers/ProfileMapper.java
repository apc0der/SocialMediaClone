package com.fasttrack.socialmedia.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.fasttrack.socialmedia.dtos.ProfileDTO;
import com.fasttrack.socialmedia.entities.Profile;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

  ProfileDTO entityToDto(Profile entity);

  List<ProfileDTO> entitiesToDtos(List<Profile> entities);

  Profile dtoToEntity(ProfileDTO profileDto);

  List<Profile> dtosToEntities(List<ProfileDTO> profileDtos);
}
