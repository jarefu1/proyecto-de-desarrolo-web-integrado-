package com.mhmstore.api.controller;

import com.mhmstore.api.dto.ApiErrorResponse;
import com.mhmstore.api.dto.AuthResponse;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:mhm_autorizacion_http;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "security.bootstrap-admin.email=admin@permisos.test",
        "security.bootstrap-admin.password=AdminPruebas2026"
})
class AutorizacionHttpIntegrationTest {

    private static final String USUARIOS = "/api/v1/usuarios";

    @Autowired
    private TestRestTemplate http;

    @Test
    void sinSesionLaRutaAdministrativaDevuelve401() {
        var respuesta = http.getForEntity(USUARIOS, ApiErrorResponse.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(respuesta.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE)).isEqualTo("Bearer");
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().status()).isEqualTo(401);
        assertThat(respuesta.getBody().path()).isEqualTo(USUARIOS);
    }

    @Test
    void clienteAutenticadoRecibe403YConservaAccesoASusPedidos() {
        var registro = http.postForEntity("/api/v1/auth/registro", Map.of(
                "nombre", "Cliente de prueba",
                "email", "cliente@permisos.test",
                "contrasena", "ClientePruebas2026"
        ), AuthResponse.class);
        assertThat(registro.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(registro.getBody()).isNotNull();
        assertThat(registro.getBody().rol()).isEqualTo("CLIENTE");
        var cliente = conToken(registro.getBody().token());

        var respuesta = http.exchange(USUARIOS, HttpMethod.GET, cliente, ApiErrorResponse.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(respuesta.getHeaders().getContentType()).isNotNull();
        assertThat(respuesta.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_JSON)).isTrue();
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().status()).isEqualTo(403);
        assertThat(respuesta.getBody().path()).isEqualTo(USUARIOS);

        var pedidos = http.exchange("/api/v1/pedidos", HttpMethod.GET, cliente, String.class);
        assertThat(pedidos.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void administradorAutenticadoPuedeListarUsuarios() {
        var login = http.postForEntity("/api/v1/auth/login", Map.of(
                "email", "admin@permisos.test",
                "contrasena", "AdminPruebas2026"
        ), AuthResponse.class);
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(login.getBody()).isNotNull();
        assertThat(login.getBody().rol()).isEqualTo("ADMIN");

        var respuesta = http.exchange(USUARIOS, HttpMethod.GET, conToken(login.getBody().token()), String.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).contains("admin@permisos.test");
    }

    private HttpEntity<Void> conToken(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return new HttpEntity<>(headers);
    }
}
