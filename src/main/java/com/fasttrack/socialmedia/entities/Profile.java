package com.fasttrack.socialmedia.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
@Embeddable
public class Profile {

  private String firstName;

  private String lastName;

  @Column(nullable = false)
  private String email;

  private String phone;
}
