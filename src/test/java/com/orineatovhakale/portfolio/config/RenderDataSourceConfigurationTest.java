package com.orineatovhakale.portfolio.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RenderDataSourceConfigurationTest {

    @Test
    void convertsRenderPostgresConnectionStringToJdbcConfiguration() {
        var connection = RenderDataSourceConfiguration.parseConnectionString(
                "postgres://portfolio:p%40ss%2Bword@db.example.com:5432/portfolio?sslmode=require"
        );

        assertThat(connection.jdbcUrl())
                .isEqualTo("jdbc:postgresql://db.example.com:5432/portfolio?sslmode=require");
        assertThat(connection.username()).isEqualTo("portfolio");
        assertThat(connection.password()).isEqualTo("p@ss+word");
    }

    @Test
    void defaultsToPostgresPortWhenConnectionStringOmitsIt() {
        var connection = RenderDataSourceConfiguration.parseConnectionString(
                "postgresql://user:password@db.example.com/portfolio?sslmode=require"
        );

        assertThat(connection.jdbcUrl())
                .isEqualTo("jdbc:postgresql://db.example.com:5432/portfolio?sslmode=require");
    }

    @Test
    void rejectsPlaceholderTextWithAnActionableMessage() {
        assertThatThrownBy(() -> RenderDataSourceConfiguration.parseConnectionString(
                "${DB_HOST}:${DB_PORT}/${DB_NAME}"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("internal PostgreSQL connection string from Render");
    }

    @Test
    void rejectsUnsupportedDatabaseSchemes() {
        assertThatThrownBy(() -> RenderDataSourceConfiguration.parseConnectionString(
                "mysql://user:password@db.example.com:3306/portfolio"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("postgres:// or postgresql://");
    }
}
