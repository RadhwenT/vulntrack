package com.vulntrack.vulnerabilite.dto;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client OpenFeign vers ActifService (nom Eureka : "ActifService").
 * Feign génère l'implémentation : appeler actifParId(5) envoie réellement
 * GET http://<adresse donnée par Eureka>/api/actifs/5 et convertit le JSON en ActifDto.
 *
 * Si ActifService répond 404, Feign lance FeignException.NotFound (attrapée dans le controller).
 */
@FeignClient(name = "ActifService")
public interface ActifClient {

	@GetMapping("/api/actifs/{id}")
	ActifDto actifParId(@PathVariable("id") Long id);
}
