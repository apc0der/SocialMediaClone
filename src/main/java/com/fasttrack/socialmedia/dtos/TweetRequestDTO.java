package com.fasttrack.socialmedia.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TweetRequestDTO {

  private String content;
  private CredentialsDTO credentials;
}
