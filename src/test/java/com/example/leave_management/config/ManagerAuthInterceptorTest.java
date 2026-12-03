package com.example.leave_management.config;

import com.example.leave_management.entity.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManagerAuthInterceptorTest {

    private ManagerAuthInterceptor interceptor;

    @BeforeEach
    void setUp() {
        interceptor = new ManagerAuthInterceptor();
    }

    @Test
    void unauthenticatedUserIsRedirectedToManagerLogin() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/manager/dashboard");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertFalse(allowed);
        assertEquals("/manager/login", response.getRedirectedUrl());
    }

    @Test
    void employeeSessionCannotAccessManagerPages() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("employeeId", 11L);
        session.setAttribute("userRole", Role.EMPLOYEE.name());

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/manager/dashboard");
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertFalse(allowed);
        assertEquals("/manager/access-denied", response.getRedirectedUrl());
    }

    @Test
    void managerSessionIsAllowed() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("managerId", 1L);
        session.setAttribute("userRole", Role.MANAGER.name());

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/manager/dashboard");
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertTrue(interceptor.preHandle(request, response, new Object()));
    }
}
