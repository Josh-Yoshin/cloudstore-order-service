package cl.duoc.cloudstore.order.messaging;

import cl.duoc.cloudstore.order.model.Order;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Productor de la cola SQS. Si QUEUE_URL no esta definida (ej. ejecucion local sin AWS),
 * no publica nada y el servicio funciona igual.
 */
@Component
public class OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);

    private final ObjectMapper mapper = new ObjectMapper();
    private final String queueUrl;
    private final SqsClient sqs;

    public OrderEventPublisher(@Value("${app.queue.url:}") String queueUrl,
                               @Value("${app.aws.region:us-east-2}") String region) {
        this.queueUrl = queueUrl;
        this.sqs = (queueUrl == null || queueUrl.isBlank())
                ? null
                : SqsClient.builder().region(Region.of(region)).build();
    }

    public void publishOrderCreated(Order order) {
        if (sqs == null) {
            log.info("SQS deshabilitado (QUEUE_URL vacia): no se publica el pedido {}", order.getId());
            return;
        }
        try {
            Map<String, Object> event = new LinkedHashMap<>();
            event.put("orderId", order.getId());
            event.put("amount", order.getTotalAmount());
            event.put("customerEmail", order.getCustomerEmail());
            String body = mapper.writeValueAsString(event);

            sqs.sendMessage(SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(body)
                    .build());
            log.info("Pedido {} publicado en SQS: {}", order.getId(), body);
        } catch (Exception e) {
            // El pedido ya esta guardado: un fallo de la cola no debe romper la creacion.
            log.error("No se pudo publicar el pedido {} en SQS: {}", order.getId(), e.getMessage());
        }
    }
}
