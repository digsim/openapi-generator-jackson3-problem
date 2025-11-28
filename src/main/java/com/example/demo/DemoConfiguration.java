package com.example.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.server.servlet.context.ServletComponentScan; // Spring Boot 4.x
//import org.springframework.boot.web.servlet.ServletComponentScan; // Spring Boot 3.x
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan
@ServletComponentScan
@RequiredArgsConstructor
public class DemoConfiguration{

}