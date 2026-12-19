package com.example.logviewer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.example.logviewer.config.LogStreamProperties;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(LogStreamProperties.class)
public class LogviewerApplication {

	public static void main(String[] args) {
		SpringApplication.run(LogviewerApplication.class, args);
	}

}
