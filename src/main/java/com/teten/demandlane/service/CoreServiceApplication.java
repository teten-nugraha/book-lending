package com.teten.demandlane.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
public class CoreServiceApplication {

  public static void main(String[] args) {

    SpringApplication.run(CoreServiceApplication.class, args);
  }
}
