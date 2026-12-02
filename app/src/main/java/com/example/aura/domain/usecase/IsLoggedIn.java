package com.example.aura.domain.usecase;

import com.example.aura.domain.repository.SessionRepository;

public class IsLoggedIn {
    private final SessionRepository sessionRepository;

    public IsLoggedIn(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public boolean execute() {
        return sessionRepository.isLoggedIn();
    }
}
