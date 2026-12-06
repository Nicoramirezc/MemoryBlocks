package com.example.memoryblock.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Estado y reglas de una partida de bloques de memoria.
 * La vista y el controlador solo consultan el estado; aquí se decide qué ocurre en cada jugada.
 */
public class MemoryBlockModel implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Niveles de dificultad con su tablero y número de parejas. */
    public enum Level implements Serializable {
        FACIL(2, 4, "Fácil"),
        INTERMEDIO(4, 4, "Intermedio"),
        AVANZADO(4, 6, "Avanzado");

        private final int rows;
        private final int columns;
        private final String label;

        Level(int rows, int columns, String label) {
            this.rows = rows;
            this.columns = columns;
            this.label = label;
        }

        public int getRows() { return rows; }
        public int getColumns() { return columns; }
        public int getBlocks() { return rows * columns; }
        public int getPairs() { return getBlocks() / 2; }

        @Override
        public String toString() {
            return label + " (" + rows + " × " + columns + ")";
        }
    }

    /** Resultado de voltear un bloque. */
    public enum FlipResult {
        IGNORED,
        FIRST_SELECTED,
        MATCH,
        MISMATCH,
        COMPLETED
    }

    // Doce símbolos distintos: el nivel avanzado usa todos.
    private static final String[] SYMBOLS = {
            "★", "♠", "♥", "♦", "♣", "☀",
            "☂", "☎", "✈", "⚑", "♪", "✿"
    };

    private Level level;
    private String[] symbols;
    private boolean[] matched;
    private int attempts;
    // Selección actual. Queda vacía entre intentos y al guardar.
    private final List<Integer> selected = new ArrayList<>();
    private boolean finished;

    public MemoryBlockModel(Level level) {
        startNewGame(level);
    }

    /** Inicia una partida nueva, mezcla las parejas y descarta el estado anterior. */
    public void startNewGame(Level level) {
        this.level = level;
        this.symbols = createSymbols(level);
        this.matched = new boolean[level.getBlocks()];
        this.attempts = 0;
        this.selected.clear();
        this.finished = false;
    }

    private String[] createSymbols(Level level) {
        List<String> deck = new ArrayList<>();
        for (int i = 0; i < level.getPairs(); i++) {
            deck.add(SYMBOLS[i]);
            deck.add(SYMBOLS[i]);
        }
        Collections.shuffle(deck, new Random());
        return deck.toArray(new String[0]);
    }

    /**
     * Procesa el clic sobre un bloque.
     * Ignora bloques ya emparejados, repetidos o un tercer clic durante la pausa.
     */
    public FlipResult flip(int index) {
        if (finished || index < 0 || index >= symbols.length) {
            return FlipResult.IGNORED;
        }
        if (matched[index] || selected.contains(index) || selected.size() >= 2) {
            return FlipResult.IGNORED;
        }

        selected.add(index);

        if (selected.size() == 1) {
            return FlipResult.FIRST_SELECTED;
        }

        attempts++;
        int first = selected.get(0);

        if (symbols[first].equals(symbols[index])) {
            matched[first] = true;
            matched[index] = true;
            selected.clear();
            finished = isBoardComplete();
            return finished ? FlipResult.COMPLETED : FlipResult.MATCH;
        }

        return FlipResult.MISMATCH;
    }

    /** Oculta la pareja que no coincidió; lo llama el controlador al terminar la pausa. */
    public void resolveMismatch() {
        if (selected.size() == 2 && !symbols[selected.get(0)].equals(symbols[selected.get(1)])) {
            selected.clear();
        }
    }

    private boolean isBoardComplete() {
        for (boolean blockMatched : matched) {
            if (!blockMatched) {
                return false;
            }
        }
        return true;
    }

    /**
     * Solo se guarda entre intentos y con la partida en curso.
     * Durante una selección pendiente o una pausa, la lista tiene uno o dos bloques.
     */
    public boolean canSave() {
        return !finished && selected.isEmpty();
    }

    /** Valida un estado recuperado antes de mostrarlo al jugador. */
    public boolean isValidState() {
        if (level == null || symbols == null || matched == null || selected == null) {
            return false;
        }
        if (symbols.length != level.getBlocks() || matched.length != level.getBlocks()) {
            return false;
        }
        if (attempts < 0 || !selected.isEmpty()) {
            return false;
        }

        java.util.Map<String, Integer> counts = new java.util.HashMap<>();
        for (String symbol : symbols) {
            if (symbol == null) {
                return false;
            }
            counts.merge(symbol, 1, Integer::sum);
        }
        if (counts.size() != level.getPairs()) {
            return false;
        }
        for (int count : counts.values()) {
            if (count != 2) {
                return false;
            }
        }

        int matchedBlocks = 0;
        java.util.Map<String, Integer> matchedCounts = new java.util.HashMap<>();
        for (int i = 0; i < matched.length; i++) {
            if (matched[i]) {
                matchedBlocks++;
                matchedCounts.merge(symbols[i], 1, Integer::sum);
            }
        }
        for (int count : matchedCounts.values()) {
            if (count != 2) {
                return false;
            }
        }
        return matchedBlocks % 2 == 0
                && attempts >= matchedBlocks / 2
                && finished == (matchedBlocks == symbols.length);
    }

    public Level getLevel() { return level; }
    public String[] getSymbols() { return symbols.clone(); }
    public String getSymbolAt(int index) { return symbols[index]; }
    public boolean isMatched(int index) { return matched[index]; }
    public boolean isSelected(int index) { return selected.contains(index); }
    public boolean isRevealed(int index) { return matched[index] || selected.contains(index); }
    public int getAttempts() { return attempts; }
    public boolean isFinished() { return finished; }

    public int getPairsFound() {
        int matchedBlocks = 0;
        for (boolean blockMatched : matched) {
            if (blockMatched) {
                matchedBlocks++;
            }
        }
        return matchedBlocks / 2;
    }

    public int getTotalPairs() { return level.getPairs(); }
}
