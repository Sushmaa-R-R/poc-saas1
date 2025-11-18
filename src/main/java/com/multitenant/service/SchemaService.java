package com.multitenant.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@AllArgsConstructor
public class SchemaService {

    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public void createSchema(String schemaName) {
        try {
            String sql = "CREATE SCHEMA IF NOT EXISTS \"" + schemaName + "\"";
            jdbcTemplate.execute(sql);
            log.info("Schema created successfully: {}", schemaName);
        } catch (Exception e) {
            log.error("Error creating schema: {}", schemaName, e);
            throw new RuntimeException("Failed to create schema: " + schemaName, e);
        }
    }

    @Transactional
    public void dropSchema(String schemaName) {
        try {
            String sql = "DROP SCHEMA IF EXISTS \"" + schemaName + "\" CASCADE";
            jdbcTemplate.execute(sql);
            log.info("Schema dropped successfully: {}", schemaName);
        } catch (Exception e) {
            log.error("Error dropping schema: {}", schemaName, e);
            throw new RuntimeException("Failed to drop schema: " + schemaName, e);
        }
    }
}
