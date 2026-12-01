package com.codemiser.order_service.controller;

import com.codemiser.order_service.dto.OrderRequest;
import com.codemiser.order_service.dto.OrderResponse;
import com.codemiser.order_service.modals.Order;
import com.codemiser.order_service.services.OrderServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class OrdersController {
    @Autowired
    OrderServices service;

    @PostMapping("/placeorder")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest order) {
        Order orderItem = service.addOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(new OrderResponse(orderItem.getOrderNumber(), orderItem.getOrderedTime()));
    }

    @GetMapping("/order-details")
    public ResponseEntity<Order> getOrderByOrderNumber(@RequestParam("orderNumber") String orderNumber) {
        return service.getOrderByOrderNumber(orderNumber);
    }

    @GetMapping("/orders")
    public List<Order> getAllOrders(){
        return  service.getAllOrders();
    }
}
