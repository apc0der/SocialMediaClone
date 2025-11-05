package com.fasttrack.socialmedia.mappers;

import java.util.List;
import org.mapstruct.Mapper;

import com.fasttrack.socialmedia.dtos.HashTagDTO;
import com.fasttrack.socialmedia.entities.Hashtag;

@Mapper(componentModel = "spring")
public interface HashTagMapper {

  HashTagDTO entityToDto(Hashtag entity);

  List<HashTagDTO> entitiesToDtos(List<Hashtag> entities);

  Hashtag dtoToEntity(HashTagDTO hashTagDto);

  List<Hashtag> dtosToEntities(List<HashTagDTO> hashTagDtos);
}
