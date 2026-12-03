-- =====================================================================
--  NotaFSS — Script de création de la base + jeu de données de test
--  Compatible MySQL 8 et MariaDB 10.4+ (XAMPP)
--  Exécution : mysql -u root < database/notafss.sql
--              (ou phpMyAdmin > Importer)
-- =====================================================================

SET NAMES utf8mb4;   -- accents (Réseaux, Génie logiciel) correctement enregistrés

DROP DATABASE IF EXISTS notafss;
CREATE DATABASE notafss CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE notafss;

-- ---------------------------------------------------------------------
-- Étudiants
-- ---------------------------------------------------------------------
CREATE TABLE etudiants (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    matricule  CHAR(8)      NOT NULL,
    nom        VARCHAR(60)  NOT NULL,
    prenom     VARCHAR(60)  NOT NULL,
    email      VARCHAR(120) NOT NULL,
    CONSTRAINT pk_etudiants       PRIMARY KEY (id),
    CONSTRAINT uq_etudiants_matr  UNIQUE (matricule),
    CONSTRAINT uq_etudiants_email UNIQUE (email)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Compétences (employabilité) : une matière alimente une seule compétence.
-- Une compétence transversale (ex. Anglais) est ignorée dans le score d'un stage.
-- ---------------------------------------------------------------------
CREATE TABLE competences (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    code         CHAR(4)     NOT NULL,
    nom          VARCHAR(60) NOT NULL,
    transversale BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_competences      PRIMARY KEY (id),
    CONSTRAINT uq_competences_code UNIQUE (code)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Matières (coefficient entre 1 et 5)
-- ---------------------------------------------------------------------
CREATE TABLE matieres (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        CHAR(6)      NOT NULL,
    nom         VARCHAR(80)  NOT NULL,
    coefficient DOUBLE       NOT NULL,
    competence_id BIGINT     NULL,
    CONSTRAINT pk_matieres      PRIMARY KEY (id),
    CONSTRAINT uq_matieres_code UNIQUE (code),
    CONSTRAINT ck_matieres_coef CHECK (coefficient BETWEEN 1 AND 5),
    CONSTRAINT fk_matieres_competence FOREIGN KEY (competence_id) REFERENCES competences (id) ON DELETE SET NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Notes : une seule note par couple (étudiant, matière), valeur 0..20
-- Supprimer un étudiant ou une matière supprime ses notes (CASCADE)
-- ---------------------------------------------------------------------
CREATE TABLE notes (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    etudiant_id BIGINT NOT NULL,
    matiere_id  BIGINT NOT NULL,
    valeur      DOUBLE NOT NULL,
    CONSTRAINT pk_notes              PRIMARY KEY (id),
    CONSTRAINT uq_notes_etu_mat      UNIQUE (etudiant_id, matiere_id),
    CONSTRAINT ck_notes_valeur       CHECK (valeur BETWEEN 0 AND 20),
    CONSTRAINT fk_notes_etudiant     FOREIGN KEY (etudiant_id) REFERENCES etudiants (id) ON DELETE CASCADE,
    CONSTRAINT fk_notes_matiere      FOREIGN KEY (matiere_id)  REFERENCES matieres (id)  ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Langues des étudiants (niveaux du Cadre européen commun de référence)
-- ---------------------------------------------------------------------
CREATE TABLE langues_etudiant (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    etudiant_id BIGINT      NOT NULL,
    langue      VARCHAR(30) NOT NULL,
    niveau      ENUM('A1','A2','B1','B2','C1','C2') NOT NULL,
    CONSTRAINT pk_langues            PRIMARY KEY (id),
    CONSTRAINT uq_langues_etu_langue UNIQUE (etudiant_id, langue),
    CONSTRAINT fk_langues_etudiant   FOREIGN KEY (etudiant_id) REFERENCES etudiants (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Certificats (référentiel) et certificats obtenus par les étudiants
-- ---------------------------------------------------------------------
CREATE TABLE certificats (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    code      VARCHAR(12)  NOT NULL,
    nom       VARCHAR(100) NOT NULL,
    organisme VARCHAR(60)  NOT NULL,
    CONSTRAINT pk_certificats      PRIMARY KEY (id),
    CONSTRAINT uq_certificats_code UNIQUE (code)
) ENGINE = InnoDB;

CREATE TABLE certificats_etudiant (
    id            BIGINT   NOT NULL AUTO_INCREMENT,
    etudiant_id   BIGINT   NOT NULL,
    certificat_id BIGINT   NOT NULL,
    annee         SMALLINT NULL,
    CONSTRAINT pk_cert_etu          PRIMARY KEY (id),
    CONSTRAINT uq_cert_etu          UNIQUE (etudiant_id, certificat_id),
    CONSTRAINT fk_cert_etu_etudiant FOREIGN KEY (etudiant_id)   REFERENCES etudiants (id)   ON DELETE CASCADE,
    CONSTRAINT fk_cert_etu_cert     FOREIGN KEY (certificat_id) REFERENCES certificats (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Offres de stage / d'emploi, critères pondérés (somme = 100, contrôlée
-- par l'application) et certificats valorisés (bonus de 0 à 10 points)
-- ---------------------------------------------------------------------
CREATE TABLE offres (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    reference  CHAR(12)     NOT NULL,
    titre      VARCHAR(120) NOT NULL,
    entreprise VARCHAR(80)  NOT NULL,
    type       ENUM('STAGE','EMPLOI') NOT NULL,
    places     INT          NOT NULL,
    langue     VARCHAR(30)  NULL,
    niveau_min ENUM('A1','A2','B1','B2','C1','C2') NULL,
    CONSTRAINT pk_offres     PRIMARY KEY (id),
    CONSTRAINT uq_offres_ref UNIQUE (reference),
    CONSTRAINT ck_offres_pl  CHECK (places >= 1)
) ENGINE = InnoDB;

CREATE TABLE criteres (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    offre_id      BIGINT NOT NULL,
    competence_id BIGINT NOT NULL,
    poids         INT    NOT NULL,
    CONSTRAINT pk_criteres          PRIMARY KEY (id),
    CONSTRAINT uq_criteres          UNIQUE (offre_id, competence_id),
    CONSTRAINT ck_criteres_poids    CHECK (poids BETWEEN 1 AND 100),
    CONSTRAINT fk_criteres_offre    FOREIGN KEY (offre_id)      REFERENCES offres (id)      ON DELETE CASCADE,
    CONSTRAINT fk_criteres_comp     FOREIGN KEY (competence_id) REFERENCES competences (id)
) ENGINE = InnoDB;

CREATE TABLE offre_certificats (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    offre_id      BIGINT NOT NULL,
    certificat_id BIGINT NOT NULL,
    bonus         DOUBLE NOT NULL,
    CONSTRAINT pk_offre_cert       PRIMARY KEY (id),
    CONSTRAINT uq_offre_cert       UNIQUE (offre_id, certificat_id),
    CONSTRAINT ck_offre_cert_bonus CHECK (bonus BETWEEN 0 AND 10),
    CONSTRAINT fk_offre_cert_offre FOREIGN KEY (offre_id)      REFERENCES offres (id)      ON DELETE CASCADE,
    CONSTRAINT fk_offre_cert_cert  FOREIGN KEY (certificat_id) REFERENCES certificats (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Jeu de données de test (LSI3)
-- ---------------------------------------------------------------------
INSERT INTO etudiants (matricule, nom, prenom, email) VALUES
  ('21301001', 'Essafi',    'Mohamed Yassine', 'yassine.essafi@fss.tn'),
  ('21301002', 'Salah',     'Ahmed',           'ahmed.salah@fss.tn'),
  ('21301003', 'Trabelsi',  'Sarra',           'sarra.trabelsi@fss.tn'),
  ('21301004', 'Gharbi',    'Youssef',         'youssef.gharbi@fss.tn'),
  ('21301005', 'Karray',    'Mariem',          'mariem.karray@fss.tn');

INSERT INTO competences (code, nom, transversale) VALUES
  ('JAVA', 'Programmation Java',          FALSE),
  ('XML',  'XML et services web',         FALSE),
  ('BD',   'Bases de données',            FALSE),
  ('RES',  'Réseaux',                     FALSE),
  ('GL',   'Génie logiciel',              FALSE),
  ('C',    'Programmation C',             FALSE),
  ('ANG',  'Anglais',                     TRUE);

-- competence_id : 1 JAVA, 2 XML, 3 BD, 4 RES, 5 GL, 6 C, 7 ANG
INSERT INTO matieres (code, nom, coefficient, competence_id) VALUES
  ('SOA301', 'Architecture SOA et services web', 3, 2),
  ('JEE302', 'Java EE',                          3, 1),
  ('BDA303', 'Bases de données avancées',        2, 3),
  ('RES304', 'Réseaux',                          2, 4),
  ('GLO306', 'Génie logiciel',                   2, 5),
  ('ANG305', 'Anglais',                          1, 7),
  ('PRG201', 'Programmation C',                  2, 6);

-- Notes : étudiants 1 à 4 admis (mentions variées), étudiante 5 en rattrapage,
--         matière GLO306 sans note pour l'étudiant 4 (cas « notes incomplètes »)
INSERT INTO notes (etudiant_id, matiere_id, valeur) VALUES
  (1, 1, 17), (1, 2, 16), (1, 3, 15), (1, 4, 14), (1, 5, 16), (1, 6, 18),
  (2, 1, 15), (2, 2, 13), (2, 3, 14), (2, 4, 12), (2, 5, 14), (2, 6, 16),
  (3, 1, 12), (3, 2, 11), (3, 3, 13), (3, 4, 10), (3, 5, 12), (3, 6, 15),
  (4, 1, 10), (4, 2, 11), (4, 3,  9), (4, 4, 12),             (4, 6, 13),
  (5, 1,  8), (5, 2,  7), (5, 3, 11), (5, 4,  6), (5, 5,  9), (5, 6, 12),
  (1, 7, 15), (2, 7, 14), (3, 7, 13), (4, 7, 12), (5, 7, 10);

-- ---------------------------------------------------------------------
-- Employabilité : langues, certificats, offres (entreprises fictives)
-- Résultat attendu pour OFF-2027-014 (stage, 2 places, Anglais >= B1) :
--   1 Essafi  85.8 RETENU      2 Salah   74.7 RETENU
--   3 Trabelsi 58.9 LISTE_ATTENTE   4 Gharbi 50.6 LISTE_ATTENTE (incomplet : pas de note GLO306)
--   5 Karray  ELIMINE (Anglais A2 < B1)
-- ---------------------------------------------------------------------
INSERT INTO langues_etudiant (etudiant_id, langue, niveau) VALUES
  (1, 'Anglais', 'B2'), (1, 'Français', 'C1'),
  (2, 'Anglais', 'B2'), (2, 'Français', 'B2'), (2, 'Allemand', 'A2'),
  (3, 'Anglais', 'B1'), (3, 'Français', 'C1'),
  (4, 'Anglais', 'B1'),
  (5, 'Anglais', 'A2'), (5, 'Français', 'B2');

INSERT INTO certificats (code, nom, organisme) VALUES
  ('ORA-JSE17', 'Oracle Certified Professional: Java SE 17 Developer', 'Oracle'),
  ('CCNA',      'Cisco Certified Network Associate',                   'Cisco'),
  ('TOEIC',     'TOEIC Listening and Reading',                         'ETS'),
  ('AWS-CCP',   'AWS Certified Cloud Practitioner',                    'Amazon Web Services'),
  ('PCAP',      'Certified Associate Python Programmer',               'OpenEDG Python Institute');

INSERT INTO certificats_etudiant (etudiant_id, certificat_id, annee) VALUES
  (1, 1, 2026), (1, 3, 2025),
  (2, 1, 2026), (2, 4, 2026),
  (3, 2, 2025),
  (4, 1, 2025),
  (5, 5, 2026);

INSERT INTO offres (reference, titre, entreprise, type, places, langue, niveau_min) VALUES
  ('OFF-2027-014', 'Stage d''été : Développeur Java / XML', 'NovaSoft Sfax',        'STAGE',  2, 'Anglais', 'B1'),
  ('OFF-2027-021', 'Développeur back-end Java',             'Atlas Digital Tunisie', 'EMPLOI', 1, 'Anglais', 'B2'),
  ('OFF-2027-030', 'Stage : Réseaux et systèmes',           'Sfax Telecom Lab',      'STAGE',  3, NULL,      NULL);

-- (offre_id, competence_id, poids) ; somme des poids = 100 par offre
INSERT INTO criteres (offre_id, competence_id, poids) VALUES
  (1, 1, 35), (1, 2, 30), (1, 3, 15), (1, 5, 10), (1, 7, 10),
  (2, 1, 40), (2, 3, 25), (2, 2, 15), (2, 5, 10), (2, 7, 10),
  (3, 4, 50), (3, 6, 30), (3, 7, 20);

INSERT INTO offre_certificats (offre_id, certificat_id, bonus) VALUES
  (1, 1, 5),
  (2, 1, 5), (2, 4, 3),
  (3, 2, 8);
