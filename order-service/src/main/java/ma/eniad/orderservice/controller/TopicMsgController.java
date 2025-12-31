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
public class TopicMsgController {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @PostMapping("/sendUserEmail")
    public ResponseEntity<?> sendUserEmail(@RequestBody OrderDto orderDto) {
        rabbitTemplate.convertAndSend("exchange.topic.email", "email.role.user", orderDto);
        return ResponseEntity.ok("Email sent successfully");
    }

    @PostMapping("/sendAdminEmail")
    public ResponseEntity<?> sendAdminEmail(@RequestBody OrderDto orderDto) {
        rabbitTemplate.convertAndSend("exchange.topic.email", "email.role.admin", orderDto);
        return ResponseEntity.ok("Email sent successfully");
    }

    @PostMapping("/sendEmailToAllRoles")
    public ResponseEntity<?> sendAllRolesEmail(@RequestBody OrderDto orderDto) {
        rabbitTemplate.convertAndSend("exchange.topic.email", "email.role.all", orderDto);
        return ResponseEntity.ok("Email sent successfully");
    }
}
