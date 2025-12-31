package ma.eniad.configserver.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class RabbitAdminInitializer implements SmartInitializingSingleton {

    private static final Logger log = LoggerFactory.getLogger(RabbitAdminInitializer.class);
    private final RabbitAdmin rabbitAdmin;

    public RabbitAdminInitializer(RabbitAdmin rabbitAdmin) {
        this.rabbitAdmin = rabbitAdmin;
    }

    @Override
    public void afterSingletonsInstantiated() {
        try {
            log.debug("Initializing RabbitAdmin after singletons instantiated");
            rabbitAdmin.initialize();
        } catch (Exception e) {
            log.warn("RabbitAdmin initialization failed", e);
        }
    }

}