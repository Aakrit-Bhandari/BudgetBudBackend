package service.rabbitMQ;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SummaryRabbitConfig {
    public static final String EXCHANGE  = "budgetbud.summary.exchange";
    public static final String SUMMARY_QUEUE = "budgetbud.summary.queue";
    public static final String SUMMARY_ROUTING_KEY = "budgetbud.summary.routingkey";

    public static final String DLQ = "budgetbud.summary.dlq";
    public static final String DLQ_ROUTING_KEY = "budgetbud.summary.dlqroutingkey";

    @Bean
    public DirectExchange summaryExchange() {
        return new DirectExchange(EXCHANGE,true,false);
    }

    @Bean
    public Queue dailySummaryQueue(){
        return QueueBuilder.durable(SUMMARY_QUEUE)
                .withArgument("x-dead-letter-exchange",EXCHANGE)
                .withArgument("x-dead-letter-routing-key",DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue dailySummaryDLQ(){
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    public Binding summaryBinding(Queue dailySummaryQueue, DirectExchange summaryExchange){
        return BindingBuilder.bind(dailySummaryQueue)
                .to(summaryExchange)
                .with(SUMMARY_ROUTING_KEY);
    }

    @Bean
    public Binding dlqBinding(Queue dailySummaryDLQ, DirectExchange summaryExchange){
        return BindingBuilder.bind(dailySummaryDLQ)
                .to(summaryExchange)
                .with(DLQ_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter(){
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter jsonMessageConverter){
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }
}
