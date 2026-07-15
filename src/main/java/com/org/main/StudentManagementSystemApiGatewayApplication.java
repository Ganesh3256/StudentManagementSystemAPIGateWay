package com.org.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.org")
public class StudentManagementSystemApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(StudentManagementSystemApiGatewayApplication.class, args);
	}

}
