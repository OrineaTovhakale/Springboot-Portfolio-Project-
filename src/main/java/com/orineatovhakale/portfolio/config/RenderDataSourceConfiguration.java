package com.orineatovhakale.portfolio.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Configuration
@Profile("render")
public class RenderDataSourceConfiguration {

    @Bean
    DataSource dataSource(@Value("${DATABASE_URL}") String databaseUrl) {
        DatabaseConnection connection = parseConnectionString(databaseUrl);
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(connection.jdbcUrl());
        config.setUsername(connection.username());
        config.setPassword(connection.password());
        return new HikariDataSource(config);
    }

    static DatabaseConnection parseConnectionString(String databaseUrl) {
        URI uri;
        try {
            uri = URI.create(databaseUrl);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "DATABASE_URL must be the internal PostgreSQL connection string from Render.",
                    exception
            );
        }

        if (!"postgres".equals(uri.getScheme()) && !"postgresql".equals(uri.getScheme())) {
            throw new IllegalArgumentException(
                    "DATABASE_URL must use the postgres:// or postgresql:// scheme."
            );
        }

        String rawUserInfo = uri.getRawUserInfo();
        String[] credentials = rawUserInfo == null ? new String[0] : rawUserInfo.split(":", 2);
        String databaseName = uri.getRawPath() == null ? "" : uri.getRawPath().replaceFirst("^/", "");
        int port = uri.getPort() == -1 ? 5432 : uri.getPort();
        if (uri.getHost() == null || port < 1 || credentials.length != 2
                || credentials[0].isBlank() || credentials[1].isBlank() || databaseName.isBlank()) {
            throw new IllegalArgumentException(
                    "DATABASE_URL must include the database host, name, username, and password."
            );
        }

        String query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();
        return new DatabaseConnection(
                "jdbc:postgresql://" + uri.getHost() + ":" + port + "/" + databaseName + query,
                decode(credentials[0]),
                decode(credentials[1])
        );
    }

    private static String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }

    record DatabaseConnection(String jdbcUrl, String username, String password) {
    }
}
