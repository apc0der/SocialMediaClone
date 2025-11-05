package com.fasttrack.socialmedia.dtos;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class TweetResponseDTO {
  private Long id;
  private UserResponseDTO author;
  private Timestamp posted;
  private String content;
  private TweetResponseDTO inReplyTo;
  private TweetResponseDTO repostOf;
}
