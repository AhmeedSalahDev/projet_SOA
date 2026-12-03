CREATE TABLE offres (
    id         BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    reference  CHAR(12) NOT NULL UNIQUE,                 -- OFF-2027-014
    type       ENUM('STAGE','EMPLOI') NOT NULL,
    places     INT NOT NULL CHECK (places >= 1),
    langue     VARCHAR(30) NULL,
    niveau_min ENUM('A1','A2','B1','B2','C1','C2') NULL
);
CREATE TABLE criteres (
    offre_id      BIGINT NOT NULL,
    competence_id BIGINT NOT NULL,
    poids         INT NOT NULL CHECK (poids BETWEEN 1 AND 100),
    UNIQUE (offre_id, competence_id),
    FOREIGN KEY (offre_id) REFERENCES offres (id) ON DELETE CASCADE,
    FOREIGN KEY (competence_id) REFERENCES competences (id)
);
