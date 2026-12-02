package com.mhmstore.api.service;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class ProductoImagenStorageTest {
    @TempDir Path temporal;

    @Test
    void almacenamientoLocalConservaBytesYEvitaRutasExternas() throws IOException {
        var storage = new ProductoImagenStorage(temporal.toString(), "", "", "", "", "");
        String nombre = "c1c36d17-069e-4fd5-bbdc-e7801e977212.png";
        byte[] bytes = {1, 2, 3};

        storage.guardar(nombre, bytes, "image/png");
        assertArrayEquals(bytes, storage.leer(nombre));
        assertThrows(IOException.class, () -> storage.leer("../secreto.txt"));
        storage.eliminar(nombre);
        assertThrows(IOException.class, () -> storage.leer(nombre));
    }
}
