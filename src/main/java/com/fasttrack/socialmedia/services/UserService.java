package com.fasttrack.socialmedia.services;

import java.util.List;

import com.fasttrack.socialmedia.dtos.CredentialsDTO;
import com.fasttrack.socialmedia.dtos.TweetResponseDTO;
import com.fasttrack.socialmedia.dtos.UserRequestDTO;
import com.fasttrack.socialmedia.dtos.UserResponseDTO;

public interface UserService {
  public List<UserResponseDTO> getUsers();

  public UserResponseDTO newUser(UserRequestDTO user);

  public UserResponseDTO getByUsername(String username);

  public UserResponseDTO updateUser(String username, UserRequestDTO user);

  public UserResponseDTO deleteUser(String username, CredentialsDTO creds);

  public List<TweetResponseDTO> getUserFeed(String username);

  public List<TweetResponseDTO> getUserMentions(String username);

  public List<UserResponseDTO> getUserFollowers(String username);

  public List<UserResponseDTO> getUserFollowing(String username);

  void followUser(String username, CredentialsDTO creds);

  void unfollowUser(String username, CredentialsDTO creds);

  List<TweetResponseDTO> getUserTweets(String username);
}
