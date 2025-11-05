package com.fasttrack.socialmedia.services.impl;

import com.fasttrack.socialmedia.entities.Hashtag;
import com.fasttrack.socialmedia.entities.User;
import com.fasttrack.socialmedia.repos.HashtagRepo;
import com.fasttrack.socialmedia.repos.UserRepo;
import com.fasttrack.socialmedia.services.ValidateService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class ValidateServiceImpl implements ValidateService {

    private HashtagRepo hr;
    private UserRepo ur;
    @Override
    public boolean validateLabelExists(String label) {
        Optional<Hashtag> h = hr.findByLabelIgnoreCase(label);
        return h.isPresent();
    }

    @Override
    public boolean validateUserNameExists(String username) {
        Optional<User> u = ur.findByCredentialsUsername(username);
        return u.isPresent();
    }

    @Override
    public boolean validateUserNameAvailable(String username) {
        Optional<User> u = ur.findByCredentialsUsername(username);
        return u.isEmpty();
    }
}
