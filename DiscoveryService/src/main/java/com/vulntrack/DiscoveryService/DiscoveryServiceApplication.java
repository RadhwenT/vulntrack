package com.vulntrack.DiscoveryService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka Server : annuaire des micro-services (Service Registry).
 *
 * - Enregistrement : au démarrage, chaque micro-service s'inscrit auprès d'Eureka
 *   avec son nom (spring.application.name), son adresse IP et son port.
 * - Heartbeat : chaque service envoie un signal toutes les 30 s pour dire qu'il est vivant.
 * - Découverte : OpenFeign et la Gateway demandent à Eureka « où est ActifService ? »
 *   au lieu d'écrire http://localhost:8081 en dur dans le code.
 *
 * Tableau de bord : http://localhost:8761
 */
@EnableEurekaServer // transforme cette application en serveur Eureka
@SpringBootApplication
public class DiscoveryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(DiscoveryServiceApplication.class, args);
	}

}
