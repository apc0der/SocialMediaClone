package com.fasttrack.socialmedia.repos;

import com.fasttrack.socialmedia.entities.User;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {

  List<User> findAllByDeletedFalse();

  Optional<User> findByCredentialsUsername(String username);
}
