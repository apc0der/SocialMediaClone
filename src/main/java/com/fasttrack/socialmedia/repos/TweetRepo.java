package com.fasttrack.socialmedia.repos;

import com.fasttrack.socialmedia.entities.Tweet;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TweetRepo extends JpaRepository<Tweet, Long> {

  List<Tweet> findAllByDeletedFalse();

  @Query("SELECT t FROM Tweet t WHERE t.id = :id AND t.deleted = false")
  Optional<Tweet> findByIdAndDeletedFalse(@Param("id") Long id);
}
