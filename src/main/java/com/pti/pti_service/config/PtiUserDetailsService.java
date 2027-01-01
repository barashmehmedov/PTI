package com.pti.pti_service.config;

import com.pti.pti_service.dao.UserRepository;
import com.pti.pti_service.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class PtiUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public PtiUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        String key = login.trim();
        User user = userRepository.findByUsername(key)
                .or(() -> userRepository.findByEmail(key))
                .orElseThrow(() -> new UsernameNotFoundException("Потребителят не е намерен: " + key));
        return new PtiUserDetails(user);
    }
}