package com.fasttrack.socialmedia.services;

import java.util.List;

import com.fasttrack.socialmedia.dtos.HashTagDTO;
import com.fasttrack.socialmedia.dtos.TweetResponseDTO;

public interface HashTagService {

  public List<HashTagDTO> getTags();

  public List<TweetResponseDTO> getByLabel(String label);
}
