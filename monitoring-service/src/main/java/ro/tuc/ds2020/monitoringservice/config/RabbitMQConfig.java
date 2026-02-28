package ro.tuc.ds2020.monitoringservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @org.springframework.beans.factory.annotation.Value("${queue.name:sensor_data_queue}")
    private String queueName;

    @Bean
    public Queue sensorDataQueue() {
        return new Queue(queueName, true); // daca nu as avea clasa asta, simulatorul da eroare sau mesajele se pierd
    }
    //vin mai multe mesaje aici, e simulatorul unui senzor ce trimite date constant
    //asemanator cu un contor real
    @Bean
    public Queue syncQueue() {
        return new Queue("sync_queue", true);//verifica existenta mesajelor
    }
    //aici vin doar mesajele critice (create, delete etc si sunt mai putine)
    //se proceseaza rapid 
    //le separam pentru eficienta, pentru a nu se bloca amandoua

    @Bean
    public Queue overconsumptionQueue() {
        return new Queue("overconsumption_queue", true);
    }
}
