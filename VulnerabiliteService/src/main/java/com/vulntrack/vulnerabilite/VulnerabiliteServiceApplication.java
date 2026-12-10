package com.vulntrack.vulnerabilite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * VulnerabiliteService : micro-service métier côté « n » de la relation 1-n.
 * Chaque vulnérabilité (faille CVE) appartient à UN actif, référencé par son id (actifId).
 * Base de données : MongoDB (NoSQL, orientée documents).
 */
@EnableFeignClients      // active OpenFeign (utilisé à l'étape 4 pour appeler ActifService)
@EnableDiscoveryClient   // s'enregistre dans Eureka sous le nom VULNERABILITESERVICE
@SpringBootApplication
public class VulnerabiliteServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VulnerabiliteServiceApplication.class, args);
	}

}
