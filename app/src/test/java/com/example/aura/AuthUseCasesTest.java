package com.example.aura;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.aura.domain.repository.SessionRepository;
import com.example.aura.domain.usecase.IsLoggedIn;
import com.example.aura.domain.usecase.Login;
import com.example.aura.domain.usecase.Logout;

import org.junit.Before;
import org.junit.Test;

public class AuthUseCasesTest {
    private FakeSessionRepository sessionRepository;
    private Login login;
    private Logout logout;
    private IsLoggedIn isLoggedIn;

    @Before
    public void setUp() {
        sessionRepository = new FakeSessionRepository();
        login = new Login(sessionRepository);
        logout = new Logout(sessionRepository);
        isLoggedIn = new IsLoggedIn(sessionRepository);
    }

    @Test
    public void emptyFieldsAreRejected() {
        assertFalse(login.execute("", ""));
        assertFalse(login.execute("demo", ""));
        assertFalse(login.execute("", "demo1234"));
        assertFalse(login.execute(null, null));
        assertFalse(isLoggedIn.execute());
    }

    @Test
    public void wrongCredentialsAreRejected() {
        assertFalse(login.execute("demo", "wrong"));
        assertFalse(login.execute("other", "demo1234"));
        assertFalse(isLoggedIn.execute());
    }

    @Test
    public void validDemoCredentialsLogInAndLogoutClearsSession() {
        assertTrue(login.execute("demo", "demo1234"));
        assertTrue(isLoggedIn.execute());

        logout.execute();
        assertFalse(isLoggedIn.execute());
    }

    private static class FakeSessionRepository implements SessionRepository {
        private boolean loggedIn = false;

        @Override
        public boolean isLoggedIn() {
            return loggedIn;
        }

        @Override
        public void setLoggedIn(boolean loggedIn) {
            this.loggedIn = loggedIn;
        }
    }
}
