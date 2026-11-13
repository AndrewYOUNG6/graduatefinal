package com.stylelab;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@MapperScan("com.stylelab.mapper") @SpringBootApplication @EnableScheduling
public class StyleLabApplication { public static void main(String[] args) { SpringApplication.run(StyleLabApplication.class, args); } }
