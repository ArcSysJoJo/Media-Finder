package uga.group2.cs6370.services;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;

import java.sql.ResultSetMetaData;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.zaxxer.hikari.HikariDataSource; // the hikari stuff is in the spring boot starter dependency so going to be using that

import jakarta.annotation.PreDestroy;

/**
 * Runs chatbot-generated SQL as the read-only `chatbot` MySQL user (see chat_user.sql).
 */
@Service
public class SqlRunner {
    // Its own connection pool, not a Spring @Bean: declaring a second DataSource bean
    // would turn off Spring Boot's auto-configured one that the rest of the app uses.
    private final HikariDataSource dataSource;

    public SqlRunner( // since we are using the auto db configuration for the maion app, spring injects the same values here which I do not want to mess up so it is explicitly injected here
            @Value("${spring.datasource.url}") String url,      // same database as the app
            @Value("${chat.db.username}") String username,      // the read-only user
            @Value("${chat.db.password}") String password) {
        dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setReadOnly(true);       // REALLY DO NOT WANT TO ALLOW WRITES FROM THE CHATBOT
        dataSource.setMaximumPoolSize(2);   // shouldnt need to be large
        dataSource.setPoolName("chat-db");
        // Connects on first query so missing or incorrect information will not stop the app from starting up
    }

    public List<Map<String, Object>> run(String sql) throws SQLException {
        sql = cleanAndCheck(sql);
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setQueryTimeout(5);
            pstmt.setMaxRows(100); 
            try (ResultSet rs = pstmt.executeQuery()) {            
            List<Map<String, Object>> results = new ArrayList<>();
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(metaData.getColumnLabel(i), rs.getObject(i));
                } // for
                results.add(row);
            } // while
            return results;
        } // try
        } // try 
    } // run

    private static String cleanAndCheck(String sql) throws SQLException {
        if (sql == null || sql.isBlank()) {
            throw new SQLException("Empty query");
        }

        sql = sql.trim();

        if (sql.endsWith(";")) {
            sql = sql.substring(0, sql.length() - 1).trim(); // models sometimes end with a ;
        }

        String lower = sql.toLowerCase();

        if (!lower.startsWith("select") && !lower.startsWith("with")) {
            throw new SQLException("Only SELECT queries are allowed");
        }
        if (sql.contains(";")) {
            throw new SQLException("Only one statement is allowed");
        }

        return sql;
    }


    @PreDestroy
    void close() {
        dataSource.close(); // Needed to not leave the connection hanging open on shut down
    }
}
