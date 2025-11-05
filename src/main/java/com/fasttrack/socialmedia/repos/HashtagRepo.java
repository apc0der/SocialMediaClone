package com.fasttrack.socialmedia.repos;

import com.fasttrack.socialmedia.entities.Hashtag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HashtagRepo extends JpaRepository<Hashtag, Long> {
    Optional<Hashtag> findByLabelIgnoreCase(String label);
}
