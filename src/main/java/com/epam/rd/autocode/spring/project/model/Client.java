package com.epam.rd.autocode.spring.project.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "CLIENTS")
public class Client extends User {
    private BigDecimal balance;

    public Client(Long id, String email, String password, String name, BigDecimal balance, boolean isBlocked) {
        super(id, email, password, name, isBlocked);
        this.balance = balance;
    }
}