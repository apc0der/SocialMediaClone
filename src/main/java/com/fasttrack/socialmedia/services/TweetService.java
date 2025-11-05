package com.fasttrack.socialmedia.services;

import java.util.List;

import com.fasttrack.socialmedia.dtos.ContextDTO;
import com.fasttrack.socialmedia.dtos.CredentialsDTO;
import com.fasttrack.socialmedia.dtos.HashTagDTO;
// import com.fasttrack.socialmedia.controllers.ContextDTO;
// import com.fasttrack.socialmedia.controllers.UserResponseDTO;
import com.fasttrack.socialmedia.dtos.TweetRequestDTO;
import com.fasttrack.socialmedia.dtos.TweetResponseDTO;
import com.fasttrack.socialmedia.dtos.UserResponseDTO;

public interface TweetService {
  public List<TweetResponseDTO> getAllTweets();

  public TweetResponseDTO newTweet(TweetRequestDTO requestBody);

  public TweetResponseDTO getTweetById(Long id);

  public TweetResponseDTO deleteTweet(Long id, CredentialsDTO user);

  public void likeTweet(Long id, CredentialsDTO user);

  public TweetResponseDTO reply(Long id, TweetRequestDTO request);

  public TweetResponseDTO repost(Long id, CredentialsDTO creds);

  public ContextDTO getTweetContext(Long id);

  public List<TweetResponseDTO> getTweetReplies(Long id);

  public List<TweetResponseDTO> getTweetReposts(Long id);

  public List<UserResponseDTO> getTweetMentions(Long id);

  public List<HashTagDTO> getTags(Long id);

  public List<UserResponseDTO> getLikes(Long id);

}
