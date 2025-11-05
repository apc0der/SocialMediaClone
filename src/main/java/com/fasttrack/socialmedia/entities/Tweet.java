package com.fasttrack.socialmedia.entities;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
public class Tweet {
  @Id
  @GeneratedValue
  private Long id;

  @ManyToOne
  @JoinColumn
  private User author;

  @ManyToOne
  private Tweet inReplyTo;

  @ManyToOne
  private Tweet repostOf;

  @OneToMany(mappedBy = "inReplyTo")
  List<Tweet> replies = new ArrayList<>();

  @OneToMany(mappedBy = "repostOf")
  List<Tweet> reposts = new ArrayList<>();


  @CreationTimestamp
  private Timestamp posted;

  private boolean deleted;

  private String content;

  @ManyToMany
  @JoinTable(
          name = "tweet_hashtags",
          joinColumns = @JoinColumn(name = "tweet_id"),
          inverseJoinColumns = @JoinColumn(name = "hashtag_id")
  )
  private Set<Hashtag> hashtags = new HashSet<>();

  @ManyToMany(mappedBy = "mentions")
  private Set<User> mentionUsers = new HashSet<>();

  @ManyToMany(mappedBy = "likes")
  private Set<User> likeUsers = new HashSet<>();

}
