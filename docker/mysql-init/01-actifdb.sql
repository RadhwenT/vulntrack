-- =====================================================================
-- Execute AUTOMATIQUEMENT par l'image MySQL au PREMIER demarrage du conteneur
-- (dossier /docker-entrypoint-initdb.d), quand le volume de donnees est vide.
-- La table reprend exactement le schema genere par Hibernate pour l'entite Actif
-- (ddl-auto=update ne la recree pas, elle existe deja).
-- =====================================================================
CREATE DATABASE IF NOT EXISTS actifdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE actifdb;

CREATE TABLE IF NOT EXISTS actif (
  id BIGINT NOT NULL AUTO_INCREMENT,
  adresse_ip VARCHAR(255),
  date_mise_en_service DATE,
  environnement ENUM('PROD','TEST','DEV') NOT NULL,
  nom VARCHAR(255) NOT NULL,
  responsable VARCHAR(255),
  type ENUM('SERVEUR','POSTE','APPLICATION','RESEAU') NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_actif_nom (nom)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO actif (id, nom, type, adresse_ip, environnement, responsable, date_mise_en_service) VALUES
(1, 'srv-web-01', 'SERVEUR', '192.168.10.11', 'PROD', 'Équipe Infra', '2022-03-14'),
(2, 'srv-db-01', 'SERVEUR', '192.168.10.21', 'PROD', 'Équipe Infra', '2021-09-01'),
(3, 'app-rh-portail', 'APPLICATION', '192.168.20.5', 'PROD', 'Service RH', '2023-01-10'),
(4, 'app-facturation', 'APPLICATION', '192.168.20.8', 'TEST', 'Équipe Dev', '2024-06-03'),
(5, 'fw-principal', 'RESEAU', '192.168.1.1', 'PROD', 'Équipe Réseau', '2020-11-20'),
(6, 'switch-etage2', 'RESEAU', '192.168.1.12', 'PROD', 'Équipe Réseau', '2021-02-08'),
(7, 'poste-compta-03', 'POSTE', '192.168.30.43', 'PROD', 'Service Comptabilité', '2022-05-17'),
(8, 'poste-dev-07', 'POSTE', '192.168.40.57', 'DEV', 'Équipe Dev', '2025-02-02'),
(9, 'srv-test-ci', 'SERVEUR', '192.168.50.3', 'TEST', 'Équipe DevOps', '2024-09-12'),
(10, 'app-intranet', 'APPLICATION', '192.168.20.15', 'DEV', 'Équipe Dev', '2025-04-22');
