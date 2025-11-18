package com.multitenant.service;

import com.multitenant.entity.User;
import com.multitenant.repository.UserRepository;
import com.multitenant.security.CustomUserDetails;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        // Platform admins have null tenant_id, tenant users have their assigned tenant
        return CustomUserDetails.builder()
                .id(user.getId())
                .email(user.getEmail())
                .password(user.getPassword())
                .role(user.getRole().toString())
                .tenantId(user.getTenantId()) // Can be null for PLATFORM_ADMIN
                .tenantIdentifier(user.getTenantId() != null ? "tenant-" + user.getTenantId() : null)
                .build();
    }
}
