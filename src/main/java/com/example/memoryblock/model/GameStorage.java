package com.example.memoryblock.model;

import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;

/**
 * Guarda y recupera una única partida en un archivo binario.
 * Cada guardado reemplaza el archivo anterior.
 */
public class GameStorage {
    public static final String DEFAULT_FILE = "partida.dat";

    // Clases que puede contener una partida serializada.
    // Object aparece porque ArrayList lee su contenido a través de un arreglo Object[].
    private static final Set<Class<?>> ALLOWED_CLASSES = Set.of(
            MemoryBlockModel.class,
            Level.class,
            Enum.class,
            String.class,
            java.util.ArrayList.class,
            Integer.class,
            Number.class,
            Object.class
    );
    private static final long MAX_ARRAY_LENGTH = 1_000;
    private static final long MAX_DEPTH = 10;

    private final Path filePath;

    public GameStorage() {
        this(DEFAULT_FILE);
    }

    public GameStorage(String path) {
        this.filePath = Paths.get(path);
    }

    /**
     * Escribe primero en un archivo temporal y lo renombra al terminar.
     * Si algo falla a mitad de la escritura, el guardado anterior queda intacto.
     */
    public void save(MemoryBlockModel model) throws IOException {
        if (model == null || !model.canSave()) {
            throw new IOException("La partida no está lista para guardar.");
        }

        Path temp = filePath.resolveSibling(filePath.getFileName() + ".tmp");
        try {
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(model);
            }
            replaceFile(temp);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException deleteError) {
                e.addSuppressed(deleteError);
            }
            throw e;
        }
    }

    private void replaceFile(Path temp) throws IOException {
        try {
            Files.move(temp, filePath,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, filePath, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public MemoryBlockModel load() throws IOException {
        if (!Files.exists(filePath)) {
            throw new IOException("No hay una partida guardada.");
        }

        Object object;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(filePath))) {
            in.setObjectInputFilter(GameStorage::filterClass);
            object = in.readObject();
        } catch (InvalidClassException e) {
            // El filtro rechazó una clase que no pertenece a una partida.
            throw new IOException("El archivo no contiene una partida válida.", e);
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

    /** Solo deja deserializar las clases de una partida y limita el tamaño de los arreglos. */
    private static ObjectInputFilter.Status filterClass(ObjectInputFilter.FilterInfo info) {
        if (info.arrayLength() > MAX_ARRAY_LENGTH || info.depth() > MAX_DEPTH) {
            return ObjectInputFilter.Status.REJECTED;
        }

        Class<?> type = info.serialClass();
        if (type == null) {
            return ObjectInputFilter.Status.UNDECIDED;
        }
        while (type.isArray()) {
            type = type.getComponentType();
        }
        if (type.isPrimitive() || ALLOWED_CLASSES.contains(type)) {
            return ObjectInputFilter.Status.ALLOWED;
        }
        return ObjectInputFilter.Status.REJECTED;
    }
}
