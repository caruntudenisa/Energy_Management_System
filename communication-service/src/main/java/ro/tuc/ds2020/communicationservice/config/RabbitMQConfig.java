package ro.tuc.ds2020.communicationservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String OVERCONSUMPTION_QUEUE = "overconsumption_queue";
    public static final String CHAT_MESSAGES_QUEUE = "chat_messages_queue";
    public static final String CHAT_REPLIES_QUEUE = "chat_replies_queue";

    @Bean
    public Queue overconsumptionQueue() {
        return new Queue(OVERCONSUMPTION_QUEUE, true);
    }

    @Bean
    public Queue chatMessagesQueue() {
        return new Queue(CHAT_MESSAGES_QUEUE, true);
    }

    @Bean
    public Queue chatRepliesQueue() {
        return new Queue(CHAT_REPLIES_QUEUE, true);
    }

    @Bean
    public org.springframework.amqp.support.converter.MessageConverter jsonMessageConverter() {
        org.springframework.amqp.support.converter.Jackson2JsonMessageConverter converter = new org.springframework.amqp.support.converter.Jackson2JsonMessageConverter();
        org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper typeMapper = new org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper();
        typeMapper.setTrustedPackages("*");
        java.util.Map<String, Class<?>> idClassMapping = new java.util.HashMap<>();
        idClassMapping.put("ro.tuc.ds2020.chatservice.dto.ChatMessageDTO", ro.tuc.ds2020.communicationservice.dto.ChatMessageDTO.class);
        idClassMapping.put("ro.tuc.ds2020.monitoringservice.dto.OverconsumptionDTO", ro.tuc.ds2020.communicationservice.dto.OverconsumptionDTO.class);
        typeMapper.setIdClassMapping(idClassMapping);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

    @Bean
    public org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory) {
        org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory factory = new org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        return factory;
    }
}
