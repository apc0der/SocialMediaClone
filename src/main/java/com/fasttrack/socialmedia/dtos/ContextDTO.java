package com.fasttrack.socialmedia.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContextDTO {

  private TweetResponseDTO target;
  private List<TweetResponseDTO> before;
  private List<TweetResponseDTO> after;

}
