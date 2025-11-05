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

@Entity(name = "user_table")
@NoArgsConstructor
@Getter
@Setter
public class User {
        @Id
        @GeneratedValue
        private Long id;

        @Embedded
        private Profile profile;

        @Embedded
        private Credentials credentials;

        @CreationTimestamp
        private Timestamp joined;

        private boolean deleted;

        @ManyToMany
        @JoinTable(name = "user_likes", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "tweet_id"))
        private Set<Tweet> likes = new HashSet<>();

        @ManyToMany
        @JoinTable(name = "user_mentions", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "tweet_id"))
        private Set<Tweet> mentions = new HashSet<>();

        @ManyToMany
        @JoinTable(name = "followers_following", joinColumns = @JoinColumn(name = "follower_id"), inverseJoinColumns = @JoinColumn(name = "following_id"))
        private Set<User> following = new HashSet<>();

        @ManyToMany(mappedBy = "following")
        private Set<User> followers = new HashSet<>();

        @OneToMany(mappedBy = "author")
        List<Tweet> tweets = new ArrayList<>();
}
