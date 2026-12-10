package com.miso.eoims.auth_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AuthServiceApplication {

	public static void main(String[] args) {
        System.out.println("PRIVATE KEY PATH: " +
                System.getenv("JWT_PRIVATE_KEY_PATH"));

        System.out.println("PUBLIC KEY PATH: " +
                System.getenv("JWT_PUBLIC_KEY_PATH"));
		SpringApplication.run(AuthServiceApplication.class, args);
	}

}
