package com.fasttrack.socialmedia.services;

public interface ValidateService {
  public boolean validateLabelExists(String label);

  public boolean validateUserNameExists(String username);

  public boolean validateUserNameAvailable(String username);
}
