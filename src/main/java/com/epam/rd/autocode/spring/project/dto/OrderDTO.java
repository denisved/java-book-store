package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private String clientEmail;
    private BigDecimal clientBalance;
    private String employeeEmail;
    private LocalDateTime orderDate;
    private BigDecimal price;
    private OrderStatus status;

    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    private List<BookItemDTO> bookItems;
}