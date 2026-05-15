package com.digitaltherapy.security;

import com.digitaltherapy.entity.User;
import com.digitaltherapy.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock UserRepository userRepository;
    @InjectMocks UserDetailsServiceImpl service;

    @Test
    void loadUserByUsername_existingUser_returnsUserDetails() {
        User user = User.builder()
            .username("alice")
            .password("hashed")
            .role(User.Role.USER)
            .enabled(true)
            .build();
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("alice");

        assertThat(details.getUsername()).isEqualTo("alice");
        assertThat(details.getPassword()).isEqualTo("hashed");
        assertThat(details.isEnabled()).isTrue();
        assertThat(details.getAuthorities()).anyMatch(a -> a.getAuthority().equals("ROLE_USER"));
    }

    @Test
    void loadUserByUsername_therapistRole_hasCorrectAuthority() {
        User user = User.builder()
            .username("therapist1")
            .password("hashed")
            .role(User.Role.THERAPIST)
            .enabled(true)
            .build();
        when(userRepository.findByUsername("therapist1")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("therapist1");

        assertThat(details.getAuthorities()).anyMatch(a -> a.getAuthority().equals("ROLE_THERAPIST"));
    }

    @Test
    void loadUserByUsername_unknownUser_throwsException() {
        when(userRepository.findByUsername("nobody")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("nobody"))
            .isInstanceOf(UsernameNotFoundException.class)
            .hasMessageContaining("nobody");
    }
}
