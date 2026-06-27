package com.hexagonal.spring.performance;

import com.hexagonal.spring.ProyectoApplication;
import com.hexagonal.spring.integration.Json;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prueba de carga concurrente usando HttpClient nativo.
 * Dispara 200 requests simultáneos (login + GET usuario) y mide throughput.
 */
@SpringBootTest(classes = ProyectoApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class LoadTest {

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    private static final int HILOS = 10;
    private static final int PETICIONES_POR_HILO = 20;

    @Test
    @DisplayName("200 requests concurrentes: login + GET usuario protegido")
    void testCargaConcurrente() throws Exception {
        int total = HILOS * PETICIONES_POR_HILO;
        var exito = new AtomicInteger(0);
        var fallo = new AtomicInteger(0);
        var base = "http://localhost:" + port + "/api";

        var executor = Executors.newFixedThreadPool(HILOS);
        var start = System.currentTimeMillis();

        for (int h = 0; h < HILOS; h++) {
            executor.submit(() -> {
                for (int i = 0; i < PETICIONES_POR_HILO; i++) {
                    try {
                        // 1. Login
                        var loginReq = HttpRequest.newBuilder()
                                .uri(URI.create(base + "/auth/login"))
                                .header("Content-Type", "application/json")
                                .POST(HttpRequest.BodyPublishers.ofString(
                                        Json.toJson(Map.of("correo", "admin@hexagonal.com", "contrasena", "admin123"))))
                                .build();
                        var loginResp = client.send(loginReq, HttpResponse.BodyHandlers.ofString());

                        if (loginResp.statusCode() == 200) {
                            var body = Json.parse(loginResp.body());
                            String token = (String) body.get("token");

                            // 2. GET usuario protegido
                            var userReq = HttpRequest.newBuilder()
                                    .uri(URI.create(base + "/usuarios/1"))
                                    .header("Authorization", "Bearer " + token)
                                    .GET()
                                    .build();
                            var userResp = client.send(userReq, HttpResponse.BodyHandlers.ofString());

                            if (userResp.statusCode() == 200) {
                                exito.incrementAndGet();
                            } else {
                                fallo.incrementAndGet();
                            }
                        } else {
                            fallo.incrementAndGet();
                        }
                    } catch (Exception e) {
                        fallo.incrementAndGet();
                    }
                }
            });
        }

        executor.shutdown();
        boolean terminado = executor.awaitTermination(60, TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - start;

        double throughput = total * 1000.0 / Math.max(elapsed, 1);

        System.out.println("===========================================");
        System.out.println("  PRUEBA DE CARGA FINALIZADA");
        System.out.println("  Total requests:      " + total);
        System.out.println("  Exitosos:            " + exito.get());
        System.out.println("  Fallidos:            " + fallo.get());
        System.out.println("  Tiempo total:        " + elapsed + " ms");
        System.out.printf("  Throughput:          %.1f req/s%n", throughput);
        System.out.println("  Hilos concurrentes:  " + HILOS);
        System.out.println("===========================================");

        assertTrue(terminado, "Debe completar en < 60s");
        assertTrue(exito.get() > 0, "Debe haber al menos 1 éxito");
        assertTrue(throughput > 0, "Throughput debe ser > 0");
    }
}
