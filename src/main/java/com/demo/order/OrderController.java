package com.demo.order;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@RestController
@RequestMapping("/api")
public class OrderController {
  private final RestClient rest = RestClient.create();
  @Value("${customer.service.url:}") private String customerServiceUrl;

  @GetMapping("/orders/{id}")
  public Map<String,Object> getOrder(@PathVariable String id) {
    return Map.of("orderId", id, "customerId", "CUST-101", "item", "Laptop",
      "amount", 75000, "status", "CREATED", "service", "order-service");
  }

  // Optional link to the already deployed first service. Configure its base URL and
  // ensure that it exposes /actuator/health before enabling this check.
  @GetMapping("/dependency-check")
  public Map<String,Object> dependencyCheck() {
    if (customerServiceUrl == null || customerServiceUrl.isBlank())
      return Map.of("customerService", "NOT_CONFIGURED", "hint", "Set CUSTOMER_SERVICE_URL");
    try {
      Object health = rest.get().uri(customerServiceUrl.replaceAll("/+$","") + "/actuator/health")
        .retrieve().body(Object.class);
      return Map.of("customerService", "UP", "response", String.valueOf(health));
    } catch (RestClientException ex) {
      return Map.of("customerService", "DOWN", "error", ex.getMessage());
    }
  }
}
