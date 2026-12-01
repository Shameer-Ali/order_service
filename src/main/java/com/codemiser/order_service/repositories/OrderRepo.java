package com.codemiser.order_service.repositories;


import com.codemiser.order_service.modals.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepo extends JpaRepository<Order, Integer> {

    Order getByOrderNumber(String orderNumber);
}
