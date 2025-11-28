package diblo.oceanica.ui;

import diblo.oceanica.servidor.Server;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class OceanicaServerApp extends Application {

    private Server server;
    private TextArea txaLog;

    @Override
    public void start(Stage stage) {
        // 1. Configurar Layout
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #222;"); // Fondo oscuro estilo consola

        // 2. Encabezado
        Label titleLabel = new Label("SERVIDOR - OCEÁNICA");
        titleLabel.setFont(new Font("Arial", 24));
        titleLabel.setStyle("-fx-text-fill: #00ff00;"); // Texto verde tipo terminal

        VBox headerBox = new VBox(titleLabel);
        headerBox.setPadding(new Insets(0, 0, 10, 0));
        root.setTop(headerBox);

        // 3. Área de Log
        txaLog = new TextArea();
        txaLog.setEditable(false); // Solo lectura
        txaLog.setWrapText(true);
        // Estilo tipo consola (fondo negro, letra verde)
        txaLog.setStyle("-fx-control-inner-background: black; -fx-text-fill: lime; -fx-font-family: 'Consolas', 'Monospaced';");

        root.setCenter(txaLog);

        // 4. Iniciar el Servidor Lógico
        server = new Server(msg -> writeLog(msg));

        // 5. Escena
        Scene scene = new Scene(root, 600, 400);
        stage.setTitle("Servidor Oceánica");
        stage.setScene(scene);

        // Al cerrar la ventana, matamos todos los hilos del servidor
        stage.setOnCloseRequest(e -> {
            System.out.println("Cerrando servidor...");
            System.exit(0);
        });

        stage.show();
    }

    // Método seguro para escribir en la UI desde otros hilos
    private void writeLog(String msg) {
        Platform.runLater(() -> {
            txaLog.appendText(msg + "\n");
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}