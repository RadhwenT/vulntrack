package com.vulntrack.actif;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * ActifService : micro-service métier côté « 1 » de la relation 1-n.
 * Un actif (serveur, poste, application, équipement réseau) peut avoir N vulnérabilités,
 * gérées par l'autre micro-service (VulnerabiliteService, base MongoDB).
 */
@EnableFeignClients      // active OpenFeign (utilisé à l'étape 4 pour appeler VulnerabiliteService)
@EnableDiscoveryClient   // s'enregistre dans Eureka sous le nom ACTIFSERVICE
@SpringBootApplication
public class ActifServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ActifServiceApplication.class, args);
	}

}
