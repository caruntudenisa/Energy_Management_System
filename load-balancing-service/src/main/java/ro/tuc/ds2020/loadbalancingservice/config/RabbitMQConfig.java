package ro.tuc.ds2020.loadbalancingservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue deviceDataQueue() {
        return new Queue("device_data_queue", true);
    }

    @Bean
    public Queue monitoringQueue1() {
        return new Queue("monitoring_queue_1", true);
    }

    @Bean
    public Queue monitoringQueue2() {
        return new Queue("monitoring_queue_2", true);
    }
}
