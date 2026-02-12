package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.JwtUtils;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.LoginDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final ClientService clientService;

    @GetMapping("/login")
    public String loginPage(Model model) {
        if (!model.containsAttribute("loginDTO")) {
            model.addAttribute("loginDTO", new LoginDTO());
        }
        return "auth/login";
    }


    @PostMapping("/login")
    public String performLogin(@Valid @ModelAttribute LoginDTO loginDTO,
                               BindingResult bindingResult,
                               HttpServletResponse response,
                               Model model) {

        if (bindingResult.hasErrors()) {
            return "auth/login";
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = jwtUtils.generateToken(authentication.getName());
            setAccessTokenCookie(response, token);

            return "redirect:/books";

        } catch (AuthenticationException e) {
            boolean isLocked = e instanceof LockedException ||
                    (e instanceof InternalAuthenticationServiceException && e.getCause() instanceof LockedException);

            if (isLocked) {
                model.addAttribute("error", "Your account is blocked. Please contact support.");
            } else {
                model.addAttribute("error", "Invalid email or password");
            }

            return "auth/login";
        }
    }


    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("clientDTO")) {
            model.addAttribute("clientDTO", new ClientDTO());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String performRegister(@Valid @ModelAttribute("clientDTO") ClientDTO clientDTO,
                                  BindingResult bindingResult,
                                  HttpServletResponse response,
                                  Model model) {

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            clientService.addClient(clientDTO);
            model.addAttribute("success", "Registration successful! Please login.");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("accessToken", null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return "redirect:/auth/login";
    }


    private void setAccessTokenCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie("accessToken", token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(10 * 60 * 60);
        response.addCookie(cookie);
    }
}