package org.bananarepublic.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.bananarepublic.core.board.Board;
import org.bananarepublic.core.board.TerrainType;
import org.bananarepublic.core.board.Tile;
import javafx.scene.shape.Polygon;
import javafx.scene.Node;
import java.util.ArrayList;
import java.util.List;

public class BoardRenderer {

    // Ukuran matematika untuk penempatan (termasuk gap)
    private static final double LAYOUT_SIZE = 57.0; 
    // Ukuran asli gambar tile (lebih kecil dari layout untuk menyisakan gap)
    private static final double IMAGE_SIZE = 54.0;

    public void render(Board board, Pane container) {
        container.getChildren().clear();

        // Gunakan getWidth dan getHeight dari container (pastikan sudah dirender oleh JavaFX)
        double paneWidth = container.getWidth() > 0 ? container.getWidth() : 800;
        double paneHeight = container.getHeight() > 0 ? container.getHeight() : 600;

        double centerOffsetX = paneWidth / 2.0;
        double centerOffsetY = paneHeight / 2.0;
        
        // Offset tambahan karena pusat board (r=0) memiliki q dari 0 sampai 4, 
        // sehingga nilai x rata-ratanya ada di q=2.
        centerOffsetX -= LAYOUT_SIZE * Math.sqrt(3) * 2;
        
        // Geser sedikit ke kanan agar tidak menutupi tombol REVEAL SECRET
        centerOffsetX += 40.0;

        List<Node> bgGroup = new ArrayList<>();
        List<Node> tileGroup = new ArrayList<>();
        List<Node> tokenGroup = new ArrayList<>();

        for (Tile tile : board.getTiles().values()) {
            int q = tile.getGridX();
            int r = tile.getGridY();

            // Pointy-topped hexagon math untuk axial coordinates (q, r) menggunakan LAYOUT_SIZE
            double x = LAYOUT_SIZE * Math.sqrt(3) * (q + r / 2.0);
            double y = LAYOUT_SIZE * 3.0 / 2.0 * r;

            y = -y; // Invert Y coordinate

            x += centerOffsetX;
            y += centerOffsetY;

            // 0. Render Background Polygon (warna cream/pasir untuk gap)
            Polygon hexBg = new Polygon();
            double w = Math.sqrt(3) / 2 * LAYOUT_SIZE;
            hexBg.getPoints().addAll(
                x, y - LAYOUT_SIZE,
                x + w, y - LAYOUT_SIZE / 2,
                x + w, y + LAYOUT_SIZE / 2,
                x, y + LAYOUT_SIZE,
                x - w, y + LAYOUT_SIZE / 2,
                x - w, y - LAYOUT_SIZE / 2
            );
            hexBg.setFill(Color.web("#d19f68")); // Warna mirip panel kayu / pasir
            bgGroup.add(hexBg);

            // 1. Render Tile Image
            String assetName = getAssetForTerrain(tile.getType());
            ImageView tileView = new ImageView();
            try {
                Image img = new Image(getClass().getResourceAsStream("/assets/" + assetName));
                tileView.setImage(img);
                
                // Ukuran gambar menggunakan IMAGE_SIZE agar ada gap antar tile
                double width = Math.sqrt(3) * IMAGE_SIZE;
                double height = 2 * IMAGE_SIZE;
                
                tileView.setFitWidth(width);
                tileView.setFitHeight(height);
                
                tileView.setLayoutX(x - width / 2);
                tileView.setLayoutY(y - height / 2);
                
                tileGroup.add(tileView);
            } catch (Exception e) {
                System.err.println("Gagal meload asset: " + assetName);
            }

            // 2. Render Number Token (kecuali Gurun)
            if (tile.getType() != TerrainType.GURUN && tile.getNumber() > 0) {
                StackPane tokenPane = createNumberToken(tile.getNumber());
                tokenPane.setLayoutX(x - 18); // 18 = setengah lebar token (36/2)
                tokenPane.setLayoutY(y - 18);
                tokenGroup.add(tokenPane);
            }
        }
        
        // Gabungkan semuanya secara berurutan agar z-index nya benar
        container.getChildren().addAll(bgGroup);
        container.getChildren().addAll(tileGroup);
        container.getChildren().addAll(tokenGroup);
    }

    private StackPane createNumberToken(int number) {
        StackPane pane = new StackPane();
        pane.setPrefSize(36, 36);

        Circle circle = new Circle(18);
        circle.setFill(Color.web("#FFF5E1")); // Putih kekuningan
        circle.setStroke(Color.web("#3F2600"));
        circle.setStrokeWidth(1.5);

        Label lbl = new Label(String.valueOf(number));
        lbl.setFont(Font.font("Cinzel", FontWeight.BOLD, 16));
        
        // Aturan: 6 dan 8 berwarna merah
        if (number == 6 || number == 8) {
            lbl.setTextFill(Color.web("#D32F2F")); // Merah
        } else {
            lbl.setTextFill(Color.web("#212121")); // Hitam
        }

        pane.getChildren().addAll(circle, lbl);
        StackPane.setAlignment(lbl, Pos.CENTER);

        // Tambahkan efek bayangan kecil
        pane.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 4, 0, 0, 2);");

        return pane;
    }

    private String getAssetForTerrain(TerrainType type) {
        if (type == null) return "desert-tile.png"; // Fallback
        switch (type) {
            case HUTAN: return "forest-tile.png";
            case LADANG: return "wheat-field-tile.png";
            case KEBUN_PISANG: return "banana-field-tile.png";
            case BUKIT: return "brick-hill-tile.png";
            case GUNUNG: return "ore-mine-tile.png";
            case GURUN: return "desert-tile.png";
            default: return "desert-tile.png";
        }
    }
}
