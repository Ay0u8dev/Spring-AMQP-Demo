package ma.eniad.emailingservice.service;

import ma.eniad.emailingservice.Dto.OrderDto;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class EmailConsumer {
    @RabbitListener(queues = "queue.email.user")
    public void ConsumeUserRoleMsg(OrderDto orderDto) {
        System.out.println("User Email : " + orderDto);
    }

    @RabbitListener(queues = "queue.email.admin")
    public void ConsumeAdminRoleMsg(OrderDto orderDto) {
        System.out.println("Admin Email : " + orderDto);
    }
}
