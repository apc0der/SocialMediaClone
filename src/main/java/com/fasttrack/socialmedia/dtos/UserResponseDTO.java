package com.fasttrack.socialmedia.dtos;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserResponseDTO {
  private String username;
  private ProfileDTO profile;
  private Timestamp joined;
}
