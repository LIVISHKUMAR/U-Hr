package com.uhr.separation;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
@SpringBootApplication
@EnableDiscoveryClient
public class SeparationServiceApplication {
  public static void main(String[] args) { SpringApplication.run(SeparationServiceApplication.class, args); }
}
