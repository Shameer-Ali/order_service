package com.codemiser.order_service.services;

import com.codemiser.order_service.dto.OrderRequest;
import com.codemiser.order_service.dto.UpdateProductCountReq;
import com.codemiser.order_service.modals.Order;
import com.codemiser.order_service.modals.OrderItem;
import com.codemiser.order_service.modals.OrderStatus;
import com.codemiser.order_service.modals.Product;
import com.codemiser.order_service.repositories.OrderRepo;

import com.codemiser.order_service.utils.Constant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderServices {

    private final RestClient restClient;
    @Autowired
    OrderRepo orderRepo;

//    public final RestClient restClient = RestClient.builder().baseUrl("http://product-service/api").build();

    OrderServices(@LoadBalanced RestClient.Builder builder){
        this.restClient = builder.baseUrl("http://product-service").build();
    }

    private String generateOrderNumber() {
        int number = ThreadLocalRandom.current().nextInt(Constant.MIN, Constant.MAX + 1);
        return String.valueOf(number);
    }


    public Order addOrder(OrderRequest order) {
        HashMap<Integer, Integer> itemsIds = new HashMap<>();
        Order orderData = new Order();
        orderData.setCustomerEmail(order.customerEmail());
        orderData.setCustomerName(order.customerName());
        orderData.setPhoneNumber(order.phoneNumber());
        orderData.setStatus(OrderStatus.PENDING);
        orderData.setOrderedTime(LocalDateTime.now());
        orderData.setOrderNumber(generateOrderNumber());
        List<OrderItem> items = new ArrayList<>();
        for (OrderItem itemReq : order.orderItems()) {
            OrderItem item = new OrderItem();
            item.setProductId(itemReq.getProductId());
            item.setCount(itemReq.getCount());
            item.setOrder(orderData);
            items.add(item);
            itemsIds.put(item.getProductId(), item.getCount());
        }
        List<Product> products = this.restClient.post().uri("/productsByIds").body(itemsIds.keySet()).retrieve().body(new ParameterizedTypeReference<List<Product>>(){});

        BigDecimal totalValue = BigDecimal.valueOf(0);
        for (Product product : products) {
            Integer count = itemsIds.get(product.getProductId());
            if (count > 0) {
//                product.setStockAvailable(product.getStockAvailable() - count);
                totalValue = totalValue.add(product.getPrice().multiply(BigDecimal.valueOf(count)));
            }
        }
        List<UpdateProductCountReq> data = products.stream().map(p->new UpdateProductCountReq(p.getProductId(), itemsIds.get(p.getProductId()))).toList();
//        restClient.post().uri("api/products").body(products).retrieve().body(new ParameterizedTypeReference<Object>() {});
        this.restClient.post().uri("/updateProductStock").body(data).retrieve().toBodilessEntity();
//        productRepo.saveAll(products);
        orderData.setTotalAmount(totalValue);
        orderData.setOrderItems(items);

        try {
            return orderRepo.save(orderData);
        } catch (RuntimeException e){
            this.restClient.post().uri("/releaseReservedStock").body(data).retrieve().toBodilessEntity();
            throw e;
        }
    }

    public ResponseEntity<Order> getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepo.getByOrderNumber(orderNumber);
        return new ResponseEntity<>(order, HttpStatus.OK);
    }

    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }
}
