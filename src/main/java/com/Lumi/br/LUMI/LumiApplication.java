package com.Lumi.br.LUMI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LumiApplication {
    public static void main(String[] args) {
        SpringApplication.run(LumiApplication.class, args);
    }
}
