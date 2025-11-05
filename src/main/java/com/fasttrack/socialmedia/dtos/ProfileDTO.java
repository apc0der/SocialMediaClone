package com.fasttrack.socialmedia.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProfileDTO {
  private String firstName;
  private String lastName;
  private String email;
  private String phone;
}
