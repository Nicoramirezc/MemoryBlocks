package com.example.memoryblock.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de las reglas del juego: niveles, parejas, clics repetidos y pausa.
 * No requieren JavaFX ni Toolkit.
 */
class MemoryBlockModelTest {

    @Test
    @DisplayName("Cada nivel duplica exactamente cada símbolo")
    void cadaNivelDuplicaSimbolos() {
        for (MemoryBlockModel.Level level : MemoryBlockModel.Level.values()) {
            MemoryBlockModel model = new MemoryBlockModel(level);
            String[] symbols = model.getSymbols();

            assertEquals(level.getBlocks(), symbols.length);
            assertEquals(level.getPairs(), level.getBlocks() / 2);

            Map<String, Integer> counts = new HashMap<>();
            for (String symbol : symbols) {
                counts.merge(symbol, 1, Integer::sum);
            }
            assertEquals(level.getPairs(), counts.size());
            assertTrue(counts.values().stream().allMatch(count -> count == 2));
        }
    }

    @Test
    @DisplayName("Se puede completar cada tablero")
    void seCompletaCadaTablero() {
        for (MemoryBlockModel.Level level : MemoryBlockModel.Level.values()) {
            MemoryBlockModel model = new MemoryBlockModel(level);
            Map<String, List<Integer>> positions = positionsBySymbol(model);

            for (List<Integer> pair : positions.values()) {
                assertEquals(MemoryBlockModel.FlipResult.FIRST_SELECTED, model.flip(pair.get(0)));
                MemoryBlockModel.FlipResult second = model.flip(pair.get(1));
                assertTrue(second == MemoryBlockModel.FlipResult.MATCH
                        || second == MemoryBlockModel.FlipResult.COMPLETED);
            }

            assertTrue(model.isFinished());
            assertEquals(level.getPairs(), model.getAttempts());
            assertEquals(level.getPairs(), model.getPairsFound());
            assertFalse(model.canSave());
        }
    }

    @Test
    @DisplayName("Pareja correcta: queda visible y suma un intento")
    void parejaCorrecta() {
        MemoryBlockModel model = new MemoryBlockModel(MemoryBlockModel.Level.FACIL);
        int[] pair = findPair(model);

        assertEquals(MemoryBlockModel.FlipResult.FIRST_SELECTED, model.flip(pair[0]));
        assertEquals(MemoryBlockModel.FlipResult.MATCH, model.flip(pair[1]));
        assertEquals(1, model.getAttempts());
        assertEquals(1, model.getPairsFound());
        assertTrue(model.isMatched(pair[0]));
        assertTrue(model.isMatched(pair[1]));
        assertTrue(model.isRevealed(pair[0]));
        assertTrue(model.isRevealed(pair[1]));
        assertTrue(model.canSave());
    }

    @Test
    @DisplayName("Clic repetido sobre el mismo bloque no cuenta como jugada")
    void clicRepetido() {
        MemoryBlockModel model = new MemoryBlockModel(MemoryBlockModel.Level.FACIL);
        int[] pair = findPair(model);

        assertEquals(MemoryBlockModel.FlipResult.FIRST_SELECTED, model.flip(pair[0]));
        assertEquals(MemoryBlockModel.FlipResult.IGNORED, model.flip(pair[0]));
        assertEquals(0, model.getAttempts());
        assertTrue(model.isSelected(pair[0]));
        assertFalse(model.canSave());
    }

    @Test
    @DisplayName("Pareja distinta y tercer clic durante la pausa")
    void parejaDistintaYPausa() {
        MemoryBlockModel model = new MemoryBlockModel(MemoryBlockModel.Level.INTERMEDIO);
        int[] different = findDifferentPair(model);

        assertEquals(MemoryBlockModel.FlipResult.FIRST_SELECTED, model.flip(different[0]));
        assertEquals(MemoryBlockModel.FlipResult.MISMATCH, model.flip(different[1]));
        assertEquals(1, model.getAttempts());
        assertTrue(model.isSelected(different[0]));
        assertTrue(model.isSelected(different[1]));
        assertFalse(model.canSave());

        int third = findHiddenBlock(model);
        assertEquals(MemoryBlockModel.FlipResult.IGNORED, model.flip(third));
        assertEquals(1, model.getAttempts());

        model.resolveMismatch();
        assertFalse(model.isRevealed(different[0]));
        assertFalse(model.isRevealed(different[1]));
        assertTrue(model.canSave());
        assertEquals(MemoryBlockModel.FlipResult.FIRST_SELECTED, model.flip(third));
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
        String[] symbols = model.getSymbols();
        for (int i = 0; i < symbols.length; i++) {
            for (int j = i + 1; j < symbols.length; j++) {
                if (symbols[i].equals(symbols[j])) {
                    return new int[]{i, j};
                }
            }
        }
        throw new IllegalStateException("No se encontró una pareja");
    }

    private static int[] findDifferentPair(MemoryBlockModel model) {
        String[] symbols = model.getSymbols();
        for (int i = 0; i < symbols.length; i++) {
            for (int j = i + 1; j < symbols.length; j++) {
                if (!symbols[i].equals(symbols[j])) {
                    return new int[]{i, j};
                }
            }
        }
        throw new IllegalStateException("No se encontró una pareja distinta");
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
