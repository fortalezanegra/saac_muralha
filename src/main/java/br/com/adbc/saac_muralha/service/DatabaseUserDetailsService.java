package br.com.adbc.saac_muralha.service;

import br.com.adbc.saac_muralha.model.EntityUser;
import br.com.adbc.saac_muralha.repository.UserPermissionRepository;
import br.com.adbc.saac_muralha.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserRepository users;
    private final UserPermissionRepository permissions;

    public DatabaseUserDetailsService(UserRepository users, UserPermissionRepository permissions) {
        this.users = users;
        this.permissions = permissions;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        EntityUser user = users.findByEmailAndDeletedAtIsNull(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        boolean locked = !user.isAccountNonLocked()
                || (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now()));

        var authorities = permissions.findEffectivePermissions(user.getUserId()).stream()
                .map(p -> new SimpleGrantedAuthority(p.getCode() + "_" + p.getScope()))
                .toList();

        return User.withUsername(user.getEmail())
                .password(user.getPassword())
                .disabled(!user.isActive())
                .accountLocked(locked)
                .accountExpired(!user.isAccountNonExpired())
                .credentialsExpired(!user.isCredentialsNonExpired())
                .authorities(authorities)
                .build();
    }
}
