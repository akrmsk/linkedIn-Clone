package com.codingshuttle.linkedInProject.ConnectionsService.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic connectionRequestedTopic(){
        return new NewTopic("connection-requested-topic",3,(short)1);
    }
    @Bean
    public NewTopic connectionAcceptedTopic(){
        return new NewTopic("connection-accepted-topic",3,(short)1);
    }
}
