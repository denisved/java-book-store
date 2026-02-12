package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.BasketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private BasketService basketService;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void getOrdersByClient_ShouldReturnList() {
        String email = "client@test.com";
        when(orderRepository.findAllByClientEmailOrderByOrderDateDesc(email)).thenReturn(List.of(new Order()));
        when(modelMapper.map(any(), eq(OrderDTO.class))).thenReturn(new OrderDTO());

        List<OrderDTO> result = orderService.getOrdersByClient(email);

        assertFalse(result.isEmpty());
    }

    @Test
    void createOrderFromBasket_ShouldCreateOrder_AndClearBasket() {
        String email = "client@test.com";
        Basket basket = new Basket();
        basket.setUser(new Client());

        Book book = new Book();
        book.setPrice(BigDecimal.TEN);

        BasketItem item = new BasketItem();
        item.setBook(book);
        item.setQuantity(2);

        basket.setItems(List.of(item));

        when(basketService.getBasketByUser(email)).thenReturn(basket);

        orderService.createOrderFromBasket(email);

        verify(orderRepository).save(any(Order.class));
        verify(basketService).clearBasket(email);
    }

    @Test
    void createOrderFromBasket_ShouldThrow_WhenBasketEmpty() {
        String email = "client@test.com";
        Basket basket = new Basket();
        basket.setItems(Collections.emptyList());

        when(basketService.getBasketByUser(email)).thenReturn(basket);

        assertThrows(IllegalStateException.class, () -> orderService.createOrderFromBasket(email));
    }

    @Test
    void updateOrderStatus_ShouldUpdateStatus() {
        Long orderId = 1L;
        String empEmail = "emp@test.com";
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);
        order.setPrice(BigDecimal.TEN);

        Client client = new Client();
        client.setBalance(BigDecimal.valueOf(100));
        order.setClient(client);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        orderService.updateOrderStatus(orderId, empEmail, OrderStatus.CANCELED);

        assertEquals(OrderStatus.CANCELED, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void updateOrderStatus_ShouldDeductBalance_WhenCompleted() {
        Long orderId = 1L;
        String empEmail = "emp@test.com";

        Client client = new Client();
        client.setBalance(BigDecimal.valueOf(100));

        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);
        order.setPrice(BigDecimal.valueOf(50));
        order.setClient(client);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(employeeRepository.findByEmail(empEmail)).thenReturn(Optional.of(new Employee()));

        orderService.updateOrderStatus(orderId, empEmail, OrderStatus.COMPLETED);

        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertEquals(BigDecimal.valueOf(50), client.getBalance()); // 100 - 50 = 50
    }

    @Test
    void updateOrderStatus_ShouldThrow_WhenNotEnoughFunds() {
        Long orderId = 1L;
        String empEmail = "emp@test.com";

        Client client = new Client();
        client.setBalance(BigDecimal.valueOf(10)); // Мало грошей

        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);
        order.setPrice(BigDecimal.valueOf(50));
        order.setClient(client);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class,
                () -> orderService.updateOrderStatus(orderId, empEmail, OrderStatus.COMPLETED));
    }
}