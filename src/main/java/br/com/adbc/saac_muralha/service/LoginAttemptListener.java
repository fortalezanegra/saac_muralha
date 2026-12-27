package br.com.adbc.saac_muralha.service;

import br.com.adbc.saac_muralha.repository.UserRepository;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class LoginAttemptListener {

    private static final int MAX_ATTEMPTS = 5;
    private static final int LOCK_MINUTES = 15;

    private final UserRepository users;

    public LoginAttemptListener(UserRepository users) {
        this.users = users;
    }

    @EventListener
    @Transactional
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        String email = event.getAuthentication().getName();
        users.incrementFailedAttempts(email);
        users.lockIfExceeded(email, MAX_ATTEMPTS, LocalDateTime.now().plusMinutes(LOCK_MINUTES));
    }

    @EventListener
    @Transactional
    public void onSuccess(AuthenticationSuccessEvent event) {
        if (event.getAuthentication() instanceof UsernamePasswordAuthenticationToken auth) {
            users.resetFailedAttempts(auth.getName());
        }
    }
}
