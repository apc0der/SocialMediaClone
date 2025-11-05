package com.fasttrack.socialmedia.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasttrack.socialmedia.dtos.ContextDTO;
import com.fasttrack.socialmedia.dtos.CredentialsDTO;
import com.fasttrack.socialmedia.dtos.HashTagDTO;
import com.fasttrack.socialmedia.dtos.TweetRequestDTO;
import com.fasttrack.socialmedia.dtos.TweetResponseDTO;
import com.fasttrack.socialmedia.dtos.UserResponseDTO;
import com.fasttrack.socialmedia.services.TweetService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tweets")
public class TweetController {
  private final TweetService tweetService;

  @GetMapping
  public List<TweetResponseDTO> getAllTweets() {
    return tweetService.getAllTweets();
  }

  @PostMapping
  public TweetResponseDTO newTweet(@RequestBody TweetRequestDTO requestBody) {
    return tweetService.newTweet(requestBody);
  }

  @GetMapping("/{id}")
  public TweetResponseDTO getTweetById(@PathVariable Long id) {
    return tweetService.getTweetById(id);
  }

  @DeleteMapping("/{id}")
  public TweetResponseDTO deleteTweet(@PathVariable Long id, @RequestBody CredentialsDTO user) {
    return tweetService.deleteTweet(id, user);
  }

  @PostMapping("/{id}/like")
  public void likeTweet(@PathVariable Long id, @RequestBody CredentialsDTO user) {
    tweetService.likeTweet(id, user);
  }

  // POST tweets/{id}/reply
  @PostMapping("/{id}/repost")
  public TweetResponseDTO repost(@PathVariable Long id, @RequestBody CredentialsDTO creds) {
    return tweetService.repost(id, creds);
  }

  @PostMapping("/{id}/reply")
  public TweetResponseDTO reply(@PathVariable Long id, @RequestBody TweetRequestDTO request) {
    return tweetService.reply(id, request);
  }

  @GetMapping("/{id}/tags")
  public List<HashTagDTO> getTags(@PathVariable Long id) {
    return tweetService.getTags(id);
  }

  @GetMapping("/{id}/likes")
  public List<UserResponseDTO> getLikes(@PathVariable Long id) {
    return tweetService.getLikes(id);
  }

  @GetMapping("/{id}/context")
  public ContextDTO getTweetContext(@PathVariable Long id) {
    return tweetService.getTweetContext(id);
  }

  // GET tweets/{id}/replies retuns TweetResponseDTO List
  @GetMapping("/{id}/replies")
  public List<TweetResponseDTO> getTweetReplies(@PathVariable Long id) {
    return tweetService.getTweetReplies(id);
  }

  @GetMapping("/{id}/reposts")
  public List<TweetResponseDTO> getTweetReposts(@PathVariable Long id) {
    return tweetService.getTweetReposts(id);
  }

  @GetMapping("/{id}/mentions")
  public List<UserResponseDTO> getTweetMentions(@PathVariable Long id) {
    return tweetService.getTweetMentions(id);
  }

}
