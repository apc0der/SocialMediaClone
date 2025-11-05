package com.fasttrack.socialmedia.services.impl;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.fasttrack.socialmedia.dtos.ContextDTO;
import com.fasttrack.socialmedia.dtos.CredentialsDTO;
import com.fasttrack.socialmedia.dtos.HashTagDTO;
import com.fasttrack.socialmedia.dtos.TweetRequestDTO;
import com.fasttrack.socialmedia.dtos.TweetResponseDTO;
import com.fasttrack.socialmedia.dtos.UserResponseDTO;
import com.fasttrack.socialmedia.entities.Hashtag;
import com.fasttrack.socialmedia.entities.Tweet;
import com.fasttrack.socialmedia.entities.User;
import com.fasttrack.socialmedia.exceptions.BadRequestException;
import com.fasttrack.socialmedia.exceptions.NotAuthorizedException;
import com.fasttrack.socialmedia.exceptions.NotFoundException;
import com.fasttrack.socialmedia.mappers.HashTagMapper;
import com.fasttrack.socialmedia.mappers.TweetMapper;
import com.fasttrack.socialmedia.mappers.UserMapper;
import com.fasttrack.socialmedia.repos.HashtagRepo;
import com.fasttrack.socialmedia.repos.TweetRepo;
import com.fasttrack.socialmedia.repos.UserRepo;
import com.fasttrack.socialmedia.services.TweetService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TweetServicesImpl implements TweetService {

  private final TweetMapper tweetMapper;
  private final HashTagMapper hashTagMapper;
  private final TweetRepo tweetRepo;
  private final UserRepo userRepo;
  private final HashtagRepo hashtagRepo;
  private final UserMapper userMapper;

  private User verifyUser(CredentialsDTO creds) {
    if (creds == null || creds.getUsername() == null || creds.getPassword() == null) {
      throw new NotAuthorizedException("Invalid credentials provided.");
    }
    Optional<User> optUser = userRepo.findByCredentialsUsername(creds.getUsername());
    if (!optUser.isPresent()) {
      throw new NotFoundException("User doesn't exist.");
    }
    User user = optUser.get();
    if (user.isDeleted()) {
      throw new NotFoundException("User is deleted.");
    }
    if (!user.getCredentials().getPassword().equals(creds.getPassword())) {
      throw new NotAuthorizedException("Incorrect login.");
    }

    return user;
  }

  private void handleMentionsAndTags(Tweet tweet, String content) {
    String[] words = content.split("\\s+");
    Set<String> mentionedUsernames = new HashSet<>();
    Set<String> hashtags = new HashSet<>();

    for (String word : words) {
      if (word.startsWith("@")) {
        String uname = word.substring(1).replaceAll("[^a-zA-Z0-9]", "");
        if (!uname.isEmpty()) {
          mentionedUsernames.add(uname);
        }
      } else if (word.startsWith("#")) {
        String tag = word.substring(1).replaceAll("[^a-zA-Z0-9]", "");
        if (!tag.isEmpty()) {
          hashtags.add(tag);
        }
      }
    }

    for (String uname : mentionedUsernames) {
      Optional<User> optMentioned = userRepo.findByCredentialsUsername(uname);
      if (optMentioned.isPresent()) {
        User mentioned = optMentioned.get();
        if (!mentioned.isDeleted()) {
          mentioned.getMentions().add(tweet);
          tweet.getMentionUsers().add(mentioned);
          userRepo.save(mentioned);
        }
      }
    }

    Timestamp now = Timestamp.from(Instant.now());
    for (String tag : hashtags) {
      Optional<Hashtag> optTag = hashtagRepo.findByLabelIgnoreCase(tag);
      Hashtag hashtag;
      if (optTag.isPresent()) {
        hashtag = optTag.get();
        hashtag.setLastUsed(now);
        hashtagRepo.save(hashtag);
      } else {
        hashtag = new Hashtag();
        hashtag.setLabel(tag);
        hashtag.setLastUsed(now);
        hashtag = hashtagRepo.save(hashtag);
      }
      tweet.getHashtags().add(hashtag);
    }
  }

  @Override
  public List<TweetResponseDTO> getAllTweets() {
    return tweetMapper.entitiesToDtos(tweetRepo.findAllByDeletedFalse());
  }

  @Override
  public TweetResponseDTO newTweet(TweetRequestDTO requestBody) {
    if (requestBody == null || requestBody.getContent() == null || requestBody.getContent().trim().isEmpty()) {
      throw new BadRequestException("Invalid content");
    }
    User tweeter = verifyUser(requestBody.getCredentials());
    Tweet tweet = tweetMapper.dtoToEntity(requestBody);

    tweet.setContent(requestBody.getContent());
    tweet.setAuthor(tweeter);
    tweet.setDeleted(false);
    tweet.setInReplyTo(null);
    tweet.setRepostOf(null);
    Tweet savedTweet = tweetRepo.saveAndFlush(tweet);
    handleMentionsAndTags(savedTweet, requestBody.getContent());
    savedTweet = tweetRepo.saveAndFlush(savedTweet);

    return tweetMapper.entityToDto(savedTweet);
  }

  @Override
  public TweetResponseDTO getTweetById(Long id) {
    if (id == null) {
      throw new BadRequestException("Invalid id");
    }
    return tweetMapper.entityToDto(tweetRepo.getReferenceById(id));
  }

  @Override
  public TweetResponseDTO deleteTweet(Long id, CredentialsDTO user) {
    User author = verifyUser(user);
    Optional<Tweet> optionalTweet = tweetRepo.findByIdAndDeletedFalse(id);
    if (optionalTweet.isEmpty()) {
      throw new NotFoundException("Tweet not found");
    }
    Tweet tweet = optionalTweet.get();
    if (!tweet.getAuthor().getId().equals(author.getId())) {
      throw new NotAuthorizedException("Unauthorized attempt to delete tweet");
    }
    tweet.setDeleted(true);
    return tweetMapper.entityToDto(tweetRepo.saveAndFlush(tweet));
  }

  @Override
  public void likeTweet(Long id, CredentialsDTO user) {
    if (id == null) {
      throw new BadRequestException("Invalid Id");
    }
    Optional<Tweet> optionalTweet = tweetRepo.findByIdAndDeletedFalse(id);
    if (optionalTweet.isEmpty()) {
      throw new NotFoundException("Tweet not found");
    }
    User author = verifyUser(user);

    Tweet tweet = optionalTweet.get();
    if (author.getLikes().contains(tweet)) {
      return;
    }
    author.getLikes().add(tweet);
    tweet.getLikeUsers().add(author);
    userRepo.save(author);
  }

  @Override
  public TweetResponseDTO reply(Long id, TweetRequestDTO request) {
    if (request == null || request.getContent() == null || request.getContent().trim().isEmpty()) {
      throw new BadRequestException("Content is required and cannot be empty.");
    }

    User author = verifyUser(request.getCredentials());

    Optional<Tweet> optionalParent = tweetRepo.findByIdAndDeletedFalse(id);
    if (optionalParent.isEmpty()) {
      throw new NotFoundException("Parent tweet not found or deleted.");
    }
    Tweet parentTweet = optionalParent.get();

    Tweet tweet = tweetMapper.dtoToEntity(request);
    tweet.setContent(request.getContent());
    tweet.setAuthor(author);
    tweet.setDeleted(false);
    tweet.setInReplyTo(parentTweet);
    tweet.setRepostOf(null);
    Tweet savedTweet = tweetRepo.saveAndFlush(tweet);

    parentTweet.getReplies().add(savedTweet);

    handleMentionsAndTags(savedTweet, request.getContent());
    tweetRepo.saveAndFlush(parentTweet);

    savedTweet = tweetRepo.saveAndFlush(savedTweet);

    return tweetMapper.entityToDto(savedTweet);
  }

  @Override
  public TweetResponseDTO repost(Long id, CredentialsDTO creds) {
    User author = verifyUser(creds);

    Optional<Tweet> optOriginal = tweetRepo.findByIdAndDeletedFalse(id);
    if (optOriginal.isEmpty()) {
      throw new NotFoundException("Original tweet not found or deleted.");
    }
    Tweet originalTweet = optOriginal.get();

    if (originalTweet.getReposts().stream().anyMatch(r -> r.getAuthor().getId().equals(author.getId()))) {
      throw new IllegalArgumentException("You have already reposted this tweet.");
    }
    Tweet repost = new Tweet();
    repost.setAuthor(author);
    repost.setContent("");
    repost.setDeleted(false);
    repost.setInReplyTo(null);
    repost.setRepostOf(originalTweet);

    originalTweet.getReposts().add(repost);
    tweetRepo.save(originalTweet);
    Tweet savedRepost = tweetRepo.save(repost);
    return tweetMapper.entityToDto(savedRepost);
  }

  @Override
  public List<HashTagDTO> getTags(Long id) {
    Optional<Tweet> optionalTweet = tweetRepo.findByIdAndDeletedFalse(id);
    if (optionalTweet.isEmpty()) {
      throw new NotFoundException("Tweet not found");
    }

    Tweet tweet = optionalTweet.get();
    List<Hashtag> hashtagList = new ArrayList<>();
    for (Hashtag hashtag : tweet.getHashtags()) {
      hashtagList.add(hashtag);
    }
    return hashTagMapper.entitiesToDtos(hashtagList);
  }

  @Override
  public List<UserResponseDTO> getLikes(Long id) {
    Optional<Tweet> optionalTweet = tweetRepo.findByIdAndDeletedFalse(id);
    if (optionalTweet.isEmpty()) {
      throw new NotFoundException("Tweet not found or deleted.");
    }

    Tweet tweet = optionalTweet.get();
    List<User> activeUsers = new ArrayList<>();
    for (User user : tweet.getLikeUsers()) {
      if (!user.isDeleted()) {
        activeUsers.add(user);
      }
    }
    return userMapper.entitiesToDtos(activeUsers);
  }

  @Override
  public ContextDTO getTweetContext(Long id) {
    if (id == null) {
      throw new BadRequestException("Invalid id");
    }

    Optional<Tweet> optionalTweet = tweetRepo.findByIdAndDeletedFalse(id);
    if (optionalTweet.isEmpty()) {
      throw new NotFoundException("Tweet not found");
    }
    Tweet tweet = optionalTweet.get();
    List<Tweet> beforeTweets = new ArrayList<>();
    Tweet current = tweet.getInReplyTo();
    while (current != null && !current.isDeleted()) {
      beforeTweets.add(current);
      current = current.getInReplyTo();
    }
    List<TweetResponseDTO> beforeDtos = tweetMapper.entitiesToDtos(beforeTweets);
    Collections.reverse(beforeDtos);
    List<Tweet> afterTweets = new ArrayList<>();
    List<Tweet> tweetsToProcess = new ArrayList<>();
    for (Tweet reply : tweet.getReplies()) {
      if (!reply.isDeleted()) {
        tweetsToProcess.add(reply);
      }
    }

    while (!tweetsToProcess.isEmpty()) {
      List<Tweet> nextTweetsToProcess = new ArrayList<>();
      for (Tweet currentTweet : tweetsToProcess) {
        afterTweets.add(currentTweet);
        for (Tweet reply : currentTweet.getReplies()) {
          if (!reply.isDeleted()) {
            nextTweetsToProcess.add(reply);
          }
        }
      }
      tweetsToProcess = nextTweetsToProcess;
    }
    List<TweetResponseDTO> afterDtos = tweetMapper.entitiesToDtos(afterTweets);
    return new ContextDTO(tweetMapper.entityToDto(tweet), beforeDtos, afterDtos);
  }

  @Override
  public List<TweetResponseDTO> getTweetReplies(Long id) {
    if (id == null) {
      throw new BadRequestException("Invalid id");
    }
    Optional<Tweet> optionalTweet = tweetRepo.findByIdAndDeletedFalse(id);
    if (optionalTweet.isEmpty()) {
      throw new NotFoundException("Tweet not found.");
    }

    Tweet tweet = optionalTweet.get();
    List<Tweet> nonDeletedReplies = new ArrayList<>();
    for (Tweet reply : tweet.getReplies()) {
      if (!reply.isDeleted()) {
        nonDeletedReplies.add(reply);
      }
    }
    return tweetMapper.entitiesToDtos(nonDeletedReplies);
  }

  @Override
  public List<TweetResponseDTO> getTweetReposts(Long id) {
    if (id == null) {
      throw new BadRequestException("Invalid id");
    }
    Optional<Tweet> optionalTweet = tweetRepo.findByIdAndDeletedFalse(id);

    if (optionalTweet.isEmpty()) {
      throw new NotFoundException("Tweet not found or deleted.");
    }

    Tweet tweet = optionalTweet.get();
    List<Tweet> nonDeletedReposts = new ArrayList<>();
    for (Tweet repost : tweet.getReposts()) {
      if (!repost.isDeleted()) {
        nonDeletedReposts.add(repost);
      }
    }
    return tweetMapper.entitiesToDtos(nonDeletedReposts);
  }

  @Override
  public List<UserResponseDTO> getTweetMentions(Long id) {
    if (id == null) {
      throw new BadRequestException("Invalid id");
    }
    Optional<Tweet> optionalTweet = tweetRepo.findByIdAndDeletedFalse(id);
    if (optionalTweet.isEmpty()) {
      throw new NotFoundException("Tweet not found or deleted.");
    }

    Tweet tweet = optionalTweet.get();
    List<User> mentions = new ArrayList<>();
    for (User user : tweet.getMentionUsers()) {
      if (!user.isDeleted()) {
        mentions.add(user);
      }
    }
    return userMapper.entitiesToDtos(mentions);
  }

}
