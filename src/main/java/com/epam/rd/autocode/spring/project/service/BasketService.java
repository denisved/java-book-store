package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.model.Basket;

public interface BasketService {
    Basket getBasketByUser(String email);
    void addBookToBasket(String email, Long bookId);
    void removeBookFromBasket(String email, Long bookId);
    void clearBasket(String email);
    void updateQuantity(String email, Long bookId, int quantity);
}