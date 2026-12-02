package com.example.aura.domain.usecase;

import com.example.aura.domain.repository.SessionRepository;

public class Logout {
    private final SessionRepository sessionRepository;

    public Logout(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public void execute() {
        sessionRepository.setLoggedIn(false);
    }
}
