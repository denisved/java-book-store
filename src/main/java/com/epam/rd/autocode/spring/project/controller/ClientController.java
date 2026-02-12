package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String getAllClients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        return "clients/list";
    }

    @GetMapping("/{email}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String getClientByEmail(@PathVariable String email, Model model) {
        model.addAttribute("client", clientService.getClientByEmail(email));
        return "clients/profile"; // Переконайся, що цей файл існує або видали цей метод, якщо не треба
    }

    @PostMapping("/{email}/block")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String blockClient(@PathVariable String email) {
        clientService.setClientStatus(email, true);
        return "redirect:/clients";
    }

    @PostMapping("/{email}/unblock")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String unblockClient(@PathVariable String email) {
        clientService.setClientStatus(email, false);
        return "redirect:/clients";
    }
}