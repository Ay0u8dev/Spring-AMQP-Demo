package ma.eniad.orderservice.controller;

import ma.eniad.orderservice.dto.OrderDto;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class DirectMsgController {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @PostMapping("/sendInventory")
    public ResponseEntity<?> sendInventory(@RequestBody OrderDto orderDto) {
        rabbitTemplate.convertAndSend("exchange.inventory", "inventory.key", orderDto);
        return ResponseEntity.ok("Inventory updated successfully");
    }
}
