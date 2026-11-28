package com.uninter.ads.back_end;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackEndApplication {

	public static void main(String[] args) {
		//System.out.println("server.servlet.context-path: " + System.getProperty("server.servlet.context-path"));
		System.out.println("######################################################################################################################################################");
		System.out.println(" -> API em Spring desenvolvida para discplina de 'Projeto: Desenvolvimento Back-end', do curso de Análise e desenvolvimento de sistemas / Uninter.");
		System.out.println(" -> Acesse 'http://localhost:8080/api/swagger-ui/index.html' para ver a documentação");
		System.out.println("######################################################################################################################################################");
		SpringApplication.run(BackEndApplication.class, args);
	}

}
