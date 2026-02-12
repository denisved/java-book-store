package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/employee/profile")
@RequiredArgsConstructor
public class EmployeeProfileController {

    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String viewProfile(Model model, Principal principal) {
        EmployeeDTO employee = employeeService.getEmployeeByEmail(principal.getName());
        model.addAttribute("employee", employee);
        return "employee_profile/view";
    }

    @GetMapping("/edit")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String editProfilePage(Model model, Principal principal) {
        EmployeeDTO employee = employeeService.getEmployeeByEmail(principal.getName());
        employee.setPassword("");
        model.addAttribute("employee", employee);
        return "employee_profile/edit";
    }

    @PostMapping("/update")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String updateProfile(@Valid @ModelAttribute("employee") EmployeeDTO employeeDTO,
                                BindingResult bindingResult,
                                Principal principal,
                                Model model) {

        if (bindingResult.hasErrors()) {
            return "employee_profile/edit";
        }

        employeeService.updateEmployeeByEmail(principal.getName(), employeeDTO);
        return "redirect:/employee/profile";
    }

    @PostMapping("/delete")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String deleteAccount(Principal principal, HttpServletResponse response) {
        employeeService.deleteEmployeeByEmail(principal.getName());
        Cookie cookie = new Cookie("JWT_TOKEN", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        return "redirect:/";
    }
}