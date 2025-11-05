package com.fasttrack.socialmedia.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasttrack.socialmedia.services.ValidateService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/validate")
public class ValidateController {

  private final ValidateService validateService;

  // GET validate/tag/exists/{label} --> boolean
  @GetMapping("tag/exists/{label}")
  public boolean validateLabelExists(@PathVariable String label) {
    return validateService.validateLabelExists(label);
  }

  // GET validate/username/exists/@{username} --> boolean
  @GetMapping("username/exists/@{username}")
  public boolean validateUsernameExists(@PathVariable String username) {
    return validateService.validateUserNameExists(username);
  }

  // GET validate/username/available/@{username} --> boolean
  @GetMapping("username/available/@{username}")
  public boolean validateUsernameAvailable(@PathVariable String username) {
    return validateService.validateUserNameAvailable(username);
  }
}
