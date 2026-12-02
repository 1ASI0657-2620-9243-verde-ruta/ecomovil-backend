package com.example.iamservice.auth.service;

import com.example.iamservice.user.model.User;
import com.example.iamservice.user.model.UserRole;
import com.example.iamservice.user.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoginSessionsTest {
    @Test
    void onlyAnActiveAdminWithAnIssuedSessionMayDelete() {
        UserRepository users = mock(UserRepository.class);
        User admin = new User();
        admin.setRole(UserRole.ADMIN);
        admin.setActive(true);
        User customer = new User();
        customer.setRole(UserRole.CUSTOMER);
        customer.setActive(true);
        when(users.findById(1L)).thenReturn(Optional.of(admin));
        when(users.findById(2L)).thenReturn(Optional.of(customer));
        LoginSessions sessions = new LoginSessions(users);
        String adminAuthorization = "Bearer " + sessions.issue(1);

        assertTrue(sessions.mayDeleteVehicle(adminAuthorization));
        assertFalse(sessions.mayDeleteVehicle("Bearer " + sessions.issue(2)));
        assertFalse(sessions.mayDeleteVehicle(null));
        admin.setActive(false);
        assertFalse(sessions.mayDeleteVehicle(adminAuthorization));
    }
}
