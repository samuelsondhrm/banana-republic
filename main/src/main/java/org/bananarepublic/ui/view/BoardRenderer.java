package org.bananarepublic.ui.view;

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
import org.bananarepublic.ui.util.CardUIHelper;

import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.board.VertexPos;
import org.bananarepublic.api.domain.Harbor;
import org.bananarepublic.api.domain.Structure;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.ui.viewmodel.BoardInteractionMode;

import java.util.ArrayList;
import java.util.List;

/**
 * BoardRenderer represents the Board renderer class.
 */
public class BoardRenderer {

    /**
     * The layout_size.
     */
    private static final double LAYOUT_SIZE = 48.0;
    /**
     * The image_size.
     */
    private static final double IMAGE_SIZE = 45.0;

    /**
     * The vertex_radius_idle.
     */
    private static final double VERTEX_RADIUS_IDLE = 7.0;
    /**
     * The vertex_radius_active.
     */
    private static final double VERTEX_RADIUS_ACTIVE = 11.0;
    /**
     * The edge_stroke_width.
     */
    private static final double EDGE_STROKE_WIDTH = 5.0;

    /**
     * The interaction handler.
     */
    private final BoardInteractionHandler interactionHandler;
    /**
     * The center offset y.
     */
    private double centerOffsetX, centerOffsetY;

    /**
     * The mode listener.
     */
    private javafx.beans.value.ChangeListener<BoardInteractionMode> modeListener;

    /**
     * The bg layer.
     */
    private final List<Node> bgLayer = new ArrayList<>();
    /**
     * The harbor layer.
     */
    private final List<Node> harborLayer = new ArrayList<>();
    /**
     * The tile layer.
     */
    private final List<Node> tileLayer = new ArrayList<>();
    /**
     * The token layer.
     */
    private final List<Node> tokenLayer = new ArrayList<>();
    /**
     * The nimon layer.
     */
    private final javafx.scene.Group nimonLayer = new javafx.scene.Group();
    /**
     * The edge layer.
     */
    private final List<Node> edgeLayer = new ArrayList<>();
    /**
     * The vertex layer.
     */
    private final List<Node> vertexLayer = new ArrayList<>();
    /**
     * The struct layer.
     */
    private final List<Node> structLayer = new ArrayList<>();
    /**
     * The tile click layer.
     */
    private final List<Node> tileClickLayer = new ArrayList<>();

    /**
     * Constructs a new BoardRenderer.
     *
     * @param interactionHandler the interaction handler
     */
    public BoardRenderer(BoardInteractionHandler interactionHandler) {
        this.interactionHandler = interactionHandler;
    }

    /**
     * Render.
     *
     * @param board the board
     * @param container the container
     */
    public void render(DefaultBoard board, Pane container) {
        container.getChildren().clear();
        bgLayer.clear();
        harborLayer.clear();
        tileLayer.clear();
        tokenLayer.clear();
        nimonLayer.getChildren().clear();
        edgeLayer.clear();
        vertexLayer.clear();
        structLayer.clear();
        tileClickLayer.clear();

        double paneWidth = container.getWidth() > 0 ? container.getWidth() : 800;
        double paneHeight = container.getHeight() > 0 ? container.getHeight() : 600;
        centerOffsetX = paneWidth / 2.0;
        centerOffsetY = paneHeight / 2.0;

        renderTilesAndHarbors(board);
        renderEdges(board);
        renderVertices(board);

        container.getChildren().addAll(bgLayer);
        container.getChildren().addAll(harborLayer);
        container.getChildren().addAll(tileLayer);
        container.getChildren().addAll(tokenLayer);
        container.getChildren().addAll(nimonLayer);
        container.getChildren().addAll(edgeLayer);
        container.getChildren().addAll(vertexLayer);
        container.getChildren().addAll(structLayer);
        container.getChildren().addAll(tileClickLayer);

        if (modeListener != null) {
            interactionHandler.interactionModeProperty().removeListener(modeListener);
        }
        modeListener = (obs, oldMode, newMode) -> updateInteractionHighlights(board, container, newMode);
        interactionHandler.interactionModeProperty().addListener(modeListener);
    }

