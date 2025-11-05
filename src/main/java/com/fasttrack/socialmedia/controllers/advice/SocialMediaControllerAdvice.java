package com.fasttrack.socialmedia.controllers.advice;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.fasttrack.socialmedia.dtos.ErrorDTO;
import com.fasttrack.socialmedia.exceptions.BadRequestException;
import com.fasttrack.socialmedia.exceptions.NotAuthorizedException;
import com.fasttrack.socialmedia.exceptions.NotFoundException;

import jakarta.servlet.http.HttpServletRequest;

@ResponseBody
@ControllerAdvice(basePackages = { "com.fasttrack.socialmedia.controllers" })
public class SocialMediaControllerAdvice {

  @ResponseStatus(HttpStatus.BAD_REQUEST)
  @ExceptionHandler(BadRequestException.class)
  public ErrorDTO handleBadRequestException(BadRequestException badRequestException, HttpServletRequest request) {
    return new ErrorDTO(badRequestException.getMessage());
  }

  @ResponseStatus(HttpStatus.NOT_FOUND)
  @ExceptionHandler(NotFoundException.class)
  public ErrorDTO handleNotFoundException(NotFoundException notFoundException, HttpServletRequest request) {
    return new ErrorDTO(notFoundException.getMessage());
  }

  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  @ExceptionHandler(NotAuthorizedException.class)
  public ErrorDTO handleNotAuthorizedException(NotAuthorizedException unAuthorizedException,
      HttpServletRequest request) {
    return new ErrorDTO(unAuthorizedException.getMessage());
  }
}
