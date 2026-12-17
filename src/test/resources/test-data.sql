-- EcoReno Test Data (FULL REBUILD)
-- Drops all tables, recreates schema, and inserts complete dataset.
-- Run against a fresh SQLite DB: sqlite3 target/ecoreno-test.db < test-data.sql
-- Then run Spring Boot tests (ddl-auto=update will not recreate tables; CommandLineRunner will skip).

-- Drop all tables (main + sequences + Envers audit)
DROP TABLE IF EXISTS HTE_project;
DROP TABLE IF EXISTS HTE_employe;
DROP TABLE IF EXISTS HTE_client;
DROP TABLE IF EXISTS project;
DROP TABLE IF EXISTS employe;
DROP TABLE IF EXISTS client;
DROP TABLE IF EXISTS project_seq;
DROP TABLE IF EXISTS employe_seq;
DROP TABLE IF EXISTS client_seq;

-- Create tables matching Hibernate schema exactly
CREATE TABLE client (
    id BIGINT NOT NULL,
    adresse_logement VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    nom VARCHAR(255) NOT NULL,
    telephone VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE employe (
    id BIGINT NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    nom VARCHAR(255) NOT NULL,
    role TINYINT NOT NULL CHECK (role BETWEEN 0 AND 1),
    PRIMARY KEY (id)
);

CREATE TABLE project (
    id BIGINT NOT NULL,
    budget FLOAT NOT NULL,
    date_creation TIMESTAMP,
    date_maj TIMESTAMP,
    description VARCHAR(255) NOT NULL,
    impact VARCHAR(255),
    name VARCHAR(255) NOT NULL UNIQUE,
    status VARCHAR(255) NOT NULL,
    type_renovation TINYINT NOT NULL CHECK (type_renovation BETWEEN 0 AND 4),
    client_id BIGINT NOT NULL,
    employe_id BIGINT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE client_seq (next_val BIGINT);
CREATE TABLE employe_seq (next_val BIGINT);
CREATE TABLE project_seq (next_val BIGINT);

-- Envers audit tables (Hibernate Envers)
CREATE TABLE HTE_client (
    rn_ INTEGER NOT NULL,
    id BIGINT,
    hib_sess_id CHAR(36) NOT NULL,
    adresseLogement VARCHAR(255),
    email VARCHAR(255),
    nom VARCHAR(255),
    telephone VARCHAR(255),
    PRIMARY KEY (rn_, hib_sess_id)
);

CREATE TABLE HTE_employe (
    rn_ INTEGER NOT NULL,
    role TINYINT,
    id BIGINT,
    hib_sess_id CHAR(36) NOT NULL,
    email VARCHAR(255),
    motDePasse VARCHAR(255),
    nom VARCHAR(255),
    PRIMARY KEY (rn_, hib_sess_id)
);

CREATE TABLE HTE_project (
    rn_ INTEGER NOT NULL,
    status VARCHAR(255),
    typeRenovation TINYINT,
    budget FLOAT,
    client_id BIGINT,
    dateCreation TIMESTAMP,
    dateMaj TIMESTAMP,
    employe_id BIGINT,
    id BIGINT,
    hib_sess_id CHAR(36) NOT NULL,
    description VARCHAR(255),
    impact VARCHAR(255),
    name VARCHAR(255),
    PRIMARY KEY (rn_, hib_sess_id)
);

-- Initialize sequences (next_val > max explicit ID used)
INSERT INTO client_seq (next_val) VALUES (7);     -- clients 1..6
INSERT INTO employe_seq (next_val) VALUES (3);    -- employes 1..2
INSERT INTO project_seq (next_val) VALUES (116);  -- projects 1..2, 103..115

-- Employes (passwords encrypted with AES-ECB, key=SHA256('d92fccd1-9c14-48b1-904f-4ff78a48e999'))
-- pass_staff -> 5ptKQuw0vo8BFEwmzcbnWw==
-- pass_admin -> bW6sQntAuZYFLDqpW/tcWQ==
INSERT INTO employe (id, nom, email, mot_de_passe, role) VALUES
(1, 'john_user', 'john.user@example.com', '5ptKQuw0vo8BFEwmzcbnWw==', 0),
(2, 'jane_admin', 'jane.admin@example.com', 'bW6sQntAuZYFLDqpW/tcWQ==', 1);

-- Clients (6 total)
INSERT INTO client (id, nom, email, telephone, adresse_logement) VALUES
(1, 'Claire', 'claire@example.com', '0698010203', '3 rue Vallet 94230 CACHAN'),
(2, 'Julien', 'julien@example.com', '0698030201', '11 rue Guesde 91000 EVRY'),
(3, 'Sophie', 'sophie@example.com', '0698040506', '5 rue du Parc 75010 PARIS'),
(4, 'Marc', 'marc@example.com', '0698060708', '8 avenue de la République 69001 LYON'),
(5, 'Élodie', 'elodie@example.com', '0698080910', '10 rue de la Paix 13001 MARSEILLE'),
(6, 'Antoine', 'antoine@example.com', '0698101112', '12 place Bellecour 69002 LYON');

-- Projects (15 total)
-- Base projects (created by CommandLineRunner originally, with JPA-audited timestamps)
-- Extra projects (103-115) with epoch-millisecond dates for deterministic sorting

INSERT INTO project (id, name, description, status, type_renovation, budget, client_id, employe_id, impact, date_creation, date_maj) VALUES
-- Base project 1: Rénovation cuisine (AUTRE, RECEIVED)
(1, 'Rénovation cuisine', 'Modernisation d''une cuisine éco-responsable', 'RECEIVED', 4, 8500.0, 1, 1, 'Faible émission', 1796336263404, 1796336263404),
-- Base project 2: Isolation toiture (ISOLATION, PLANNED)
(2, 'Isolation toiture', 'Amélioration thermique d''un logement', 'PLANNED', 0, 12000.0, 2, 1, 'Économie d''énergie', 1796336263619, 1796336263619),
-- Extra projects 103-115
-- employe_id is assigned deterministically: john_user (1) owns 8 projects, jane_admin (2) owns 7.
-- This keeps pagination tests stable (john always has > 5 projects).
(103, 'Chauffage solaire', 'Installation de panneaux solaires thermiques', 'QUALIFIED', 1, 9500.0, 1, 1, 'Réduction CO2', 1794608441000, 1794781241000),
(104, 'Ventilation double flux', 'Rénovation du système de ventilation', 'QUOTATION_SENT', 2, 6200.0, 3, 1, 'Qualité air', 1794176441000, 1794608441000),
(105, 'Menuiseries PVC', 'Remplacement fenêtres et portes', 'COMPLETED', 3, 7800.0, 2, 1, 'Isolation phonique', 1793744441000, 1793917241000),
(106, 'Isolation murs', 'Isolation thermique par l''extérieur', 'RECEIVED', 0, 14500.0, 4, 1, 'Économie d''énergie', 1793312441000, 1793744441000),
(107, 'Pompe à chaleur', 'Remplacement de la chaudière', 'QUALIFIED', 1, 11000.0, 1, 1, 'Réduction CO2', 1792880441000, 1793571641000),
(108, 'VMC hygroréglable', 'Installation VMC basse consommation', 'QUOTATION_SENT', 2, 5300.0, 5, 1, 'Qualité air', 1792448441000, 1792880441000),
(109, 'Fenêtres double vitrage', 'Remplacement vitrage existant', 'PLANNED', 3, 8900.0, 3, 2, 'Isolation phonique', 1792016441000, 1792707641000),
(110, 'Toiture végétalisée', 'Toiture écologique avec plantes', 'RECEIVED', 4, 18000.0, 6, 2, 'Biodiversité', 1791584441000, 1792448441000),
(111, 'Chaudière biomasse', 'Chauffage au bois et pellets', 'QUALIFIED', 1, 9200.0, 4, 2, 'Énergie renouvelable', 1791152441000, 1792189241000),
(112, 'Isolation comble perdu', 'Isolation des combles non aménagés', 'QUOTATION_SENT', 0, 4100.0, 5, 2, 'Économie d''énergie', 1790720441000, 1792016441000),
(113, 'Porte d''entrée blindée', 'Sécurité et isolation thermique', 'PLANNED', 3, 3500.0, 6, 2, 'Sécurité', 1790288441000, 1791584441000),
(114, 'Système aéraulique', 'Optimisation des flux d''air', 'COMPLETED', 2, 7200.0, 1, 2, 'Confort', 1789856441000, 1791152441000),
(115, 'Façade extérieure', 'Ravalement et isolation', 'RECEIVED', 0, 16500.0, 2, 2, 'Esthétique', 1789424441000, 1790720441000);
