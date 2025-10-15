package com.seckill.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String SECKILL_QUEUE = "seckill.queue";
    public static final String SECKILL_DELAY_QUEUE = "seckill.delay.queue";
    public static final String DEAD_LETTER_EXCHANGE = "seckill.dead.letter.exchange";
    public static final String DEAD_LETTER_ROUTING_KEY = "seckill.dead.letter.routing.key";

    // 普通队列
    @Bean
    public Queue seckillQueue() {
        return new Queue(SECKILL_QUEUE, true);
    }

    // 死信交换机
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE);
    }

    // 延迟队列（设置TTL和死信交换机）
    @Bean
    public Queue delayQueue() {
        return QueueBuilder.durable("seckill.delay.queue")
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", "seckill.delay.process")
                .build();
    }

    @Bean
    public Queue processQueue() {
        return new Queue("seckill.delay.process");
    }

    @Bean
    public Binding delayBinding() {
        return BindingBuilder.bind(delayQueue())
                .to(exchange())
                .with("seckill.delay");
    }

    private DirectExchange exchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE);
    }

    // 绑定死信交换机和普通队列
    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(seckillQueue())
                .to(deadLetterExchange())
                .with(DEAD_LETTER_ROUTING_KEY);
    }
}