package diblo.oceanica.ui;

import diblo.oceanica.cliente.Client;
import diblo.oceanica.models.Fighter;
import diblo.oceanica.models.commands.Command;
import diblo.oceanica.models.commands.CommandFactory;
import diblo.oceanica.models.commands.CommandSetupPlayer;
import diblo.oceanica.models.commands.CommandUtil;
import diblo.oceanica.models.Cell;
import diblo.oceanica.models.CivilizationMap;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OceanicaClientApp extends Application {

    private Client client;
    private TextArea txaLog;
    private TextField txfCommand;

    // Componentes Visuales
    private MapPanel myMapPanel;
    private FlowPane mapsContainer;
    private FighterStatsPanel sideStatsPanel; // Panel derecho visual
    private Label lblTotalLife, lblDestroyedCells; // Stats globales
    private HBox fightersTextStatsBox; // Stats de texto abajo (Bob Esponja 40/120)

    private final Map<String, MapPanel> playerPanels = new HashMap<>();
    private String playerName;
    private List<Fighter> myFighters; // Guardamos referencia para cálculos

    @Override
    public void start(Stage stage) {
        // 1. Login
        TextInputDialog dialog = new TextInputDialog("Jugador1");
        dialog.setTitle("Oceánica");
        dialog.setHeaderText("Bienvenido al Océano");
        dialog.setContentText("Nombre de Civilización:");
        Optional<String> result = dialog.showAndWait();
        if (!result.isPresent()) System.exit(0);
        playerName = result.orElse("JugadorAnonimo");

        // 2. Selección
        CharacterSelectionDialog charDialog = new CharacterSelectionDialog();
        Optional<List<Fighter>> fightersOpt = charDialog.showAndWait();
        if (!fightersOpt.isPresent()) System.exit(0);
        myFighters = fightersOpt.get();

        // 3. Layout Principal (BorderPane)
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        root.setStyle("-fx-background-color: #1a1a1a;");

        // --- CENTRO: Mapas y Stats de Texto ---
        VBox centerLayout = new VBox(15);
        centerLayout.setPadding(new Insets(10));

        // Contenedor de Mapas
        mapsContainer = new FlowPane();
        mapsContainer.setHgap(20);
        mapsContainer.setVgap(20);
        mapsContainer.setAlignment(Pos.CENTER);

        // Crear MI mapa
        myMapPanel = new MapPanel(true);
        playerPanels.put(playerName, myMapPanel);
        mapsContainer.getChildren().add(createMapContainer(playerName, myMapPanel, true));

        // Panel de Estadísticas de Texto (Debajo del mapa, estilo Profesor)
        VBox statsDashboard = createStatsDashboard();

        centerLayout.getChildren().addAll(mapsContainer, statsDashboard);
        root.setCenter(centerLayout);

        // --- DERECHA: Cartas Visuales de Luchadores ---
        sideStatsPanel = new FighterStatsPanel();
        sideStatsPanel.updateStats(myFighters);
        // Rotar a vertical para que quede a la derecha
        VBox rightBox = new VBox(10);
        rightBox.setPadding(new Insets(10));
        rightBox.setStyle("-fx-background-color: #222; -fx-border-color: #444;");
        rightBox.getChildren().addAll(new Label("MIS GUERREROS"), sideStatsPanel);
        // Hack: FighterStatsPanel es HBox, vamos a dejarlo así o ajustarlo si se ve raro
        // Lo ideal sería que FighterStatsPanel fuera VBox, pero usaremos el HBox arriba del log o a la derecha

        // MEJOR: Poner el log a la izquierda y las cartas a la derecha
        root.setRight(rightBox);

        // --- IZQUIERDA: Bitácora ---
        VBox leftBox = new VBox(5);
        Label lLog = new Label("Bitácora de Batalla");
        lLog.setTextFill(Color.LIME);
        txaLog = new TextArea();
        txaLog.setEditable(false);
        txaLog.setWrapText(true);
        txaLog.setPrefWidth(250);
        txaLog.setStyle("-fx-control-inner-background: black; -fx-text-fill: #00ff00;");
        leftBox.getChildren().addAll(lLog, txaLog);
        root.setLeft(leftBox);

        // --- ABAJO: Comandos ---
        HBox bottomBox = new HBox(10);
        bottomBox.setPadding(new Insets(10));
        bottomBox.setAlignment(Pos.CENTER_LEFT);

        Label lCmd = new Label("Comando >");
        lCmd.setTextFill(Color.WHITE);
        lCmd.setFont(Font.font("Monospaced", FontWeight.BOLD, 14));

        txfCommand = new TextField();
        txfCommand.setStyle("-fx-background-color: #333; -fx-text-fill: white; -fx-font-family: 'Monospaced';");
        HBox.setHgrow(txfCommand, Priority.ALWAYS);

        Button btnSend = new Button("EJECUTAR");
        btnSend.setStyle("-fx-background-color: #444; -fx-text-fill: white; -fx-font-weight: bold;");

        btnSend.setOnAction(e -> sendCommand());
        txfCommand.setOnAction(e -> sendCommand());

        bottomBox.getChildren().addAll(lCmd, txfCommand, btnSend);
        root.setBottom(bottomBox);

        // 4. Cliente y Conexión
        client = new Client(this, playerName);
        try {
            CommandSetupPlayer cmdSetup = CommandSetupPlayer.create(myFighters);
            client.objectSender.writeObject(cmdSetup);
        } catch (IOException ex) {
            writeLog("Error enviando config: " + ex.getMessage());
        }

        // 5. Escena Final
        Scene scene = new Scene(root, 1350, 800);
        stage.setTitle("Oceánica - " + playerName);
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> System.exit(0));
        stage.show();

        // Calcular stats iniciales (todo al 100%)
        refreshGameStats();
    }

    // --- CREACIÓN DEL DASHBOARD DE TEXTO (ESTILO BLUE CONSOLE) ---
    private VBox createStatsDashboard() {
        VBox box = new VBox(10);
        box.setStyle("-fx-background-color: #001a33; -fx-padding: 15; -fx-border-color: #004d99; -fx-border-width: 2;");

        // Fila 1: Globales
        HBox globalRow = new HBox(30);
        globalRow.setAlignment(Pos.CENTER);

        lblTotalLife = new Label("Vida: 100%");
        lblTotalLife.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        lblTotalLife.setTextFill(Color.WHITE);

        lblDestroyedCells = new Label("Casillas destruidas: 0");
        lblDestroyedCells.setFont(Font.font("Arial", 20));
        lblDestroyedCells.setTextFill(Color.LIGHTGRAY);

        globalRow.getChildren().addAll(lblTotalLife, lblDestroyedCells);

        // Fila 2: Por Luchador (Se llenará dinámicamente)
        fightersTextStatsBox = new HBox(20);
        fightersTextStatsBox.setAlignment(Pos.CENTER);

        box.getChildren().addAll(globalRow, new Separator(), fightersTextStatsBox);
        return box;
    }

    // --- LÓGICA MATEMÁTICA DE ESTADÍSTICAS ---
    private void refreshGameStats() {
        if (myMapPanel == null || myMapPanel.getMap() == null) return;

        CivilizationMap map = myMapPanel.getMap();
        Cell[][] grid = map.getGrid();

        int totalCells = CivilizationMap.ROWS * CivilizationMap.COLS; // 600
        int destroyedCount = 0;

        // Mapas para contar celdas por luchador
        Map<String, Integer> fighterTotalCells = new HashMap<>();
        Map<String, Integer> fighterAliveCells = new HashMap<>();

        // Inicializar contadores con los nombres de mis luchadores
        for(Fighter f : myFighters) {
            fighterTotalCells.put(f.getName(), 0);
            fighterAliveCells.put(f.getName(), 0);
        }

        // Recorrer matriz una vez
        for (int i = 0; i < CivilizationMap.ROWS; i++) {
            for (int j = 0; j < CivilizationMap.COLS; j++) {
                Cell c = grid[i][j];
                String ownerFighter = c.getOwnerFighterName();

                if (c.isDestroyed()) {
                    destroyedCount++;
                }

                // Si la celda pertenece a uno de mis luchadores (y no es nula)
                if (ownerFighter != null && fighterTotalCells.containsKey(ownerFighter)) {
                    fighterTotalCells.put(ownerFighter, fighterTotalCells.get(ownerFighter) + 1);
                    if (!c.isDestroyed()) {
                        fighterAliveCells.put(ownerFighter, fighterAliveCells.get(ownerFighter) + 1);
                    }
                }
            }
        }

        // 1. Actualizar Globales
        double totalLifePercent = 100.0 - ((double)destroyedCount / totalCells * 100.0);
        lblTotalLife.setText(String.format("Vida: %.1f%%", totalLifePercent));
        lblTotalLife.setTextFill(totalLifePercent < 30 ? Color.RED : Color.WHITE);
        lblDestroyedCells.setText("Casillas destruidas: " + destroyedCount);

        // 2. Actualizar Fila de Luchadores (Bob Esponja 40 de 120)
        fightersTextStatsBox.getChildren().clear();

        for (Fighter f : myFighters) {
            String name = f.getName();
            int total = fighterTotalCells.get(name);
            int alive = fighterAliveCells.get(name);

            // Calcular porcentaje de vida individual
            double pct = (total == 0) ? 0 : ((double)alive / total * 100.0);

            VBox fighterBox = new VBox(5);
            fighterBox.setAlignment(Pos.CENTER);
            fighterBox.setStyle("-fx-background-color: #003366; -fx-padding: 8; -fx-background-radius: 5;");

            Label lName = new Label(name);
            lName.setTextFill(Color.CYAN);
            lName.setFont(Font.font("Arial", FontWeight.BOLD, 14));

            Label lPct = new Label(String.format("%.0f%%", pct));
            lPct.setTextFill(pct < 50 ? Color.ORANGE : Color.WHITE);
            lPct.setFont(Font.font("Arial", FontWeight.BOLD, 18));

            Label lCount = new Label(alive + " de " + total + " casillas");
            lCount.setTextFill(Color.LIGHTGRAY);

            fighterBox.getChildren().addAll(lName, lPct, lCount);
            fightersTextStatsBox.getChildren().add(fighterBox);
        }
    }

    // --- MÉTODO DE ACTUALIZACIÓN DEL SERVIDOR ---
    public void updateMapCell(int x, int y, double health, boolean isDestroyed, String owner, String fighterName,
                              boolean v, boolean w, boolean r, boolean k) {
        Platform.runLater(() -> {
            MapPanel targetPanel = playerPanels.get(owner);

            if (targetPanel == null) {
                targetPanel = new MapPanel(false);
                playerPanels.put(owner, targetPanel);
                mapsContainer.getChildren().add(createMapContainer(owner, targetPanel, false));
            }

            Cell c = targetPanel.getMap().getCell(x, y);
            if (c != null) {
                c.setHealth(health);
                if (isDestroyed) c.setHealth(0);
                c.setOwnerName(owner);
                if (fighterName != null && !fighterName.equals("null")) {
                    c.setOwnerFighterName(fighterName);
                }

                // Actualización Visual (Iconos)
                c.setHasVolcano(v);
                c.setHasWhirlpool(w);
                c.setRadioactive(r);
                c.setHasKraken(k);

                targetPanel.draw();

                // IMPORTANTE: Si es mi mapa, recalcular estadísticas
                if (owner.equals(playerName)) {
                    refreshGameStats();
                }
            }
        });
    }

    // ... (Resto de métodos auxiliares: createMapContainer, sendCommand, etc. iguales que antes) ...

    private VBox createMapContainer(String title, MapPanel panel, boolean isMe) {
        VBox box = new VBox(5);
        Label lbl = new Label(isMe ? "Yo: " + title : "Enemigo: " + title);
        lbl.setStyle(isMe ? "-fx-text-fill: #00ff00; -fx-font-weight: bold;" : "-fx-text-fill: #ff5555; -fx-font-weight: bold;");
        box.getChildren().addAll(lbl, panel);
        box.setStyle("-fx-border-color: #555; -fx-padding: 5;");
        return box;
    }

    private void sendCommand() {
        String text = txfCommand.getText().trim();
        if(text.isEmpty()) return;
        String[] args = CommandUtil.tokenizerArgs(text);
        if(args.length>0){
            Command cmd = CommandFactory.getCommand(args);
            if(cmd!=null) {
                try{ client.objectSender.writeObject(cmd); txfCommand.clear(); }
                catch(Exception e){ writeLog("Error: "+e.getMessage());}
            }
        }
    }

    public void writeLog(String msg) { Platform.runLater(() -> txaLog.appendText(msg + "\n")); }
    public static void main(String[] args) { launch(args); }
}