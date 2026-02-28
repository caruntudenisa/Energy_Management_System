package ro.tuc.ds2020.userservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue syncQueue() {
        return new Queue("sync_queue", true); //true pentru ca coada sa existe chiar daca nu sunt mesaje
        //daca nu exista coada, o face automat
    }
}
