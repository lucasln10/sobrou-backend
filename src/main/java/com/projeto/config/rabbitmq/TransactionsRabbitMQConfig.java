package com.projeto.config.rabbitmq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransactionsRabbitMQConfig {

    private static final Logger log = LoggerFactory.getLogger(TransactionsRabbitMQConfig.class);
    private final AmqpAdmin amqpAdmin;

    public TransactionsRabbitMQConfig(AmqpAdmin amqpAdmin) {
        this.amqpAdmin = amqpAdmin;
    }

    private Queue queue(String name){
        return new Queue(name, true, true, false);
    }

    private DirectExchange exchange(String exchange){
        return new DirectExchange(exchange);
    }

    private Binding bindingBetweenQueueAndExchange(Queue queue, DirectExchange exchange, String direct) {
        return BindingBuilder.bind(queue).to(exchange).with(direct);
    }

    public void addQueue(String nameQueue, String nameExchange, String direct){
        Queue queue = this.queue(nameQueue);
        DirectExchange exchange = this.exchange(nameExchange);
        Binding binding = this.bindingBetweenQueueAndExchange(queue, exchange, direct);

        log.info("queue {} exchange {} binding {}", queue, exchange, binding);
        this.amqpAdmin.declareQueue(queue);
        this.amqpAdmin.declareExchange(exchange);
        this.amqpAdmin.declareBinding(binding);
    }
}
