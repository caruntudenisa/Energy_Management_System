package ro.tuc.ds2020.chatservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String CHAT_MESSAGES_QUEUE = "chat_messages_queue";
    public static final String CHAT_REPLIES_QUEUE = "chat_replies_queue";

    @Bean
    public Queue chatMessagesQueue() {
        // creez coada unde vin mesajele de la useri
        // true = durable (daca pica serverul de rabbit, coada ramane)
        return new Queue(CHAT_MESSAGES_QUEUE, true);
    }

    @Bean
    public Queue chatRepliesQueue() {
        // creez coada unde pun raspunsurile (de la admin sau robot)
        return new Queue(CHAT_REPLIES_QUEUE, true);
    }

    @Bean
    public org.springframework.amqp.support.converter.MessageConverter jsonMessageConverter() {
        // asta e vital: imi transforma automat obiectele Java in JSON cand trimit
        // si din JSON in obiecte cand primesc. Fara asta trebuia sa fac manual parsing.
        return new org.springframework.amqp.support.converter.Jackson2JsonMessageConverter();
    }

    @Bean("jsonRabbitListenerContainerFactory")
    public org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory jsonRabbitListenerContainerFactory(org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory) {
        // aici configurez "ascultatorul" sa foloseasca convertorul de mai sus
        org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory factory = new org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        return factory;
    }
}
