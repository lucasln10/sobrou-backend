package com.projeto.config.rabbitmq.queue;

import com.projeto.config.rabbitmq.TransactionsRabbitMQConfig;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransactionsRabbitMQQueue {

    @Value("${rabbitmq.queue.transactions}")
    private String queue;
    @Value("${rabbitmq.exchange.transactions}")
    private String exchange;
    @Value(("${rabbitmq.direct.transactions}"))
    private String direct;

    private final TransactionsRabbitMQConfig doneRabbitMQConfig;

    public TransactionsRabbitMQQueue(TransactionsRabbitMQConfig doneRabbitMQConfig) {
        this.doneRabbitMQConfig = doneRabbitMQConfig;
    }

//    @PostConstruct
//    public void init(){
//        this.doneRabbitMQConfig.addQueue(queue, exchange, direct);
//    }
}
