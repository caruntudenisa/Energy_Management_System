package ro.tuc.ds2020.deviceservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue syncQueue() { //pot crea coada daca nu exista
        return new Queue("sync_queue", true);
    }
}
