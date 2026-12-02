package com.mhmstore.api.service;

import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/** Guarda imágenes localmente en desarrollo y en un bucket S3 privado en Railway. */
@Component
public class ProductoImagenStorage {
    private final Path directorio;
    private final String bucket;
    private final S3Client s3;

    public ProductoImagenStorage(
            @Value("${app.storage.product-images:uploads/productos}") String carpeta,
            @Value("${app.storage.bucket.name:}") String bucket,
            @Value("${app.storage.bucket.endpoint:}") String endpoint,
            @Value("${app.storage.bucket.region:}") String region,
            @Value("${app.storage.bucket.access-key:}") String accessKey,
            @Value("${app.storage.bucket.secret-key:}") String secretKey) {
        this.directorio = Path.of(carpeta).toAbsolutePath().normalize();
        this.bucket = bucket;
        if (bucket.isBlank()) {
            this.s3 = null;
        } else {
            if (endpoint.isBlank() || region.isBlank() || accessKey.isBlank() || secretKey.isBlank()) {
                throw new IllegalStateException("Faltan credenciales del bucket de imágenes.");
            }
            this.s3 = S3Client.builder()
                    .endpointOverride(URI.create(endpoint))
                    .region(Region.of(region))
                    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                    .build();
        }
    }

    public void guardar(String nombre, byte[] contenido, String tipo) throws IOException {
        String clave = clave(nombre);
        if (s3 == null) {
            Files.createDirectories(directorio);
            Files.write(directorio.resolve(clave), contenido);
            return;
        }
        try {
            s3.putObject(PutObjectRequest.builder().bucket(bucket).key(clave).contentType(tipo).build(),
                    RequestBody.fromBytes(contenido));
        } catch (RuntimeException ex) {
            throw new IOException("No se pudo guardar la imagen en el bucket.", ex);
        }
    }

    public byte[] leer(String nombre) throws IOException {
        String clave = clave(nombre);
        if (s3 == null) return Files.readAllBytes(directorio.resolve(clave));
        try {
            return s3.getObjectAsBytes(GetObjectRequest.builder().bucket(bucket).key(clave).build()).asByteArray();
        } catch (RuntimeException ex) {
            throw new IOException("No se pudo leer la imagen del bucket.", ex);
        }
    }

    public void eliminar(String nombre) throws IOException {
        String clave = clave(nombre);
        if (s3 == null) {
            Files.deleteIfExists(directorio.resolve(clave));
            return;
        }
        try {
            s3.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(clave).build());
        } catch (RuntimeException ex) {
            throw new IOException("No se pudo eliminar la imagen del bucket.", ex);
        }
    }

    private String clave(String nombre) throws IOException {
        if (nombre == null || !nombre.matches("[a-fA-F0-9-]{36}\\.(png|jpg|webp)")) {
            throw new IOException("Nombre de imagen inválido.");
        }
        return nombre;
    }

    @PreDestroy
    public void cerrar() {
        if (s3 != null) s3.close();
    }
}
