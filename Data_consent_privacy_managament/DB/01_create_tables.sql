CREATE DATABASE IF NOT EXISTS data_privacy_consent;
USE data_privacy_consent;

CREATE TABLE data_principal (
    principal_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(20),
    created_at DATE NOT NULL DEFAULT (CURRENT_DATE)
);

CREATE TABLE processing_purpose (
    purpose_id INT AUTO_INCREMENT PRIMARY KEY,
    purpose_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE data_category (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE purpose_data_category (
    purpose_id INT NOT NULL,
    category_id INT NOT NULL,
    PRIMARY KEY (purpose_id, category_id),
    CONSTRAINT fk_pdc_purpose FOREIGN KEY (purpose_id)
        REFERENCES processing_purpose(purpose_id),
    CONSTRAINT fk_pdc_category FOREIGN KEY (category_id)
        REFERENCES data_category(category_id)
);

CREATE TABLE consent_record (
    consent_id INT AUTO_INCREMENT PRIMARY KEY,
    principal_id INT NOT NULL,
    purpose_id INT NOT NULL,
    consent_status ENUM('ACTIVE', 'WITHDRAWN') NOT NULL,
    consent_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expiry_date DATETIME NULL,
    CONSTRAINT fk_consent_principal FOREIGN KEY (principal_id)
        REFERENCES data_principal(principal_id),
    CONSTRAINT fk_consent_purpose FOREIGN KEY (purpose_id)
        REFERENCES processing_purpose(purpose_id),
    CONSTRAINT uq_principal_purpose_consent UNIQUE (principal_id, purpose_id)
);

CREATE TABLE rights_request (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    principal_id INT NOT NULL,
    request_type ENUM('ACCESS', 'ERASURE') NOT NULL,
    request_status ENUM('RECEIVED', 'IN_PROGRESS', 'COMPLETED', 'REJECTED', 'ESCALATED')
        NOT NULL DEFAULT 'RECEIVED',
    request_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    due_date DATE NOT NULL,
    completed_date DATE NULL,
    rejection_reason VARCHAR(500) NULL,
    CONSTRAINT fk_request_principal FOREIGN KEY (principal_id)
        REFERENCES data_principal(principal_id),
    CONSTRAINT chk_request_due_date CHECK (due_date >= request_date)
);

CREATE TABLE retention_policy (
    policy_id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    retention_days INT NOT NULL,
    legal_hold BOOLEAN NOT NULL DEFAULT FALSE,
    policy_description VARCHAR(255),
    CONSTRAINT fk_retention_category FOREIGN KEY (category_id)
        REFERENCES data_category(category_id),
    CONSTRAINT chk_retention_days CHECK (retention_days > 0)
);
