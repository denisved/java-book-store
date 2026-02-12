package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll().stream()
                .map(client -> modelMapper.map(client, ClientDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found: " + email));
        return modelMapper.map(client, ClientDTO.class);
    }

    @Override
    @Transactional
    public ClientDTO updateClientByEmail(String email, ClientDTO clientDTO) {
        Client existingClient = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found: " + email));

        String oldPasswordHash = existingClient.getPassword();
        java.math.BigDecimal oldBalance = existingClient.getBalance();
        boolean isBlockedStatus = existingClient.isBlocked(); // Також варто зберегти статус блокування

        modelMapper.map(clientDTO, existingClient);

        String newPasswordInput = clientDTO.getPassword();

        if (newPasswordInput != null && !newPasswordInput.trim().isEmpty()) {
            existingClient.setPassword(passwordEncoder.encode(newPasswordInput));
        } else {
            existingClient.setPassword(oldPasswordHash);
        }

        existingClient.setBalance(oldBalance);
        existingClient.setBlocked(isBlockedStatus);

        return modelMapper.map(clientRepository.save(existingClient), ClientDTO.class);
    }

    @Override
    @Transactional
    public void deleteClientByEmail(String email) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found: " + email));
        clientRepository.delete(client);
    }

    @Override
    @Transactional
    public ClientDTO addClient(ClientDTO clientDTO) {
        if (clientRepository.findByEmail(clientDTO.getEmail()).isPresent()) {
            throw new AlreadyExistException("Client already exists: " + clientDTO.getEmail());
        }

        Client client = modelMapper.map(clientDTO, Client.class);

        client.setPassword(passwordEncoder.encode(client.getPassword()));

        if (client.getBalance() == null) {
            client.setBalance(java.math.BigDecimal.ZERO);
        }

        return modelMapper.map(clientRepository.save(client), ClientDTO.class);
    }

    @Override
    @Transactional
    public void setClientStatus(String email, boolean isBlocked) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found"));
        client.setBlocked(isBlocked);
        clientRepository.save(client);
    }

    @Override
    @Transactional
    public void topUpBalance(String email, java.math.BigDecimal amount) {
        if (amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found"));

        java.math.BigDecimal newBalance = client.getBalance().add(amount);
        client.setBalance(newBalance);

        clientRepository.save(client);
    }

}