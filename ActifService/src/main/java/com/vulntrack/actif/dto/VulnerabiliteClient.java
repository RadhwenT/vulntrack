package com.vulntrack.actif.dto;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client OpenFeign vers VulnerabiliteService (même principe que ProductClient dans le TP Commande).
 *
 * On écrit seulement une INTERFACE : Feign génère l'implémentation au démarrage
 * (grâce à @EnableFeignClients sur la classe principale).
 *
 * name = "VulnerabiliteService" : nom du service dans Eureka. Feign demande à Eureka
 * l'adresse réelle (localhost:8082) : aucune URL n'est écrite en dur.
 * Les méthodes recopient la signature des endpoints du controller distant.
 */
@FeignClient(name = "VulnerabiliteService")
public interface VulnerabiliteClient {

	// Appelle GET http://VulnerabiliteService/api/vulnerabilites/actif/{actifId}
	@GetMapping("/api/vulnerabilites/actif/{actifId}")
	List<VulnerabiliteDto> vulnerabilitesDeLActif(@PathVariable("actifId") Long actifId);

	// Appelle GET http://VulnerabiliteService/api/vulnerabilites/actif/{actifId}/non-corrigees/count
	@GetMapping("/api/vulnerabilites/actif/{actifId}/non-corrigees/count")
	long nombreNonCorrigees(@PathVariable("actifId") Long actifId);

	// Appelle DELETE http://VulnerabiliteService/api/vulnerabilites/actif/{actifId}/corrigees
	// (suppression en cascade de l'historique ; renvoie le nombre de failles supprimées)
	@DeleteMapping("/api/vulnerabilites/actif/{actifId}/corrigees")
	long supprimerHistoriqueCorrigees(@PathVariable("actifId") Long actifId);
}
