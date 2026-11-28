package cl.duoc.cloudstore.order;

import cl.duoc.cloudstore.order.messaging.OrderEventPublisher;
import cl.duoc.cloudstore.order.model.Order;
import cl.duoc.cloudstore.order.repository.OrderRepository;
import cl.duoc.cloudstore.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas unitarias (sin Spring, sin AWS). */
@ExtendWith(MockitoExtension.class)
class OrderServiceUnitTests {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    @InjectMocks
    private OrderService orderService;

    @Test
    void saveOrderAsignaEstadoPendienteYPublicaEvento() {
        when(orderRepository.save(any(Order.class))).then(returnsFirstArg());

        Order saved = orderService.saveOrder(new Order());

        assertEquals("PENDIENTE", saved.getStatus());
        verify(orderEventPublisher).publishOrderCreated(saved);
    }

    @Test
    void publisherSinQueueUrlNoFallaNiUsaAws() {
        OrderEventPublisher publisher = new OrderEventPublisher("", "us-east-2");
        assertDoesNotThrow(() -> publisher.publishOrderCreated(new Order()));
    }
}
