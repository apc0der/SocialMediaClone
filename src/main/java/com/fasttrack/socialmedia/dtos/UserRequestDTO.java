package com.fasttrack.socialmedia.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserRequestDTO {
  private CredentialsDTO credentials;
  private ProfileDTO profile;
}
