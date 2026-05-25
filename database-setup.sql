CREATE DATABASE IF NOT EXISTS pdf_parsing;
USE pdf_parsing;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS uploaded_files (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    original_file_name VARCHAR(512) NOT NULL,
    generated_excel_name VARCHAR(512),
    pdf_path VARCHAR(1024),
    upload_status VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_uploaded_files_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS processing_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_id BIGINT NOT NULL,
    processing_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    records_extracted INT NOT NULL,
    processing_status VARCHAR(100) NOT NULL,
    error_message VARCHAR(1000),
    CONSTRAINT fk_processing_history_file FOREIGN KEY (file_id) REFERENCES uploaded_files(id) ON DELETE CASCADE
);
