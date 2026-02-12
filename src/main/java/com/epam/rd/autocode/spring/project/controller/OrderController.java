package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/place")
    @PreAuthorize("hasRole('CLIENT')")
    public String placeOrder(Principal principal) {
        try {
            orderService.createOrderFromBasket(principal.getName());
        } catch (IllegalStateException e) {
            return "redirect:/basket"; // Якщо кошик пустий
        }
        return "redirect:/orders/my";
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CLIENT')")
    public String getMyOrders(Model model, Principal principal) {
        model.addAttribute("orders", orderService.getOrdersByClient(principal.getName()));
        return "orders/my-orders";
    }


    // Employee

    @GetMapping("/manage")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String manageOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "orders/manage-orders";
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String confirmOrder(@PathVariable Long id, Principal principal, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, principal.getName(), OrderStatus.COMPLETED);
        } catch (IllegalStateException e) {
            // Передаємо повідомлення про помилку на сторінку
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/manage";
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String cancelOrder(@PathVariable Long id, Principal principal) {
        orderService.updateOrderStatus(id, principal.getName(), OrderStatus.CANCELED);
        return "redirect:/orders/manage";
    }
}