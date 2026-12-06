package com.example.memoryblock.model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Guarda y recupera una única partida en un archivo binario.
 * Cada guardado reemplaza el archivo anterior.
 */
public class GameStorage {
    public static final String DEFAULT_FILE = "partida.dat";

    private final Path filePath;

    public GameStorage() {
        this(DEFAULT_FILE);
    }

    public GameStorage(String path) {
        this.filePath = Paths.get(path);
    }

    public void save(MemoryBlockModel model) throws IOException {
        if (model == null || !model.canSave()) {
            throw new IOException("La partida no está lista para guardar.");
        }
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(filePath))) {
            out.writeObject(model);
        }
    }

    public MemoryBlockModel load() throws IOException {
        if (!Files.exists(filePath)) {
            throw new IOException("No hay una partida guardada.");
        }

        Object object;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(filePath))) {
            object = in.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("El archivo de la partida no es válido.", e);
        }

        if (!(object instanceof MemoryBlockModel model)) {
            throw new IOException("El archivo no contiene una partida válida.");
        }
        if (!model.isValidState()) {
            throw new IOException("La partida guardada está dañada o es incompatible.");
        }
        return model;
    }
}
