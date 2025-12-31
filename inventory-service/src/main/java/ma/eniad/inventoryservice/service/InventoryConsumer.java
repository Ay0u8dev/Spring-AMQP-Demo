package ma.eniad.inventoryservice.service;

import ma.eniad.inventoryservice.Dto.OrderDto;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class InventoryConsumer {
    @RabbitListener(queues = "queue.inventory")
    public void ConsumeMessage(OrderDto orderDto){
        System.out.println("Inventory Service : " + orderDto);
    }
}
