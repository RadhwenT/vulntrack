package com.vulntrack.configservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Config Server : centralise la configuration de tous les micro-services.
 *
 * Au démarrage, chaque micro-service (client) demande sa configuration au Config Server
 * via l'URL http://localhost:8888/{spring.application.name}/default.
 * Le Config Server lit alors le fichier MyConfig/{spring.application.name}.properties
 * (+ MyConfig/application.properties, commun à tous) dans le dépôt Git local.
 *
 * Intérêt : modifier une config (BD, port, URL Eureka...) sans toucher au code des services.
 */
@EnableConfigServer // active le serveur de configuration Spring Cloud
@SpringBootApplication
public class ConfigServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConfigServiceApplication.class, args);
	}

}
