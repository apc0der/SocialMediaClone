package com.fasttrack.socialmedia.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.fasttrack.socialmedia.dtos.CredentialsDTO;
import com.fasttrack.socialmedia.entities.Credentials;

@Mapper(componentModel = "spring")
public interface CredentialsMapper {

  CredentialsDTO entityToDto(Credentials entity);

  List<CredentialsDTO> entitiesToDtos(List<Credentials> entities);

  Credentials dtoToEntity(CredentialsDTO credentialsDto);

  List<Credentials> dtosToEntities(List<CredentialsDTO> credentialsDtos);
}
