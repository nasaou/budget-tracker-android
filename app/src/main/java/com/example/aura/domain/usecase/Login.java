package com.example.aura.domain.usecase;

import com.example.aura.domain.repository.SessionRepository;

public class Login {
    public static final String DEMO_USERNAME = "demo";
    public static final String DEMO_PASSWORD = "demo1234";

    private final SessionRepository sessionRepository;

    public Login(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public boolean execute(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        String trimmedUsername = username.trim();
        if (trimmedUsername.isEmpty() || password.isEmpty()) {
            return false;
        }
        if (DEMO_USERNAME.equals(trimmedUsername) && DEMO_PASSWORD.equals(password)) {
            sessionRepository.setLoggedIn(true);
            return true;
        }
        return false;
    }
}
