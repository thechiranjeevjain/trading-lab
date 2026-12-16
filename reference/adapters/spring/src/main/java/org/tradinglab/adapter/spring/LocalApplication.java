package org.tradinglab.adapter.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.tradinglab.concurrency.SingleWriter;

@SpringBootApplication
public class LocalApplication {
    public static void main(String[] args) {
        SpringApplication.run(LocalApplication.class,args);
    }

    @Bean(destroyMethod = "close")
    SingleWriter.Engine venueWriter() {
        return new SingleWriter.Engine(32);
    }

    @Bean(destroyMethod = "close")
    SingleWriter.Engine bankWriter() {
        return new SingleWriter.Engine(16);
    }
}
