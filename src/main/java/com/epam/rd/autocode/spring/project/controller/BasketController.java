package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.service.BasketService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/basket")
@RequiredArgsConstructor
public class BasketController {

    private final BasketService basketService;

    @GetMapping
    @PreAuthorize("hasRole('CLIENT')")
    public String viewBasket(Model model, Principal principal) {
        model.addAttribute("basket", basketService.getBasketByUser(principal.getName()));
        return "basket/view";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('CLIENT')")
    public String addToBasket(@RequestParam("bookId") Long bookId,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        try {
            basketService.addBookToBasket(principal.getName(), bookId);
            redirectAttributes.addFlashAttribute("success", "Book added to basket!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }

        return "redirect:/books";
    }

    @PostMapping("/update")
    @PreAuthorize("hasRole('CLIENT')")
    public String updateQuantity(@RequestParam("bookId") Long bookId,
                                 @RequestParam("quantity") int quantity,
                                 Principal principal) {
        basketService.updateQuantity(principal.getName(), bookId, quantity);
        return "redirect:/basket";
    }


    @PostMapping("/remove")
    @PreAuthorize("hasRole('CLIENT')")
    public String removeFromBasket(@RequestParam("bookId") Long bookId,
                                   Principal principal) {
        basketService.removeBookFromBasket(principal.getName(), bookId);
        return "redirect:/basket";
    }

    @PostMapping("/clear")
    @PreAuthorize("hasRole('CLIENT')")
    public String clearBasket(Principal principal) {
        basketService.clearBasket(principal.getName());
        return "redirect:/basket";
    }
}