package com.example.do_an_ck_J2EE.repository;

import com.example.do_an_ck_J2EE.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT FUNCTION('DATE', o.createdAt), SUM(o.totalAmount) " +
           "FROM Order o GROUP BY FUNCTION('DATE', o.createdAt) ORDER BY FUNCTION('DATE', o.createdAt)")
    List<Object[]> getRevenueByDate();
}