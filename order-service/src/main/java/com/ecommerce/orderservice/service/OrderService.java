package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.PaymentClient;
import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.client.UserClient;
import com.ecommerce.orderservice.dto.OrderRequest;
import com.ecommerce.orderservice.dto.PaymentRequest;
import com.ecommerce.orderservice.dto.PaymentResponse;
import com.ecommerce.orderservice.dto.ProductDto;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.entity.OrderStatus;
import com.ecommerce.orderservice.exception.InsufficientStockException;
import com.ecommerce.orderservice.exception.OrderNotFoundException;
import com.ecommerce.orderservice.exception.ResourceNotFoundException;
import com.ecommerce.orderservice.repository.OrderRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final UserClient userClient;
    private final ProductClient productClient;
    private final PaymentClient paymentClient;

    public OrderService(OrderRepository repository, UserClient userClient, ProductClient productClient, PaymentClient paymentClient) {
        this.repository = repository;
        this.userClient = userClient;
        this.productClient = productClient;
        this.paymentClient = paymentClient;
    }

    public Order placeOrder(OrderRequest request) {
        // 1. Check that the user exists
        try {
            userClient.getUserById(request.getUserId());
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("User not found with ID: " + request.getUserId());
        }

        // 2. Get the product and check stock
        ProductDto product;
        try {
            product = productClient.getProductById(request.getProductId());
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Product not found with ID: " + request.getProductId());
        }

        if (product.getQuantity() < request.getQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock for product ID: " + request.getProductId() + ". Available: " + product.getQuantity());
        }

        // 3. Calculate total from product's price
        double totalAmount = product.getPrice() * request.getQuantity();

        // 4. Reduce stock and save order as PENDING
        productClient.reduceStock(request.getProductId(), request.getQuantity());

        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());

        Order savedOrder = repository.save(order);

        // 5. Call Payment Service
        String method = (request.getPaymentMethod() != null && !request.getPaymentMethod().isBlank())
                ? request.getPaymentMethod()
                : "UPI";
        try {
            PaymentResponse payment = paymentClient.processPayment(
                    new PaymentRequest(savedOrder.getId(), totalAmount, method, request.isSimulateFailure()));
            if ("SUCCESS".equalsIgnoreCase(payment.getStatus())) {
                savedOrder.setStatus(OrderStatus.PAID);
            } else {
                savedOrder.setStatus(OrderStatus.FAILED);
                productClient.restoreStock(request.getProductId(), request.getQuantity());
            }
        } catch (Exception ex) {
            savedOrder.setStatus(OrderStatus.FAILED);
            productClient.restoreStock(request.getProductId(), request.getQuantity());
        }

        return repository.save(savedOrder);
    }

    public List<Order> getAllOrders() {
        return repository.findAll();
    }

    public Order getOrderById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return repository.findByUserId(userId);
    }

    public Order updateOrderStatus(Long id, OrderStatus status) {
        Order order = getOrderById(id);
        if (status == OrderStatus.CANCELLED && order.getStatus() != OrderStatus.CANCELLED) {
            productClient.restoreStock(order.getProductId(), order.getQuantity());
        }
        order.setStatus(status);
        return repository.save(order);
    }
}
