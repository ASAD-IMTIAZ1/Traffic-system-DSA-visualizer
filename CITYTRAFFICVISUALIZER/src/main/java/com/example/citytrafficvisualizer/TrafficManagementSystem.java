package com.example.citytrafficvisualizer;

import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap; //
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.*;
import java.util.stream.Collectors;

public class TrafficManagementSystem extends Application {

    private final OperationStack<String> undoStack = new OperationStack<>();
    private final TrafficQueue<String> signalQueue = new TrafficQueue<>();
    private final EmergencyPriorityQueue emergencyQueue = new EmergencyPriorityQueue();
    private DoublyLinkedList vehicleList = new DoublyLinkedList();
    private final TrafficSignalBST signalBST = new TrafficSignalBST();
    private final AVLTree intersectionAVL = new AVLTree();
    private final Graph roadNetwork = new Graph();
    private final TrafficHashMap locationMap = new TrafficHashMap();
    private final SinglyLinkedList maintenanceLog = new SinglyLinkedList();
    private final MinHeap constructionCosts = new MinHeap();

    private TableView<VehicleData> vehicleTable;
    private TableView<SignalData> signalTable;
    private Pane graphPane;
    private Pane networkGraphPane;
    private Label statsVehicles, statsSignals, statsIntersections, statsEmergency, statsQueue;
    private TextArea networkResultArea;
    private ListView<String> emergencyListView;
    private final Map<Integer, double[]> nodePositions = new HashMap<>();


    private final Map<Integer, Circle> visualNodes = new HashMap<>();
    private final List<Line> visualEdges = new ArrayList<>();

    private final ComboBox<String> networkStartNodeBox = new ComboBox<>();
    private final ComboBox<String> networkEndNodeBox = new ComboBox<>();

    private HBox visualDLLContainer;
    private HBox visualQueueContainer;
    private Pane visualBSTPane;
    private HBox visualEmergencyContainer;
    private HBox visualSLLContainer;
    private Pane visualHeapPane;
    private VBox visualHashContainer;


    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("City Traffic Management System - Comprehensive DSA Project");

        initializeData();

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #1a1a2e;");

        MenuBar menuBar = createMenuBar();
        root.setTop(menuBar);

        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: #16213e; -fx-tab-min-width: 100px;");

        Tab dashboardTab = new Tab("Dashboard", createDashboard());
        dashboardTab.setClosable(false);

        Tab vehiclesTab = new Tab("Vehicles (DLL)", createVehiclesPanel());
        vehiclesTab.setClosable(false);

        Tab signalsTab = new Tab("Signals (BST/Queue)", createSignalsPanel());
        signalsTab.setClosable(false);

        Tab networkTab = new Tab("Road Network (Graph)", createNetworkPanel());
        networkTab.setClosable(false);

        Tab locationsTab = new Tab("Locations", createLocationsPanel());
        locationsTab.setClosable(false);

        Tab emergencyTab = new Tab("Emergency (PQ)", createEmergencyPanel());
        emergencyTab.setClosable(false);

        Tab algoTab = new Tab("Algorithms & Structs", createAlgorithmsPanel());
        algoTab.setClosable(false);

