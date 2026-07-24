package com.ps.movie.config;

import com.ps.movie.entity.TheatrePartner;
import com.ps.movie.entity.User;
import com.ps.movie.repository.TheatrePartnerRepository;
import com.ps.movie.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final TheatrePartnerRepository partnerRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Try to find as customer first
        return userRepository.findByEmail(email)
                .map(user -> buildUserDetails(user, user.getRole() != null ? user.getRole() : "ROLE_USER"))
                .orElseGet(() -> partnerRepository.findByEmail(email)
                        .map(partner -> buildPartnerDetails(partner))
                        .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email)));
    }

    private UserDetails buildUserDetails(User user, String role) {
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                user.getIsActive(),
                true,
                true,
                true,
                Collections.singletonList(new SimpleGrantedAuthority(role))
        );
    }

    private UserDetails buildPartnerDetails(TheatrePartner partner) {
        return new org.springframework.security.core.userdetails.User(
                partner.getEmail(),
                partner.getPasswordHash(),
                partner.getIsActive(),
                true,
                true,
                true,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_PARTNER"))
        );
    }
}
