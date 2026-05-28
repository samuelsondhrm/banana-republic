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
import org.bananarepublic.core.board.Harbor;
import org.bananarepublic.core.board.Vertex;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Line;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.List;

public class BoardRenderer {

    private static final double LAYOUT_SIZE = 48.0; 
    private static final double IMAGE_SIZE = 45.0;

    public void render(Board board, Pane container) {
        container.getChildren().clear();

        double paneWidth = container.getWidth() > 0 ? container.getWidth() : 800;
        double paneHeight = container.getHeight() > 0 ? container.getHeight() : 600;
        double centerOffsetX = paneWidth / 2.0;
        double centerOffsetY = paneHeight / 2.0;
        centerOffsetX -= LAYOUT_SIZE * Math.sqrt(3) * 2;
        centerOffsetX += 40.0;

        List<Node> bgGroup = new ArrayList<>();
        List<Node> harborGroup = new ArrayList<>();
        List<Node> tileGroup = new ArrayList<>();
        List<Node> tokenGroup = new ArrayList<>();
        List<Harbor> boardHarbors = getHarborsFromBoard(board);
        for (int i = 0; i < boardHarbors.size(); i++) {
            Harbor harbor = boardHarbors.get(i);
            double[][] points = getVisualHarborPoints(i, centerOffsetX, centerOffsetY);
            double[] p1 = points[0];
            double[] p2 = points[1];
            double mx = (p1[0] + p2[0]) / 2.0;
            double my = (p1[1] + p2[1]) / 2.0;
            double cx = LAYOUT_SIZE * Math.sqrt(3) * 2 + centerOffsetX;
            double cy = centerOffsetY;
            double dx = mx - cx;
            double dy = my - cy;
            double len = Math.sqrt(dx*dx + dy*dy);
            if (len > 0) {
                dx /= len;
                dy /= len;
            }
            
            // Posisi kapal
            double hx = mx + dx * 40; 
            double hy = my + dy * 40;
            
            // Papan Kayu
            Line l1 = new Line(p1[0], p1[1], hx, hy);
            l1.setStroke(Color.web("#8b5a2b"));
            l1.setStrokeWidth(4);
            
            Line l2 = new Line(p2[0], p2[1], hx, hy);
            l2.setStroke(Color.web("#8b5a2b"));
            l2.setStrokeWidth(4);
            
            harborGroup.add(l1);
            harborGroup.add(l2);
            
            StackPane shipPane = createHarborNode(harbor);
            shipPane.setLayoutX(hx - 30);
            shipPane.setLayoutY(hy - 30);
            harborGroup.add(shipPane);
        }

        for (Tile tile : board.getTiles().values()) {
            int q = tile.getGridX();
            int r = tile.getGridY();
            double x = LAYOUT_SIZE * Math.sqrt(3) * (q + r / 2.0);
            double y = LAYOUT_SIZE * 3.0 / 2.0 * r;

            y = -y;
            x += centerOffsetX;
            y += centerOffsetY;

            // Render Background Polygon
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
            hexBg.setFill(Color.web("#d19f68"));
            bgGroup.add(hexBg);

            String assetName = getAssetForTerrain(tile.getType());
            ImageView tileView = new ImageView();
            try {
                Image img = new Image(getClass().getResourceAsStream("/assets/" + assetName));
                tileView.setImage(img);
                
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

            // Render Token (kecuali tile Gurun)
            if (tile.getType() != TerrainType.GURUN && tile.getNumber() > 0) {
                StackPane tokenPane = createNumberToken(tile.getNumber());
                tokenPane.setLayoutX(x - 18);
                tokenPane.setLayoutY(y - 18);
                tokenGroup.add(tokenPane);
            }
        }
        
        container.getChildren().addAll(bgGroup);
        container.getChildren().addAll(harborGroup);
        container.getChildren().addAll(tileGroup);
        container.getChildren().addAll(tokenGroup);
    }

    private StackPane createNumberToken(int number) {
        StackPane pane = new StackPane();
        pane.setPrefSize(36, 36);

        Circle circle = new Circle(18);
        circle.setFill(Color.web("#FFF5E1"));
        circle.setStroke(Color.web("#3F2600"));
        circle.setStrokeWidth(1.5);

        Label lbl = new Label(String.valueOf(number));
        lbl.setFont(Font.font("Cinzel", FontWeight.BOLD, 16));
        
        if (number == 6 || number == 8) {
            lbl.setTextFill(Color.web("#D32F2F"));
        } else {
            lbl.setTextFill(Color.web("#212121"));
        }

        pane.getChildren().addAll(circle, lbl);
        StackPane.setAlignment(lbl, Pos.CENTER);

        pane.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 4, 0, 0, 2);");

        return pane;
    }