        tabPane.getTabs().addAll(dashboardTab, vehiclesTab, signalsTab, networkTab, locationsTab, emergencyTab, algoTab);
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1280, 850);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();

        if (graphPane != null) drawRoadNetwork(graphPane, false);
        if (networkGraphPane != null) drawRoadNetwork(networkGraphPane, true);
    }

    private void updateEmergencyVisualization() {
        if (visualEmergencyContainer == null)
            return;
        visualEmergencyContainer.getChildren().clear();

        List<EmergencyPriorityQueue.PQNode> list = emergencyQueue.getAll();

        if (list.isEmpty()) {
            Label l = new Label("No Active Emergencies");
            l.setTextFill(Color.GRAY);
            l.setFont(Font.font("Arial", 16));
            visualEmergencyContainer.getChildren().add(l);
            return;
        }

        for (int i = 0; i < list.size(); i++) {
            EmergencyPriorityQueue.PQNode node = list.get(i);

            VBox card = new VBox(5);
            card.setPadding(new Insets(10));
            card.setMinWidth(140);
            card.setAlignment(Pos.CENTER_LEFT);

            String colorHex;
            if (node.priority == 1) colorHex = "#e74c3c";
            else if (node.priority == 2) colorHex = "#e67e22";
            else if (node.priority == 3) colorHex = "#f1c40f";
            else colorHex = "#3498db";

            card.setStyle("-fx-background-color: #1a1a2e; -fx-border-color: " + colorHex + "; -fx-border-width: 3; -fx-background-radius: 8; -fx-border-radius: 8;");

            HBox topRow = new HBox(10);
            topRow.setAlignment(Pos.CENTER_LEFT);

            Label pBadge = new Label("P" + node.priority);
            pBadge.setStyle("-fx-background-color: " + colorHex + "; -fx-text-fill: white; -fx-background-radius: 4; -fx-padding: 3 8 3 8;");
            pBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));

            if (i == 0) {
                Label nextLbl = new Label("NEXT");
                nextLbl.setTextFill(Color.web("#2ecc71"));
                nextLbl.setFont(Font.font("Arial", FontWeight.BOLD, 10));
                topRow.getChildren().addAll(pBadge, nextLbl);

                card.setEffect(new DropShadow(10, Color.web(colorHex)));
            } else {
                topRow.getChildren().add(pBadge);
            }

            Label typeLbl = new Label(node.type);
            typeLbl.setTextFill(Color.WHITE);
            typeLbl.setFont(Font.font("Arial", FontWeight.BOLD, 14));

            Label idLbl = new Label("ID: " + node.vehicleId);
            idLbl.setTextFill(Color.LIGHTGRAY);
            idLbl.setFont(Font.font("Monospaced", 12));

            card.getChildren().addAll(topRow, typeLbl, idLbl);

            visualEmergencyContainer.getChildren().add(card);

            if (i < list.size() - 1) {
                Label arrow = new Label("◀");
                arrow.setTextFill(Color.GRAY);
                arrow.setFont(Font.font(18));
                arrow.setPadding(new Insets(30, 0, 0, 0));
                visualEmergencyContainer.getChildren().add(arrow);
            }
        }
    }

    private void updateQueueVisualization() {
        if (visualQueueContainer == null) return;
        visualQueueContainer.getChildren().clear();

        List<String> items = signalQueue.getAll();
        if (items.isEmpty()) {
            Label empty = new Label("Queue Empty");
            empty.setTextFill(Color.GRAY);
            visualQueueContainer.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            VBox box = new VBox(5);
            box.setAlignment(Pos.CENTER);
            box.setPadding(new Insets(8));

            String color = (i == 0) ? "#2ecc71" : "#3498db";
            box.setStyle("-fx-border-color: " + color + "; -fx-border-width: 2; -fx-background-color: #1a1a2e; -fx-background-radius: 5;");
            box.setMinWidth(120);

            Label lbl = new Label(items.get(i));
            lbl.setTextFill(Color.WHITE);
            lbl.setFont(Font.font("Arial", 11));
            lbl.setWrapText(true);

            Label idx = new Label(i == 0 ? "HEAD (Next)" : "Pos: " + i);
            idx.setTextFill(Color.GRAY);
            idx.setFont(Font.font("Monospaced", 10));

            box.getChildren().addAll(lbl, idx);
            visualQueueContainer.getChildren().add(box);

            if (i < items.size() - 1) {
                Label arrow = new Label("➡");
                arrow.setTextFill(Color.GRAY);
                visualQueueContainer.getChildren().add(arrow);
            }
        }
    }

    private void updateBSTVisualization() {
        if (visualBSTPane == null)
            return;
        visualBSTPane.getChildren().clear();

        if (signalBST.root == null) {
            Label l = new Label("Tree is Empty");
            l.setTextFill(Color.GRAY);
            l.layoutXProperty().bind(visualBSTPane.widthProperty().divide(2).subtract(40));
            l.setLayoutY(50);
            visualBSTPane.getChildren().add(l);
            return;
        }

        Map<Integer, double[]> layoutMap = new HashMap<>();
        int[] rankCounter = {0};
        int[] maxDepth = {0};

        calculateNodePositions(signalBST.root, 0, layoutMap, rankCounter, maxDepth);

        int totalNodesWidth = rankCounter[0];
        double hGap = 60;
        double vGap = 80;
        double requiredWidth = (totalNodesWidth * hGap) + 100;
        double requiredHeight = (maxDepth[0] * vGap) + 100;

        visualBSTPane.setPrefSize(Math.max(800, requiredWidth), Math.max(400, requiredHeight));

        double currentPaneWidth = visualBSTPane.getPrefWidth();
        double treeActualWidth = (totalNodesWidth - 1) * hGap;
        double startX = (currentPaneWidth - treeActualWidth) / 2;
        double startY = 50;

        javafx.scene.Group lineGroup = new javafx.scene.Group();
        javafx.scene.Group nodeGroup = new javafx.scene.Group();

        drawTreeElements(signalBST.root, layoutMap, startX, startY, hGap, vGap, lineGroup, nodeGroup);

        visualBSTPane.getChildren().addAll(lineGroup, nodeGroup);
    }

    private void calculateNodePositions(TrafficSignalBST.SignalNode node, int depth,
                                        Map<Integer, double[]> map, int[] rank, int[] maxDepth) {
        if (node == null) return;

        calculateNodePositions(node.left, depth + 1, map, rank, maxDepth);

        map.put(node.signalId, new double[]{rank[0], depth});
        rank[0]++;
        if (depth > maxDepth[0]) maxDepth[0] = depth;

        calculateNodePositions(node.right, depth + 1, map, rank, maxDepth);
    }

    private void drawTreeElements(TrafficSignalBST.SignalNode node, Map<Integer, double[]> map,
                                  double startX, double startY, double hGap, double vGap,
                                  javafx.scene.Group lines, javafx.scene.Group nodes) {
        if (node == null) return;

        double[] pos = map.get(node.signalId);
        double x = startX + (pos[0] * hGap);
        double y = startY + (pos[1] * vGap);

        if (node.left != null) {
            double[] leftPos = map.get(node.left.signalId);
            double lx = startX + (leftPos[0] * hGap);
            double ly = startY + (leftPos[1] * vGap);

            Line line = new Line(x, y, lx, ly);
            line.setStroke(Color.web("#7f8c8d"));
            line.setStrokeWidth(2);
            lines.getChildren().add(line);

            drawTreeElements(node.left, map, startX, startY, hGap, vGap, lines, nodes);
        }

        if (node.right != null) {
            double[] rightPos = map.get(node.right.signalId);
            double rx = startX + (rightPos[0] * hGap);
            double ry = startY + (rightPos[1] * vGap);

            Line line = new Line(x, y, rx, ry);
            line.setStroke(Color.web("#7f8c8d"));
            line.setStrokeWidth(2);
            lines.getChildren().add(line);

            drawTreeElements(node.right, map, startX, startY, hGap, vGap, lines, nodes);
        }

        StackPane stack = new StackPane();
        stack.setLayoutX(x - 20);
        stack.setLayoutY(y - 20);

        Circle c = new Circle(20);
        switch (node.status.toUpperCase()) {
            case "GREEN": c.setFill(Color.web("#2ecc71")); break;
            case "YELLOW": c.setFill(Color.web("#f1c40f")); break;
            case "RED": c.setFill(Color.web("#e74c3c")); break;
            default: c.setFill(Color.GRAY);
        }
        c.setStroke(Color.WHITE);
        c.setStrokeWidth(2);
        c.setEffect(new DropShadow(5, Color.BLACK));

        Label idLbl = new Label(String.valueOf(node.signalId));
        idLbl.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        idLbl.setTextFill(Color.BLACK);

        stack.getChildren().addAll(c, idLbl);

        Tooltip tp = new Tooltip(node.location + "\nTimer: " + node.timer + "s");
        Tooltip.install(stack, tp);

        nodes.getChildren().add(stack);
    }

    private void updateDLLVisualization() {
        if (visualDLLContainer == null) return;
        visualDLLContainer.getChildren().clear();

        List<VehicleNode> nodes = vehicleList.getAllVehicles();

        if (nodes.isEmpty()) {
            Label emptyLbl = new Label("List is Empty");
            emptyLbl.setTextFill(Color.GRAY);
            visualDLLContainer.getChildren().add(emptyLbl);
            return;
        }

        for (int i = 0; i < nodes.size(); i++) {
            VehicleNode node = nodes.get(i);

            VBox nodeBox = new VBox(5);
            nodeBox.setAlignment(Pos.CENTER);
            nodeBox.setPadding(new Insets(10));

            String borderColor = (i == 0) ? "#2ecc71" : (i == nodes.size() - 1) ? "#e74c3c" : "#00d4ff";
            nodeBox.setStyle("-fx-border-color: " + borderColor + "; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-color: #1a1a2e;");
            nodeBox.setMinWidth(100);

            Label idLbl = new Label(node.vehicleId);
            idLbl.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            idLbl.setTextFill(Color.WHITE);

            Label speedLbl = new Label(node.speed + " km/h");
            speedLbl.setFont(Font.font("Arial", 10));
            speedLbl.setTextFill(Color.LIGHTGRAY);

            Label ptrLbl = new Label((node.prev == null ? "null" : "<-") + " | " + (node.next == null ? "null" : "->"));
            ptrLbl.setFont(Font.font("Monospaced", 10));
            ptrLbl.setTextFill(Color.GRAY);

            nodeBox.getChildren().addAll(idLbl, speedLbl, new Separator(), ptrLbl);

            visualDLLContainer.getChildren().add(nodeBox);

            if (i < nodes.size() - 1) {
                Label arrow = new Label("⟺");
                arrow.setFont(Font.font(20));
                arrow.setTextFill(Color.YELLOW);
                arrow.setPadding(new Insets(10, 5, 0, 5));
                visualDLLContainer.getChildren().add(arrow);
            }
        }
    }

    private void initializeData() {
        roadNetwork.addNodeWithId(1, "Downtown");
        roadNetwork.addNodeWithId(2, "Airport");
        roadNetwork.addNodeWithId(3, "University");
        roadNetwork.addNodeWithId(4, "Hospital");
        roadNetwork.addNodeWithId(5, "Mall");
        roadNetwork.addNodeWithId(6, "Stadium");

        roadNetwork.addEdge(1, 2, 15);
        roadNetwork.addEdge(1, 3, 10);
        roadNetwork.addEdge(2, 4, 20);
        roadNetwork.addEdge(3, 4, 12);
        roadNetwork.addEdge(3, 5, 8);
        roadNetwork.addEdge(4, 6, 18);
        roadNetwork.addEdge(5, 6, 14);

        nodePositions.put(1, new double[]{150, 200});
        nodePositions.put(2, new double[]{400, 100});
        nodePositions.put(3, new double[]{150, 350});
        nodePositions.put(4, new double[]{550, 200});
        nodePositions.put(5, new double[]{400, 350});
        nodePositions.put(6, new double[]{650, 300});

        vehicleList.addVehicle("V001", "Downtown", 45.5);
        vehicleList.addVehicle("V002", "Airport", 60.0);
        vehicleList.addVehicle("V003", "University", 35.2);
        vehicleList.addVehicle("V004", "Mall", 50.8);

        signalBST.insert(100, "Main St & 1st Ave", "GREEN", 45);
        signalBST.insert(10, "Park Ave & 2nd St", "RED", 30);
        signalBST.insert(110, "Highway 101 Exit", "YELLOW", 15);
        signalBST.insert(14, "University Gate", "GREEN", 40);

        intersectionAVL.insert(1, "Central Junction", 75);
        intersectionAVL.insert(2, "North Plaza", 45);
        intersectionAVL.insert(3, "South Gate", 90);
        intersectionAVL.insert(4, "East Bridge", 60);

        locationMap.put("Downtown", "Central Business District");
        locationMap.put("Airport", "International Airport");
        locationMap.put("University", "State University Campus");
        locationMap.put("Hospital", "City General Hospital");

        signalQueue.enqueue("Signal-101: Process");
        signalQueue.enqueue("Signal-102: Update");
        signalQueue.enqueue("Signal-103: Check");

        emergencyQueue.enqueue("AMB-001", 1, "Ambulance");
        emergencyQueue.enqueue("FIRE-002", 2, "Fire Truck");
        emergencyQueue.enqueue("POL-003", 3, "Police");

        maintenanceLog.add("Fix pothole on Main St");
        maintenanceLog.add("Replace bulb at Sig-102");
        constructionCosts.insert(5000);
        constructionCosts.insert(1200);
        constructionCosts.insert(8000);
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        menuBar.setStyle("-fx-background-color: #0f3460;");

        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> Platform.exit());
        fileMenu.getItems().add(exitItem);

        Menu editMenu = new Menu("Edit");
        MenuItem undoItem = new MenuItem("Undo Last Operation");
        undoItem.setOnAction(e -> performUndo());

        MenuItem peekItem = new MenuItem("Peek Undo");
        peekItem.setOnAction(e -> {
            String nextOp = undoStack.peek();
            showAlert("Peek Undo", nextOp != null ? "Next Undo: " + nextOp : "Nothing to undo.", Alert.AlertType.INFORMATION);
        });

        editMenu.getItems().addAll(undoItem, peekItem);

        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> showAbout());
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, editMenu, helpMenu);
        return menuBar;
    }

    private VBox createDashboard() {
        VBox dashboard = new VBox(15);
        dashboard.setPadding(new Insets(20));
        dashboard.setStyle("-fx-background-color: #16213e;");

        Label title = new Label("🚦 Traffic Management Dashboard");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        title.setTextFill(Color.web("#e94560"));

        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(15);
        statsGrid.setPadding(new Insets(15));
        statsGrid.setStyle("-fx-background-color: #0f3460; -fx-background-radius: 10;");

        statsVehicles = new Label(String.valueOf(vehicleList.size));
        statsSignals = new Label("4");
        statsIntersections = new Label("4");
        statsEmergency = new Label("3");
        statsQueue = new Label(String.valueOf(signalQueue.size()));

        addStatCard(statsGrid, 0, 0, "Active Vehicles", statsVehicles, "#00d4ff");
        addStatCard(statsGrid, 1, 0, "Traffic Signals", statsSignals, "#f39c12");
        addStatCard(statsGrid, 2, 0, "Intersections", statsIntersections, "#2ecc71");
        addStatCard(statsGrid, 3, 0, "Emergency Vehicles", statsEmergency, "#e74c3c");
        addStatCard(statsGrid, 4, 0, "Queue Pending", statsQueue, "#9b59b6");

        graphPane = new Pane();
        graphPane.setPrefSize(700, 350);
        graphPane.setStyle("-fx-background-color: #0f3460; -fx-background-radius: 10; -fx-border-color: #444; -fx-border-radius: 10;");

        dashboard.getChildren().addAll(title, statsGrid, new Label("Overview Map:") {{
            setFont(Font.font("Arial", FontWeight.BOLD, 18));
            setTextFill(Color.WHITE);
        }}, graphPane);

        return dashboard;
    }

    private void addStatCard(GridPane grid, int col, int row, String label, Label valueLabel, String color) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 8; -fx-border-color: " + color + "; -fx-border-width: 2; -fx-border-radius: 8;");
        card.setPrefSize(220, 100);
        card.setAlignment(Pos.CENTER);

        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        valueLabel.setTextFill(Color.web(color));

        Label labelText = new Label(label);
        labelText.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        labelText.setTextFill(Color.WHITE);

        card.getChildren().addAll(valueLabel, labelText);
        grid.add(card, col, row);
    }

    private void drawRoadNetwork(Pane pane, boolean interactive) {
        pane.getChildren().clear();
        if (interactive) {
            visualNodes.clear();
            visualEdges.clear();
        }

        for (int u : roadNetwork.getAdjList().keySet()) {
            for (Graph.Edge edge : roadNetwork.getAdjList().get(u)) {
                if (u < edge.dest && nodePositions.containsKey(u) && nodePositions.containsKey(edge.dest)) {
                    double[] pos1 = nodePositions.get(u);
                    double[] pos2 = nodePositions.get(edge.dest);

                    Line line = new Line(pos1[0], pos1[1], pos2[0], pos2[1]);
                    line.setStroke(Color.web("#00d4ff", 0.6));
                    line.setStrokeWidth(3);
                    line.setStrokeLineCap(StrokeLineCap.ROUND);

                    if (interactive) visualEdges.add(line);

                    Label weight = new Label(String.valueOf(edge.weight));
                    weight.setLayoutX((pos1[0] + pos2[0]) / 2 - 10);
                    weight.setLayoutY((pos1[1] + pos2[1]) / 2 - 10);
                    weight.setTextFill(Color.YELLOW);
                    weight.setFont(Font.font("Arial", FontWeight.BOLD, 12));
                    weight.setStyle("-fx-background-color: #1a1a2e; -fx-padding: 2; -fx-background-radius: 3;");

                    pane.getChildren().addAll(line, weight);
                }
            }
        }

        for (Map.Entry<Integer, double[]> entry : nodePositions.entrySet()) {
            if (roadNetwork.getNodeNames().containsKey(entry.getKey())) {
                double[] pos = entry.getValue();

                Circle circle = new Circle(pos[0], pos[1], 20);
                circle.setFill(Color.web("#e94560"));
                circle.setStroke(Color.WHITE);
                circle.setStrokeWidth(2);
                circle.setEffect(new DropShadow(10, Color.BLACK));

                if (interactive) visualNodes.put(entry.getKey(), circle);

                Label label = new Label(roadNetwork.getNodeNames().get(entry.getKey()));
                label.setLayoutX(pos[0] - 30);
                label.setLayoutY(pos[1] + 25);
                label.setTextFill(Color.WHITE);
                label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
                label.setAlignment(Pos.CENTER);

                pane.getChildren().addAll(circle, label);
            }
        }
    }

    private VBox createVehiclesPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #16213e;");

        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("🚗 Vehicle Management (DLL)");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#00d4ff"));

        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Search ID or Location...");
        searchField.setStyle("-fx-background-color: #0f3460; -fx-text-fill: white; -fx-prompt-text-fill: gray;");
        header.getChildren().addAll(title, new Region() {{ HBox.setHgrow(this, Priority.ALWAYS); }}, searchField);

        Label visTitle = new Label("Live Linked List Structure:");
        visTitle.setTextFill(Color.LIGHTGRAY);

        visualDLLContainer = new HBox(5);
        visualDLLContainer.setAlignment(Pos.CENTER_LEFT);
        visualDLLContainer.setPadding(new Insets(10));

        ScrollPane visScroll = new ScrollPane(visualDLLContainer);
        visScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        visScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        visScroll.setStyle("-fx-background: #0f3460; -fx-border-color: #00d4ff; -fx-control-inner-background: #0f3460;");
        visScroll.setPrefHeight(130);
        visScroll.setMinHeight(130);

        GridPane controls = new GridPane();
        controls.setHgap(10); controls.setVgap(10);
        controls.setPadding(new Insets(10));
        controls.setStyle("-fx-background-color: #0f3460; -fx-background-radius: 5;");

        TextField idField = new TextField(); idField.setPromptText("ID");
        ComboBox<String> locBox = new ComboBox<>(); updateLocationComboBox(locBox);
        TextField speedField = new TextField(); speedField.setPromptText("Speed");

        Button addBtn = new Button("Add Head");
        addBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");

        Button updateBtn = new Button("Update Info");
        updateBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        Button removeBtn = new Button("Remove ID");
        removeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        Button sortBtn = new Button("Sort (Speed)");
        sortBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");

        controls.add(new Label("ID:"){{setTextFill(Color.WHITE);}}, 0, 0);
        controls.add(idField, 1, 0);
        controls.add(new Label("Loc:"){{setTextFill(Color.WHITE);}}, 2, 0);
        controls.add(locBox, 3, 0);
        controls.add(new Label("Spd:"){{setTextFill(Color.WHITE);}}, 4, 0);
        controls.add(speedField, 5, 0);

        controls.add(addBtn, 6, 0);
        controls.add(updateBtn, 7, 0);
        controls.add(removeBtn, 8, 0);
        controls.add(sortBtn, 9, 0);

        addBtn.setOnAction(e -> {
            try {
                String id = idField.getText();
                String loc = locBox.getValue();
                double speed = Double.parseDouble(speedField.getText());
                if (id.isEmpty() || loc == null) throw new Exception();

                vehicleList.addVehicle(id, loc, speed);
                undoStack.push("ADD_VEHICLE:" + id);
                updateVehicleTable(); updateDLLVisualization(); updateStats();
                idField.clear(); speedField.clear();
            } catch (Exception ex) { showAlert("Error", "Check Inputs", Alert.AlertType.ERROR); }
        });

        updateBtn.setOnAction(e -> {
            try {
                String id = idField.getText();
                if(id.isEmpty()) throw new Exception();

                String loc = locBox.getValue();
                Double speed = speedField.getText().isEmpty() ? null : Double.parseDouble(speedField.getText());

                boolean found = vehicleList.updateVehicleStatus(id, loc, speed);
                if (found) {
                    showAlert("Success", "Vehicle Updated In-Place", Alert.AlertType.INFORMATION);
                    updateVehicleTable(); updateDLLVisualization();
                } else {
                    showAlert("Error", "Vehicle ID Not Found", Alert.AlertType.ERROR);
                }
            } catch (Exception ex) { showAlert("Error", "Invalid ID or Speed", Alert.AlertType.ERROR); }
        });

        removeBtn.setOnAction(e -> {
            String id = idField.getText();
            if (!id.isEmpty()) {
                vehicleList.removeVehicle(id);
                undoStack.push("REMOVE_VEHICLE:" + id);
                updateVehicleTable(); updateDLLVisualization(); updateStats();
            }
        });

        sortBtn.setOnAction(e -> {
            List<VehicleNode> list = new ArrayList<>(vehicleList.getAllVehicles());
            SortingAlgorithms.quickSort(list, 0, list.size() - 1);
            vehicleList = new DoublyLinkedList();
            for(VehicleNode n : list) vehicleList.addVehicle(n.vehicleId, n.location, n.speed);
            updateVehicleTable(); updateDLLVisualization();
        });

        vehicleTable = new TableView<>();
        vehicleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<VehicleData, String> idCol = new TableColumn<>("Vehicle ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<VehicleData, String> locCol = new TableColumn<>("Location");
        locCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        TableColumn<VehicleData, String> speedCol = new TableColumn<>("Speed (km/h)");
        speedCol.setCellValueFactory(new PropertyValueFactory<>("speed"));
        vehicleTable.getColumns().addAll(idCol, locCol, speedCol);

        updateVehicleTable();
        updateDLLVisualization();

        panel.getChildren().addAll(header, visTitle, visScroll, controls, vehicleTable);
        return panel;
    }

    private List<VehicleData> getVehicleDataList() {
        List<VehicleData> list = new ArrayList<>();
        for (VehicleNode node : vehicleList.getAllVehicles()) {
            list.add(new VehicleData(node.vehicleId, node.location, String.format("%.1f", node.speed)));
        }
        return list;
    }

    private VBox createSignalsPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #16213e;");

        Label title = new Label("🚦 Traffic Signal Management (BST & Queue)");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#f39c12"));

        VBox queueSection = new VBox(5);
        Label qTitle = new Label("Pending Operations Queue (FIFO):");
        qTitle.setTextFill(Color.LIGHTGRAY);

        visualQueueContainer = new HBox(5);
        visualQueueContainer.setAlignment(Pos.CENTER_LEFT);
        visualQueueContainer.setPadding(new Insets(10));
        ScrollPane qScroll = new ScrollPane(visualQueueContainer);
        qScroll.setFitToHeight(true);
        qScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        qScroll.setStyle("-fx-background: #0f3460; -fx-control-inner-background: #0f3460; -fx-border-color: #3498db;");
        qScroll.setPrefHeight(90);
        qScroll.setMinHeight(90);

        HBox queueOps = new HBox(10);
        Button processBtn = new Button("▶ Process Next");
        processBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold;");

        Button addQBtn = new Button("+ Enqueue Dummy Task");
        addQBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        queueOps.getChildren().addAll(processBtn, addQBtn);
        queueSection.getChildren().addAll(qTitle, qScroll, queueOps);

        GridPane controls = new GridPane();
        controls.setHgap(10); controls.setVgap(10);
        controls.setPadding(new Insets(15));
        controls.setStyle("-fx-background-color: #0f3460; -fx-background-radius: 5;");

        TextField idField = new TextField(); idField.setPromptText("Signal ID");
        TextField locField = new TextField(); locField.setPromptText("Location");
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("GREEN", "YELLOW", "RED"); statusBox.setValue("GREEN");
        TextField timerField = new TextField(); timerField.setPromptText("Timer (s)");

        Button addSignalBtn = new Button("Insert into BST");
        addSignalBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");

        Button deleteSignalBtn = new Button("Delete ID");
        deleteSignalBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");

        controls.add(new Label("ID:"){{setTextFill(Color.WHITE);}}, 0, 0);
        controls.add(idField, 1, 0);
        controls.add(new Label("Loc:"){{setTextFill(Color.WHITE);}}, 2, 0);
        controls.add(locField, 3, 0);
        controls.add(new Label("Status:"){{setTextFill(Color.WHITE);}}, 4, 0);
        controls.add(statusBox, 5, 0);
        controls.add(new Label("Timer:"){{setTextFill(Color.WHITE);}}, 6, 0);
        controls.add(timerField, 7, 0);

        controls.add(addSignalBtn, 8, 0);
        controls.add(deleteSignalBtn, 9, 0);

        deleteSignalBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                signalBST.delete(id);

                updateSignalTable();
                updateBSTVisualization();
                updateStats();

                showAlert("Success", "Deleted Signal ID: " + id, Alert.AlertType.INFORMATION);
                idField.clear();
            } catch (Exception ex) {
                showAlert("Error", "Invalid ID or ID not found", Alert.AlertType.ERROR);
            }});

        SplitPane split = new SplitPane();
        split.setDividerPositions(0.6);
        split.setStyle("-fx-background-color: transparent;");

        VBox treeContainer = new VBox(5);
        Label treeLbl = new Label("Binary Search Tree Structure:");
        treeLbl.setTextFill(Color.LIGHTGRAY);

        visualBSTPane = new Pane();
        visualBSTPane.setStyle("-fx-background-color: #1a1a2e; -fx-border-color: #f39c12;");
        visualBSTPane.setPrefHeight(400);

        visualBSTPane.widthProperty().addListener((obs, oldVal, newVal) -> {
            updateBSTVisualization();
        });

        ScrollPane treeScroll = new ScrollPane(visualBSTPane);
        treeScroll.setFitToWidth(true);
        treeScroll.setFitToHeight(true);
        treeContainer.getChildren().addAll(treeLbl, treeScroll);

        VBox tableContainer = new VBox(5);
        Label tblLbl = new Label("Signal Data List:");
        tblLbl.setTextFill(Color.LIGHTGRAY);

        signalTable = new TableView<>();
        signalTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<SignalData, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<SignalData, String> locCol = new TableColumn<>("Location");
        locCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        TableColumn<SignalData, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        TableColumn<SignalData, String> timerCol = new TableColumn<>("Timer");
        timerCol.setCellValueFactory(new PropertyValueFactory<>("timer"));
        signalTable.getColumns().addAll(idCol, locCol, statusCol, timerCol);

        tableContainer.getChildren().addAll(tblLbl, signalTable);

        split.getItems().addAll(treeContainer, tableContainer);

        addSignalBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                String loc = locField.getText();
                String status = statusBox.getValue();
                int timer = Integer.parseInt(timerField.getText());

                signalBST.insert(id, loc, status, timer);
                signalQueue.enqueue("Added Signal ID-" + id);

                updateSignalTable();
                updateBSTVisualization();
                updateQueueVisualization();
                updateStats();

                idField.clear(); locField.clear(); timerField.clear();
            } catch (Exception ex) { showAlert("Error", "Invalid Input", Alert.AlertType.ERROR); }
        });

        processBtn.setOnAction(e -> {
            String item = signalQueue.dequeue();
            if (item != null) {
                showAlert("Processed", "Completed task: " + item, Alert.AlertType.INFORMATION);
                updateQueueVisualization();
                updateStats();
            } else {
                showAlert("Queue", "Queue is empty!", Alert.AlertType.WARNING);
            }
        });

        addQBtn.setOnAction(e -> {
            signalQueue.enqueue("Manual Check: " + new Date().toString().substring(11, 19));
            updateQueueVisualization();
            updateStats();
        });

        updateSignalTable();
        updateBSTVisualization();
        updateQueueVisualization();

        panel.getChildren().addAll(title, queueSection, controls, split);
        return panel;
    }

    private VBox createNetworkPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #16213e;");

        Label title = new Label("🗺️ Road Network Analysis (Graph Algorithms)");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#2ecc71"));

        VBox controlArea = new VBox(10);
        controlArea.setStyle("-fx-background-color: #0f3460; -fx-padding: 10; -fx-background-radius: 10;");

        HBox row1 = new HBox(15);
        row1.setAlignment(Pos.CENTER_LEFT);

        updateLocationComboBox(networkStartNodeBox);
        updateLocationComboBox(networkEndNodeBox);
        networkStartNodeBox.setPromptText("Start Node");
        networkEndNodeBox.setPromptText("End Node (Optional)");

        Button dijkstraBtn = new Button("Shortest Path (Dijkstra)");
        dijkstraBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        dijkstraBtn.setOnAction(e -> runDijkstraAnimation(networkStartNodeBox.getValue(), networkEndNodeBox.getValue()));

        Button bfsBtn = new Button("BFS");
        bfsBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold;");
        bfsBtn.setOnAction(e -> runTraversalAnimation(networkStartNodeBox.getValue(), "BFS"));

        Button dfsBtn = new Button("DFS");
        dfsBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        dfsBtn.setOnAction(e -> runTraversalAnimation(networkStartNodeBox.getValue(), "DFS"));

        row1.getChildren().addAll(new Label("Path:") {{setTextFill(Color.WHITE);}}, networkStartNodeBox, new Label("→") {{setTextFill(Color.WHITE);}}, networkEndNodeBox, dijkstraBtn, bfsBtn, dfsBtn);

        HBox row2 = new HBox(15);
        row2.setAlignment(Pos.CENTER_LEFT);

        Button primBtn = new Button("Prim's MST");
        primBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        primBtn.setOnAction(e -> runMSTAnimation("Prim"));

        Button kruskalBtn = new Button("Kruskal's MST");
        kruskalBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
        kruskalBtn.setOnAction(e -> runMSTAnimation("Kruskal"));

        Button resetBtn = new Button("Reset View");
        resetBtn.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white;");
        resetBtn.setOnAction(e -> {
            drawRoadNetwork(networkGraphPane, true);
            networkResultArea.setText("Visualization reset.");
        });

        row2.getChildren().addAll(new Label("Spanning Tree:") {{setTextFill(Color.WHITE);}}, primBtn, kruskalBtn, new Separator(), resetBtn);

        controlArea.getChildren().addAll(row1, row2);

        networkGraphPane = new Pane();
        networkGraphPane.setPrefSize(900, 450);
        networkGraphPane.setStyle("-fx-background-color: #0f3460; -fx-background-radius: 10; -fx-border-color: #2ecc71; -fx-border-width: 2;");

        networkResultArea = new TextArea();
        networkResultArea.setEditable(false);
        networkResultArea.setPrefHeight(120);
        networkResultArea.setStyle("-fx-control-inner-background: #0f3460; -fx-text-fill: #00ff00; -fx-font-family: 'Courier New'; -fx-font-size: 14;");
        networkResultArea.setText("Select Start/End nodes and click an algorithm to visualize traffic flow.");

        panel.getChildren().addAll(title, controlArea, networkGraphPane, networkResultArea);

        return panel;
    }

    private void runDijkstraAnimation(String startNode, String endNode) {
        if (startNode == null || endNode == null || startNode.equals(endNode)) {
            showAlert("Selection Error", "Please select different Start and End nodes.", Alert.AlertType.ERROR);
            return;
        }

        int startId = getNodeId(startNode);
        int endId = getNodeId(endNode);

        List<Integer> path = roadNetwork.getShortestPath(startId, endId);

        if (path.isEmpty() || path.size() < 2) {
            networkResultArea.setText("No path found between " + startNode + " and " + endNode);
            return;
        }

        networkResultArea.setText("Calculating Shortest Path (Dijkstra):\n" + path.stream().map(id -> roadNetwork.getNodeNames().get(id)).collect(Collectors.joining(" -> ")));

        drawRoadNetwork(networkGraphPane, true);

        SequentialTransition seqTransition = new SequentialTransition();

        Circle car = new Circle(10, Color.YELLOW);
        car.setEffect(new Glow(0.8));
        double[] startPos = nodePositions.get(path.get(0));
        car.setCenterX(startPos[0]);
        car.setCenterY(startPos[1]);
        networkGraphPane.getChildren().add(car);

        for (int i = 0; i < path.size() - 1; i++) {
            int u = path.get(i);
            int v = path.get(i+1);

            double[] posU = nodePositions.get(u);
            double[] posV = nodePositions.get(v);

            final int nodeId = u;
            PauseTransition highlightNode = new PauseTransition(Duration.millis(100));
            highlightNode.setOnFinished(e -> {
                if (visualNodes.containsKey(nodeId)) visualNodes.get(nodeId).setFill(Color.YELLOW);
            });

            TranslateTransition move = new TranslateTransition(Duration.seconds(1), car);
            move.setFromX(posU[0] - startPos[0]);
            move.setFromY(posU[1] - startPos[1]);
            move.setToX(posV[0] - startPos[0]);
            move.setToY(posV[1] - startPos[1]);

            seqTransition.getChildren().addAll(highlightNode, move);
        }

        seqTransition.setOnFinished(e -> {
            int last = path.get(path.size()-1);
            if (visualNodes.containsKey(last)) visualNodes.get(last).setFill(Color.YELLOW);
            networkResultArea.appendText("\nVehicle reached destination!");
            networkGraphPane.getChildren().remove(car);
        });

        seqTransition.play();
    }

    private void runTraversalAnimation(String startNode, String type) {
        if (startNode == null) return;
        int startId = getNodeId(startNode);

        List<Integer> order = type.equals("BFS") ? roadNetwork.bfs(startId) : roadNetwork.dfs(startId);

        networkResultArea.setText(type + " Traversal Order:\n" + order.stream().map(id -> roadNetwork.getNodeNames().get(id)).collect(Collectors.joining(" -> ")));

        drawRoadNetwork(networkGraphPane, true);

        SequentialTransition seq = new SequentialTransition();

        for (int id : order) {
            PauseTransition pause = new PauseTransition(Duration.millis(500));
            pause.setOnFinished(e -> {
                if (visualNodes.containsKey(id)) {
                    visualNodes.get(id).setFill(Color.LIGHTGREEN);
                    visualNodes.get(id).setEffect(new Glow(0.5));
                }
            });
            seq.getChildren().add(pause);
        }
        seq.play();
    }

    private void runMSTAnimation(String type) {
        String startNodeName = networkStartNodeBox.getValue();
        int startId = -1;

        if (startNodeName != null) {
            startId = getNodeId(startNodeName);
        }

        List<String> mstEdges;
        if (type.equals("Prim")) {
            if (startId != -1) {
                mstEdges = roadNetwork.primMST(startId);
                networkResultArea.setText("Calculating Prim's MST starting from: " + startNodeName + "\n");
            } else {
                mstEdges = roadNetwork.primMST();
                networkResultArea.setText("Calculating Prim's MST (Default Start)\n");
            }
        } else {
            mstEdges = roadNetwork.kruskalMST();
            networkResultArea.setText("Calculating Kruskal's MST (Global Edges)\n");
        }

        drawRoadNetwork(networkGraphPane, true);

        SequentialTransition seq = new SequentialTransition();

        for (String edgeDesc : mstEdges) {
            try {
                String[] parts = edgeDesc.split(" -> ");
                String uName = parts[0];
                String vPart = parts[1];
                String vName = vPart.substring(0, vPart.indexOf(" ("));

                int u = getNodeId(uName);
                int v = getNodeId(vName);

                Line visualLine = null;
                for (Line line : visualEdges) {
                    double[] pos1 = nodePositions.get(u);
                    double[] pos2 = nodePositions.get(v);
                    if ((line.getStartX() == pos1[0] && line.getStartY() == pos1[1] && line.getEndX() == pos2[0] && line.getEndY() == pos2[1]) ||
                            (line.getStartX() == pos2[0] && line.getStartY() == pos2[1] && line.getEndX() == pos1[0] && line.getEndY() == pos1[1])) {
                        visualLine = line;
                        break;
                    }
                }

                if (visualLine != null) {
                    final Line targetLine = visualLine;
                    PauseTransition pt = new PauseTransition(Duration.millis(600));
                    pt.setOnFinished(e -> {
                        targetLine.setStroke(Color.LIGHTGREEN);
                        targetLine.setStrokeWidth(6);
                        targetLine.setEffect(new Glow(0.8));
                    });
                    seq.getChildren().add(pt);
                }
            } catch (Exception e) {
            }
        }

        seq.setOnFinished(e -> networkResultArea.appendText("\nTotal MST Cost: " + finalTotalWeight(mstEdges)));
        seq.play();
    }

    private int finalTotalWeight(List<String> mstEdges) {
        int w = 0;
        for (String s : mstEdges) {
            try {
                String wStr = s.substring(s.lastIndexOf(":") + 2, s.lastIndexOf(")"));
                w += Integer.parseInt(wStr.trim());
            } catch (Exception e) {}
        }
        return w;
    }

    private VBox createLocationsPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #16213e;");

        Label title = new Label("📍 Location Management");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#e67e22"));

        HBox addForm = new HBox(10);
        TextField nameField = new TextField();
        nameField.setPromptText("Location Name");
        TextField xField = new TextField();
        xField.setPromptText("X");
        xField.setPrefWidth(60);
        TextField yField = new TextField();
        yField.setPromptText("Y");
        yField.setPrefWidth(60);

        Button addBtn = new Button("Add Node");
        addBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> {
            try {
                String name = nameField.getText();
                double x = Double.parseDouble(xField.getText());
                double y = Double.parseDouble(yField.getText());
                int id = roadNetwork.addNode(name);
                nodePositions.put(id, new double[]{x, y});

                undoStack.push("ADD_NODE:" + id);

                drawRoadNetwork(graphPane, false);
                drawRoadNetwork(networkGraphPane, true);

                updateLocationComboBox(networkStartNodeBox);
                updateLocationComboBox(networkEndNodeBox);

                promptConnectNewNode(id);

                nameField.clear(); xField.clear(); yField.clear();
            } catch (Exception ex) {
                showAlert("Error", "Invalid Input", Alert.AlertType.ERROR);
            }
        });

        addForm.getChildren().addAll(nameField, xField, yField, addBtn);

        HBox roadForm = new HBox(10);
        ComboBox<String> fromBox = new ComboBox<>();
        ComboBox<String> toBox = new ComboBox<>();
        fromBox.setOnMouseClicked(e -> updateLocationComboBox(fromBox));
        toBox.setOnMouseClicked(e -> updateLocationComboBox(toBox));

        fromBox.setPromptText("From");
        toBox.setPromptText("To");
        TextField weightField = new TextField();
        weightField.setPromptText("Dist");
        weightField.setPrefWidth(60);

        Button addRoadBtn = new Button("Add Road");
        addRoadBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        addRoadBtn.setOnAction(e -> {
            try {
                int u = getNodeId(fromBox.getValue());
                int v = getNodeId(toBox.getValue());
                int w = Integer.parseInt(weightField.getText());
                roadNetwork.addEdge(u, v, w);
                undoStack.push("ADD_EDGE:" + u + ":" + v);

                drawRoadNetwork(graphPane, false);
                drawRoadNetwork(networkGraphPane, true);
                showAlert("Success", "Road Added", Alert.AlertType.INFORMATION);
            } catch(Exception ex) {
                showAlert("Error", "Invalid Input", Alert.AlertType.ERROR);
            }
        });

        roadForm.getChildren().addAll(fromBox, toBox, weightField, addRoadBtn);

        panel.getChildren().addAll(title, new Label("Add Location:") {{setTextFill(Color.WHITE);}}, addForm, new Label("Add Connection:") {{setTextFill(Color.WHITE);}}, roadForm);
        return panel;
    }

    private void promptConnectNewNode(int newId) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));

        ComboBox<String> existing = new ComboBox<>();
        updateLocationComboBox(existing);
        TextField wField = new TextField();
        wField.setPromptText("Distance");

        Button btn = new Button("Connect");
        btn.setOnAction(e -> {
            try {
                int target = getNodeId(existing.getValue());
                int w = Integer.parseInt(wField.getText());
                roadNetwork.addEdge(newId, target, w);
                undoStack.push("ADD_EDGE:" + newId + ":" + target);

                drawRoadNetwork(graphPane, false);
                drawRoadNetwork(networkGraphPane, true);
                dialog.close();
            } catch(Exception ex) {}
        });

        box.getChildren().addAll(new Label("Connect to existing node?"), existing, wField, btn);
        dialog.setScene(new Scene(box));
        dialog.show();
    }

    private VBox createEmergencyPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #16213e;");

        HBox header = new HBox(15);
        Label title = new Label("🚨 Emergency Dispatch (Priority Queue)");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#e74c3c"));
        header.getChildren().add(title);

        Label visTitle = new Label("Active Dispatch Queue (Sorted by Priority):");
        visTitle.setTextFill(Color.LIGHTGRAY);

        visualEmergencyContainer = new HBox(10);
        visualEmergencyContainer.setAlignment(Pos.CENTER_LEFT);
        visualEmergencyContainer.setPadding(new Insets(15));

        ScrollPane visScroll = new ScrollPane(visualEmergencyContainer);
        visScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        visScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        visScroll.setStyle("-fx-background: #0f3460; -fx-control-inner-background: #0f3460; -fx-border-color: #e74c3c;");
        visScroll.setPrefHeight(140);
        visScroll.setMinHeight(140);

        HBox controlsLayout = new HBox(20);

        VBox manualForm = new VBox(10);
        manualForm.setPadding(new Insets(15));
        manualForm.setStyle("-fx-background-color: #0f3460; -fx-background-radius: 5;");
        manualForm.setPrefWidth(350);

        Label formLbl = new Label("Manual Dispatch");
        formLbl.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        formLbl.setTextFill(Color.WHITE);

        TextField idField = new TextField(); idField.setPromptText("Vehicle ID (e.g., AMB-99)");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Ambulance", "Fire Truck", "Police", "VIP Escort");
        typeBox.setValue("Ambulance");
        typeBox.setMaxWidth(Double.MAX_VALUE);

        HBox prioBox = new HBox(10);
        Label pLbl = new Label("Priority:"); pLbl.setTextFill(Color.WHITE);
        Spinner<Integer> prioritySpinner = new Spinner<>(1, 10, 1);
        prioBox.getChildren().addAll(pLbl, prioritySpinner);

        Button dispatchBtn = new Button("DISPATCH NOW");
        dispatchBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        dispatchBtn.setMaxWidth(Double.MAX_VALUE);

        manualForm.getChildren().addAll(formLbl, idField, typeBox, prioBox, dispatchBtn);

        VBox actionPanel = new VBox(10);

        GridPane quickGrid = new GridPane();
        quickGrid.setHgap(10); quickGrid.setVgap(10);

        Button qAmb = createQuickBtn("🚑 Ambulance (P1)", "#c0392b");
        Button qFire = createQuickBtn("🚒 Fire (P2)", "#d35400");
        Button qPol = createQuickBtn("🚓 Police (P3)", "#2980b9");

        qAmb.setOnAction(e -> quickDispatch("AMB-" + System.currentTimeMillis() % 1000, "Ambulance", 1));
        qFire.setOnAction(e -> quickDispatch("FIRE-" + System.currentTimeMillis() % 1000, "Fire Truck", 2));
        qPol.setOnAction(e -> quickDispatch("POL-" + System.currentTimeMillis() % 1000, "Police", 3));

        quickGrid.add(new Label("Quick Dispatch:"){{setTextFill(Color.GRAY);}}, 0, 0, 2, 1);
        quickGrid.add(qAmb, 0, 1);
        quickGrid.add(qFire, 1, 1);
        quickGrid.add(qPol, 0, 2);

        Button resolveBtn = new Button("✅ RESOLVE HIGHEST PRIORITY");
        resolveBtn.setPrefHeight(50);
        resolveBtn.setPrefWidth(220);
        resolveBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13;");

        actionPanel.getChildren().addAll(quickGrid, new Separator(), resolveBtn);

        controlsLayout.getChildren().addAll(manualForm, actionPanel);

        Label listTitle = new Label("Full Emergency Log:");
        listTitle.setTextFill(Color.GRAY);
        emergencyListView = new ListView<>();
        emergencyListView.setPrefHeight(200);

        dispatchBtn.setOnAction(e -> {
            if (idField.getText().isEmpty()) {
                showAlert("Error", "ID Required", Alert.AlertType.ERROR);
                return;
            }
            emergencyQueue.enqueue(idField.getText(), prioritySpinner.getValue(), typeBox.getValue());
            refreshAll();
            idField.clear();
        });

        resolveBtn.setOnAction(e -> {
            if (!emergencyQueue.isEmpty()) {
                EmergencyPriorityQueue.PQNode resolved = emergencyQueue.dequeue();

                showAlert("Resolved", "Vehicle dispatched to site:\n" + resolved.vehicleId + " (" + resolved.type + ")", Alert.AlertType.INFORMATION);
                refreshAll();
            } else {
                showAlert("Clear", "No active emergencies.", Alert.AlertType.INFORMATION);
            }
        });

        updateEmergencyVisualization();
        updateEmergencyList();

        panel.getChildren().addAll(header, visTitle, visScroll, controlsLayout, listTitle, emergencyListView);
        return panel;
    }

    private void refreshAll() {
        updateEmergencyVisualization();
        updateEmergencyList();
        updateStats();
    }

    private Button createQuickBtn(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;");
        b.setPrefWidth(140);
        return b;
    }

    private void quickDispatch(String id, String type, int prio) {
        emergencyQueue.enqueue(id, prio, type);
        refreshAll();
    }

    private Pane createAlgorithmsPanel() {
        VBox mainContainer = new VBox(15);
        mainContainer.setPadding(new Insets(15));
        mainContainer.setStyle("-fx-background-color: #16213e;");

        Label header = new Label("⚙️ Algorithms & Data Structures Playground");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        header.setTextFill(Color.web("#9b59b6"));

        TabPane algoTabs = new TabPane();
        algoTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        algoTabs.setStyle("-fx-background-color: transparent;");

        Tab heapTab = new Tab("Min-Heap (Priority)");
        VBox heapContent = new VBox(15);
        heapContent.setPadding(new Insets(15));

        HBox heapControls = new HBox(10);
        TextField costField = new TextField(); costField.setPromptText("Project Cost ($)");
        Button addCostBtn = new Button("Insert Cost");
        addCostBtn.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white;");
        Button extractMinBtn = new Button("Extract Min (Cheapest)");
        extractMinBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");

        heapControls.getChildren().addAll(costField, addCostBtn, extractMinBtn);

        visualHeapPane = new Pane();
        visualHeapPane.setPrefHeight(400);
        visualHeapPane.setStyle("-fx-background-color: #1a1a2e; -fx-border-color: #8e44ad; -fx-border-radius: 5;");
        visualHeapPane.widthProperty().addListener(e -> updateHeapVisualization());

        heapContent.getChildren().addAll(new Label("Visualizing Min-Heap Structure (Parent ≤ Children):"){{setTextFill(Color.LIGHTGRAY);}}, heapControls, visualHeapPane);
        heapTab.setContent(heapContent);

        addCostBtn.setOnAction(e -> {
            try { constructionCosts.insert(Integer.parseInt(costField.getText())); updateHeapVisualization(); costField.clear(); }
            catch(Exception ex){ showAlert("Error", "Invalid Number", Alert.AlertType.ERROR); }
        });
        extractMinBtn.setOnAction(e -> {
            Integer min = constructionCosts.extractMin();
            showAlert("Extracted", min != null ? "Lowest Cost: " + min : "Heap Empty", Alert.AlertType.INFORMATION);
            updateHeapVisualization();
        });

        Tab sllTab = new Tab("Singly Linked List");
        VBox sllContent = new VBox(15);
        sllContent.setPadding(new Insets(15));

        HBox sllControls = new HBox(10);
        TextField taskField = new TextField(); taskField.setPromptText("Task Name");
        Button addTaskBtn = new Button("Add Task");
        Button removeTaskBtn = new Button("Remove Task");
        sllControls.getChildren().addAll(taskField, addTaskBtn, removeTaskBtn);

        visualSLLContainer = new HBox(10);
        visualSLLContainer.setAlignment(Pos.CENTER_LEFT);
        ScrollPane sllScroll = new ScrollPane(visualSLLContainer);
        sllScroll.setStyle("-fx-background: #1a1a2e; -fx-control-inner-background: #1a1a2e;");
        sllScroll.setPrefHeight(150);

        sllContent.getChildren().addAll(new Label("Maintenance Log Chain:"){{setTextFill(Color.LIGHTGRAY);}}, sllControls, sllScroll);
        sllTab.setContent(sllContent);

        addTaskBtn.setOnAction(e -> {
            if(!taskField.getText().isEmpty()) { maintenanceLog.add(taskField.getText()); updateSLLVisualization(); taskField.clear(); }
        });
        removeTaskBtn.setOnAction(e -> {
            if(maintenanceLog.remove(taskField.getText())) { updateSLLVisualization(); taskField.clear(); }
            else showAlert("Error", "Task not found", Alert.AlertType.ERROR);
        });

        Tab hashTab = new Tab("Hash Map");
        VBox hashContent = new VBox(15);
        hashContent.setPadding(new Insets(15));

        HBox hashControls = new HBox(10);
        TextField keyField = new TextField(); keyField.setPromptText("Location Key");
        TextField valField = new TextField(); valField.setPromptText("Description");
        Button putBtn = new Button("Put (Key, Value)");
        hashControls.getChildren().addAll(keyField, valField, putBtn);

        visualHashContainer = new VBox(5);
        ScrollPane hashScroll = new ScrollPane(visualHashContainer);
        hashScroll.setStyle("-fx-background: #1a1a2e; -fx-control-inner-background: #1a1a2e;");
        hashScroll.setPrefHeight(300);

        hashContent.getChildren().addAll(new Label("Key-Value Store (O(1) Access):"){{setTextFill(Color.LIGHTGRAY);}}, hashControls, hashScroll);
        hashTab.setContent(hashContent);

        putBtn.setOnAction(e -> {
            if(!keyField.getText().isEmpty()) {
                locationMap.put(keyField.getText(), valField.getText());
                updateHashVisualization();
                keyField.clear(); valField.clear();
            }
        });

        algoTabs.getTabs().addAll(heapTab, sllTab, hashTab);

        updateHeapVisualization();
        updateSLLVisualization();
        updateHashVisualization();

        mainContainer.getChildren().addAll(header, algoTabs);
        return mainContainer;
    }

    private int getNodeId(String nodeName) {
        for (Map.Entry<Integer, String> entry : roadNetwork.getNodeNames().entrySet()) {
            if (entry.getValue().equals(nodeName)) return entry.getKey();
        }
        return -1;
    }
    private void updateHeapVisualization() {
        if (visualHeapPane == null) return;
        visualHeapPane.getChildren().clear();

        List<Integer> heap = constructionCosts.toList();
        if (heap.isEmpty()) {
            Label l = new Label("Heap is Empty");
            l.setTextFill(Color.GRAY);
            l.layoutXProperty().bind(visualHeapPane.widthProperty().divide(2).subtract(40));
            l.setLayoutY(50);
            visualHeapPane.getChildren().add(l);
            return;
        }

        drawHeapRecursive(heap, 0, visualHeapPane.getWidth() / 2, 40, visualHeapPane.getWidth() / 4);
    }

    //converts the arraylist info from bst class into tree
    private void drawHeapRecursive(List<Integer> heap, int index, double x, double y, double xSpread) {
        if (index >= heap.size()) return;

        int leftIdx = 2 * index + 1;
        int rightIdx = 2 * index + 2;

        if (leftIdx < heap.size()) {
            Line l = new Line(x, y, x - xSpread, y + 60);
            l.setStroke(Color.GRAY);
            visualHeapPane.getChildren().add(l);
            drawHeapRecursive(heap, leftIdx, x - xSpread, y + 60, xSpread / 2);
        }
        if (rightIdx < heap.size()) {
            Line l = new Line(x, y, x + xSpread, y + 60);
            l.setStroke(Color.GRAY);
            visualHeapPane.getChildren().add(l);
            drawHeapRecursive(heap, rightIdx, x + xSpread, y + 60, xSpread / 2);
        }

        StackPane stack = new StackPane();
        stack.setLayoutX(x - 20); stack.setLayoutY(y - 20);

        Circle c = new Circle(20);
        c.setFill(Color.web("#8e44ad"));
        c.setStroke(Color.WHITE);

        Label lbl = new Label(String.valueOf(heap.get(index)));
        lbl.setTextFill(Color.WHITE);
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        stack.getChildren().addAll(c, lbl);
        visualHeapPane.getChildren().add(stack);
    }
    private void updateSLLVisualization() {
        if (visualSLLContainer == null) return;
        visualSLLContainer.getChildren().clear();

        List<String> items = maintenanceLog.toList();
        if(items.isEmpty()) {
            visualSLLContainer.getChildren().add(new Label("Log Empty"){{setTextFill(Color.GRAY);}});
            return;
        }

        for(int i=0; i<items.size(); i++) {
            VBox node = new VBox(5);
            node.setStyle("-fx-border-color: #2ecc71; -fx-background-color: #1a1a2e; -fx-padding: 10; -fx-background-radius: 5;");
            node.setAlignment(Pos.CENTER);

            Label val = new Label(items.get(i));
            val.setTextFill(Color.WHITE);

            Label ptr = new Label(i == items.size()-1 ? "Next: null" : "Next: ->");
            ptr.setTextFill(Color.GRAY);
            ptr.setFont(Font.font(10));

            node.getChildren().addAll(val, ptr);
            visualSLLContainer.getChildren().add(node);

            if(i < items.size()-1) {
                Label arrow = new Label("➜");
                arrow.setTextFill(Color.WHITE);
                arrow.setFont(Font.font(16));
                visualSLLContainer.getChildren().add(arrow);
            }
        }
    }
    private void updateHashVisualization() {
        if(visualHashContainer == null) return;
        visualHashContainer.getChildren().clear();

        Set<String> keys = locationMap.getAllKeys();
        if(keys.isEmpty()) {
            visualHashContainer.getChildren().add(new Label("Map Empty"){{setTextFill(Color.GRAY);}});
            return;
        }

        for(String key : keys) {
            HBox row = new HBox(15);
            row.setPadding(new Insets(10));
            row.setStyle("-fx-background-color: #0f3460; -fx-background-radius: 5; -fx-border-color: #e67e22; -fx-border-width: 0 0 0 4;");
            row.setAlignment(Pos.CENTER_LEFT);

            Label hashLbl = new Label("h(" + key.hashCode() % 100 + ")");
            hashLbl.setPrefWidth(80);
            hashLbl.setTextFill(Color.GRAY);
            hashLbl.setFont(Font.font("Monospaced", 12));

            Label keyLbl = new Label(key);
            keyLbl.setPrefWidth(150);
            keyLbl.setTextFill(Color.web("#e67e22"));
            keyLbl.setFont(Font.font("Arial", FontWeight.BOLD, 14));

            Label arrow = new Label("➜");
            arrow.setTextFill(Color.WHITE);

            Label valLbl = new Label(locationMap.get(key));
            valLbl.setTextFill(Color.WHITE);

            row.getChildren().addAll(hashLbl, keyLbl, arrow, valLbl);
            visualHashContainer.getChildren().add(row);
        }
    }

    private void updateVehicleTable() {
        if (vehicleTable != null) {
            vehicleTable.getItems().clear();
            for (VehicleNode node : vehicleList.getAllVehicles()) {
                vehicleTable.getItems().add(new VehicleData(node.vehicleId, node.location, String.format("%.1f", node.speed)));
            }
        }
    }

    private void updateSignalTable() {
        if (signalTable != null) {
            signalTable.getItems().clear();
            List<TrafficSignalBST.SignalNode> signals = new ArrayList<>();
            signalBST.inorder(signalBST.root, signals);
            for (TrafficSignalBST.SignalNode node : signals) {
                signalTable.getItems().add(new SignalData(String.valueOf(node.signalId), node.location, node.status, String.valueOf(node.timer)));
            }
        }
    }

    private void updateEmergencyList() {
        if (emergencyListView != null) {
            emergencyListView.getItems().clear();
            List<EmergencyPriorityQueue.PQNode> emergencies = emergencyQueue.getAll();
            if (emergencies.isEmpty()) emergencyListView.getItems().add("No active emergencies.");
            for (EmergencyPriorityQueue.PQNode node : emergencies) {
                emergencyListView.getItems().add("Priority " + node.priority + ": " + node.vehicleId + " (" + node.type + ")");
            }
        }
    }

    private void updateLocationComboBox(ComboBox<String> comboBox) {
        if (comboBox == null) return;
        String selected = comboBox.getValue();
        comboBox.getItems().clear();
        for (String location : roadNetwork.getNodeNames().values()) {
            comboBox.getItems().add(location);
        }
        if (selected != null && comboBox.getItems().contains(selected)) comboBox.setValue(selected);
    }

    private void updateStats() {
        if (statsVehicles != null) statsVehicles.setText(String.valueOf(vehicleList.size));
        if (statsSignals != null) {
            List<TrafficSignalBST.SignalNode> signals = new ArrayList<>();
            signalBST.inorder(signalBST.root, signals);
            statsSignals.setText(String.valueOf(signals.size()));
        }
        if (statsEmergency != null) statsEmergency.setText(String.valueOf(emergencyQueue.getAll().size()));
        if (statsIntersections != null) {
            List<AVLTree.AVLNode> list = new ArrayList<>();
            intersectionAVL.inorder(intersectionAVL.root, list);
            statsIntersections.setText(String.valueOf(list.size()));
        }
        if (statsQueue != null) statsQueue.setText(String.valueOf(signalQueue.size()));
    }

    private void performUndo() {
        String operation = undoStack.pop();
        if (operation == null) {
            showAlert("Undo", "Nothing to undo!", Alert.AlertType.WARNING);
            return;
        }

        String[] parts = operation.split(":");
        String opCode = parts[0];

        switch (opCode) {
            case "ADD_VEHICLE":
                String vId = parts[1];
                vehicleList.removeVehicle(vId);
                updateVehicleTable();
                updateStats();
                showAlert("Undo", "Removed Vehicle: " + vId, Alert.AlertType.INFORMATION);
                break;
            case "ADD_NODE":
                int nodeId = Integer.parseInt(parts[1]);
                roadNetwork.removeNode(nodeId);
                nodePositions.remove(nodeId);
                drawRoadNetwork(graphPane, false);
                drawRoadNetwork(networkGraphPane, true);
                updateLocationComboBox(networkStartNodeBox);
                updateLocationComboBox(networkEndNodeBox);
                showAlert("Undo", "Removed Node ID: " + nodeId, Alert.AlertType.INFORMATION);
                break;
            case "ADD_EDGE":
                int u = Integer.parseInt(parts[1]);
                int v = Integer.parseInt(parts[2]);
                roadNetwork.removeEdge(u, v);
                drawRoadNetwork(graphPane, false);
                drawRoadNetwork(networkGraphPane, true);
                showAlert("Undo", "Removed Road between nodes " + u + " and " + v, Alert.AlertType.INFORMATION);
                break;
            default:
                showAlert("Undo", "Undo not implemented for: " + opCode, Alert.AlertType.WARNING);
        }
    }

    private void showAbout() {
        showAlert("About", "Traffic Management System\nDSA Project\nCovers: Stack, Queue, PQ, SLL, DLL, Heap, BST, AVL, Graph (BFS/DFS/Dijkstra/Prim/Kruskal), Hashing.", Alert.AlertType.INFORMATION);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class VehicleData {
        private String id, location, speed;
        public VehicleData(String id, String location, String speed) {
            this.id = id; this.location = location; this.speed = speed;
        }
        public String getId() { return id; }
        public String getLocation() { return location; }
        public String getSpeed() { return speed; }
    }

    public static class SignalData {
        private String id, location, status, timer;
        public SignalData(String id, String location, String status, String timer) {
            this.id = id; this.location = location; this.status = status; this.timer = timer;
        }
        public String getId() { return id; }
        public String getLocation() { return location; }
        public String getStatus() { return status; }
        public String getTimer() { return timer; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}