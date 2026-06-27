package com.cabbage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.cabbage"})
@MapperScan("com.cabbage.dal.mapper")
public class CabbageApplication {

    public static void main(String[] args) {
        SpringApplication.run(CabbageApplication.class, args);
    }
}