    private StackPane createHarborNode(Harbor harbor) {
        StackPane pane = new StackPane();
        pane.setPrefSize(60, 60); 
        
        ImageView shipView = new ImageView();
        try {
            Image shipImg = new Image(getClass().getResourceAsStream("/assets/ship.png"));
            shipView.setImage(shipImg);
            shipView.setFitWidth(55);
            shipView.setFitHeight(55);
        } catch (Exception e) {}
        
        pane.getChildren().add(shipView);
        
        VBox contentBox = new VBox(0);
        contentBox.setAlignment(Pos.CENTER);
        
        if (harbor.getType() == Harbor.HarborType.GENERAL) {
            Label qMark = new Label("?");
            qMark.setFont(Font.font("Cinzel", FontWeight.BOLD, 12));
            qMark.setTextFill(Color.BLACK);
            contentBox.getChildren().add(qMark);
        } else {
            String iconFile = getIconForHarbor(harbor.getType());
            try {
                ImageView resIcon = new ImageView(new Image(getClass().getResourceAsStream("/assets/" + iconFile)));
                resIcon.setFitWidth(12);
                resIcon.setFitHeight(12);
                contentBox.getChildren().add(resIcon);
            } catch (Exception e) {}
        }
        
        String ratioStr = (harbor.getType() == Harbor.HarborType.GENERAL) ? "3:1" : "2:1";
        Label ratioLbl = new Label(ratioStr);
        ratioLbl.setFont(Font.font("Cinzel", FontWeight.BOLD, 8));
        ratioLbl.setTextFill(Color.BLACK);
        
        contentBox.getChildren().add(ratioLbl);
        contentBox.setTranslateY(-8);
        
        pane.getChildren().add(contentBox);
        return pane;
    }

    private double[][] getVisualHarborPoints(int index, double offsetX, double offsetY) {
        int q = 0, r = 0, angle1 = 0, angle2 = 0;
        switch (index % 7) {
            case 0: q = 0; r = 2; angle1 = 210; angle2 = 270; break;
            case 1: q = 2; r = 2; angle1 = 270; angle2 = 330; break;
            case 2: q = 4; r = 0; angle1 = 330; angle2 = 30; break;
            case 3: q = 4; r = -2; angle1 = 30; angle2 = 90; break;
            case 4: q = 2; r = -2; angle1 = 90; angle2 = 150; break;
            case 5: q = 0; r = 0; angle1 = 150; angle2 = 210; break;
            case 6: q = 0; r = 1; angle1 = 150; angle2 = 210; break;
        }
        
        double cx = LAYOUT_SIZE * Math.sqrt(3) * (q + r / 2.0) + offsetX;
        double cy = -(LAYOUT_SIZE * 3.0 / 2.0 * r) + offsetY;
        double p1x = cx + LAYOUT_SIZE * Math.cos(Math.toRadians(angle1));
        double p1y = cy + LAYOUT_SIZE * Math.sin(Math.toRadians(angle1));
        double p2x = cx + LAYOUT_SIZE * Math.cos(Math.toRadians(angle2));
        double p2y = cy + LAYOUT_SIZE * Math.sin(Math.toRadians(angle2));        
        return new double[][]{{p1x, p1y}, {p2x, p2y}};
    }



    private String getIconForHarbor(Harbor.HarborType type) {
        switch (type) {
            case KAYU: return "tree-icon.png";
            case BATU_BATA: return "brick-icon.png";
            case GANDUM: return "wheat-icon.png";
            case BIJIH: return "ore-icon.png";
            case PISANG: return "banana-icon.png";
            default: return "tree-icon.png";
        }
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

    @SuppressWarnings("unchecked")
    private List<Harbor> getHarborsFromBoard(Board board) {
        try {
            java.lang.reflect.Field field = Board.class.getDeclaredField("harbors");
            field.setAccessible(true);
            return (List<Harbor>) field.get(board);
        } catch (Exception e) {
            System.err.println("Gagal mengakses private field harbors di Board.java via Reflection.");
            return new java.util.ArrayList<>();
        }
    }
}
