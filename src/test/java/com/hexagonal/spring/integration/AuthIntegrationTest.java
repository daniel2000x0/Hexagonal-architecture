package com.hexagonal.spring.integration;

import com.hexagonal.spring.ProyectoApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = ProyectoApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthIntegrationTest {

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();
    private String base;
    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() throws Exception {
        base = "http://localhost:" + port + "/api";

        var adminResp = post("/auth/login", Map.of("correo", "admin@hexagonal.com", "contrasena", "admin123"));
        if (adminResp.statusCode() == 200) {
            var body = Json.parse(adminResp.body());
            adminToken = (String) body.get("token");
        }

        var userResp = post("/auth/login", Map.of("correo", "juan@example.com", "contrasena", "123456"));
        if (userResp.statusCode() == 200) {
            var body = Json.parse(userResp.body());
            userToken = (String) body.get("token");
        }
    }

    @Test
    @DisplayName("POST /api/auth/register → 201 + JWT")
    void testRegister() throws Exception {
        var body = Map.of(
                "nombre", "Test User",
                "correo", "test-register@test.com",
                "contrasena", "pass123",
                "roles", Set.of("USER")
        );
        var resp = post("/auth/register", body);
        assertEquals(201, resp.statusCode());
        var json = Json.parse(resp.body());
        assertNotNull(json.get("token"));
        assertEquals("Bearer", json.get("tipo"));
    }

    @Test
    @DisplayName("POST /api/auth/login → válido devuelve 200 + JWT")
    void testLoginSuccess() throws Exception {
        var resp = post("/auth/login", Map.of("correo", "juan@example.com", "contrasena", "123456"));
        assertEquals(200, resp.statusCode());
        var json = Json.parse(resp.body());
        assertNotNull(json.get("token"));
    }

    @Test
    @DisplayName("POST /api/auth/login → inválido devuelve 401")
    void testLoginFailure() throws Exception {
        var resp = post("/auth/login", Map.of("correo", "juan@example.com", "contrasena", "WRONG"));
        assertEquals(401, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/usuarios → con admin token lista usuarios")
    void testListarUsuarios() throws Exception {
        var resp = get("/usuarios", adminToken);
        assertEquals(200, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/usuarios → con user token también funciona")
    void testListarUsuariosConUserRole() throws Exception {
        var resp = get("/usuarios", userToken);
        assertEquals(200, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/usuarios/1 → con token admin devuelve usuario")
    void testGetUsuarioWithAdminToken() throws Exception {
        var resp = get("/usuarios/1", adminToken);
        assertEquals(200, resp.statusCode());
        var json = Json.parse(resp.body());
        assertNotNull(json.get("nombre"));
    }

    @Test
    @DisplayName("GET /api/usuarios/1 → con token user también funciona")
    void testGetUsuarioWithUserToken() throws Exception {
        var resp = get("/usuarios/1", userToken);
        assertEquals(200, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/usuarios/1 → sin token devuelve 401")
    void testGetUsuarioWithoutToken() throws Exception {
        var resp = get("/usuarios/1", null);
        assertEquals(401, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/usuarios/999 → con admin token devuelve 404")
    void testGetUsuarioNotFound() throws Exception {
        var resp = get("/usuarios/999", adminToken);
        assertEquals(404, resp.statusCode());
    }

    @Test
    @DisplayName("POST /api/usuarios sin token → 401")
    void testCrearUsuarioSinToken() throws Exception {
        var body = Map.of("nombre", "NoAuth", "correo", "noauth@test.com", "contrasena", "pass123", "roles", Set.of("USER"));
        var resp = post("/usuarios", body, null);
        assertEquals(401, resp.statusCode());
    }

    @Test
    @DisplayName("POST /api/usuarios con user token → 403 (solo ADMIN)")
    void testCrearUsuarioConUserRole() throws Exception {
        var body = Map.of("nombre", "NoAdmin", "correo", "noadmin@test.com", "contrasena", "pass123", "roles", Set.of("USER"));
        var resp = post("/usuarios", body, userToken);
        assertEquals(403, resp.statusCode());
    }

    @Test
    @DisplayName("PUT /api/usuarios/1 → admin actualiza usuario")
    void testActualizarUsuario() throws Exception {
        var body = Map.of(
                "nombre", "Admin Modificado",
                "correo", "admin@hexagonal.com",
                "contrasena", "admin123",
                "activo", true,
                "roles", List.of("ADMIN", "USER")
        );
        var resp = put("/usuarios/1", body, adminToken);
        assertEquals(200, resp.statusCode());
        var json = Json.parse(resp.body());
        assertEquals("Admin Modificado", json.get("nombre"));
    }

    @Test
    @DisplayName("PUT /api/usuarios/1 con user token → 403")
    void testActualizarUsuarioConUserRole() throws Exception {
        var body = Map.of("nombre", "Hacker", "correo", "hacker@test.com", "contrasena", "pass123", "activo", true, "roles", List.of("USER"));
        var resp = put("/usuarios/1", body, userToken);
        assertEquals(403, resp.statusCode());
    }

    @Test
    @DisplayName("DELETE /api/usuarios/2 con user token → 403")
    void testEliminarUsuarioConUserRole() throws Exception {
        var resp = delete("/usuarios/2", userToken);
        assertEquals(403, resp.statusCode());
    }

    @Test
    @DisplayName("DELETE /api/usuarios/999 → 404")
    void testEliminarUsuarioInexistente() throws Exception {
        var resp = delete("/usuarios/999", adminToken);
        assertEquals(404, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/roles → con user token devuelve 403")
    void testListarRolesConUserRole() throws Exception {
        var resp = get("/roles", userToken);
        assertEquals(403, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/roles → con admin token lista roles")
    void testListarRoles() throws Exception {
        var resp = get("/roles", adminToken);
        assertEquals(200, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/roles/1 → devuelve rol")
    void testGetRolById() throws Exception {
        var resp = get("/roles/1", adminToken);
        assertEquals(200, resp.statusCode());
        var json = Json.parse(resp.body());
        assertEquals("ADMIN", json.get("nombreRol"));
    }

    @Test
    @DisplayName("POST /api/roles → admin crea rol")
    void testCrearRol() throws Exception {
        var body = Map.of("nombreRol", "TEST", "descripcion", "Rol de prueba");
        var resp = post("/roles", body, adminToken);
        assertEquals(201, resp.statusCode());
    }

    @Test
    @DisplayName("POST /api/roles con user token → 403")
    void testCrearRolConUserRole() throws Exception {
        var body = Map.of("nombreRol", "HACKED", "descripcion", "No debería");
        var resp = post("/roles", body, userToken);
        assertEquals(403, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/nominas → con admin token lista nóminas")
    void testListarNominas() throws Exception {
        var resp = get("/nominas", adminToken);
        assertEquals(200, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/nominas → con user token devuelve 403")
    void testListarNominasConUserRole() throws Exception {
        var resp = get("/nominas", userToken);
        assertEquals(403, resp.statusCode());
    }

    @Test
    @DisplayName("GET /api/nominas/usuario/2 → nóminas de Juan")
    void testNominasPorUsuario() throws Exception {
        var resp = get("/nominas/usuario/2", adminToken);
        assertEquals(200, resp.statusCode());
    }

    @Test
    @DisplayName("POST /api/nominas con user token → 403")
    void testCrearNominaConUserRole() throws Exception {
        var body = Map.of("usuarioId", 2, "mes", 6, "anio", 2026,
                "detalles", List.of(Map.of("tipo", "Ingreso", "concepto", "Bono", "monto", 100)));
        var resp = post("/nominas", body, userToken);
        assertEquals(403, resp.statusCode());
    }

    // ---- helpers HTTP ----

    private HttpResponse<String> post(String path, Object body) throws Exception {
        return post(path, body, null);
    }

    private HttpResponse<String> post(String path, Object body, String token) throws Exception {
        var json = Json.toJson(body);
        var builder = HttpRequest.newBuilder()
                .uri(URI.create(base + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> put(String path, Object body, String token) throws Exception {
        var json = Json.toJson(body);
        var builder = HttpRequest.newBuilder()
                .uri(URI.create(base + path))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        var builder = HttpRequest.newBuilder()
                .uri(URI.create(base + path))
                .GET();
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> delete(String path, String token) throws Exception {
        var builder = HttpRequest.newBuilder()
                .uri(URI.create(base + path))
                .DELETE();
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
