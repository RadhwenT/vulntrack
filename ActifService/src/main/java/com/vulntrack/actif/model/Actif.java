package com.vulntrack.actif.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Entité JPA : chaque objet Actif = une ligne de la table "actif" dans MySQL.
 *
 * Relation 1-n avec Vulnerabilite : il n'y a PAS de @OneToMany ici, car les vulnérabilités
 * sont stockées dans une AUTRE base (MongoDB) gérée par un AUTRE micro-service.
 * Le lien se fait par l'id : chaque vulnérabilité contient le champ "actifId".
 */
@Entity
public class Actif {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO_INCREMENT de MySQL
	private Long id;

	@NotBlank(message = "Le nom de l'actif est obligatoire")
	@Column(unique = true, nullable = false) // deux actifs ne peuvent pas avoir le même nom
	private String nom; // ex. srv-web-01

	@NotNull(message = "Le type est obligatoire")
	@Enumerated(EnumType.STRING) // stocke "SERVEUR" en base au lieu de 0 (plus lisible)
	private TypeActif type;

	// Format IPv4 simple : 4 nombres de 1 à 3 chiffres séparés par des points
	@Pattern(regexp = "^(\\d{1,3}\\.){3}\\d{1,3}$", message = "Adresse IP invalide (ex. 192.168.1.10)")
	private String adresseIp;

	@NotNull(message = "L'environnement est obligatoire")
	@Enumerated(EnumType.STRING)
	private Environnement environnement;

	private String responsable;

	private LocalDate dateMiseEnService;

	// Constructeur vide obligatoire pour JPA (Hibernate crée les objets par réflexion)
	public Actif() {
		super();
	}

	public Actif(String nom, TypeActif type, String adresseIp, Environnement environnement, String responsable,
			LocalDate dateMiseEnService) {
		super();
		this.nom = nom;
		this.type = type;
		this.adresseIp = adresseIp;
		this.environnement = environnement;
		this.responsable = responsable;
		this.dateMiseEnService = dateMiseEnService;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public TypeActif getType() {
		return type;
	}

	public void setType(TypeActif type) {
		this.type = type;
	}

	public String getAdresseIp() {
		return adresseIp;
	}

	public void setAdresseIp(String adresseIp) {
		this.adresseIp = adresseIp;
	}

	public Environnement getEnvironnement() {
		return environnement;
	}

	public void setEnvironnement(Environnement environnement) {
		this.environnement = environnement;
	}

	public String getResponsable() {
		return responsable;
	}

	public void setResponsable(String responsable) {
		this.responsable = responsable;
	}

	public LocalDate getDateMiseEnService() {
		return dateMiseEnService;
	}

	public void setDateMiseEnService(LocalDate dateMiseEnService) {
		this.dateMiseEnService = dateMiseEnService;
	}

}
