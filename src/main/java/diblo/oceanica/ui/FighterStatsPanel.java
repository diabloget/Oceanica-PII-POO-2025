package diblo.oceanica.ui;

import diblo.oceanica.models.Fighter;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.List;

public class FighterStatsPanel extends HBox {

    public FighterStatsPanel() {
        this.setSpacing(20);
        this.setPadding(new Insets(10));
        this.setStyle("-fx-background-color: #2b2b2b; -fx-border-color: white;");
    }

    public void updateStats(List<Fighter> fighters) {
        this.getChildren().clear();

        for (Fighter f : fighters) {
            this.getChildren().add(createFighterCard(f));
        }
    }

    private VBox createFighterCard(Fighter f) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: #444; -fx-padding: 8; -fx-background-radius: 5;");
        card.setPrefWidth(150);

        // Imagen
        ImageView imgView = new ImageView();
        Image img = ImageLoader.getImage(f.getImageName());
        if(img != null) {
            imgView.setImage(img);
            imgView.setFitHeight(50);
            imgView.setFitWidth(50);
        }

        Label nameLbl = new Label(f.getName());
        nameLbl.setTextFill(Color.WHITE);
        nameLbl.setFont(Font.font("Arial", 14));

        // Barras de estado simplificadas
        card.getChildren().addAll(
                imgView,
                nameLbl,
                createStatRow("Poder", f.getPower(), Color.RED),
                createStatRow("Resist", f.getResistance(), Color.BLUE),
                createStatRow("Sanidad", f.getSanity(), Color.GREEN)
        );

        return card;
    }

    private HBox createStatRow(String label, int value, Color c) {
        Label lbl = new Label(label);
        lbl.setTextFill(Color.LIGHTGRAY);
        lbl.setPrefWidth(60);

        ProgressBar pb = new ProgressBar(value / 100.0);
        pb.setPrefWidth(80);
        pb.setStyle("-fx-accent: " + toHexString(c) + ";");

        return new HBox(5, lbl, pb);
    }

    private String toHexString(Color c) {
        return String.format("#%02X%02X%02X",
                (int) (c.getRed() * 255),
                (int) (c.getGreen() * 255),
                (int) (c.getBlue() * 255));
    }
}