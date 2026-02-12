package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ClientService clientService;

    @GetMapping
    @PreAuthorize("hasRole('CLIENT')")
    public String viewProfile(Model model, Principal principal) {
        String email = principal.getName();
        ClientDTO client = clientService.getClientByEmail(email);

        model.addAttribute("client", client);
        return "profile/view";
    }

    @GetMapping("/edit")
    @PreAuthorize("hasRole('CLIENT')")
    public String editProfilePage(Model model, Principal principal) {
        String email = principal.getName();
        ClientDTO client = clientService.getClientByEmail(email);

        client.setPassword("");

        model.addAttribute("client", client);
        return "profile/edit";
    }

    @PostMapping("/update")
    @PreAuthorize("hasRole('CLIENT')")
    public String updateProfile(@ModelAttribute ClientDTO clientDTO, Principal principal) {
        String email = principal.getName();

        clientService.updateClientByEmail(email, clientDTO);

        return "redirect:/profile";
    }

    @PostMapping("/delete")
    @PreAuthorize("hasRole('CLIENT')")
    public String deleteAccount(Principal principal, jakarta.servlet.http.HttpServletResponse response) {
        clientService.deleteClientByEmail(principal.getName());

        jakarta.servlet.http.Cookie cookie = new jakarta.servlet.http.Cookie("JWT_TOKEN", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);

        return "redirect:/";
    }


    @PostMapping("/deposit")
    @PreAuthorize("hasRole('CLIENT')")
    public String deposit(@RequestParam("amount") java.math.BigDecimal amount, Principal principal) {
        clientService.topUpBalance(principal.getName(), amount);
        return "redirect:/profile";
    }
}