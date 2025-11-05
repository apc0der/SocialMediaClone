package com.fasttrack.socialmedia.entities;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Hashtag {
  @Id
  @GeneratedValue
  private Long id;

  @Column(nullable = false)
  private String label;

  @CreationTimestamp
  private Timestamp firstUsed;

  private Timestamp lastUsed;

  @ManyToMany(mappedBy = "hashtags")
  private Set<Tweet> tweets = new HashSet<>();

}
