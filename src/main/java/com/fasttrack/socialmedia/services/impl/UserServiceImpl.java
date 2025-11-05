package com.fasttrack.socialmedia.services.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.fasttrack.socialmedia.entities.Tweet;
import com.fasttrack.socialmedia.entities.User;
import com.fasttrack.socialmedia.exceptions.BadRequestException;
import com.fasttrack.socialmedia.exceptions.NotAuthorizedException;
import com.fasttrack.socialmedia.exceptions.NotFoundException;
import com.fasttrack.socialmedia.mappers.CredentialsMapper;
import com.fasttrack.socialmedia.mappers.ProfileMapper;
import com.fasttrack.socialmedia.mappers.TweetMapper;
import org.springframework.stereotype.Service;

import com.fasttrack.socialmedia.dtos.CredentialsDTO;
import com.fasttrack.socialmedia.dtos.TweetResponseDTO;
import com.fasttrack.socialmedia.dtos.UserRequestDTO;
import com.fasttrack.socialmedia.dtos.UserResponseDTO;
import com.fasttrack.socialmedia.mappers.UserMapper;
import com.fasttrack.socialmedia.repos.UserRepo;
import com.fasttrack.socialmedia.services.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

  private final UserRepo userRepo;
  private final UserMapper userMapper;
  private final ProfileMapper profileMapper;
  private final CredentialsMapper credentialsMapper;
  private final TweetMapper tweetMapper;

  @Override
  public List<UserResponseDTO> getUsers() {
    return userMapper.entitiesToDtos(userRepo.findAllByDeletedFalse());
  }

  @Override
  public UserResponseDTO newUser(UserRequestDTO userRequestDTO) {
    if (userRequestDTO.getCredentials() == null || userRequestDTO.getCredentials().getUsername() == null
        || userRequestDTO.getCredentials().getPassword() == null) {
      throw new BadRequestException("Missing required fields.");
    }
    Optional<User> existingUser = userRepo.findByCredentialsUsername(userRequestDTO.getCredentials().getUsername());
    if (existingUser.isPresent()) {
      User u = existingUser.get();
      if (!u.isDeleted()) {
        throw new BadRequestException("User exists.");
      }

      u.setDeleted(false);
      u.setCredentials(credentialsMapper.dtoToEntity(userRequestDTO.getCredentials()));
      if (userRequestDTO.getProfile() != null && userRequestDTO.getProfile().getEmail() != null) {
        u.setProfile(profileMapper.dtoToEntity(userRequestDTO.getProfile()));
      }

      return userMapper.entityToDto(userRepo.saveAndFlush(u));
    }

    if (userRequestDTO.getProfile() == null || userRequestDTO.getProfile().getEmail() == null) {
      throw new BadRequestException("Missing required fields.");
    }

    User newUser = userMapper.dtoToEntity(userRequestDTO);
    newUser.setDeleted(false);

    return userMapper.entityToDto(userRepo.saveAndFlush(newUser));
  }

  @Override
  public UserResponseDTO getByUsername(String username) {
    Optional<User> existsUser = userRepo.findByCredentialsUsername(username);
    if (existsUser.isPresent()) {
      if (existsUser.get().isDeleted()) {
        throw new NotFoundException("User is deleted.");
      }
      return userMapper.entityToDto(existsUser.get());
    }
    throw new NotFoundException("User doesn't exist.");
  }

  @Override
  public UserResponseDTO updateUser(String username, UserRequestDTO user) {
    if (user.getCredentials() == null || user.getCredentials().getUsername() == null
        || user.getCredentials().getPassword() == null || user.getProfile() == null) {
      throw new BadRequestException("Missing required fields.");
    }
    Optional<User> existsUser = userRepo.findByCredentialsUsername(username);
    if (existsUser.isEmpty()) {
      throw new NotFoundException("User doesn't exist.");
    }
    User u = existsUser.get();
    if (u.isDeleted()) {
      throw new NotFoundException("User is deleted.");
    }
    String loginUser = user.getCredentials().getUsername();
    String loginPass = user.getCredentials().getPassword();
    if (!loginUser.equals(u.getCredentials().getUsername()) || !loginPass.equals(u.getCredentials().getPassword())) {
      throw new NotAuthorizedException("Incorrect login.");
    }

    if (user.getProfile().getEmail() != null) {
      u.setProfile(profileMapper.dtoToEntity(user.getProfile()));
    }

    return userMapper.entityToDto(userRepo.saveAndFlush(u));
  }

  @Override
  public UserResponseDTO deleteUser(String username, CredentialsDTO credentialsDTO) {
    if (credentialsDTO.getUsername() == null || credentialsDTO.getPassword() == null) {
      throw new BadRequestException("Missing required fields.");
    }
    Optional<User> existsUser = userRepo.findByCredentialsUsername(username);
    if (existsUser.isPresent()) {
      User u = existsUser.get();
      if (u.isDeleted()) {
        throw new NotFoundException("User is already deleted.");
      }
      String loginUser = credentialsDTO.getUsername();
      String loginPass = credentialsDTO.getPassword();
      if (!loginUser.equals(u.getCredentials().getUsername()) || !loginPass.equals(u.getCredentials().getPassword())) {
        throw new NotAuthorizedException("Incorrect login.");
      }

      u.setDeleted(true);
      return userMapper.entityToDto(userRepo.saveAndFlush(u));
    }
    throw new NotFoundException("User doesn't exist.");
  }

  @Override
  public void followUser(String username, CredentialsDTO credentialsDTO) {
    if (credentialsDTO.getUsername() == null || credentialsDTO.getPassword() == null) {
      throw new BadRequestException("Missing required fields.");
    }
    Optional<User> existsUser = userRepo.findByCredentialsUsername(username);
    if (existsUser.isPresent()) {
      User toFollow = existsUser.get();
      if (toFollow.isDeleted()) {
        throw new NotFoundException("User is already deleted.");
      }

      String loginUser = credentialsDTO.getUsername();
      String loginPass = credentialsDTO.getPassword();
      Optional<User> existsFollower = userRepo.findByCredentialsUsername(loginUser);
      if (existsFollower.isEmpty() || existsFollower.get().isDeleted()) {
        throw new NotFoundException("Following user doesn't exist.");
      }

      User follower = existsFollower.get();
      if (!loginPass.equals(follower.getCredentials().getPassword())) {
        throw new NotAuthorizedException("Incorrect login.");
      }

      if (follower.getFollowing().contains(toFollow) || toFollow.getFollowers().contains(follower)) {
        throw new BadRequestException("@" + loginUser + " already follows @" + username + ".");
      }
      follower.getFollowing().add(toFollow);
      toFollow.getFollowers().add(follower);
      userRepo.saveAndFlush(follower);
      userRepo.saveAndFlush(toFollow);
      return;
    }
    throw new NotFoundException("User to follow doesn't exist.");
  }

  @Override
  public void unfollowUser(String username, CredentialsDTO credentialsDTO) {
    if (credentialsDTO.getUsername() == null || credentialsDTO.getPassword() == null) {
      throw new BadRequestException("Missing required fields.");
    }
    Optional<User> existsUser = userRepo.findByCredentialsUsername(username);
    if (existsUser.isPresent()) {
      User toFollow = existsUser.get();
      if (toFollow.isDeleted()) {
        throw new NotFoundException("User is already deleted.");
      }

      String loginUser = credentialsDTO.getUsername();
      String loginPass = credentialsDTO.getPassword();
      Optional<User> existsFollower = userRepo.findByCredentialsUsername(loginUser);
      if (existsFollower.isEmpty() || existsFollower.get().isDeleted()) {
        throw new NotFoundException("Following user doesn't exist.");
      }

      User follower = existsFollower.get();
      if (!loginPass.equals(follower.getCredentials().getPassword())) {
        throw new NotAuthorizedException("Incorrect login.");
      }

      if (!follower.getFollowing().contains(toFollow) && !toFollow.getFollowers().contains(follower)) {
        throw new BadRequestException("@" + loginUser + " doesn't follow @" + username + ".");
      }
      follower.getFollowing().remove(toFollow);
      toFollow.getFollowers().remove(follower);
      userRepo.saveAndFlush(follower);
      userRepo.saveAndFlush(toFollow);
      return;
    }
    throw new NotFoundException("User to unfollow doesn't exist.");
  }

  @Override
  public List<TweetResponseDTO> getUserFeed(String username) {
    Optional<User> existsUser = userRepo.findByCredentialsUsername(username);
    if (existsUser.isEmpty() || existsUser.get().isDeleted()) {
      throw new NotFoundException("User doesn't exist.");
    }

    User targetUser = existsUser.get();
    List<Tweet> targetFeed = new ArrayList<>();
    if (targetUser.getTweets() != null) {
      for (Tweet t : targetUser.getTweets()) {
        if (!t.isDeleted()) {
          targetFeed.add(t);
        }
      }
    }

    if (targetUser.getFollowing() != null) {
      for (User f : targetUser.getFollowing()) {
        if (f.getTweets() != null) {
          for (Tweet t : f.getTweets()) {
            if (!t.isDeleted()) {
              targetFeed.add(t);
            }
          }
        }
      }
    }

    targetFeed.sort(Comparator.comparing(Tweet::getPosted).reversed());
    return tweetMapper.entitiesToDtos(targetFeed);
  }

  @Override
  public List<TweetResponseDTO> getUserTweets(String username) {
    Optional<User> existsUser = userRepo.findByCredentialsUsername(username);
    if (existsUser.isEmpty() || existsUser.get().isDeleted()) {
      throw new NotFoundException("User doesn't exist.");
    }

    User targetUser = existsUser.get();
    if (targetUser.getTweets() == null) {
      throw new NotFoundException("No tweets authored by @" + username + ".");
    }
    List<Tweet> authoredTweets = new ArrayList<>();
    for (Tweet t : targetUser.getTweets()) {
      if (!t.isDeleted()) {
        authoredTweets.add(t);
      }
    }
    authoredTweets.sort(Comparator.comparing(Tweet::getPosted).reversed());
    return tweetMapper.entitiesToDtos(authoredTweets);
  }

  @Override
  public List<TweetResponseDTO> getUserMentions(String username) {
    Optional<User> existsUser = userRepo.findByCredentialsUsername(username);
    if (existsUser.isEmpty() || existsUser.get().isDeleted()) {
      throw new NotFoundException("User doesn't exist.");
    }

    User targetUser = existsUser.get();
    if (targetUser.getMentions() == null) {
      throw new NotFoundException("No tweets mentioning @" + username + ".");
    }
    List<Tweet> mentionTweets = new ArrayList<>();
    for (Tweet t : targetUser.getMentions()) {
      if (!t.isDeleted()) {
        mentionTweets.add(t);
      }
    }
    mentionTweets.sort(Comparator.comparing(Tweet::getPosted).reversed());
    return tweetMapper.entitiesToDtos(mentionTweets);
  }

  @Override
  public List<UserResponseDTO> getUserFollowers(String username) {
    Optional<User> existsUser = userRepo.findByCredentialsUsername(username);
    if (existsUser.isEmpty() || existsUser.get().isDeleted()) {
      throw new NotFoundException("User doesn't exist.");
    }

    User targetUser = existsUser.get();
    if (targetUser.getFollowers() == null) {
      throw new NotFoundException("No followers of @" + username + ".");
    }
    List<User> followers = new ArrayList<>();
    for (User u : targetUser.getFollowers()) {
      if (!u.isDeleted()) {
        followers.add(u);
      }
    }
    return userMapper.entitiesToDtos(followers);
  }

  @Override
  public List<UserResponseDTO> getUserFollowing(String username) {
    Optional<User> existsUser = userRepo.findByCredentialsUsername(username);
    if (existsUser.isEmpty() || existsUser.get().isDeleted()) {
      throw new NotFoundException("User doesn't exist.");
    }

    User targetUser = existsUser.get();
    if (targetUser.getFollowing() == null) {
      throw new NotFoundException("@" + username + " follows no one.");
    }
    List<User> following = new ArrayList<>();
    for (User u : targetUser.getFollowing()) {
      if (!u.isDeleted()) {
        following.add(u);
      }
    }
    return userMapper.entitiesToDtos(following);
  }
}
