package com.example.order_service.service;

import com.example.order_service.client.ProductClient;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.ProductDto;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderStatus;
import com.example.order_service.exception.OrderNotFoundException;
import com.example.order_service.repository.OrderRepository;
import com.example.order_service.repository.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OutboxRepository outboxRepository;

    @Mock
    private ProductClient productClient;

    @InjectMocks
    private OrderService orderService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() throws Exception {
        var field = OrderService.class.getDeclaredField("objectMapper");
        field.setAccessible(true);
        field.set(orderService, objectMapper);
    }

    @Test
    void createOrder_validatesProduct_savesOrderAndOutboxEvent() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1L);
        request.setQuantity(2);

        ProductDto product = new ProductDto();
        product.setId(1L);
        product.setName("Wireless Mouse");
        product.setPrice(25.99);

        when(productClient.getProduct(1L)).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(100L);
            return o;
        });

        Order result = orderService.createOrder(request);

        assertEquals(100L, result.getId());
        assertEquals(OrderStatus.CREATED, result.getStatus());
        assertEquals(51.98, result.getTotalPrice(), 0.001);

        ArgumentCaptor<com.example.order_service.entity.OutboxEvent> captor =
                ArgumentCaptor.forClass(com.example.order_service.entity.OutboxEvent.class);
        verify(outboxRepository).save(captor.capture());
        assertEquals("ORDER_CREATED", captor.getValue().getEventType());
        assertEquals("PENDING", captor.getValue().getStatus());
        assertTrue(captor.getValue().getPayload().contains("\"orderId\":100"));
    }

    @Test
    void getOrder_throwsNotFoundException_whenMissing() {
        when(orderRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.getOrder(404L));
    }
}
