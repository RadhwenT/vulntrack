package com.vulntrack.vulnerabilite.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.vulntrack.vulnerabilite.model.Gravite;
import com.vulntrack.vulnerabilite.model.Statut;
import com.vulntrack.vulnerabilite.model.Vulnerabilite;

/**
 * MongoRepository<Vulnerabilite, String> : même principe que JpaRepository
 * (findAll, findById, save, deleteById...), mais Spring Data génère des requêtes MongoDB
 * au lieu de SQL. Les requêtes dérivées s'écrivent exactement de la même façon.
 */
@Repository
public interface VulnerabiliteRepository extends MongoRepository<Vulnerabilite, String> {

	// Toutes les vulnérabilités d'un actif = le côté "n" de la relation 1-n
	// MongoDB : db.vulnerabilites.find({ actifId: ? })
	List<Vulnerabilite> findByActifId(Long actifId);

	List<Vulnerabilite> findByStatut(Statut statut);

	List<Vulnerabilite> findByGravite(Gravite gravite);

	// En retard : pas corrigée ET date limite dépassée
	// db.vulnerabilites.find({ statut: { $ne: "CORRIGEE" }, dateLimiteCorrection: { $lt: ? } })
	List<Vulnerabilite> findByStatutNotAndDateLimiteCorrectionBefore(Statut statut, LocalDate date);

	// Règle "pas deux fois la même CVE non corrigée sur le même actif"
	boolean existsByActifIdAndCveIdAndStatutNot(Long actifId, String cveId, Statut statut);

	// Nombre de failles non corrigées d'un actif (servira à ActifService à l'étape 4)
	long countByActifIdAndStatutNot(Long actifId, Statut statut);

	// Suppression dérivée : supprime les failles d'un actif ayant un statut donné
	// et renvoie le nombre de documents supprimés (cascade appelée par ActifService)
	long deleteByActifIdAndStatut(Long actifId, Statut statut);
}
