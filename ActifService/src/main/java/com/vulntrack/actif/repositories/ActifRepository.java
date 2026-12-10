package com.vulntrack.actif.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vulntrack.actif.model.Actif;
import com.vulntrack.actif.model.Environnement;
import com.vulntrack.actif.model.TypeActif;

/**
 * JpaRepository<Actif, Long> fournit déjà : findAll, findById, save, deleteById, count, existsById...
 * Les méthodes ci-dessous sont des « requêtes dérivées » : Spring Data génère le SQL
 * à partir du NOM de la méthode (comme findByPrixBetween dans le TP Microcommerce).
 */
@Repository
public interface ActifRepository extends JpaRepository<Actif, Long> {

	// SELECT * FROM actif WHERE environnement = ?
	List<Actif> findByEnvironnement(Environnement environnement);

	// SELECT * FROM actif WHERE type = ?
	List<Actif> findByType(TypeActif type);

	// SELECT * FROM actif WHERE LOWER(nom) LIKE LOWER('%?%')
	List<Actif> findByNomContainingIgnoreCase(String nom);

	// SELECT COUNT(*) > 0 FROM actif WHERE nom = ?   -> sert à refuser les doublons
	boolean existsByNom(String nom);

	// Même chose, mais en ignorant l'actif en cours de modification (pour le PUT)
	boolean existsByNomAndIdNot(String nom, Long id);
}
