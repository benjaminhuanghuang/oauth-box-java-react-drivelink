package com.drivelink.auth;

import com.drivelink.user.User;
import com.drivelink.user.UserRepository;
import java.security.Principal;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Principal.getName() is the user's email (the login username); resolve it to the user's id. */
@Component
public class CurrentUserResolver {

    private final UserRepository userRepository;

    public CurrentUserResolver(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UUID resolveId(Principal principal) {
        User user = userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found: " + principal.getName()));
        return user.getId();
    }
}
