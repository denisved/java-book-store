package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.repo.*;
import com.epam.rd.autocode.spring.project.service.BasketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BasketServiceImpl implements BasketService {

    private final BasketRepository basketRepository;
    private final BookRepository bookRepository;
    private final ClientRepository clientRepository;

    @Override
    public Basket getBasketByUser(String email) {
        return basketRepository.findByUserEmail(email)
                .orElseGet(() -> createBasket(email));
    }

    private Basket createBasket(String email) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found: " + email));

        Basket basket = new Basket();
        basket.setUser(client);
        return basketRepository.save(basket);
    }

    @Override
    @Transactional
    public void addBookToBasket(String email, Long bookId) {
        Basket basket = getBasketByUser(email);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book not found"));

        Optional<BasketItem> existingItem = basket.getItems().stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + 1);
        } else {
            basket.getItems().add(new BasketItem(basket, book, 1));
        }
        basketRepository.save(basket);
    }

    @Override
    @Transactional
    public void removeBookFromBasket(String email, Long bookId) {
        Basket basket = getBasketByUser(email);
        basket.getItems().removeIf(item -> item.getBook().getId().equals(bookId));
        basketRepository.save(basket);
    }

    @Override
    @Transactional
    public void clearBasket(String email) {
        Basket basket = getBasketByUser(email);
        basket.getItems().clear();
        basketRepository.save(basket);
    }

    @Override
    @Transactional
    public void updateQuantity(String email, Long bookId, int quantity) {
        if (quantity <= 0) {
            removeBookFromBasket(email, bookId);
            return;
        }

        Basket basket = getBasketByUser(email);
        basket.getItems().stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst()
                .ifPresent(item -> item.setQuantity(quantity));

        basketRepository.save(basket);
    }
}