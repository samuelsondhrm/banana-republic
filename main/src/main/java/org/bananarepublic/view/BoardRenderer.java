package org.bananarepublic.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.bananarepublic.core.board.Board;
import org.bananarepublic.core.board.Edge;
import org.bananarepublic.core.board.Harbor;
import org.bananarepublic.core.board.Structure;
import org.bananarepublic.core.board.StructureType;
import org.bananarepublic.core.board.TerrainType;
import org.bananarepublic.core.board.Tile;
import org.bananarepublic.core.board.Vertex;
import org.bananarepublic.viewmodel.BoardInteractionMode;
import org.bananarepublic.viewmodel.GameViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BoardRenderer {

    private static final double LAYOUT_SIZE = 48.0;
    private static final double IMAGE_SIZE  = 45.0;

    // Radius/ukuran elemen interaktif
    private static final double VERTEX_RADIUS_IDLE    = 7.0;
    private static final double VERTEX_RADIUS_ACTIVE  = 11.0;
    private static final double EDGE_STROKE_WIDTH     = 5.0;

    private final GameViewModel gameVM;
    private double centerOffsetX, centerOffsetY;

    // Layer-layer rendering (urutan z-order penting)
    private final List<Node> bgLayer = new ArrayList<>();
    private final List<Node> harborLayer = new ArrayList<>();
    private final List<Node> tileLayer = new ArrayList<>();
    private final List<Node> tokenLayer = new ArrayList<>();
    private final javafx.scene.Group nimonLayer = new javafx.scene.Group();
    private final List<Node> edgeLayer = new ArrayList<>();
    private final List<Node> vertexLayer = new ArrayList<>();
    private final List<Node> structLayer = new ArrayList<>(); // reserved
    private final List<Node> tileClickLayer = new ArrayList<>();

    public BoardRenderer(GameViewModel gameVM) {
        this.gameVM = gameVM;
    }

    public void render(Board board, Pane container) {
        container.getChildren().clear();
        bgLayer.clear(); harborLayer.clear(); tileLayer.clear();
        tokenLayer.clear(); nimonLayer.getChildren().clear(); edgeLayer.clear(); vertexLayer.clear(); structLayer.clear(); tileClickLayer.clear();

        double paneWidth  = container.getWidth()  > 0 ? container.getWidth()  : 800;
        double paneHeight = container.getHeight() > 0 ? container.getHeight() : 600;
        centerOffsetX = paneWidth / 2.0 - LAYOUT_SIZE * Math.sqrt(3) * 2 + 40.0;
        centerOffsetY = paneHeight / 2.0;

        // 1. Tiles + harbors (sudah ada, tidak berubah)
        renderTilesAndHarbors(board);

        // 2. Edges — render sebagai Line interaktif
        renderEdges(board);

        // 3. Vertices — render sebagai Circle interaktif
        renderVertices(board);

        // 4. Structures yang sudah ada di board (Post, Lab, Road)
        renderExistingStructures(board);

        // 5. Commit semua layer ke container (z-order: bg -> harbor -> tile -> token -> edge -> vertex -> struct)
        container.getChildren().addAll(bgLayer);
        container.getChildren().addAll(harborLayer);
        container.getChildren().addAll(tileLayer);
        container.getChildren().addAll(tokenLayer);
        container.getChildren().addAll(nimonLayer);
        container.getChildren().addAll(edgeLayer);
        container.getChildren().addAll(vertexLayer);
        container.getChildren().addAll(structLayer);
        container.getChildren().addAll(tileClickLayer);

        // 6. Pasang listener interaksi mode — re-highlight saat mode berubah
        gameVM.interactionModeProperty().addListener((obs, oldMode, newMode) ->
            updateInteractionHighlights(board, container, newMode)
        );
    }

    private void renderTilesAndHarbors(Board board) {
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
            
            harborLayer.add(l1);
            harborLayer.add(l2);
            
            StackPane shipPane = createHarborNode(harbor);
            shipPane.setLayoutX(hx - 30);
            shipPane.setLayoutY(hy - 30);
            harborLayer.add(shipPane);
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
            bgLayer.add(hexBg);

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
                
                tileLayer.add(tileView);
            } catch (Exception e) {
                System.err.println("Gagal meload asset: " + assetName);
            }

            // Render Token (kecuali tile Gurun)
            if (tile.getType() != TerrainType.GURUN && tile.getNumber() > 0) {
                StackPane tokenPane = createNumberToken(tile.getNumber());
                tokenPane.setLayoutX(x - 18);
                tokenPane.setLayoutY(y - 18);
                tokenLayer.add(tokenPane);
            }

            // Render Nimon Ungu (skip desert — nimon starts there but no need to show)
            if (tile.hasNimonUngu() && tile.getType() != TerrainType.GURUN) {
                ImageView nimonView = new ImageView();
                try {
                    Image nimonImg = new Image(getClass().getResourceAsStream("/assets/purple-nimon.png"));
                    nimonView.setImage(nimonImg);
                    nimonView.setFitWidth(30);
                    nimonView.setFitHeight(30);
                    nimonView.setLayoutX(x - 15);
                    nimonView.setLayoutY(y + 12); // below number token
                    nimonLayer.getChildren().add(nimonView);
                } catch (Exception e) {}
            }

            // Render Tile Click Overlay untuk interaksi MOVING_ROBBER
            Circle tileCircle = new Circle(x, y, 25);
            tileCircle.setFill(Color.TRANSPARENT);
            tileCircle.setStroke(Color.TRANSPARENT);
            String tileId = q + "," + r;
            tileCircle.setId(tileId);
            tileCircle.setOnMouseClicked(e -> handleTileClick(tileId, tile));
            tileCircle.setCursor(javafx.scene.Cursor.HAND);
            tileClickLayer.add(tileCircle);
        }
    }

    private void handleTileClick(String tileId, Tile tile) {
        BoardInteractionMode mode = gameVM.interactionModeProperty().get();
        if (mode == BoardInteractionMode.MOVING_ROBBER) {
            if (tile.getType() != TerrainType.GURUN && !tile.hasNimonUngu()) {
                gameVM.moveRobber(tile);
            }
        }
    }

    private void renderExistingStructures(Board board) {
        // intentionally left blank, structures are handled in renderVertices and renderEdges
    }

    private double[] vertexToPixel(String vertexId, double centerOffsetX, double centerOffsetY) {
        // Format: "q,r,ORIENTATION"
        String[] parts = vertexId.split(",");
        int q = Integer.parseInt(parts[0]);
        int r = Integer.parseInt(parts[1]);
        String orientation = parts[2]; // "TOP" atau "BOTTOM"

        double cx = LAYOUT_SIZE * Math.sqrt(3) * (q + r / 2.0) + centerOffsetX;
        double cy = -(LAYOUT_SIZE * 3.0 / 2.0 * r) + centerOffsetY;

        if ("TOP".equals(orientation)) return new double[]{cx, cy - LAYOUT_SIZE};
        else                           return new double[]{cx, cy + LAYOUT_SIZE};
    }

    private double[] edgeMidpoint(Edge edge, double offsetX, double offsetY) {
        double[] p0 = vertexToPixel(edge.endpoints()[0].getId(), offsetX, offsetY);
        double[] p1 = vertexToPixel(edge.endpoints()[1].getId(), offsetX, offsetY);
        return new double[]{(p0[0] + p1[0]) / 2.0, (p0[1] + p1[1]) / 2.0};
    }

    private void renderVertices(Board board) {
        int currentPlayerId = gameVM.currentPlayerIdProperty().get();

        for (Map.Entry<String, Vertex> entry : board.getVertices().entrySet()) {
            String vId  = entry.getKey();
            Vertex vertex = entry.getValue();
            double[] px = vertexToPixel(vId, centerOffsetX, centerOffsetY);

            Circle circle = new Circle(px[0], px[1], VERTEX_RADIUS_IDLE);
            circle.setId(vId);

            if (vertex.isEmpty()) {
                // Kosong: transparan — hanya terlihat saat mode aktif
                circle.setFill(Color.TRANSPARENT);
                circle.setStroke(Color.TRANSPARENT);
            } else {
                // Ada bangunan: render solid dengan warna pemain
                Structure s = vertex.getStructure();
                Color playerColor = Color.web(s.getOwner().getColor());
                boolean isLab = s.getType() == StructureType.LABORATORIUM;
                circle.setRadius(isLab ? 14 : VERTEX_RADIUS_ACTIVE);
                circle.setFill(playerColor);
                circle.setStroke(Color.WHITE);
                circle.setStrokeWidth(2);
            }

            // Click handler — aktif saat mode PLACING_POST atau PLACING_LAB
            circle.setOnMouseClicked(e -> handleVertexClick(vId, vertex, currentPlayerId));
            circle.setCursor(javafx.scene.Cursor.HAND);
            vertexLayer.add(circle);
        }
    }

    private void handleVertexClick(String vId, Vertex vertex, int playerId) {
        BoardInteractionMode mode = gameVM.interactionModeProperty().get();
        
        if (mode == BoardInteractionMode.PLACING_POST && gameVM.canPlacePostAt(vertex)) {
            gameVM.buildPost(vId);
        } else if (mode == BoardInteractionMode.PLACING_LAB && gameVM.canPlaceLabAt(vertex)) {
            gameVM.buildLab(vId);
        }
    }

    private void renderEdges(Board board) {
        int currentPlayerId = gameVM.currentPlayerIdProperty().get();

        for (Map.Entry<String, Edge> entry : board.getEdges().entrySet()) {
            String eId = entry.getKey();
            Edge   edge = entry.getValue();

            Vertex[] endpoints = edge.endpoints();
            if (endpoints == null || endpoints[0] == null || endpoints[1] == null) continue;

            double[] p0 = vertexToPixel(endpoints[0].getId(), centerOffsetX, centerOffsetY);
            double[] p1 = vertexToPixel(endpoints[1].getId(), centerOffsetX, centerOffsetY);

            Line line = new Line(p0[0], p0[1], p1[0], p1[1]);
            line.setId(eId);
            line.setStrokeWidth(EDGE_STROKE_WIDTH);
            line.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

            if (edge.getRoad() != null) {
                // Road sudah ada: render dengan warna pemilik
                Color roadColor = Color.web(edge.getRoad().getOwner().getColor());
                line.setStroke(roadColor);
            } else {
                // Kosong: transparan default
                line.setStroke(Color.TRANSPARENT);
            }

            // Click handler — aktif saat mode PLACING_ROAD
            String v0Id = endpoints[0].getId();
            String v1Id = endpoints[1].getId();
            line.setOnMouseClicked(e -> handleEdgeClick(eId, edge, v0Id, v1Id, currentPlayerId));
            line.setCursor(javafx.scene.Cursor.HAND);
            edgeLayer.add(line);
        }
    }

    private void handleEdgeClick(String eId, Edge edge, String v0Id, String v1Id, int playerId) {
        BoardInteractionMode mode = gameVM.interactionModeProperty().get();
        
        if (mode == BoardInteractionMode.PLACING_ROAD && gameVM.canPlaceRoadAt(edge)) {
            gameVM.buildRoad(v0Id, v1Id);
        }
    }

    private void updateInteractionHighlights(Board board, Pane container,
                                              BoardInteractionMode mode) {
        int playerId = gameVM.currentPlayerIdProperty().get();

        // Update Nimon visual placement
        nimonLayer.getChildren().clear();
        for (Tile tile : board.getTiles().values()) {
            if (tile.hasNimonUngu() && tile.getType() != TerrainType.GURUN) {
                int q = tile.getGridX();
                int r = tile.getGridY();
                double x = LAYOUT_SIZE * Math.sqrt(3) * (q + r / 2.0);
                double y = LAYOUT_SIZE * 3.0 / 2.0 * r;
                y = -y;
                x += centerOffsetX;
                y += centerOffsetY;

                ImageView nimonView = new ImageView();
                try {
                    Image nimonImg = new Image(getClass().getResourceAsStream("/assets/purple-nimon.png"));
                    nimonView.setImage(nimonImg);
                    nimonView.setFitWidth(30);
                    nimonView.setFitHeight(30);
                    nimonView.setLayoutX(x - 15);
                    nimonView.setLayoutY(y + 12); // below number token
                    nimonLayer.getChildren().add(nimonView);
                } catch (Exception e) {}
            }
        }

        // Update vertex circles
        for (Node node : vertexLayer) {
            if (!(node instanceof Circle)) continue;
            Circle c = (Circle) node;
            String vId = c.getId();
            Vertex vertex = board.getVertex(vId);
            if (vertex == null || !vertex.isEmpty()) continue; // skip jika ada bangunan

            if (mode == BoardInteractionMode.PLACING_POST && gameVM.canPlacePostAt(vertex)) {
                // Highlight teal — valid placement
                c.setFill(Color.web("#00BFA5", 0.4));
                c.setStroke(Color.web("#00BFA5"));
                c.setStrokeWidth(2);
                c.setRadius(VERTEX_RADIUS_ACTIVE);
            } else if (mode == BoardInteractionMode.PLACING_LAB && gameVM.canPlaceLabAt(vertex)) {
                c.setFill(Color.web("#7C4DFF", 0.4));
                c.setStroke(Color.web("#7C4DFF"));
                c.setStrokeWidth(2);
                c.setRadius(VERTEX_RADIUS_ACTIVE);
            } else {
                // Reset ke transparan
                c.setFill(Color.TRANSPARENT);
                c.setStroke(Color.TRANSPARENT);
                c.setRadius(VERTEX_RADIUS_IDLE);
            }
        }

        // Update edge lines
        for (Node node : edgeLayer) {
            if (!(node instanceof Line)) continue;
            Line line = (Line) node;
            Edge edge = board.getEdge(line.getId());
            if (edge == null || edge.getRoad() != null) continue; // skip jika sudah ada road

            if (mode == BoardInteractionMode.PLACING_ROAD && gameVM.canPlaceRoadAt(edge)) {
                line.setStroke(Color.web("#00BFA5", 0.7));
            } else {
                line.setStroke(Color.TRANSPARENT);
            }
        }

        // Update tile click layer for MOVING_ROBBER
        for (Node node : tileClickLayer) {
            if (!(node instanceof Circle)) continue;
            Circle c = (Circle) node;
            String tileId = c.getId();
            String[] parts = tileId.split(",");
            int q = Integer.parseInt(parts[0]);
            int r = Integer.parseInt(parts[1]);
            Tile tile = board.getTile(q + "," + r);

            if (mode == BoardInteractionMode.MOVING_ROBBER) {
                if (tile != null && tile.getType() != TerrainType.GURUN && !tile.hasNimonUngu()) {
                    c.setFill(Color.web("#FF5252", 0.4));
                    c.setStroke(Color.web("#FF5252"));
                    c.setStrokeWidth(2);
                } else {
                    c.setFill(Color.TRANSPARENT);
                    c.setStroke(Color.TRANSPARENT);
                }
            } else {
                c.setFill(Color.TRANSPARENT);
                c.setStroke(Color.TRANSPARENT);
            }
        }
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
