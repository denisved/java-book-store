package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Test
    void getAllEmployees_ShouldReturnList() {
        when(employeeRepository.findAll()).thenReturn(List.of(new Employee()));
        when(modelMapper.map(any(), eq(EmployeeDTO.class))).thenReturn(new EmployeeDTO());

        List<EmployeeDTO> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
    }

    @Test
    void getEmployeeByEmail_ShouldReturnEmployee() {
        String email = "emp@test.com";
        Employee employee = new Employee();
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(employee));
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(new EmployeeDTO());

        EmployeeDTO result = employeeService.getEmployeeByEmail(email);

        assertNotNull(result);
    }

    @Test
    void updateEmployeeByEmail_ShouldPreserveBirthDate_IfDtoNull() {
        // 1. Дані
        String email = "emp@test.com";
        EmployeeDTO dto = new EmployeeDTO();
        dto.setBirthDate(null); // Нова дата не прийшла

        Employee existing = new Employee();
        LocalDate oldDate = LocalDate.of(1990, 1, 1);
        existing.setBirthDate(oldDate);
        existing.setPassword("oldHash");

        // 2. Налаштування моків
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(existing));

        // Налаштовуємо ПЕРШИЙ виклик (копіювання полів)
        // Використовуємо lenient(), щоб Mockito не сварився на "зайвий" стаббінг
        lenient().doAnswer(invocation -> null)
                .when(modelMapper).map(any(EmployeeDTO.class), any(Employee.class));

        // Налаштовуємо ДРУГИЙ виклик (конвертація для return)
        when(modelMapper.map(any(Employee.class), eq(EmployeeDTO.class))).thenReturn(dto);

        when(employeeRepository.save(existing)).thenReturn(existing);

        // 3. Виконання
        employeeService.updateEmployeeByEmail(email, dto);

        // 4. Перевірки
        assertEquals(oldDate, existing.getBirthDate()); // Перевіряємо, що дата залишилась старою
        verify(employeeRepository).save(existing);
        verify(modelMapper).map(any(Employee.class), eq(EmployeeDTO.class));
    }

    @Test
    void deleteEmployeeByEmail_ShouldDelete() {
        String email = "del@test.com";
        Employee employee = new Employee();
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployeeByEmail(email);

        verify(employeeRepository).delete(employee);
    }
}