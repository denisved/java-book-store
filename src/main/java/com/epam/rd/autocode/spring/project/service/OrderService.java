package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;

import java.util.List;

public interface OrderService {

    List<OrderDTO> getOrdersByClient(String clientEmail);

    List<OrderDTO> getAllOrders();

    void createOrderFromBasket(String clientEmail);

    void updateOrderStatus(Long orderId, String employeeEmail, OrderStatus status);
}