package ma.eniad.configserver.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    // Inventory Configuration
    @Bean
    public Queue inventoryQueue() {
        return new Queue("queue.inventory");
    }
    @Bean
    public DirectExchange inventoryExchange() {
        return new DirectExchange("exchange.inventory");
    }
    @Bean
    public Binding inventoryBinding(Queue inventoryQueue, DirectExchange inventoryExchange) {
        return BindingBuilder.bind(inventoryQueue).to(inventoryExchange).with("inventory.key");
    }

    // Fanout Configuration
    @Bean
    public FanoutExchange fanoutExchange() {
        return new FanoutExchange("exchange.fanout");
    }
    @Bean
    public Binding fanoutInventoryBinding(FanoutExchange fanoutExchange, Queue inventoryQueue) {
        return BindingBuilder.bind(inventoryQueue).to(fanoutExchange);
    }
    @Bean
    public Binding fanoutEmailBinding(FanoutExchange fanoutExchange, Queue emailUserQueue) {
        return BindingBuilder.bind(emailUserQueue).to(fanoutExchange);
    }

    // Topic Configuration
    @Bean
    public Queue emailUserQueue() {
        return new Queue("queue.email.user");
    }
    @Bean
    public Queue emailAdminQueue() {
        return new Queue("queue.email.admin");
    }

    @Bean
    public TopicExchange emailTopicExchange() {
        return new TopicExchange("exchange.topic.email");
    }

    @Bean
    public Binding bindingUserQueue(Queue emailUserQueue, TopicExchange emailExchange) {
        return BindingBuilder.bind(emailUserQueue).to(emailExchange).with("email.role.user");
    }
    @Bean
    public Binding bindingAdminQueue(Queue emailAdminQueue, TopicExchange emailExchange) {
        return BindingBuilder.bind(emailAdminQueue).to(emailExchange).with("email.role.admin");
    }

    @Bean
    public Binding bindingUserQueue2(Queue emailUserQueue, TopicExchange emailExchange) {
        return BindingBuilder.bind(emailUserQueue).to(emailExchange).with("email.role.all.#");
    }
    @Bean
    public Binding bindingAdminQueue2(Queue emailAdminQueue, TopicExchange emailExchange) {
        return BindingBuilder.bind(emailAdminQueue).to(emailExchange).with("email.role.all.#");
    }

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin admin = new RabbitAdmin(connectionFactory);
        admin.setAutoStartup(true);
        admin.setIgnoreDeclarationExceptions(true);
        return admin;
    }
}
