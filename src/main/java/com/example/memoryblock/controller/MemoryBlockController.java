package com.example.memoryblock.controller;

import com.example.memoryblock.model.GameStorage;
import com.example.memoryblock.model.MemoryBlockModel;
import com.example.memoryblock.model.MemoryBlockModel.FlipResult;
import com.example.memoryblock.model.MemoryBlockModel.Level;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador: conecta los eventos de la vista (FXML) con la lógica del modelo.
 * La lógica del juego vive en el modelo; aquí solo se manejan eventos y se actualiza la vista.
 */
public class MemoryBlockController {
    private static final String HIDDEN = "?";
    private static final String HIDDEN_STYLE =
            "-fx-font-size: 24; -fx-background-color: #455a64; -fx-text-fill: white; "
                    + "-fx-background-radius: 8; -fx-min-width: 72; -fx-min-height: 62;";
    private static final String VISIBLE_STYLE =
            "-fx-font-size: 24; -fx-background-color: #ffffff; -fx-text-fill: #263238; "
                    + "-fx-border-color: #90a4ae; -fx-border-radius: 8; -fx-background-radius: 8; "
                    + "-fx-min-width: 72; -fx-min-height: 62;";
    private static final String MATCHED_STYLE =
            "-fx-font-size: 24; -fx-background-color: #c8e6c9; -fx-text-fill: #1b5e20; "
                    + "-fx-border-color: #81c784; -fx-border-radius: 8; -fx-background-radius: 8; "
                    + "-fx-min-width: 72; -fx-min-height: 62;";

    // Controles de la vista, inyectados por FXML.
    @FXML private ComboBox<Level> cmbNivel;
    @FXML private Button btnNuevaPartida;
    @FXML private Button btnGuardar;
    @FXML private Button btnContinuar;
    @FXML private GridPane gridTablero;
    @FXML private Label lblNivel;
    @FXML private Label lblIntentos;
    @FXML private Label lblParejas;
    @FXML private Label lblMensaje;

    // Modelo de la partida y persistencia.
    private final GameStorage storage = new GameStorage();
    private final List<Button> blockButtons = new ArrayList<>();
    private MemoryBlockModel model;
    private PauseTransition pause;

    @FXML
    public void initialize() {
        cmbNivel.getItems().setAll(Level.values());
        cmbNivel.getSelectionModel().select(Level.FACIL);
        btnGuardar.setDisable(true);
        lblNivel.setText("Nivel: —");
        lblIntentos.setText("Intentos: 0");
        lblParejas.setText("Parejas: 0 / 0");
        mostrarMensaje("Elige un nivel y pulsa «Nueva partida».", false);
    }

    @FXML
    private void onNuevaPartida() {
        detenerPausa();
        Level level = cmbNivel.getValue() == null ? Level.FACIL : cmbNivel.getValue();
        model = new MemoryBlockModel(level);
        construirTablero();
        actualizarVista();
        mostrarMensaje("Encuentra todas las parejas. Voltea dos bloques por intento.", false);
    }

    @FXML
    private void onGuardar() {
        if (model == null || !model.canSave()) {
            mostrarMensaje("Guarda entre intentos, cuando el tablero esté listo.", true);
            return;
        }
        try {
            storage.save(model);
            mostrarMensaje("Partida guardada correctamente.", false);
        } catch (IOException e) {
            mostrarMensaje("No se pudo guardar la partida: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onContinuar() {
        try {
            MemoryBlockModel loaded = storage.load();
            detenerPausa();
            model = loaded;
            construirTablero();
            actualizarVista();
            mostrarMensaje("Partida recuperada. Continúa desde donde la dejaste.", false);
        } catch (IOException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void onBlockClick(int index) {
        if (model == null) {
            return;
        }

        FlipResult result = model.flip(index);
        actualizarVista();

        switch (result) {
            case FIRST_SELECTED ->
                    mostrarMensaje("Selecciona el segundo bloque.", false);
            case MATCH ->
                    mostrarMensaje("¡Pareja encontrada!", false);
            case MISMATCH -> {
                mostrarMensaje("No coinciden. Se ocultarán en un segundo...", true);
                iniciarPausa();
            }
            case COMPLETED -> mostrarMensaje(
                    "¡Felicidades! Completaste el tablero en " + model.getAttempts() + " intentos.", false);
            case IGNORED -> {
                // Un bloque repetido, ya emparejado o un tercer clic durante la pausa no cuenta.
            }
        }
    }

    private void iniciarPausa() {
        detenerPausa();
        pause = new PauseTransition(Duration.seconds(1));
        pause.setOnFinished(event -> {
            model.resolveMismatch();
            actualizarVista();
            mostrarMensaje("Intenta otra pareja.", false);
        });
        pause.play();
    }

    private void detenerPausa() {
        if (pause != null) {
            pause.stop();
            pause = null;
        }
    }

    private void construirTablero() {
        gridTablero.getChildren().clear();
        blockButtons.clear();

        Level level = model.getLevel();
        for (int row = 0; row < level.getRows(); row++) {
            for (int column = 0; column < level.getColumns(); column++) {
                int index = row * level.getColumns() + column;
                Button button = new Button(HIDDEN);
                button.setStyle(HIDDEN_STYLE);
                button.setOnAction(event -> onBlockClick(index));
                gridTablero.add(button, column, row);
                blockButtons.add(button);
            }
        }
    }

    private void actualizarVista() {
        if (model == null) {
            return;
        }

        lblNivel.setText("Nivel: " + model.getLevel());
        lblIntentos.setText("Intentos: " + model.getAttempts());
        lblParejas.setText("Parejas: " + model.getPairsFound() + " / " + model.getTotalPairs());

        for (int i = 0; i < blockButtons.size(); i++) {
            Button button = blockButtons.get(i);
            if (model.isMatched(i)) {
                button.setText(model.getSymbolAt(i));
                button.setStyle(MATCHED_STYLE);
            } else if (model.isSelected(i)) {
                button.setText(model.getSymbolAt(i));
                button.setStyle(VISIBLE_STYLE);
            } else {
                button.setText(HIDDEN);
                button.setStyle(HIDDEN_STYLE);
            }
        }

        btnGuardar.setDisable(!model.canSave());
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.setStyle(esError
                ? "-fx-text-fill: #c62828; -fx-font-weight: bold;"
                : "-fx-text-fill: #37474f;");
    }
}
