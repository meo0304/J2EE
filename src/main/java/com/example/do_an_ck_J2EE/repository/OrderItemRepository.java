package com.example.do_an_ck_J2EE.repository;

import com.example.do_an_ck_J2EE.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}