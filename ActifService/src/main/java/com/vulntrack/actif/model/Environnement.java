package com.vulntrack.actif.model;

/**
 * Environnement de l'actif.
 * Règle métier (étape 4) : une faille sur un actif en PROD doit être corrigée deux fois plus vite.
 */
public enum Environnement {
	PROD, TEST, DEV
}
