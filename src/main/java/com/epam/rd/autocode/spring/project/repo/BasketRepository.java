package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.Basket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BasketRepository extends JpaRepository<Basket, Long> {
    Optional<Basket> findByUserEmail(String email);
}