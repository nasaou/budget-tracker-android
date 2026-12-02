package com.example.aura.data.repository;

import com.example.aura.data.local.SessionStorage;
import com.example.aura.domain.repository.SessionRepository;

public class SessionRepositoryImpl implements SessionRepository {
    private final SessionStorage sessionStorage;

    public SessionRepositoryImpl(SessionStorage sessionStorage) {
        this.sessionStorage = sessionStorage;
    }

    @Override
    public boolean isLoggedIn() {
        return sessionStorage.isLoggedIn();
    }

    @Override
    public void setLoggedIn(boolean loggedIn) {
        sessionStorage.setLoggedIn(loggedIn);
    }
}
