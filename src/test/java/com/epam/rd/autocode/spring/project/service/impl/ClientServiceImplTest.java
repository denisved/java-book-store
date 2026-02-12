package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ClientServiceImpl clientService;

    @Test
    void getAllClients_ShouldReturnList() {
        when(clientRepository.findAll()).thenReturn(List.of(new Client()));
        when(modelMapper.map(any(), eq(ClientDTO.class))).thenReturn(new ClientDTO());

        List<ClientDTO> result = clientService.getAllClients();

        assertEquals(1, result.size());
    }

    @Test
    void getClientByEmail_ShouldReturnClient() {
        String email = "test@email.com";
        Client client = new Client();
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(new ClientDTO());

        ClientDTO result = clientService.getClientByEmail(email);

        assertNotNull(result);
    }

    @Test
    void addClient_ShouldSaveClient_WithEncodedPassword() {
        ClientDTO dto = new ClientDTO();
        dto.setEmail("new@email.com");
        dto.setPassword("rawPass");

        Client client = new Client();
        client.setPassword("rawPass");

        when(clientRepository.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(modelMapper.map(dto, Client.class)).thenReturn(client);
        when(passwordEncoder.encode("rawPass")).thenReturn("encodedPass");
        when(clientRepository.save(client)).thenReturn(client);
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(dto);

        clientService.addClient(dto);

        assertEquals("encodedPass", client.getPassword());
        verify(clientRepository).save(client);
    }

    @Test
    void addClient_ShouldThrow_WhenEmailExists() {
        ClientDTO dto = new ClientDTO();
        dto.setEmail("exist@email.com");
        when(clientRepository.findByEmail(dto.getEmail())).thenReturn(Optional.of(new Client()));

        assertThrows(AlreadyExistException.class, () -> clientService.addClient(dto));
    }

    @Test
    void updateClientByEmail_ShouldUpdateFields_AndPreserveBalance() {
        // 1. Налаштування даних
        String email = "test@email.com";
        ClientDTO dto = new ClientDTO();
        dto.setPassword("newPass");

        Client existing = new Client();
        existing.setPassword("oldHash");
        existing.setBalance(BigDecimal.TEN);
        existing.setBlocked(true);

        // 2. Стаббінг (Stubbing)
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(existing));

        // Використовуємо lenient(), щоб Mockito не сварився, якщо виклики здаються йому зайвими
        lenient().when(passwordEncoder.encode("newPass")).thenReturn("newHash");

        // Налаштовуємо ПЕРШИЙ виклик: map(dto, existing) -> копіювання (void)
        // Ми нічого не повертаємо, просто дозволяємо виклик
        lenient().doAnswer(invocation -> null)
                .when(modelMapper).map(any(ClientDTO.class), any(Client.class));

        // Налаштовуємо ДРУГИЙ виклик: map(existing, ClientDTO.class) -> створення DTO
        when(modelMapper.map(any(Client.class), eq(ClientDTO.class))).thenReturn(dto);

        when(clientRepository.save(existing)).thenReturn(existing);

        // 3. Виконання
        clientService.updateClientByEmail(email, dto);

        // 4. Перевірки (Asserts)
        assertEquals("newHash", existing.getPassword());
        assertEquals(BigDecimal.TEN, existing.getBalance());
        assertTrue(existing.isBlocked());

        // Перевіряємо, що збереження в базу було
        verify(clientRepository).save(existing);
    }

    @Test
    void topUpBalance_ShouldIncreaseBalance() {
        String email = "test@email.com";
        BigDecimal initial = BigDecimal.valueOf(100);
        BigDecimal amount = BigDecimal.valueOf(50);

        Client client = new Client();
        client.setBalance(initial);

        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));

        clientService.topUpBalance(email, amount);

        assertEquals(BigDecimal.valueOf(150), client.getBalance());
        verify(clientRepository).save(client);
    }
}