package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Basket;
import com.epam.rd.autocode.spring.project.model.BasketItem;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.BasketRepository;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasketServiceImplTest {

    @Mock
    private BasketRepository basketRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private BasketServiceImpl basketService;

    @Test
    void getBasketByUser_ShouldReturnExistingBasket() {
        String email = "test@email.com";
        Basket basket = new Basket();
        when(basketRepository.findByUserEmail(email)).thenReturn(Optional.of(basket));

        Basket result = basketService.getBasketByUser(email);

        assertNotNull(result);
        verify(basketRepository, never()).save(any());
    }

    @Test
    void getBasketByUser_ShouldCreateNewBasket_WhenNoneExists() {
        String email = "test@email.com";
        Client client = new Client();
        Basket newBasket = new Basket();

        when(basketRepository.findByUserEmail(email)).thenReturn(Optional.empty());
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(basketRepository.save(any(Basket.class))).thenReturn(newBasket);

        Basket result = basketService.getBasketByUser(email);

        assertNotNull(result);
        verify(clientRepository).findByEmail(email);
        verify(basketRepository).save(any(Basket.class));
    }

    @Test
    void addBookToBasket_ShouldAddNewItem() {
        String email = "test@email.com";
        Long bookId = 1L;
        Basket basket = new Basket();
        basket.setItems(new ArrayList<>());
        Book book = new Book();
        book.setId(bookId);

        when(basketRepository.findByUserEmail(email)).thenReturn(Optional.of(basket));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));

        basketService.addBookToBasket(email, bookId);

        assertEquals(1, basket.getItems().size());
        assertEquals(bookId, basket.getItems().get(0).getBook().getId());
        verify(basketRepository).save(basket);
    }

    @Test
    void addBookToBasket_ShouldIncrementQuantity_WhenItemExists() {
        String email = "test@email.com";
        Long bookId = 1L;
        Basket basket = new Basket();
        basket.setItems(new ArrayList<>());

        Book book = new Book();
        book.setId(bookId);

        BasketItem item = new BasketItem(basket, book, 1);
        basket.getItems().add(item);

        when(basketRepository.findByUserEmail(email)).thenReturn(Optional.of(basket));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));

        basketService.addBookToBasket(email, bookId);

        assertEquals(1, basket.getItems().size());
        assertEquals(2, basket.getItems().get(0).getQuantity());
    }

    @Test
    void removeBookFromBasket_ShouldRemoveItem() {
        String email = "test@email.com";
        Long bookId = 1L;
        Basket basket = new Basket();
        basket.setItems(new ArrayList<>());

        Book book = new Book();
        book.setId(bookId);
        basket.getItems().add(new BasketItem(basket, book, 1));

        when(basketRepository.findByUserEmail(email)).thenReturn(Optional.of(basket));

        basketService.removeBookFromBasket(email, bookId);

        assertTrue(basket.getItems().isEmpty());
        verify(basketRepository).save(basket);
    }

    @Test
    void clearBasket_ShouldRemoveAllItems() {
        String email = "test@email.com";
        Basket basket = new Basket();
        basket.setItems(new ArrayList<>());
        basket.getItems().add(new BasketItem());

        when(basketRepository.findByUserEmail(email)).thenReturn(Optional.of(basket));

        basketService.clearBasket(email);

        assertTrue(basket.getItems().isEmpty());
        verify(basketRepository).save(basket);
    }

    @Test
    void updateQuantity_ShouldUpdate_WhenPositive() {
        String email = "test@email.com";
        Long bookId = 1L;
        int newQuantity = 5;

        Basket basket = new Basket();
        basket.setItems(new ArrayList<>());
        Book book = new Book();
        book.setId(bookId);
        BasketItem item = new BasketItem(basket, book, 1);
        basket.getItems().add(item);

        when(basketRepository.findByUserEmail(email)).thenReturn(Optional.of(basket));

        basketService.updateQuantity(email, bookId, newQuantity);

        assertEquals(newQuantity, item.getQuantity());
        verify(basketRepository).save(basket);
    }
}