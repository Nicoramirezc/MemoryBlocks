package com.example.memoryblock.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de guardado y recuperación binaria de la partida.
 */
class GameStorageTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Guardar y recuperar conserva nivel, símbolos, parejas e intentos")
    void guardaYRecuperaPartida() throws IOException {
        MemoryBlockModel original = new MemoryBlockModel(MemoryBlockModel.Level.AVANZADO);
        int[] pair = findPair(original);
        original.flip(pair[0]);
        original.flip(pair[1]);

        GameStorage storage = new GameStorage(tempDir.resolve("partida.dat").toString());
        storage.save(original);
        MemoryBlockModel loaded = storage.load();

        assertEquals(original.getLevel(), loaded.getLevel());
        assertArrayEquals(original.getSymbols(), loaded.getSymbols());
        assertEquals(original.getAttempts(), loaded.getAttempts());
        assertEquals(original.getPairsFound(), loaded.getPairsFound());
        assertTrue(loaded.isMatched(pair[0]));
        assertTrue(loaded.isMatched(pair[1]));
        assertTrue(loaded.canSave());

        int hidden = findHiddenBlock(loaded);
        assertFalse(loaded.isRevealed(hidden));

        for (List<Integer> positions : positionsBySymbol(loaded).values()) {
            if (!loaded.isMatched(positions.get(0))) {
                assertEquals(MemoryBlockModel.FlipResult.FIRST_SELECTED, loaded.flip(positions.get(0)));
                MemoryBlockModel.FlipResult result = loaded.flip(positions.get(1));
                assertTrue(result == MemoryBlockModel.FlipResult.MATCH
                        || result == MemoryBlockModel.FlipResult.COMPLETED);
            }
        }

        assertTrue(loaded.isFinished());
        assertEquals(original.getTotalPairs(), loaded.getPairsFound());
        assertEquals(original.getAttempts() + original.getTotalPairs() - original.getPairsFound(),
                loaded.getAttempts());
    }

    @Test
    @DisplayName("Continuar sin archivo guardado informa el problema")
    void archivoFaltante() {
        GameStorage storage = new GameStorage(tempDir.resolve("no-existe.dat").toString());

        IOException error = assertThrows(IOException.class, storage::load);
        assertEquals("No hay una partida guardada.", error.getMessage());
    }

    @Test
    @DisplayName("Un archivo inválido no se puede recuperar")
    void archivoInvalido() throws IOException {
        Path file = tempDir.resolve("invalido.dat");
        Files.writeString(file, "esto no es una partida");
        GameStorage storage = new GameStorage(file.toString());

        assertThrows(IOException.class, storage::load);
    }

    @Test
    @DisplayName("Un objeto de otro tipo no se acepta como partida")
    void objetoDeOtroTipo() throws IOException {
        Path file = tempDir.resolve("otro.dat");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject("no soy una partida");
        }
        GameStorage storage = new GameStorage(file.toString());

        IOException error = assertThrows(IOException.class, storage::load);
        assertEquals("El archivo no contiene una partida válida.", error.getMessage());
    }

    private static Map<String, List<Integer>> positionsBySymbol(MemoryBlockModel model) {
        Map<String, List<Integer>> positions = new HashMap<>();
        String[] symbols = model.getSymbols();
        for (int i = 0; i < symbols.length; i++) {
            positions.computeIfAbsent(symbols[i], key -> new ArrayList<>()).add(i);
        }
        return positions;
    }

    private static int[] findPair(MemoryBlockModel model) {
        for (List<Integer> pair : positionsBySymbol(model).values()) {
            if (pair.size() == 2) {
                return new int[]{pair.get(0), pair.get(1)};
            }
        }
        throw new IllegalStateException("No se encontró una pareja");
    }

    private static int findHiddenBlock(MemoryBlockModel model) {
        for (int i = 0; i < model.getSymbols().length; i++) {
            if (!model.isMatched(i) && !model.isSelected(i)) {
                return i;
            }
        }
        throw new IllegalStateException("No quedan bloques ocultos");
    }
}
