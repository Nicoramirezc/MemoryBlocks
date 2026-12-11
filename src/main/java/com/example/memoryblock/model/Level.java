package com.example.memoryblock.model;

/** Niveles de dificultad con su tablero y número de parejas. */
public enum Level {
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
