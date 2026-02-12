package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.BasketService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final BasketService basketService; // Підключаємо кошик!
    private final EmployeeRepository employeeRepository; // Щоб знайти того, хто підтвердив
    private final ModelMapper modelMapper;

    @Override
    public List<OrderDTO> getOrdersByClient(String email) {
        return orderRepository.findAllByClientEmailOrderByOrderDateDesc(email).stream()
                .map(order -> modelMapper.map(order, OrderDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc().stream()
                .map(order -> modelMapper.map(order, OrderDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void createOrderFromBasket(String clientEmail) {
        Basket basket = basketService.getBasketByUser(clientEmail);
        if (basket.getItems().isEmpty()) {
            throw new IllegalStateException("Basket is empty");
        }

        Order order = new Order();
        order.setClient(basket.getUser());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setPrice(basket.getTotalPrice());

        List<BookItem> bookItems = basket.getItems().stream()
                .map(basketItem -> {
                    BookItem bookItem = new BookItem();
                    bookItem.setOrder(order);
                    bookItem.setBook(basketItem.getBook());
                    bookItem.setQuantity(basketItem.getQuantity());
                    bookItem.setPriceAtPurchase(basketItem.getBook().getPrice());
                    return bookItem;
                })
                .collect(Collectors.toList());

        order.setBookItems(bookItems);

        orderRepository.save(order);

        basketService.clearBasket(clientEmail);
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long orderId, String employeeEmail, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));


        if (status == OrderStatus.COMPLETED && order.getStatus() != OrderStatus.COMPLETED) {
            Client client = order.getClient();
            java.math.BigDecimal totalAmount = order.getPrice();

            if (client.getBalance().compareTo(totalAmount) < 0) {
                throw new IllegalStateException("Client does not have enough funds. Balance: " + client.getBalance() + ", Order: " + totalAmount);
            }

            client.setBalance(client.getBalance().subtract(totalAmount));

        }

        if (status == OrderStatus.COMPLETED) {
            Employee employee = employeeRepository.findByEmail(employeeEmail)
                    .orElseThrow(() -> new NotFoundException("Employee not found"));
            order.setEmployee(employee);
        }

        order.setStatus(status);
        orderRepository.save(order);
    }
}