package com.fasttrack.socialmedia.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasttrack.socialmedia.dtos.HashTagDTO;
import com.fasttrack.socialmedia.dtos.TweetResponseDTO;
import com.fasttrack.socialmedia.services.HashTagService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tags")
public class TagController {

  private final HashTagService hashTagService;

  @GetMapping
  public List<HashTagDTO> getTags() {
    return hashTagService.getTags();
  }

  @GetMapping("/{label}")
  public List<TweetResponseDTO> getByLabel(@PathVariable String label) {
    return hashTagService.getByLabel(label);
  }
}
