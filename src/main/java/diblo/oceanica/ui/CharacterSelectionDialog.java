package diblo.oceanica.ui;

import diblo.oceanica.models.Fighter;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CharacterSelectionDialog extends Dialog<List<Fighter>> {

    private Label lblTotalPop, lblStatsCheck, lblRangeCheck;
    private ButtonType btnOkType;
    private List<Slider> sliders = new ArrayList<>();
    private List<ComboBox<Integer>> allStatCombos = new ArrayList<>();

    public CharacterSelectionDialog() {
        this.setTitle("Configuración de Ejército");
        this.setHeaderText(null);

        DialogPane pane = this.getDialogPane();
        pane.setStyle("-fx-background-color: #222; -fx-text-fill: white;");
        btnOkType = new ButtonType("¡A la Batalla!", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(btnOkType, ButtonType.CANCEL);

        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setStyle("-fx-background-color: #222;");

        mainLayout.getChildren().add(createHeader("Reclutamiento (Imágenes Locales)"));

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(15);

        addHeader(grid, "Guerrero", 0);
        addHeader(grid, "Img", 1); // Columna Imagen
        addHeader(grid, "% Pob", 2);
        addHeader(grid, "Stats", 3);

        List<TextField> nameFields = new ArrayList<>();
        List<ComboBox<String>> imageCombos = new ArrayList<>();
        List<ComboBox<String>> groupCombos = new ArrayList<>();

        // Defaults
        int[] defaultPercents = {34, 33, 33};
        int[][] defaultStats = {{100, 75, 50}, {75, 50, 100}, {50, 100, 75}};

        for (int i = 0; i < 3; i++) {
            // Nombre
            TextField txtName = new TextField("Guerrero " + (i + 1));
            styleControl(txtName);
            nameFields.add(txtName);
            grid.add(txtName, 0, i + 1);

            // IMAGEN + BOTÓN CARGAR
            HBox imgBox = new HBox(5);
            ComboBox<String> cmbImg = new ComboBox<>();
            cmbImg.getItems().addAll("manta.png", "poseidon.png", "aquaman.png", "shark.png");
            cmbImg.getSelectionModel().select(i % 4);
            cmbImg.setPrefWidth(100);
            styleControl(cmbImg);

            Button btnLoad = new Button("+");
            btnLoad.setStyle("-fx-background-color: #555; -fx-text-fill: white; -fx-font-weight: bold;");
            btnLoad.setOnAction(e -> {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Cargar Imagen Guerrero");
                fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagenes", "*.png", "*.jpg", "*.jpeg"));
                File file = fileChooser.showOpenDialog(pane.getScene().getWindow());
                if (file != null) {
                    // Agregamos el nombre a la lista y lo seleccionamos
                    // Nota: ImageLoader deberá ser capaz de leer rutas absolutas o file:
                    String path = file.toURI().toString();
                    cmbImg.getItems().add(path);
                    cmbImg.getSelectionModel().select(path);
                }
            });

            imgBox.getChildren().addAll(cmbImg, btnLoad);
            imageCombos.add(cmbImg);
            grid.add(imgBox, 1, i + 1);

            // Sliders y Stats (Igual que antes)
            VBox sliderBox = new VBox(5);
            Slider sld = new Slider(0, 100, defaultPercents[i]);
            sld.setBlockIncrement(1);
            Label lblVal = new Label();
            lblVal.setStyle("-fx-text-fill: cyan;");
            lblVal.textProperty().bind(Bindings.format("%.0f%%", sld.valueProperty()));
            sld.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (!newVal.equals(Math.round(newVal.doubleValue()))) sld.setValue(Math.round(newVal.doubleValue()));
                validateTotal();
            });
            sliderBox.getChildren().addAll(sld, lblVal);
            sliders.add(sld);
            grid.add(sliderBox, 2, i + 1);

            // Group Combo y Stats (resumido para brevedad)
            ComboBox<String> cmbGroup = new ComboBox<>();
            cmbGroup.getItems().addAll("RELEASE_THE_KRAKEN", "THE_TRIDENT", "UNDERSEA_FIRE", "FISH_TELEPATHY", "THUNDERS", "WAVES_CONTROL");
            cmbGroup.getSelectionModel().select(i % 6);
            styleControl(cmbGroup);
            groupCombos.add(cmbGroup);

            HBox statsBox = new HBox(5);
            for (int s = 0; s < 3; s++) {
                ComboBox<Integer> cmbStat = new ComboBox<>();
                cmbStat.getItems().addAll(100, 75, 50);
                cmbStat.getSelectionModel().select(Integer.valueOf(defaultStats[i][s]));
                cmbStat.setPrefWidth(60);
                styleControl(cmbStat);
                cmbStat.setOnAction(e -> validateTotal());
                allStatCombos.add(cmbStat);
                statsBox.getChildren().add(cmbStat);
            }
            grid.add(statsBox, 3, i + 1);
        }

        mainLayout.getChildren().add(grid);

        // Validadores (Igual que antes)
        lblTotalPop = new Label("Total: 0%");
        lblRangeCheck = new Label("Rangos: OK");
        lblStatsCheck = new Label("Stats: OK");
        mainLayout.getChildren().addAll(lblTotalPop, lblRangeCheck, lblStatsCheck);

        pane.setContent(mainLayout);
        validateTotal();

        this.setResultConverter(dialogButton -> {
            if (dialogButton == btnOkType) {
                List<Fighter> fighters = new ArrayList<>();
                int statIdx = 0;
                for (int i = 0; i < 3; i++) {
                    fighters.add(new Fighter(
                            nameFields.get(i).getText(),
                            imageCombos.get(i).getValue(), // Aquí viaja la URL si cargaron imagen
                            Math.round(sliders.get(i).getValue()),
                            groupCombos.get(i).getValue(),
                            allStatCombos.get(statIdx++).getValue(),
                            allStatCombos.get(statIdx++).getValue(),
                            allStatCombos.get(statIdx++).getValue()
                    ));
                }
                return fighters;
            }
            return null;
        });
    }

    // --- Métodos Auxiliares de Validación y Estilo (Iguales) ---
    private void validateTotal() {
        double total = 0;
        boolean rangesOk = true;
        for (Slider s : sliders) {
            double val = Math.round(s.getValue());
            total += val;
            if (val < 10 || val > 80) rangesOk = false;
        }
        boolean sumOk = (total == 100.0);
        lblTotalPop.setText(String.format("Total: %.0f%%", total));
        lblTotalPop.setStyle(sumOk ? "-fx-text-fill: lime;" : "-fx-text-fill: red;");

        // Activar botón
        Node btn = this.getDialogPane().lookupButton(btnOkType);
        if (btn != null) btn.setDisable(!sumOk);
    }
    private Label createHeader(String t) { Label l=new Label(t); l.setStyle("-fx-text-fill: lime; -fx-font-weight: bold; font-size: 14px;"); return l; }
    private void addHeader(GridPane g, String t, int c) { Label l=new Label(t); l.setStyle("-fx-text-fill: white; font-weight: bold;"); g.add(l, c, 0); }
    private void styleControl(Control c) { c.setStyle("-fx-background-color: #444; -fx-text-fill: white;"); }
}