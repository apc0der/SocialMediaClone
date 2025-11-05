package com.fasttrack.socialmedia.services.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.fasttrack.socialmedia.entities.Hashtag;
import com.fasttrack.socialmedia.entities.Tweet;
import com.fasttrack.socialmedia.exceptions.NotFoundException;
import com.fasttrack.socialmedia.mappers.TweetMapper;
import org.springframework.stereotype.Service;

import com.fasttrack.socialmedia.dtos.HashTagDTO;
import com.fasttrack.socialmedia.dtos.TweetResponseDTO;
import com.fasttrack.socialmedia.mappers.HashTagMapper;
import com.fasttrack.socialmedia.repos.HashtagRepo;
import com.fasttrack.socialmedia.services.HashTagService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HashTagServiceImpl implements HashTagService {

  private final HashtagRepo hashtagRepo;
  private final HashTagMapper hashTagMapper;
  private final TweetMapper tweetMapper;

  @Override
  public List<HashTagDTO> getTags() {
    return hashTagMapper.entitiesToDtos(hashtagRepo.findAll());
  }

  @Override
  public List<TweetResponseDTO> getByLabel(String label) {
    Optional<Hashtag> tag = hashtagRepo.findByLabelIgnoreCase(label);
    if (tag.isPresent()) {
      List<Tweet> hasThisTag = new ArrayList<>();
      for (Tweet x : tag.get().getTweets()) {
        if (!x.isDeleted()) {
          hasThisTag.add(x);
        }
      }

      hasThisTag.sort(Comparator.comparing(Tweet::getPosted).reversed());
      return tweetMapper.entitiesToDtos(hasThisTag);
    }
    throw new NotFoundException("No such hashtag.");
  }
}
