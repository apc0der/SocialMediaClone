package com.fasttrack.socialmedia.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.fasttrack.socialmedia.dtos.TweetRequestDTO;
import com.fasttrack.socialmedia.dtos.TweetResponseDTO;
import com.fasttrack.socialmedia.entities.Tweet;

@Mapper(componentModel = "spring", uses = { UserMapper.class })
public interface TweetMapper {

  @Mapping(target = "content", source = "content")
  @Mapping(target = "author", source = "author")
  @Mapping(target = "posted", source = "posted")
  TweetResponseDTO entityToDto(Tweet entity);

  List<TweetResponseDTO> entitiesToDtos(List<Tweet> entities);

  @Mapping(target = "content", source = "content")
  Tweet dtoToEntity(TweetRequestDTO tweetRequestDto);

  List<Tweet> dtosToEntities(List<TweetRequestDTO> tweetRequestDtos);

}
