package com.fasttrack.socialmedia.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasttrack.socialmedia.dtos.CredentialsDTO;
import com.fasttrack.socialmedia.dtos.TweetResponseDTO;
import com.fasttrack.socialmedia.dtos.UserRequestDTO;
import com.fasttrack.socialmedia.dtos.UserResponseDTO;
import com.fasttrack.socialmedia.services.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

  private final UserService userService;

  @GetMapping
  public List<UserResponseDTO> getUsers() {
    return userService.getUsers();
  }

  @PostMapping
  public UserResponseDTO newUser(@RequestBody UserRequestDTO user) {
    return userService.newUser(user);
  }

  @GetMapping("/@{username}")
  public UserResponseDTO getUserByUsername(@PathVariable String username) {
    return userService.getByUsername(username);
  }

  @PatchMapping("/@{username}")
  public UserResponseDTO updateUserProfile(@PathVariable String username, @RequestBody UserRequestDTO user) {
    return userService.updateUser(username, user);
  }

  @DeleteMapping("/@{username}")
  public UserResponseDTO deleteUser(@PathVariable String username, @RequestBody CredentialsDTO creds) {
    return userService.deleteUser(username, creds);
  }

  @PostMapping("/@{username}/follow")
  public void followUser(@PathVariable String username, @RequestBody CredentialsDTO creds){
    userService.followUser(username, creds);
  }
  // --> Double check return type
  @PostMapping("/@{username}/unfollow")
  public void unfollowUser(@PathVariable String username, @RequestBody CredentialsDTO creds){
    userService.unfollowUser(username, creds);
  }

  // GET users/@{username}/feed
  @GetMapping("/@{username}/feed")
  public List<TweetResponseDTO> getUserFeed(@PathVariable String username) {
    return userService.getUserFeed(username);
  }

  @GetMapping("/@{username}/tweets")
  public List<TweetResponseDTO> getUserTweets(@PathVariable String username) {
    return userService.getUserTweets(username);
  }

  @GetMapping("/@{username}/mentions")
  public List<TweetResponseDTO> getUserMentions(@PathVariable String username) {
    return userService.getUserMentions(username);
  }

  @GetMapping("/@{username}/followers")
  public List<UserResponseDTO> getUserFollowers(@PathVariable String username) {
    return userService.getUserFollowers(username);
  }

  @GetMapping("/@{username}/following")
  public List<UserResponseDTO> getUserFollowing(@PathVariable String username) {
    return userService.getUserFollowing(username);
  }
}