    /**
     * Render tiles and harbors.
     *
     * @param board the board
     */
    private void renderTilesAndHarbors(DefaultBoard board) {
        List<Harbor> boardHarbors = board.getHarbors();
        for (int i = 0; i < boardHarbors.size(); i++) {
            Harbor harbor = boardHarbors.get(i);
            double[] p1 = vertexPosToPixel(harbor.getV0(), centerOffsetX, centerOffsetY);
            double[] p2 = vertexPosToPixel(harbor.getV1(), centerOffsetX, centerOffsetY);
            double mx = (p1[0] + p2[0]) / 2.0;
            double my = (p1[1] + p2[1]) / 2.0;
            double cx = centerOffsetX;
            double cy = centerOffsetY;
            double dx = mx - cx;
            double dy = my - cy;
            double len = Math.sqrt(dx * dx + dy * dy);
            if (len > 0) {
                dx /= len;
                dy /= len;
            }

            double hx = mx + dx * 60;
            double hy = my + dy * 60;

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

        for (Tile tile : board.getTiles()) {
            int q = tile.coordinate().q();
            int r = tile.coordinate().r();
            double x = LAYOUT_SIZE * Math.sqrt(3) * (q + r / 2.0);
            double y = LAYOUT_SIZE * 3.0 / 2.0 * r;

            y = -y;
            x += centerOffsetX;
            y += centerOffsetY;

            Polygon hexBg = new Polygon();
            double w = Math.sqrt(3) / 2 * LAYOUT_SIZE;
            hexBg.getPoints().addAll(
                    x, y - LAYOUT_SIZE,
                    x + w, y - LAYOUT_SIZE / 2,
                    x + w, y + LAYOUT_SIZE / 2,
                    x, y + LAYOUT_SIZE,
                    x - w, y + LAYOUT_SIZE / 2,
                    x - w, y - LAYOUT_SIZE / 2);
            hexBg.setFill(Color.web("#d19f68"));
            bgLayer.add(hexBg);

            String assetName = tile.type() != null ? getAssetFile(tile.type()) : "desert-tile.png";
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

            if (tile.type() != Tile.Type.DESERT && tile.number() > 0) {
                StackPane tokenPane = createNumberToken(tile.number());
                tokenPane.setLayoutX(x - 18);
                tokenPane.setLayoutY(y - 18);
                tokenLayer.add(tokenPane);
            }

            if (tile.hasPurpleNimon() && tile.type() != Tile.Type.DESERT) {
                ImageView nimonView = new ImageView();
                try {
                    Image nimonImg = new Image(getClass().getResourceAsStream("/assets/purple-nimon.png"));
                    nimonView.setImage(nimonImg);
                    nimonView.setFitWidth(30);
                    nimonView.setFitHeight(30);
                    nimonView.setLayoutX(x - 15);
                    nimonView.setLayoutY(y + 12);
                    nimonLayer.getChildren().add(nimonView);
                } catch (Exception e) {
                }
            }

            Circle tileCircle = new Circle(x, y, 25);
            tileCircle.setFill(Color.TRANSPARENT);
            tileCircle.setStroke(Color.TRANSPARENT);
            String tileId = q + "," + r;
            tileCircle.setId(tileId);
            tileCircle.setOnMouseClicked(e -> handleTileClick(tile));
            tileCircle.setCursor(javafx.scene.Cursor.HAND);
            tileClickLayer.add(tileCircle);
        }
    }

    /**
     * Handle tile click.
     *
     * @param tile the tile
     */
    private void handleTileClick(Tile tile) {
        BoardInteractionMode mode = interactionHandler.interactionModeProperty().get();
        if (mode == BoardInteractionMode.MOVING_ROBBER) {
            if (tile.type() != Tile.Type.DESERT && !tile.hasPurpleNimon()) {
                interactionHandler.moveRobber(tile);
            }
        }
    }

    /**
     * Vertex to pixel.
     *
     * @param vertex the vertex
     * @param offsetX the offset x
     * @param offsetY the offset y
     * @return the vertex to pixel value
     */
    private double[] vertexToPixel(Vertex vertex, double offsetX, double offsetY) {
        return vertexPosToPixel(vertex.position(), offsetX, offsetY);
    }

    /**
     * Vertex pos to pixel.
     *
     * @param position the position
     * @param offsetX the offset x
     * @param offsetY the offset y
     * @return the vertex pos to pixel value
     */
    private double[] vertexPosToPixel(VertexPos position, double offsetX, double offsetY) {
        int q = position.coordinate().q();
        int r = position.coordinate().r();
        VertexPos.Orientation orientation = position.orientation();

        double cx = LAYOUT_SIZE * Math.sqrt(3) * (q + r / 2.0) + offsetX;
        double cy = -(LAYOUT_SIZE * 3.0 / 2.0 * r) + offsetY;

        // Flipped orientation offset to match negated cy coordinate
        if (orientation == VertexPos.Orientation.NORTH)
            return new double[] { cx, cy + LAYOUT_SIZE };
        else
            return new double[] { cx, cy - LAYOUT_SIZE };
    }

    /**
     * Render vertices.
     *
     * @param board the board
     */
    private void renderVertices(DefaultBoard board) {
        int currentPlayerId = interactionHandler.currentPlayerIdProperty().get();

        for (Vertex vertex : board.getVertices()) {
            String vId = DefaultBoard.vertexPosToId(vertex.position());
            double[] px = vertexToPixel(vertex, centerOffsetX, centerOffsetY);

            Circle circle = new Circle(px[0], px[1], VERTEX_RADIUS_IDLE);
            circle.setId(vId);

            if (vertex.isEmpty()) {
                circle.setFill(Color.TRANSPARENT);
                circle.setStroke(Color.TRANSPARENT);
            } else {
                Structure s = vertex.getStructure();
                String colorName = CardUIHelper.getColorName(s.getOwner().getColor());
                boolean isLab = s.getType() == Structure.Type.LABORATORY;
                String assetName = (isLab ? "Lab-" : "Pos-") + colorName + ".png";
                double size = isLab ? 60.0 : 50.0; // Ukuran asset post dan lab

                try {
                    ImageView iv = new ImageView(
                            new Image(getClass().getResourceAsStream("/assets/" + assetName)));
                    iv.setFitWidth(size);
                    iv.setFitHeight(size);
                    iv.setPreserveRatio(true);
                    iv.setLayoutX(px[0] - size / 2.0);
                    iv.setLayoutY(px[1] - size / 2.0);
                    iv.setMouseTransparent(true);
                    structLayer.add(iv);
                } catch (Exception e) {
                    // fallback: circle berwarna jika asset tidak ada
                    circle.setRadius(isLab ? 14 : VERTEX_RADIUS_ACTIVE);
                    Color playerColor = Color.web(s.getOwner().getColor());
                    circle.setFill(playerColor);
                    circle.setStroke(Color.WHITE);
                    circle.setStrokeWidth(2);
                }

                // Circle tetap ada tapi transparan (untuk interaksi klik)
                circle.setFill(Color.TRANSPARENT);
                circle.setStroke(Color.TRANSPARENT);
                circle.setRadius(size / 2.0);
            }

            circle.setOnMouseClicked(e -> handleVertexClick(vId, vertex, currentPlayerId));
            circle.setCursor(javafx.scene.Cursor.HAND);
            vertexLayer.add(circle);
        }
    }

    /**
     * Handle vertex click.
     *
     * @param vId the v id
     * @param vertex the vertex
     * @param playerId the player id
     */
    private void handleVertexClick(String vId, Vertex vertex, int playerId) {
        BoardInteractionMode mode = interactionHandler.interactionModeProperty().get();

        if (mode == BoardInteractionMode.PLACING_POST && interactionHandler.canPlacePostAt(vertex)) {
            interactionHandler.buildPost(vId);
            interactionHandler.cancelInteraction();
            updateVertexNodeVisual(vId, vertex);
        } else if (mode == BoardInteractionMode.PLACING_LAB && interactionHandler.canPlaceLabAt(vertex)) {
            interactionHandler.buildLab(vId);
            interactionHandler.cancelInteraction();
            updateVertexNodeVisual(vId, vertex);
        }
    }

    /**
     * Update vertex node visual.
     *
     * @param vId the v id
     * @param vertex the vertex
     */
    private void updateVertexNodeVisual(String vId, Vertex vertex) {
        for (Node node : vertexLayer) {
            if (node instanceof Circle && vId.equals(node.getId())) {
                Circle circle = (Circle) node;
                Structure s = vertex.getStructure();
                if (s != null) {
                    circle.setFill(Color.web(s.getOwner().getColor()));
                    circle.setStroke(Color.WHITE);
                    circle.setStrokeWidth(2);
                    boolean isLab = s.getType() == Structure.Type.LABORATORY;
                    circle.setRadius(isLab ? 24.0 : 19.0);
                }
                break;
            }
        }
    }

    /**
     * Update edge node visual.
     *
     * @param pos the pos
     * @param edge the edge
     */
    private void updateEdgeNodeVisual(org.bananarepublic.api.board.EdgePos pos, Edge edge) {
        String eId = DefaultBoard.edgePosToId(pos);
        for (Node node : edgeLayer) {
            if (node instanceof Line && eId.equals(node.getId())) {
                Line line = (Line) node;
                if (edge.getRoadOwner() != null) {
                    line.setStroke(Color.web(edge.getRoadOwner().getColor()));
                    line.setOpacity(1.0);
                }
                break;
            }
        }
    }

    /**
     * Render edges.
     *
     * @param board the board
     */
    private void renderEdges(DefaultBoard board) {
        int currentPlayerId = interactionHandler.currentPlayerIdProperty().get();

        for (Edge edge : board.getEdges()) {
            String eId = DefaultBoard.edgePosToId(edge.position());
            List<Vertex> endpoints = board.getEndpoints(edge);
            if (endpoints.size() < 2)
                continue;

            double[] p0 = vertexToPixel(endpoints.get(0), centerOffsetX, centerOffsetY);
            double[] p1 = vertexToPixel(endpoints.get(1), centerOffsetX, centerOffsetY);

            Line line = new Line(p0[0], p0[1], p1[0], p1[1]);
            line.setId(eId);
            line.setStrokeWidth(EDGE_STROKE_WIDTH);
            line.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

            if (edge.getRoadOwner() != null) {
                Color roadColor = Color.web(edge.getRoadOwner().getColor());
                line.setStroke(roadColor);
            } else {
                line.setStroke(Color.TRANSPARENT);
            }

            String v0Id = DefaultBoard.vertexPosToId(endpoints.get(0).position());
            String v1Id = DefaultBoard.vertexPosToId(endpoints.get(1).position());
            line.setOnMouseClicked(e -> handleEdgeClick(edge, v0Id, v1Id, currentPlayerId));
            line.setCursor(javafx.scene.Cursor.HAND);
            edgeLayer.add(line);
        }
    }

    /**
     * Handle edge click.
     *
     * @param edge the edge
     * @param v0Id the v0 id
     * @param v1Id the v1 id
     * @param playerId the player id
     */
    private void handleEdgeClick(Edge edge, String v0Id, String v1Id, int playerId) {
        BoardInteractionMode mode = interactionHandler.interactionModeProperty().get();

        if (mode == BoardInteractionMode.PLACING_ROAD && interactionHandler.canPlaceRoadAt(edge)) {
            interactionHandler.buildRoad(v0Id, v1Id);
            interactionHandler.cancelInteraction();
            updateEdgeNodeVisual(edge.position(), edge);
        }
    }

    /**
     * Update interaction highlights.
     *
     * @param board the board
     * @param container the container
     * @param mode the mode
     */
    private void updateInteractionHighlights(DefaultBoard board, Pane container, BoardInteractionMode mode) {
        nimonLayer.getChildren().clear();
        for (Tile tile : board.getTiles()) {
            if (tile.hasPurpleNimon() && tile.type() != Tile.Type.DESERT) {
                int q = tile.coordinate().q();
                int r = tile.coordinate().r();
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
                    nimonView.setLayoutY(y + 12);
                    nimonLayer.getChildren().add(nimonView);
                } catch (Exception e) {
                }
            }
        }

        for (Node node : vertexLayer) {
            if (!(node instanceof Circle))
                continue;
            Circle c = (Circle) node;
            String vId = c.getId();
            Vertex vertex = board.getVertexById(vId);
            if (vertex == null || !vertex.isEmpty())
                continue;

            if (mode == BoardInteractionMode.PLACING_POST && interactionHandler.canPlacePostAt(vertex)) {
                c.setFill(Color.web("#00BFA5", 0.4));
                c.setStroke(Color.web("#00BFA5"));
                c.setStrokeWidth(2);
                c.setRadius(VERTEX_RADIUS_ACTIVE);
            } else if (mode == BoardInteractionMode.PLACING_LAB && interactionHandler.canPlaceLabAt(vertex)) {
                c.setFill(Color.web("#7C4DFF", 0.4));
                c.setStroke(Color.web("#7C4DFF"));
                c.setStrokeWidth(2);
                c.setRadius(VERTEX_RADIUS_ACTIVE);
            } else {
                c.setFill(Color.TRANSPARENT);
                c.setStroke(Color.TRANSPARENT);
                c.setRadius(VERTEX_RADIUS_IDLE);
            }
        }

        for (Node node : edgeLayer) {
            if (!(node instanceof Line))
                continue;
            Line line = (Line) node;
            Edge edge = board.getEdgeById(line.getId());
            if (edge == null || edge.getRoadOwner() != null)
                continue;

            if (mode == BoardInteractionMode.PLACING_ROAD && interactionHandler.canPlaceRoadAt(edge)) {
                line.setStroke(Color.web("#00BFA5", 0.7));
            } else {
                line.setStroke(Color.TRANSPARENT);
            }
        }

        for (Node node : tileClickLayer) {
            if (!(node instanceof Circle))
                continue;
            Circle c = (Circle) node;
            String tileId = c.getId();
            Tile tile = board.getTileById(tileId);

            if (mode == BoardInteractionMode.MOVING_ROBBER) {
                if (tile != null && tile.type() != Tile.Type.DESERT && !tile.hasPurpleNimon()) {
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

    /**
     * Create number token.
     *
     * @param number the number
     * @return the create number token value
     */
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

    /**
     * Create harbor node.
     *
     * @param harbor the harbor
     * @return the create harbor node value
     */
    private StackPane createHarborNode(Harbor harbor) {
        StackPane pane = new StackPane();
        pane.setPrefSize(60, 60);

        ImageView shipView = new ImageView();
        try {
            Image shipImg = new Image(getClass().getResourceAsStream("/assets/ship.png"));
            shipView.setImage(shipImg);
            shipView.setFitWidth(55);
            shipView.setFitHeight(55);
        } catch (Exception e) {
        }

        pane.getChildren().add(shipView);

        VBox contentBox = new VBox(0);
        contentBox.setAlignment(Pos.CENTER);

        if (harbor.getType() == Harbor.Type.GENERAL) {
            Label qMark = new Label("?");
            qMark.setFont(Font.font("Cinzel", FontWeight.BOLD, 12));
            qMark.setTextFill(Color.BLACK);
            contentBox.getChildren().add(qMark);
        } else {
            String iconFile = harbor.getType().getIconFile();
            try {
                ImageView resIcon = new ImageView(new Image(getClass().getResourceAsStream("/assets/" + iconFile)));
                resIcon.setFitWidth(12);
                resIcon.setFitHeight(12);
                contentBox.getChildren().add(resIcon);
            } catch (Exception e) {
            }
        }

        String ratioStr = (harbor.getType() == Harbor.Type.GENERAL) ? "3:1" : "2:1";
        Label ratioLbl = new Label(ratioStr);
        ratioLbl.setFont(Font.font("Cinzel", FontWeight.BOLD, 8));
        ratioLbl.setTextFill(Color.BLACK);

        contentBox.getChildren().add(ratioLbl);
        contentBox.setTranslateY(-8);

        pane.getChildren().add(contentBox);
        return pane;
    }

    /**
     * Gets the asset file.
     *
     * @param type the type
     * @return the get asset file value
     */
    private String getAssetFile(Tile.Type type) {
        switch (type) {
            case DESERT:
                return "desert-tile.png";
            case FIELD:
                return "wheat-field-tile.png";
            case FOREST:
                return "forest-tile.png";
            case GARDEN:
                return "banana-field-tile.png";
            case HILL:
                return "brick-hill-tile.png";
            case MOUNTAIN:
                return "ore-mine-tile.png";
            default:
                return "";
        }
    }

}
