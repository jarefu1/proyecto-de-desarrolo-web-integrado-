package com.mhmstore.api.controller;

import com.mhmstore.api.dto.ApiErrorResponse;
import com.mhmstore.api.dto.AuthResponse;
import com.mhmstore.api.dto.CarritoResponse;
import com.mhmstore.api.dto.PedidoResponse;
import com.mhmstore.api.dto.ProductoResponse;
import com.mhmstore.api.model.Almacen;
import com.mhmstore.api.model.Categoria;
import com.mhmstore.api.model.EstadoPedido;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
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
        "spring.datasource.url=jdbc:h2:mem:mhm_validacion_http;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "security.bootstrap-admin.email=admin@validacion.test",
        "security.bootstrap-admin.password=AdminValidacion2026"
})
class ValidacionHttpIntegrationTest {

    private static final String RUTA_LOGIN = "/api/v1/auth/login";

    @Autowired
    private TestRestTemplate http;

    @Test
    void loginConCamposVaciosOFaltantesDevuelve400ConErroresEnEspanol() {
        var respuestaVacios = http.postForEntity(RUTA_LOGIN, Map.of(
                "email", "",
                "contrasena", ""
        ), ApiErrorResponse.class);

        assertThat(respuestaVacios.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(respuestaVacios.getBody()).isNotNull();
        assertThat(respuestaVacios.getBody().status()).isEqualTo(400);
        assertThat(respuestaVacios.getBody().path()).isEqualTo(RUTA_LOGIN);
        assertThat(respuestaVacios.getBody().message()).isEqualTo("La solicitud contiene datos inválidos");
        assertThat(respuestaVacios.getBody().fieldErrors())
                .containsEntry("email", "El correo electrónico es obligatorio")
                .containsEntry("contrasena", "La contraseña es obligatoria");

        var respuestaFaltantes = http.postForEntity(RUTA_LOGIN, Map.of(), ApiErrorResponse.class);

        assertThat(respuestaFaltantes.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(respuestaFaltantes.getBody()).isNotNull();
        assertThat(respuestaFaltantes.getBody().status()).isEqualTo(400);
        assertThat(respuestaFaltantes.getBody().path()).isEqualTo(RUTA_LOGIN);
        assertThat(respuestaFaltantes.getBody().fieldErrors())
                .containsEntry("email", "El correo electrónico es obligatorio")
                .containsEntry("contrasena", "La contraseña es obligatoria");
    }

    @Test
    void loginConFormatoDeCorreoInvalidoDevuelve400ConErrorEnEmail() {
        var respuesta = http.postForEntity(RUTA_LOGIN, Map.of(
                "email", "correo-sin-formato-valido",
                "contrasena", "ClaveSegura2026"
        ), ApiErrorResponse.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().status()).isEqualTo(400);
        assertThat(respuesta.getBody().path()).isEqualTo(RUTA_LOGIN);
        assertThat(respuesta.getBody().message()).isEqualTo("La solicitud contiene datos inválidos");
        assertThat(respuesta.getBody().fieldErrors())
                .containsEntry("email", "El correo electrónico no tiene un formato válido")
                .doesNotContainKey("contrasena");
    }

    @Test
    void loginConJsonMalFormadoDevuelve400ConMensajeClaro() {
        HttpHeaders cabeceras = new HttpHeaders();
        cabeceras.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> solicitud = new HttpEntity<>("{ \"email\": \"admin@validacion.test\", ", cabeceras);

        var respuesta = http.postForEntity(RUTA_LOGIN, solicitud, ApiErrorResponse.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().status()).isEqualTo(400);
        assertThat(respuesta.getBody().path()).isEqualTo(RUTA_LOGIN);
        assertThat(respuesta.getBody().message())
                .isEqualTo("El JSON está mal formado o contiene tipos de datos incorrectos");
    }

    @Test
    void pagoSimuladoValidaMetodoYCompletaPedidoConMetodoPermitido() {
        String tokenAdmin = iniciarSesionAdmin();
        String tokenCliente = registrarCliente("cliente.pago." + UUID.randomUUID() + "@validacion.test");
        Long pedidoId = crearPedidoPendienteParaCliente(tokenAdmin, tokenCliente);
        String rutaPago = "/api/v1/pedidos/" + pedidoId + "/pago-simulado";

        // Caso 1: método nulo
        var respuestaNulo = http.exchange(
                rutaPago,
                HttpMethod.POST,
                conTokenYCuerpo(tokenCliente, Collections.singletonMap("metodo", null)),
                ApiErrorResponse.class
        );
        assertThat(respuestaNulo.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(respuestaNulo.getBody()).isNotNull();
        assertThat(respuestaNulo.getBody().status()).isEqualTo(400);
        assertThat(respuestaNulo.getBody().path()).isEqualTo(rutaPago);
        assertThat(respuestaNulo.getBody().fieldErrors())
                .containsEntry("metodo", "El método de pago es obligatorio");

        // Caso 2: método vacío
        var respuestaVacio = http.exchange(
                rutaPago,
                HttpMethod.POST,
                conTokenYCuerpo(tokenCliente, Map.of("metodo", "")),
                ApiErrorResponse.class
        );
        assertThat(respuestaVacio.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(respuestaVacio.getBody()).isNotNull();
        assertThat(respuestaVacio.getBody().status()).isEqualTo(400);
        assertThat(respuestaVacio.getBody().path()).isEqualTo(rutaPago);
        assertThat(respuestaVacio.getBody().fieldErrors()).containsKey("metodo");
        assertThat(respuestaVacio.getBody().fieldErrors().get("metodo")).isNotBlank();

        // Caso 3: método no permitido
        var respuestaInvalido = http.exchange(
                rutaPago,
                HttpMethod.POST,
                conTokenYCuerpo(tokenCliente, Map.of("metodo", "EFECTIVO")),
                ApiErrorResponse.class
        );
        assertThat(respuestaInvalido.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(respuestaInvalido.getBody()).isNotNull();
        assertThat(respuestaInvalido.getBody().status()).isEqualTo(400);
        assertThat(respuestaInvalido.getBody().path()).isEqualTo(rutaPago);
        assertThat(respuestaInvalido.getBody().fieldErrors()).containsKey("metodo");
        assertThat(respuestaInvalido.getBody().fieldErrors().get("metodo"))
                .contains("TARJETA", "TRANSFERENCIA", "BILLETERA");

        // Caso 4: método válido completa el pedido
        var respuestaExitosa = http.exchange(
                rutaPago,
                HttpMethod.POST,
                conTokenYCuerpo(tokenCliente, Map.of("metodo", "TARJETA")),
                PedidoResponse.class
        );
        assertThat(respuestaExitosa.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuestaExitosa.getBody()).isNotNull();
        assertThat(respuestaExitosa.getBody().id()).isEqualTo(pedidoId);
        assertThat(respuestaExitosa.getBody().estado()).isEqualTo(EstadoPedido.COMPLETADO);
        assertThat(respuestaExitosa.getBody().metodoPago()).isEqualTo("TARJETA");
        assertThat(respuestaExitosa.getBody().fechaPago()).isNotNull();
    }

    private String iniciarSesionAdmin() {
        var login = http.postForEntity(RUTA_LOGIN, Map.of(
                "email", "admin@validacion.test",
                "contrasena", "AdminValidacion2026"
        ), AuthResponse.class);
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(login.getBody()).isNotNull();
        return login.getBody().token();
    }

    private String registrarCliente(String email) {
        var registro = http.postForEntity("/api/v1/auth/registro", Map.of(
                "nombre", "Cliente Validación",
                "email", email,
                "contrasena", "ClienteValidacion2026"
        ), AuthResponse.class);
        assertThat(registro.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(registro.getBody()).isNotNull();
        assertThat(registro.getBody().rol()).isEqualTo("CLIENTE");
        return registro.getBody().token();
    }

    private Long crearPedidoPendienteParaCliente(String tokenAdmin, String tokenCliente) {
        String sufijo = UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        var categoriaResp = http.exchange(
                "/api/v1/categorias",
                HttpMethod.POST,
                conTokenYCuerpo(tokenAdmin, Map.of(
                        "nombre", "Urbana " + sufijo,
                        "descripcion", "Categoría para pruebas HTTP"
                )),
                Categoria.class
        );
        assertThat(categoriaResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(categoriaResp.getBody()).isNotNull();

        var almacenResp = http.exchange(
                "/api/v1/almacenes",
                HttpMethod.POST,
                conTokenYCuerpo(tokenAdmin, Map.of(
                        "nombre", "Almacén " + sufijo,
                        "ubicacion", "Lima Centro",
                        "descripcion", "Almacén para pruebas HTTP"
                )),
                Almacen.class
        );
        assertThat(almacenResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(almacenResp.getBody()).isNotNull();

        var productoResp = http.exchange(
                "/api/v1/productos",
                HttpMethod.POST,
                conTokenYCuerpo(tokenAdmin, Map.of(
                        "codigo", "VAL-" + sufijo,
                        "modelo", "Mochila Validación",
                        "color", "Negro",
                        "categoriaId", categoriaResp.getBody().getId(),
                        "almacenId", almacenResp.getBody().getId(),
                        "precio", new BigDecimal("125.00"),
                        "cantidad", 10
                )),
                ProductoResponse.class
        );
        assertThat(productoResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(productoResp.getBody()).isNotNull();

        var miCarritoResp = http.exchange(
                "/api/v1/carritos/mi-carrito",
                HttpMethod.GET,
                conToken(tokenCliente),
                CarritoResponse.class
        );
        assertThat(miCarritoResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(miCarritoResp.getBody()).isNotNull();
        Long carritoId = miCarritoResp.getBody().id();

        var carritoConItemResp = http.exchange(
                "/api/v1/carritos/" + carritoId + "/items",
                HttpMethod.POST,
                conTokenYCuerpo(tokenCliente, Map.of(
                        "productoId", productoResp.getBody().id(),
                        "cantidad", 2
                )),
                CarritoResponse.class
        );
        assertThat(carritoConItemResp.getStatusCode()).isEqualTo(HttpStatus.OK);

        var pedidoResp = http.exchange(
                "/api/v1/pedidos",
                HttpMethod.POST,
                conTokenYCuerpo(tokenCliente, Map.of("carritoId", carritoId)),
                PedidoResponse.class
        );
        assertThat(pedidoResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(pedidoResp.getBody()).isNotNull();
        assertThat(pedidoResp.getBody().estado()).isEqualTo(EstadoPedido.PENDIENTE);

        return pedidoResp.getBody().id();
    }

    private HttpEntity<Void> conToken(String token) {
        HttpHeaders cabeceras = new HttpHeaders();
        cabeceras.setBearerAuth(token);
        return new HttpEntity<>(cabeceras);
    }

    private <T> HttpEntity<T> conTokenYCuerpo(String token, T cuerpo) {
        HttpHeaders cabeceras = new HttpHeaders();
        cabeceras.setBearerAuth(token);
        cabeceras.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(cuerpo, cabeceras);
    }
}
