package ro.tuc.ds2020.loadbalancingservice.service;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class LoadBalancerService {

    private final RabbitTemplate rabbitTemplate;
    private final AtomicInteger counter = new AtomicInteger(0);
    private final String[] queues = {"monitoring_queue_1", "monitoring_queue_2"};

    public LoadBalancerService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "device_data_queue")
    public void distributeMessage(String message) {
        int index = Math.abs(counter.getAndIncrement() % queues.length);
        String targetQueue = queues[index];
        
        System.out.println("Forwarding to " + targetQueue + ": " + message);
        rabbitTemplate.convertAndSend(targetQueue, message);
    }
}
