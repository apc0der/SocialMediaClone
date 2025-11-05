package com.fasttrack.socialmedia.dtos;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class HashTagDTO {
  private String label;
  private Timestamp firstUsed;
  private Timestamp lastUsed;
}
