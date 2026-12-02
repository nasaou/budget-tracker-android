package com.example.aura.domain.repository;

public interface SessionRepository {
    boolean isLoggedIn();

    void setLoggedIn(boolean loggedIn);
}
