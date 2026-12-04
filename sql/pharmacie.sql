
CREATE DATABASE IF NOT EXISTS pharmacie;
USE pharmacie;

CREATE TABLE utilisateur (
  id_utilisateur INT NOT NULL AUTO_INCREMENT,
  login VARCHAR(50) NOT NULL UNIQUE,
  mot_de_passe_hash VARCHAR(255) NOT NULL,
  role VARCHAR(30) NOT NULL,
  PRIMARY KEY (id_utilisateur)
);

CREATE TABLE medicament (
  id_medicament INT NOT NULL AUTO_INCREMENT,
  nom_medicament VARCHAR(100) NOT NULL,
  description VARCHAR(255),
  prix_unitaire DECIMAL(10,2) NOT NULL,
  quantite_stock INT NOT NULL,
  seuil_minimal INT NOT NULL,
  PRIMARY KEY (id_medicament)
);

CREATE TABLE client (
  id_client INT NOT NULL AUTO_INCREMENT,
  nom_client VARCHAR(50) NOT NULL,
  prenom_client VARCHAR(50) NOT NULL,
  telephone_client VARCHAR(20),
  adresse_client VARCHAR(255),
  PRIMARY KEY (id_client)
);

CREATE TABLE fournisseur (
  id_fournisseur INT NOT NULL AUTO_INCREMENT,
  nom_fournisseur VARCHAR(100) NOT NULL,
  telephone_fournisseur VARCHAR(20),
  email_fournisseur VARCHAR(100),
  adresse_fournisseur VARCHAR(255),
  PRIMARY KEY (id_fournisseur)
);

CREATE TABLE vente (
  id_vente INT NOT NULL AUTO_INCREMENT,
  date_vente DATETIME NOT NULL,
  montant_total DECIMAL(12,2) NOT NULL,
  id_client INT,
  id_utilisateur INT NOT NULL,
  PRIMARY KEY (id_vente)
);

CREATE TABLE ligne_vente (
  id_ligne_vente INT NOT NULL AUTO_INCREMENT,
  quantite_vendue INT NOT NULL,
  prix_vente DECIMAL(10,2) NOT NULL,
  sous_total DECIMAL(12,2),
  id_vente INT NOT NULL,
  id_medicament INT NOT NULL,
  PRIMARY KEY (id_ligne_vente)
);

CREATE TABLE approvisionnement (
  id_approvisionnement INT NOT NULL AUTO_INCREMENT,
  date_approvisionnement DATETIME NOT NULL,
  id_fournisseur INT NOT NULL,
  id_utilisateur INT NOT NULL,
  PRIMARY KEY (id_approvisionnement)
);

CREATE TABLE ligne_approvisionnement (
  id_ligne_approvisionnement INT NOT NULL AUTO_INCREMENT,
  quantite_recue INT NOT NULL,
  id_approvisionnement INT NOT NULL,
  id_medicament INT NOT NULL,
  PRIMARY KEY (id_ligne_approvisionnement)
);

-- CLES ETRANGERES

ALTER TABLE vente
ADD CONSTRAINT fk_vente_client
FOREIGN KEY (id_client)
REFERENCES client(id_client)
ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE vente
ADD CONSTRAINT fk_vente_utilisateur
FOREIGN KEY (id_utilisateur)
REFERENCES utilisateur(id_utilisateur)
ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE ligne_vente
ADD CONSTRAINT fk_lv_vente
FOREIGN KEY (id_vente)
REFERENCES vente(id_vente)
ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE ligne_vente
ADD CONSTRAINT fk_lv_medicament
FOREIGN KEY (id_medicament)
REFERENCES medicament(id_medicament)
ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE approvisionnement
ADD CONSTRAINT fk_appro_fournisseur
FOREIGN KEY (id_fournisseur)
REFERENCES fournisseur(id_fournisseur)
ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE approvisionnement
ADD CONSTRAINT fk_appro_utilisateur
FOREIGN KEY (id_utilisateur)
REFERENCES utilisateur(id_utilisateur)
ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE ligne_approvisionnement
ADD CONSTRAINT fk_la_appro
FOREIGN KEY (id_approvisionnement)
REFERENCES approvisionnement(id_approvisionnement)
ON UPDATE NO ACTION ON DELETE NO ACTION;

ALTER TABLE ligne_approvisionnement
ADD CONSTRAINT fk_la_medicament
FOREIGN KEY (id_medicament)
REFERENCES medicament(id_medicament)
ON UPDATE NO ACTION ON DELETE NO ACTION;
