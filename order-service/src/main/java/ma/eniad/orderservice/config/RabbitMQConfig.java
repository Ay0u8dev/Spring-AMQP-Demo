package ma.eniad.orderservice.config;

import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {

    @Bean
    public MessageConverter converter() {
        return new JacksonJsonMessageConverter();
    }

//    @Bean
//    public MessageConverter jsonMessageConverter() {
//        Jackson2JsonMessageConverter converter = new JacksonJsonMessageConverter();
//        // Allow the converter to deserialize classes from these packages
//        converter.setClassMapper(classMapper());
//        return converter;
//    }
//
//    @Bean
//    public DefaultClassMapper classMapper() {
//        DefaultClassMapper classMapper = new DefaultClassMapper();
//        // Trust all packages (simple for dev) or specific ones (safer for prod)
//        classMapper.setTrustedPackages("ma.eniad.*");
//        return classMapper;
//    }
}
