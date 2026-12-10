package com.vulntrack.ProxyService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway (Spring Cloud Gateway, basé sur WebFlux = réactif, non bloquant).
 *
 * Point d'entrée UNIQUE de l'application : le client (Postman, front) appelle toujours
 * http://localhost:8083/..., et la Gateway route la requête vers le bon micro-service.
 * Elle demande l'adresse réelle du service à Eureka (lb:// = load balancing).
 *
 * Les routes sont définies dans le Config Server : MyConfig/ProxyService.properties.
 */
@EnableDiscoveryClient // s'enregistre dans Eureka et peut interroger l'annuaire
@SpringBootApplication
public class ProxyServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProxyServiceApplication.class, args);
	}

}
