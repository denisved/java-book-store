package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_ShouldReturnEmployee_WhenFound() {
        String email = "emp@test.com";
        Employee employee = new Employee();
        employee.setEmail(email);
        employee.setPassword("pass");
        employee.setBlocked(false);

        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(employee));

        UserDetails result = userDetailsService.loadUserByUsername(email);

        assertEquals(email, result.getUsername());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLOYEE")));
    }

    @Test
    void loadUserByUsername_ShouldReturnClient_WhenEmployeeNotFound() {
        String email = "client@test.com";
        Client client = new Client();
        client.setEmail(email);
        client.setPassword("pass");
        client.setBlocked(false);

        when(employeeRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));

        UserDetails result = userDetailsService.loadUserByUsername(email);

        assertEquals(email, result.getUsername());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT")));
    }

    @Test
    void loadUserByUsername_ShouldThrow_WhenNotFoundAnywhere() {
        String email = "unknown@test.com";
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(clientRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername(email));
    }

    @Test
    void loadUserByUsername_ShouldThrow_WhenBlocked() {
        String email = "blocked@test.com";
        Client client = new Client();
        client.setBlocked(true);

        when(employeeRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));

        assertThrows(LockedException.class, () -> userDetailsService.loadUserByUsername(email));
    }
}