package io.giftandgo.techtest.candidate.billsullivan.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientTestConfiguration {

    @Value("${spring.gift-and-go.ipapi.client.protocol}")
    private String protocol;
    @Value("${spring.gift-and-go.ipapi.client.port}")
    private int port;
    @Value("${spring.gift-and-go.ipapi.client.domainname}")
    private String domainName;

    @Primary
    @Bean("restClientPrimary")
    public RestClient restClient() {
        return RestClient.create(this.protocol+"://"+this.domainName+":"+this.port);
    }
}