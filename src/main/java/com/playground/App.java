package com.playground;

import com.playground.service.TransformationService;
import com.playground.service.TransformerEngine;
import com.playground.view.EditorPanel;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Comparator;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import atlantafx.base.theme.NordDark;
import atlantafx.base.theme.NordLight;
import atlantafx.base.theme.Dracula;

public class App extends Application {

    private Stage primaryStage;
    private int currentThemeIndex = 0;
    private final atlantafx.base.theme.Theme[] themes = new atlantafx.base.theme.Theme[]{
        new PrimerDark(), new PrimerLight(), new NordDark(), new NordLight(), new Dracula()
    };
    private final String[] themeIcons = new String[]{"🌙 Primer", "☀️ Primer", "🌙 Nord", "☀️ Nord", "🦇 Dracula"};
    private VBox sidebarVBox;
    private ScrollPane sidebarScrollPane;
    
    // --- MULTI-STUDIO EDITORS ---
    private TabPane studioTabPane;
    
    // Studio 1: XML / MX (targeted by Enrichment)
    private EditorPanel leftEditor1;
    private EditorPanel middleEditor1;
    private EditorPanel rightEditor1;

    // Studio 2: MT to MX
    private EditorPanel leftEditor2;
    private EditorPanel middleEditor2;
    private EditorPanel rightEditor2;

    // Studio 3: MX to MT
    private EditorPanel leftEditor3;
    private EditorPanel middleEditor3;
    private EditorPanel rightEditor3;

    // Studio 4: Transformer Studio (Groovy / JSLT / Freemarker / XSLT)
    private EditorPanel leftEditor4;
    private EditorPanel middleEditor4;
    private EditorPanel rightEditor4;
    private TransformerEngine.Mode currentEngine = TransformerEngine.Mode.UNKNOWN;
    private Label engineBadgeLabel;

    private Label workspaceStatusLabel;
    private Label systemStatusLabel;
    private Label timeLabel;
    
    private File currentWorkspace = null;

    // --- CONSOLE FIELDS ---
    private org.fxmisc.richtext.InlineCssTextArea consoleOutput;
    private SplitPane mainVerticalSplit;
    private Button toggleConsoleBtn;
    private boolean consoleCollapsed = false;
    private double lastConsoleDividerPos = 0.75;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(themes[0].getUserAgentStylesheet());
        this.primaryStage = stage;
        stage.setTitle("Fuel Station Playground - XSLT & SWIFT Transformer Studio");

        try {
            String[] iconSizes = {"16", "32", "64", "128", ""};
            for (String size : iconSizes) {
                String suffix = size.isEmpty() ? "" : "-" + size;
                String resourcePath = "/icons/fuel" + suffix + ".png";
                java.io.InputStream iconStream = Launcher.class.getResourceAsStream(resourcePath);
                if (iconStream != null) {
                    stage.getIcons().add(new javafx.scene.image.Image(iconStream));
                } else {
                    java.io.File iconFile = new java.io.File("src/main/resources/icons/fuel" + suffix + ".png");
                    if (iconFile.exists()) {
                        stage.getIcons().add(new javafx.scene.image.Image(iconFile.toURI().toString()));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[WARN] Could not load app icon: " + e.getMessage());
        }

        // --- TOP TOOLBAR ---
        HBox topBar = new HBox();
        topBar.getStyleClass().add("tool-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        HBox titleBox = new HBox();
        titleBox.setAlignment(Pos.CENTER_LEFT);
        titleBox.setSpacing(8);
        try {
            java.io.InputStream is = Launcher.class.getResourceAsStream("/icons/fuel-32.png");
            if (is == null) {
                java.io.File f = new java.io.File("src/main/resources/icons/fuel-32.png");
                if (f.exists()) is = new java.io.FileInputStream(f);
            }
            if (is != null) {
                javafx.scene.image.ImageView logoView = new javafx.scene.image.ImageView(new javafx.scene.image.Image(is));
                logoView.setFitWidth(20);
                logoView.setFitHeight(20);
                titleBox.getChildren().add(logoView);
            }
        } catch (Exception ignored) {}

        Label titleLogo = new Label("FUEL STATION");
        titleLogo.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        titleBox.getChildren().add(titleLogo);

        Label titleSub = new Label("XSLT Designer");
        titleSub.setStyle("-fx-font-size: 14px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button selectDirBtn = new Button("📂 Load Workspace");
        selectDirBtn.setOnAction(e -> selectWorkspace());

        Button genSamplesBtn = new Button("⚙️ Generate Samples");
        genSamplesBtn.getStyleClass().add("button-secondary");
        genSamplesBtn.setOnAction(e -> generateSampleData());

        Button browseXsdBtn = new Button("📁 Add XSD");
        browseXsdBtn.getStyleClass().add("button-secondary");
        browseXsdBtn.setOnAction(e -> browseAndAddXsd());

        Button transformBtn = new Button("▶ Enrich");
        transformBtn.getStyleClass().add("button-primary");
        transformBtn.setOnAction(e -> runTransformation());

        Button validateBtn = new Button("✔️ Validate");
        validateBtn.getStyleClass().add("button-secondary");
        validateBtn.setOnAction(e -> runValidation());

        // Config gear — change default workspace location
        Button configBtn = new Button();
        configBtn.setStyle("-fx-cursor: hand; -fx-padding: 6px 8px;");
        SVGPath configIcon = new SVGPath();
        configIcon.setContent("M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z");
        configIcon.setFill(javafx.scene.paint.Color.TRANSPARENT);
        configIcon.setStroke(javafx.scene.paint.Color.web("#94a3b8"));
        configIcon.setStrokeWidth(1.5);
        configBtn.setGraphic(configIcon);
        Tooltip.install(configBtn, new Tooltip("Configure Workspace Settings"));
        configBtn.hoverProperty().addListener((obs, o, n) ->
            configIcon.setStroke(javafx.scene.paint.Color.web(n ? "#ffffff" : "#94a3b8")));
        configBtn.setOnAction(e -> showConfigDialog());

        // Help button — full feature guide
        Button helpBtn = new Button();
        helpBtn.setStyle("-fx-cursor: hand; -fx-padding: 6px 8px;");
        SVGPath helpIcon = new SVGPath();
        helpIcon.setContent("M12 22c5.523 0 10-4.477 10-10S17.523 2 12 2 2 6.477 2 12s4.477 10 10 10z M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3 M12 17h.01");
        helpIcon.setFill(javafx.scene.paint.Color.TRANSPARENT);
        helpIcon.setStroke(javafx.scene.paint.Color.web("#94a3b8"));
        helpIcon.setStrokeWidth(1.5);
        helpBtn.setGraphic(helpIcon);
        Tooltip.install(helpBtn, new Tooltip("Help & Feature Guide"));
        helpBtn.hoverProperty().addListener((obs, o, n) ->
            helpIcon.setStroke(javafx.scene.paint.Color.web(n ? "#ffffff" : "#94a3b8")));
        helpBtn.setOnAction(e -> showHelpDialog());

        // Theme toggle button
        Button themeBtn = new Button(themeIcons[0]);
        themeBtn.setStyle("-fx-cursor: hand; -fx-font-size: 13px;");
        themeBtn.setOnAction(e -> {
            currentThemeIndex = (currentThemeIndex + 1) % themes.length;
            themeBtn.setText(themeIcons[currentThemeIndex]);
            Application.setUserAgentStylesheet(themes[currentThemeIndex].getUserAgentStylesheet());
            
            boolean isDark = (currentThemeIndex == 0 || currentThemeIndex == 2 || currentThemeIndex == 4);
            String customCss = isDark ? "/styles-dark.css" : "/styles-light.css";
            
            javafx.scene.Scene scene = topBar.getScene();
            if (scene != null) {
                scene.getStylesheets().clear();
                scene.getStylesheets().add(getClass().getResource(customCss).toExternalForm());
            }
        });

        topBar.getChildren().addAll(titleBox, titleSub, spacer, themeBtn, genSamplesBtn, selectDirBtn, configBtn, helpBtn, browseXsdBtn, transformBtn, validateBtn);

        // --- SIDEBAR (COLLAPSIBLE FOLDERS) ---
        VBox sidebarContainer = new VBox();
        sidebarContainer.setPrefWidth(200);
        sidebarContainer.setMinWidth(150);
        sidebarContainer.setSpacing(10);
        sidebarContainer.setPadding(new Insets(14));
        sidebarContainer.getStyleClass().add("sidebar-container");

        Label sidebarTitle = new Label("Workspace Scenarios");
        sidebarTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        sidebarContainer.getChildren().add(sidebarTitle);

        sidebarVBox = new VBox();
        sidebarVBox.setSpacing(8);
        
        sidebarScrollPane = new ScrollPane(sidebarVBox);
        sidebarScrollPane.setFitToWidth(true);
        VBox.setVgrow(sidebarScrollPane, Priority.ALWAYS);
        
        showSidebarPlaceholder();
        sidebarContainer.getChildren().add(sidebarScrollPane);

        // --- THE THREE STUDIO TABS ---
        studioTabPane = new TabPane();
        studioTabPane.getStyleClass().add("studio-tab-pane");

        // Studio 1: XML / MX Enrichment Studio (dual-XML tabs: Original + Truncated)
        leftEditor1 = new EditorPanel("Source MX Messages", false, false, true); // Dual-XML tabs!
        middleEditor1 = new EditorPanel("XSLT Transformation (XML)", false);
        rightEditor1 = new EditorPanel("Enriched Output", true);
        SplitPane split1 = new SplitPane(leftEditor1, middleEditor1, rightEditor1);
        split1.setDividerPositions(0.3333, 0.6666);
        Tab tab1 = new Tab("XML / MX Studio", split1);
        tab1.setClosable(false);

        // Studio 2: MT to MX Studio
        leftEditor2 = new EditorPanel("Source MT Message", false, true); // Dual-tab: Raw MT + Parsed XML!
        middleEditor2 = new EditorPanel("XSLT Transformation (XML)", false);
        rightEditor2 = new EditorPanel("Transformed Output", true);
        SplitPane split2 = new SplitPane(leftEditor2, middleEditor2, rightEditor2);
        split2.setDividerPositions(0.3333, 0.6666);
        Tab tab2 = new Tab("MT to MX Studio", split2);
        tab2.setClosable(false);

        // Studio 3: MX to MT Studio
        leftEditor3 = new EditorPanel("Source MX Message (XML)", false);
        middleEditor3 = new EditorPanel("XSLT Transformation (XML)", false);
        rightEditor3 = new EditorPanel("Transformed Output", true);
        SplitPane split3 = new SplitPane(leftEditor3, middleEditor3, rightEditor3);
        split3.setDividerPositions(0.3333, 0.6666);
        Tab tab3 = new Tab("MX to MT Studio", split3);
        tab3.setClosable(false);

        studioTabPane.getTabs().addAll(tab1, tab2, tab3);

        // Studio 4: Transformer Studio – Groovy / JSLT / Freemarker / XSLT
        leftEditor4  = new EditorPanel("Source Input", false);
        middleEditor4 = new EditorPanel("Transform Script / Template", false);
        rightEditor4  = new EditorPanel("Transformed Output", true);
        SplitPane split4 = new SplitPane(leftEditor4, middleEditor4, rightEditor4);
        split4.setDividerPositions(0.3333, 0.6666);
        Tab tab4 = new Tab("Transformer Studio", split4);
        tab4.setClosable(false);
        studioTabPane.getTabs().add(tab4);

        studioTabPane.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.intValue() == 0) {
                transformBtn.setText("▶ Enrich");
            } else {
                transformBtn.setText("▶ Transform");
            }
        });

        setupMiddleEditorCodeIcons();

        // --- CONTENT SPLIT (Sidebar + Studio Tabs) ---
        SplitPane contentSplitPane = new SplitPane();
        contentSplitPane.getItems().addAll(sidebarContainer, studioTabPane);
        contentSplitPane.setDividerPositions(0.15);
        VBox.setVgrow(contentSplitPane, Priority.ALWAYS);

        // --- CONSOLE PANEL ---
        VBox consolePanel = createConsolePanel();

        // --- MAIN VERTICAL SPLIT (Content + Console) ---
        mainVerticalSplit = new SplitPane();
        mainVerticalSplit.setOrientation(javafx.geometry.Orientation.VERTICAL);
        mainVerticalSplit.getItems().addAll(contentSplitPane, consolePanel);
        mainVerticalSplit.setDividerPositions(0.75); // 75% editor content, 25% console
        VBox.setVgrow(mainVerticalSplit, Priority.ALWAYS);

        // --- BOTTOM STATUS BAR ---
        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setSpacing(20);

        workspaceStatusLabel = new Label("No workspace directory loaded");
        workspaceStatusLabel.getStyleClass().add("label-muted");

        Region statusSpacer = new Region();
        HBox.setHgrow(statusSpacer, Priority.ALWAYS);

        systemStatusLabel = new Label("Ready");
        systemStatusLabel.setStyle("-fx-font-weight: bold;");

        timeLabel = new Label("-");
        timeLabel.getStyleClass().add("label-muted");

        statusBar.getChildren().addAll(workspaceStatusLabel, statusSpacer, systemStatusLabel, timeLabel);

        // --- ROOT LAYOUT ---
        VBox root = new VBox();
        root.getChildren().addAll(topBar, mainVerticalSplit, statusBar);

        Scene scene = new Scene(root, 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/styles-dark.css").toExternalForm());
        stage.setScene(scene);
        stage.show();

        logInfo("Fuel Station Playground initialized.");

        // Auto-load default workspace folder (respects .fuel-station.properties config)
        File defaultSamples = new File(loadDefaultWorkspacePath());
        if (defaultSamples.exists() && defaultSamples.isDirectory()) {
            loadWorkspace(defaultSamples);
        }
    }

    private void showSidebarPlaceholder() {
        sidebarVBox.getChildren().clear();
        Label placeholder = new Label("Click 'Load Workspace' to scan folders or 'Generate Samples' to create sample scenarios.");
        placeholder.setWrapText(true);
        placeholder.getStyleClass().add("label-muted");
        placeholder.setStyle("-fx-font-size: 12px; -fx-padding: 10px 0 0 0; -fx-text-alignment: center;");
        sidebarVBox.getChildren().add(placeholder);
    }

    private void selectWorkspace() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Workspace Folder containing mt-to-mx, mx-to-mt and enrichment");
        if (currentWorkspace != null && currentWorkspace.exists()) {
            chooser.setInitialDirectory(currentWorkspace);
        } else {
            chooser.setInitialDirectory(new File("/home/pratyush/javafx"));
        }
        
        File selected = chooser.showDialog(primaryStage);
        if (selected != null) {
            loadWorkspace(selected);
        }
    }

    /**
     * Scans the workspace directory and groups folders into MT to MX, MX to MT, and Enrichment sections.
     */
    private void loadWorkspace(File directory) {
        currentWorkspace = directory;
        saveDefaultWorkspacePath(directory.getAbsolutePath());
        workspaceStatusLabel.setText("Workspace: " + directory.getAbsolutePath());
        sidebarVBox.getChildren().clear();

        logInfo("Scanning workspace directory: " + directory.getAbsolutePath());

        // Create the top-level Accordion container
        Accordion topAccordion = new Accordion();
        topAccordion.getStyleClass().add("top-accordion");

        // Group 1: MT to MX (points to mt-to-mx/ subfolder, target tab index 1)
        File mtToMxDir = new File(directory, "mt-to-mx");
        TitledPane mtToMxPane = createGroupPane("MT to MX", mtToMxDir, 1);

        // Group 2: MX to MT (points to mx-to-mt/ subfolder, target tab index 2)
        File mxToMtDir = new File(directory, "mx-to-mt");
        TitledPane mxToMtPane = createGroupPane("MX to MT", mxToMtDir, 2);

        // Group 3: Enrichment (points to enrichment/ subfolder, target tab index 0)
        File enrichmentDir = new File(directory, "enrichment");
        TitledPane enrichmentPane = createGroupPane("Enrichment", enrichmentDir, 0);

        // Group 4: Transformers (Groovy, JSLT, Freemarker, XSLT samples)
        File transformersDir = new File(directory, "transformers");
        TitledPane transformersPane = createTransformersGroupPane(transformersDir);

        topAccordion.getPanes().addAll(mtToMxPane, mxToMtPane, enrichmentPane, transformersPane);
        
        // Expand the first populated group
        if (mtToMxDir.exists() && mtToMxDir.list() != null && mtToMxDir.list().length > 0) {
            topAccordion.setExpandedPane(mtToMxPane);
        } else if (mxToMtDir.exists() && mxToMtDir.list() != null && mxToMtDir.list().length > 0) {
            topAccordion.setExpandedPane(mxToMtPane);
        } else {
            topAccordion.setExpandedPane(enrichmentPane);
        }

        sidebarVBox.getChildren().add(topAccordion);
        logInfo("Workspace scanned. Nested folders loaded into category groups.");
    }

    /**
     * Builds a titled pane representing a collapsible category group (e.g. MT to MX) referencing a subfolder.
     */
    private TitledPane createGroupPane(String title, File groupDir, int targetTabIdx) {
        TitledPane groupPane = new TitledPane();
        groupPane.setText(title + " (0)");
        groupPane.getStyleClass().add("group-titled-pane");
        
        VBox groupContent = new VBox();
        groupContent.setSpacing(6);
        groupContent.setPadding(new Insets(6, 0, 6, 0));

        if (!groupDir.exists() || !groupDir.isDirectory()) {
            Label placeholder = new Label("Folder not found in workspace:\n/" + groupDir.getName());
            placeholder.getStyleClass().add("label-muted");
            placeholder.setStyle("-fx-font-size: 11px; -fx-padding: 6px 12px;");
            groupContent.getChildren().add(placeholder);
            groupPane.setContent(groupContent);
            return groupPane;
        }

        File[] subDirs = groupDir.listFiles(File::isDirectory);
        if (subDirs == null || subDirs.length == 0) {
            Label placeholder = new Label("No scenario folders in this category.");
            placeholder.getStyleClass().add("label-muted");
            placeholder.setStyle("-fx-font-size: 11px; -fx-padding: 6px 12px;");
            groupContent.getChildren().add(placeholder);
            groupPane.setContent(groupContent);
            return groupPane;
        }

        Arrays.sort(subDirs, Comparator.comparing(File::getName));
        groupPane.setText(title + " (" + subDirs.length + ")");

        // Inner scenarios list
        Accordion scenariosAccordion = new Accordion();
        scenariosAccordion.getStyleClass().add("scenarios-accordion");

        for (File subDir : subDirs) {
            TitledPane scenarioPane = new TitledPane();
            scenarioPane.setText(subDir.getName());
            scenarioPane.getStyleClass().add("scenario-titled-pane");

            VBox paneContent = new VBox();
            paneContent.setSpacing(8);
            paneContent.setPadding(new Insets(10, 8, 10, 8));

            File[] files = subDir.listFiles(f -> f.isFile() && !f.getName().startsWith("."));
            File tempMsg = null;
            File tempXslt = null;

            if (files != null && files.length > 0) {
                Label filesHeader = new Label("Scenario Files:");
                filesHeader.getStyleClass().add("label-muted");
                filesHeader.setStyle("-fx-font-size: 10px;");
                paneContent.getChildren().add(filesHeader);

                Arrays.sort(files, Comparator.comparing(File::getName));

                for (File file : files) {
                    String name = file.getName();
                    String nameLower = name.toLowerCase();

                    HBox fileRow = new HBox();
                    fileRow.getStyleClass().add("file-list-item");
                    fileRow.setSpacing(8);
                    fileRow.setAlignment(Pos.CENTER_LEFT);

                    Label iconLabel;
                    boolean isXslt = nameLower.endsWith(".xslt") || nameLower.endsWith(".xsl");
                    if (isXslt) {
                        iconLabel = new Label("📄");
                        tempXslt = file;
                    } else {
                        iconLabel = new Label("✉️");
                        tempMsg = file;
                    }

                    Label nameLabel = new Label(name);
                    nameLabel.setStyle("-fx-font-family: monospace; -fx-font-size: 11px;");
                    fileRow.getChildren().addAll(iconLabel, nameLabel);

                    final File fFile = file;
                    final boolean fIsXslt = isXslt;
                    fileRow.setOnMouseClicked(e -> {
                        // Switch active studio tab dynamically
                        studioTabPane.getSelectionModel().select(targetTabIdx);
                        
                        EditorPanel activeLeft = getActiveLeftEditor();
                        EditorPanel activeMiddle = getActiveMiddleEditor();
                        if (fIsXslt) {
                            activeMiddle.loadFile(fFile);
                            showStatus("Loaded XSLT: " + name, false);
                            logInfo("Loaded XSLT: " + name + " into active studio.");
                        } else {
                            activeLeft.loadFile(fFile);
                            showStatus("Loaded source file: " + name, false);
                            logInfo("Loaded source file: " + name + " into active studio.");
                        }
                    });

                    paneContent.getChildren().add(fileRow);
                }
            } else {
                Label emptyLabel = new Label("No files in this folder");
                emptyLabel.getStyleClass().add("label-muted");
                paneContent.getChildren().add(emptyLabel);
            }

            final File msgFile = tempMsg;
            final File xsltFile = tempXslt;

            // Scenario Expanded: Dynamic tab switching and auto-loading
            scenarioPane.expandedProperty().addListener((obs, wasExpanded, isExpanded) -> {
                if (isExpanded) {
                    studioTabPane.getSelectionModel().select(targetTabIdx);

                    EditorPanel activeLeft = getActiveLeftEditor();
                    EditorPanel activeMiddle = getActiveMiddleEditor();
                    EditorPanel activeRight = getActiveRightEditor();

                    if (targetTabIdx == 0) {
                        // Enrichment: scan for original.xml and truncated.xml separately
                        File originalFile = new File(subDir, "original.xml");
                        File truncatedFile = new File(subDir, "truncated.xml");
                        if (originalFile.exists()) activeLeft.loadFile(originalFile);
                        else activeLeft.clear();
                        if (truncatedFile.exists()) activeLeft.loadTruncatedFile(truncatedFile);
                    } else {
                        if (msgFile != null) activeLeft.loadFile(msgFile);
                        else activeLeft.clear();
                    }

                    if (xsltFile != null) activeMiddle.loadFile(xsltFile);
                    else activeMiddle.clear();

                    activeRight.clear();
                    showStatus("Selected scenario: " + subDir.getName(), false);
                    logInfo("Loaded scenario: " + subDir.getName());
                }
            });

            Button loadScenarioBtn = new Button("Load Scenario");
            loadScenarioBtn.getStyleClass().add("button-primary");
            loadScenarioBtn.setMaxWidth(Double.MAX_VALUE);
            loadScenarioBtn.setOnAction(e -> {
                studioTabPane.getSelectionModel().select(targetTabIdx);

                EditorPanel activeLeft = getActiveLeftEditor();
                EditorPanel activeMiddle = getActiveMiddleEditor();
                EditorPanel activeRight = getActiveRightEditor();

                if (targetTabIdx == 0) {
                    File originalFile = new File(subDir, "original.xml");
                    File truncatedFile = new File(subDir, "truncated.xml");
                    if (originalFile.exists()) activeLeft.loadFile(originalFile);
                    else activeLeft.clear();
                    if (truncatedFile.exists()) activeLeft.loadTruncatedFile(truncatedFile);
                } else {
                    if (msgFile != null) activeLeft.loadFile(msgFile);
                    else activeLeft.clear();
                }

                if (xsltFile != null) activeMiddle.loadFile(xsltFile);
                else activeMiddle.clear();

                activeRight.clear();
                String ctx = title.toUpperCase() + " / " + subDir.getName();
                com.playground.service.XsltVisualizer.currentContext = ctx;
                showStatus("Loaded scenario: " + subDir.getName(), false);
                logInfo("Loaded scenario: " + subDir.getName());
            });

            paneContent.getChildren().add(loadScenarioBtn);
            scenarioPane.setContent(paneContent);
            scenariosAccordion.getPanes().add(scenarioPane);
        }

        groupContent.getChildren().add(scenariosAccordion);
        groupPane.setContent(groupContent);
        return groupPane;
    }

    /**
     * Builds the top-level "Transformers" group pane with nested engine sub-groups.
     * Directory structure: transformers/<engine-name>/<ScenarioName>/source.* + mapping.*
     * Engine is auto-detected from the mapping file extension.
     */
    private TitledPane createTransformersGroupPane(File transformersDir) {
        TitledPane groupPane = new TitledPane();
        groupPane.getStyleClass().add("group-titled-pane");

        VBox groupContent = new VBox();
        groupContent.setSpacing(8);
        groupContent.setPadding(new Insets(8, 0, 8, 0));

        if (!transformersDir.exists() || !transformersDir.isDirectory()) {
            groupPane.setText("Transformers (0)");
            Label ph = new Label("Folder not found: /transformers");
            ph.getStyleClass().add("label-muted");
            ph.setStyle("-fx-font-size: 11px; -fx-padding: 6px 12px;");
            groupContent.getChildren().add(ph);
            groupPane.setContent(groupContent);
            return groupPane;
        }

        File[] engineDirs = transformersDir.listFiles(File::isDirectory);
        int totalScenarios = 0;
        if (engineDirs != null) {
            Arrays.sort(engineDirs, Comparator.comparing(File::getName));
            for (File engineDir : engineDirs) {
                File[] scenDirs = engineDir.listFiles(File::isDirectory);
                if (scenDirs != null) totalScenarios += scenDirs.length;

                // Determine a badge color from engine name
                String engName = engineDir.getName();
                String badgeColor = engineBadgeColor(engName);

                // Engine section label
                HBox engineHeader = new HBox();
                engineHeader.setAlignment(Pos.CENTER_LEFT);
                engineHeader.setSpacing(8);
                engineHeader.setStyle("-fx-padding: 4px 8px;");

                Label badge = new Label(engName.toUpperCase());
                badge.setStyle("-fx-background-color: " + badgeColor + "33; " +
                        "-fx-text-fill: " + badgeColor + "; " +
                        "-fx-font-size: 10px; -fx-font-weight: bold; " +
                        "-fx-background-radius: 4px; -fx-padding: 2px 8px;");
                engineHeader.getChildren().add(badge);
                groupContent.getChildren().add(engineHeader);

                // Scenarios under this engine
                Accordion scenAccordion = new Accordion();
                scenAccordion.getStyleClass().add("scenarios-accordion");

                if (scenDirs != null) {
                    Arrays.sort(scenDirs, Comparator.comparing(File::getName));
                    for (File scenDir : scenDirs) {
                        TitledPane scenPane = new TitledPane();
                        scenPane.setText(scenDir.getName());
                        scenPane.getStyleClass().add("scenario-titled-pane");

                        VBox content = new VBox();
                        content.setSpacing(8);
                        content.setPadding(new Insets(10, 8, 10, 8));

                        File[] files = scenDir.listFiles(f -> f.isFile() && !f.getName().startsWith("."));
                        File srcFile = null;
                        File mapFile = null;
                        TransformerEngine.Mode detectedMode = TransformerEngine.Mode.UNKNOWN;

                        if (files != null && files.length > 0) {
                            Arrays.sort(files, Comparator.comparing(File::getName));
                            Label fh = new Label("Scenario Files:");
                            fh.getStyleClass().add("label-muted");
                            fh.setStyle("-fx-font-size: 10px;");
                            content.getChildren().add(fh);

                            for (File f : files) {
                                String n = f.getName();
                                String nl = n.toLowerCase();
                                boolean isMap = nl.endsWith(".xslt") || nl.endsWith(".xsl")
                                        || nl.endsWith(".groovy") || nl.endsWith(".jslt")
                                        || nl.endsWith(".ftl") || nl.endsWith(".jolt")
                                        || nl.endsWith(".jsonata") || nl.endsWith(".vm")
                                        || nl.endsWith(".mustache") || nl.endsWith(".st")
                                        || nl.endsWith(".jte") || nl.endsWith(".html")
                                        || nl.endsWith(".joor") || nl.endsWith(".java")
                                        || nl.endsWith(".xq") || nl.endsWith(".xquery")
                                        || nl.endsWith(".xsd") || nl.endsWith(".adm")
                                        || nl.endsWith(".pzmap.xml") || nl.contains("spec.json")
                                        || nl.contains("dozer") || nl.contains("smooks")
                                        || (nl.endsWith(".xml") && (nl.contains("mapping") || nl.contains("spec") || nl.contains("template") || nl.contains("schema") || nl.contains("config")));

                                HBox row = new HBox();
                                row.getStyleClass().add("file-list-item");
                                row.setSpacing(8);
                                row.setAlignment(Pos.CENTER_LEFT);
                                row.getChildren().addAll(
                                        new Label(isMap ? "📜" : "📄"),
                                        new Label(n) {{ setStyle("-fx-font-family: monospace; -fx-font-size: 11px;"); }}
                                );
                                content.getChildren().add(row);

                                if (isMap) {
                                    mapFile = f;
                                    detectedMode = TransformerEngine.detectMode(n);
                                } else if (srcFile == null) {
                                    srcFile = f;
                                }
                            }
                        }

                        final File finalSrc = srcFile;
                        final File finalMap = mapFile;
                        final TransformerEngine.Mode finalMode = detectedMode;

                        // Engine info label in scenario card
                        Label engineInfo = new Label("Engine: " + finalMode.label + "  (" + finalMode.extensions + ")");
                        engineInfo.setStyle("-fx-font-size: 10px; -fx-text-fill: " + finalMode.color + ";");
                        content.getChildren().add(engineInfo);

                        Runnable loadScenario = () -> {
                            studioTabPane.getSelectionModel().select(3);
                            currentEngine = finalMode;
                            if (finalSrc != null) leftEditor4.loadFile(finalSrc);
                            else leftEditor4.clear();
                            if (finalMap != null) middleEditor4.loadFile(finalMap);
                            else middleEditor4.clear();
                            rightEditor4.clear();
                            com.playground.service.XsltVisualizer.currentContext = finalMode.label + " / " + scenDir.getName();
                            showStatus("Loaded [" + finalMode.label + "]: " + scenDir.getName(), false);
                            logInfo("Transformer Studio: [" + finalMode.label + "] scenario loaded: " + scenDir.getName());
                        };

                        scenPane.expandedProperty().addListener((obs, was, is) -> {
                            if (is) loadScenario.run();
                        });

                        Button loadBtn = new Button("Load Scenario");
                        loadBtn.getStyleClass().add("button-primary");
                        loadBtn.setMaxWidth(Double.MAX_VALUE);
                        loadBtn.setOnAction(e -> loadScenario.run());
                        content.getChildren().add(loadBtn);

                        scenPane.setContent(content);
                        scenAccordion.getPanes().add(scenPane);
                    }
                }
                groupContent.getChildren().add(scenAccordion);
            }
        }

        groupPane.setText("Transformers (" + totalScenarios + ")");
        groupPane.setContent(groupContent);
        return groupPane;
    }

    private String engineBadgeColor(String name) {
        String n = name.toLowerCase();
        if (n.contains("groovy"))    return "#10b981";
        if (n.contains("jslt"))      return "#f59e0b";
        if (n.contains("freemarker") || n.contains("ftl")) return "#8b5cf6";
        if (n.contains("xslt"))      return "#3b82f6";
        return "#94a3b8";
    }

    private void runTransformation() {
        int studioIdx = studioTabPane.getSelectionModel().getSelectedIndex();
        EditorPanel activeLeft   = getActiveLeftEditor();
        EditorPanel activeMiddle = getActiveMiddleEditor();
        EditorPanel activeRight  = getActiveRightEditor();

        String input  = activeLeft.getTransformInput();
        String script = activeMiddle.getText();

        if (input == null || input.trim().isEmpty()) {
            showStatus("Error: Source content is empty.", true);
            activeRight.setText("Transformation aborted: Source content is empty.");
            logError("Transformation aborted: Source content is empty.", null);
            return;
        }
        if (script == null || script.trim().isEmpty()) {
            showStatus("Error: Transform script / template is empty.", true);
            activeRight.setText("Transformation aborted: Script / template is empty.");
            logError("Transformation aborted: Script / template is empty.", null);
            return;
        }

        long start = System.currentTimeMillis();

        // Studio 4 → route through multi-engine TransformerEngine
        if (studioIdx == 3) {
            logInfo("Transformer Studio: engine=" + currentEngine.label + " dispatching...");
            showStatus("Running " + currentEngine.label + " transformation...", false);
            try {
                String result = TransformerEngine.transform(input, script, currentEngine);
                activeRight.setText(result);
                long elapsed = System.currentTimeMillis() - start;
                showStatus("Transformation successful! [" + currentEngine.label + "]", false);
                timeLabel.setText(elapsed + " ms");
                logSuccess("[" + currentEngine.label + "] completed in " + elapsed + " ms.");
            } catch (Exception e) {
                activeRight.setText("TRANSFORMATION ERROR [" + currentEngine.label + "]:\n\n" + getStackTraceString(e));
                showStatus("Transformation failed!", true);
                timeLabel.setText("Failed");
                logError("[" + currentEngine.label + "] failed!", e);
            }
            return;
        }

        // All other studios → Saxon-HE XSLT
        showStatus("Running XSLT transformation...", false);
        logInfo("Initiating Saxon-HE XML/XSLT transformation pipeline on active studio...");
        try {
            String result = TransformationService.transform(input, script);
            activeRight.setText(result);
            long elapsed = System.currentTimeMillis() - start;
            showStatus("Transformation successful!", false);
            timeLabel.setText(elapsed + " ms");
            logSuccess("Transformation successfully executed in " + elapsed + " ms.");
        } catch (Exception e) {
            activeRight.setText("TRANSFORMATION ERROR:\n\n" + getStackTraceString(e));
            showStatus("Transformation failed!", true);
            timeLabel.setText("Failed");
            logError("XSLT Transformation Failed!", e);
        }
    }

    private void browseAndAddXsd() {
        int studioIdx = studioTabPane.getSelectionModel().getSelectedIndex();
        if (studioIdx != 0 && studioIdx != 1) {
            showStatus("XSD addition is only supported in Enrich and MT to MX studios.", true);
            logError("XSD addition is only supported in Enrich and MT to MX studios.", null);
            return;
        }
        
        EditorPanel activeLeft = getActiveLeftEditor();
        File sourceFile = activeLeft.getCurrentFile();
        if (sourceFile == null) {
            showStatus("No active scenario loaded to add XSD to.", true);
            return;
        }
        File sourceDir = sourceFile.getParentFile();

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Select XSD File");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("XSD Files (*.xsd)", "*.xsd"));
        File selectedFile = fileChooser.showOpenDialog(primaryStage);
        
        if (selectedFile != null) {
            try {
                File targetFile = new File(sourceDir, selectedFile.getName());
                java.nio.file.Files.copy(selectedFile.toPath(), targetFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                showStatus("Added XSD: " + selectedFile.getName() + " to scenario folder", false);
                logInfo("Copied XSD file " + selectedFile.getName() + " to " + sourceDir.getAbsolutePath());
            } catch (IOException ex) {
                showStatus("Failed to copy XSD file", true);
                logError("Failed to copy XSD file: " + ex.getMessage(), ex);
            }
        }
    }

    private void runValidation() {
        int studioIdx = studioTabPane.getSelectionModel().getSelectedIndex();
        if (studioIdx != 0 && studioIdx != 1) {
            showStatus("Validation only supported in Enrich and MT to MX studios.", true);
            logError("Validation only supported in Enrich and MT to MX studios.", null);
            return;
        }

        EditorPanel activeLeft = getActiveLeftEditor();
        EditorPanel activeRight = getActiveRightEditor();
        
        File sourceFile = activeLeft.getCurrentFile();
        if (sourceFile == null) {
            showStatus("No scenario loaded. Cannot find XSD.", true);
            return;
        }
        
        String targetXml = activeRight.getText();
        if (targetXml == null || targetXml.trim().isEmpty()) {
            showStatus("No output XML to validate.", true);
            return;
        }

        File sourceDir = sourceFile.getParentFile();
        File[] xsdFiles = sourceDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".xsd"));
        
        if (xsdFiles == null || xsdFiles.length == 0) {
            showStatus("No XSD found in scenario folder.", true);
            logError("No XSD found in scenario folder: " + sourceDir.getAbsolutePath(), null);
            return;
        }

        File xsdFile = xsdFiles[0];
        try {
            String xsdContent = java.nio.file.Files.readString(xsdFile.toPath());
            showStatus("Validating against " + xsdFile.getName() + "...", false);
            logInfo("Validating output XML against " + xsdFile.getName());
            
            String result = TransformerEngine.transform(targetXml, xsdContent, TransformerEngine.Mode.VALIDATOR);
            
            if (result.contains("VALIDATION SUCCESSFUL")) {
                writeToConsole("========== XML VALIDATION RESULTS ==========\n" + result, "-fx-fill: #10b981; -fx-font-weight: bold;");
            } else {
                writeToConsole("========== XML VALIDATION RESULTS ==========\n" + result, "-fx-fill: #ef4444; -fx-font-weight: bold;");
            }
            if (result.contains("VALIDATION SUCCESSFUL")) {
                showStatus("Validation Successful!", false);
                logSuccess("Output XML validated successfully against " + xsdFile.getName());
            } else {
                showStatus("Validation Failed! Check console.", true);
                logError("XML Validation Failed against " + xsdFile.getName() + ".", null);
            }
        } catch (Exception e) {
            showStatus("Validation Error: " + e.getMessage(), true);
            logError("Validation Error", e);
        }
    }

    private EditorPanel getActiveLeftEditor() {
        int index = studioTabPane.getSelectionModel().getSelectedIndex();
        if (index == 1) return leftEditor2;
        if (index == 2) return leftEditor3;
        if (index == 3) return leftEditor4;
        return leftEditor1;
    }

    private EditorPanel getActiveMiddleEditor() {
        int index = studioTabPane.getSelectionModel().getSelectedIndex();
        if (index == 1) return middleEditor2;
        if (index == 2) return middleEditor3;
        if (index == 3) return middleEditor4;
        return middleEditor1;
    }

    private EditorPanel getActiveRightEditor() {
        int index = studioTabPane.getSelectionModel().getSelectedIndex();
        if (index == 1) return rightEditor2;
        if (index == 2) return rightEditor3;
        if (index == 3) return rightEditor4;
        return rightEditor1;
    }

    private void showStatus(String message, boolean isError) {
        systemStatusLabel.setText(message);
        if (isError) {
            systemStatusLabel.setStyle("-fx-font-weight: bold;");
        } else {
            systemStatusLabel.setStyle("-fx-font-weight: bold;");
        }
    }

    private String getStackTraceString(Throwable e) {
        StringBuilder sb = new StringBuilder();
        sb.append(e.getClass().getName()).append(": ").append(e.getMessage()).append("\n");
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append("\tat ").append(element.toString()).append("\n");
        }
        return sb.toString();
    }

    // --- CONSOLE ENGINE LOG UTILITIES ---
    
    public void logInfo(String message) {
        writeToConsole("🔵 [INFO] " + message, "-fx-fill: #3b82f6;");
    }

    public void logSuccess(String message) {
        writeToConsole("🟢 [SUCCESS] " + message, "-fx-fill: #10b981; -fx-font-weight: bold;");
    }

    public void logError(String message, Throwable t) {
        if (t != null) {
            writeToConsole("🔴 [ERROR] " + message + "\n" + getStackTraceString(t), "-fx-fill: #ef4444; -fx-font-weight: bold;");
        } else {
            writeToConsole("🔴 [ERROR] " + message, "-fx-fill: #ef4444; -fx-font-weight: bold;");
        }
    }

    private void writeToConsole(String formattedLine) {
        writeToConsole(formattedLine, "-fx-fill: #cbd5e1;");
    }

    private void writeToConsole(String formattedLine, String style) {
        String timestamp = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        String line = "[" + timestamp + "] " + formattedLine + "\n";
        
        javafx.application.Platform.runLater(() -> {
            if (consoleOutput != null) {
                consoleOutput.append(line, style);
                if (consoleOutput.getLength() > 80000) {
                    consoleOutput.replaceText(0, 40000, "");
                }
                consoleOutput.requestFollowCaret();
            }
        });
    }

    // --- CONSOLE PANEL UI BUILDER ---
    
    private VBox createConsolePanel() {
        VBox panel = new VBox();
        panel.setMinHeight(32);
        
        HBox header = new HBox();
        header.getStyleClass().add("console-header");
        
        Label consoleTitle = new Label("💻 Console Output");
        consoleTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button clearBtn = new Button();
        clearBtn.setStyle("-fx-cursor: hand; -fx-padding: 2px 6px;");
        SVGPath trashIcon = new SVGPath();
        trashIcon.setContent("M3 6h18 M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6 M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2");
        trashIcon.setFill(javafx.scene.paint.Color.TRANSPARENT);
        trashIcon.setStroke(javafx.scene.paint.Color.web("#94a3b8"));
        trashIcon.setStrokeWidth(1.5);
        clearBtn.setGraphic(trashIcon);
        clearBtn.setOnAction(e -> consoleOutput.clear());
        
        Tooltip.install(clearBtn, new Tooltip("Clear Console Logs"));
        clearBtn.hoverProperty().addListener((obs, oldVal, newVal) -> {
            trashIcon.setStroke(javafx.scene.paint.Color.web(newVal ? "#ffffff" : "#94a3b8"));
        });

        toggleConsoleBtn = new Button();
        toggleConsoleBtn.setStyle("-fx-cursor: hand; -fx-padding: 2px 6px;");
        SVGPath arrowIcon = new SVGPath();
        arrowIcon.setContent("M18 15l-6-6-6 6");
        arrowIcon.setFill(javafx.scene.paint.Color.TRANSPARENT);
        arrowIcon.setStroke(javafx.scene.paint.Color.web("#94a3b8"));
        arrowIcon.setStrokeWidth(1.5);
        toggleConsoleBtn.setGraphic(arrowIcon);
        toggleConsoleBtn.setOnAction(e -> {
            consoleCollapsed = !consoleCollapsed;
            if (consoleCollapsed) {
                lastConsoleDividerPos = mainVerticalSplit.getDividerPositions()[0];
                mainVerticalSplit.setDividerPositions(1.0);
                arrowIcon.setContent("M6 9l6 6 6-6");
            } else {
                mainVerticalSplit.setDividerPositions(lastConsoleDividerPos < 0.95 ? lastConsoleDividerPos : 0.75);
                arrowIcon.setContent("M18 15l-6-6-6 6");
            }
        });
        
        Tooltip.install(toggleConsoleBtn, new Tooltip("Toggle Console Panel"));
        toggleConsoleBtn.hoverProperty().addListener((obs, oldVal, newVal) -> {
            arrowIcon.setStroke(javafx.scene.paint.Color.web(newVal ? "#ffffff" : "#94a3b8"));
        });
        
        header.getChildren().addAll(consoleTitle, spacer, clearBtn, toggleConsoleBtn);
        
        consoleOutput = new org.fxmisc.richtext.InlineCssTextArea();
        consoleOutput.setEditable(false);
        consoleOutput.getStyleClass().add("console-output");
        
        javafx.scene.control.ContextMenu consoleMenu = new javafx.scene.control.ContextMenu();
        javafx.scene.control.MenuItem consoleCopy = new javafx.scene.control.MenuItem("Copy");
        consoleCopy.setOnAction(e -> consoleOutput.copy());
        javafx.scene.control.MenuItem consoleSelectAll = new javafx.scene.control.MenuItem("Select All");
        consoleSelectAll.setOnAction(e -> consoleOutput.selectAll());
        consoleMenu.getItems().addAll(consoleCopy, new javafx.scene.control.SeparatorMenuItem(), consoleSelectAll);
        consoleOutput.setContextMenu(consoleMenu);
        
        org.fxmisc.flowless.VirtualizedScrollPane<org.fxmisc.richtext.InlineCssTextArea> scrollPane = new org.fxmisc.flowless.VirtualizedScrollPane<>(consoleOutput);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        panel.getChildren().addAll(header, scrollPane);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────
    // CONFIG DIALOG — change default workspace path
    // ─────────────────────────────────────────────────────────────────────
    private static final java.io.File CONFIG_FILE =
        new java.io.File(System.getProperty("user.dir"), ".fuel-station.properties");

    private String loadDefaultWorkspacePath() {
        java.util.Properties props = new java.util.Properties();
        if (CONFIG_FILE.exists()) {
            try (java.io.FileInputStream fis = new java.io.FileInputStream(CONFIG_FILE)) {
                props.load(fis);
                return props.getProperty("workspace.default",
                    new java.io.File(System.getProperty("user.dir"), "sample-scenarios").getAbsolutePath());
            } catch (IOException ignored) {}
        }
        return new java.io.File(System.getProperty("user.dir"), "sample-scenarios").getAbsolutePath();
    }

    private void saveDefaultWorkspacePath(String path) {
        java.util.Properties props = new java.util.Properties();
        props.setProperty("workspace.default", path);
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(CONFIG_FILE)) {
            props.store(fos, "Fuel Station Playground — Configuration");
        } catch (IOException e) {
            logError("Could not save config: " + e.getMessage(), null);
        }
    }

    private void showConfigDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("⚙  Workspace Configuration");
        dialog.setHeaderText("Configure the default scenarios folder.\nThis is where the app looks for mt-to-mx, mx-to-mt,\nenrichment, and transformers sub-directories.");

        DialogPane pane = dialog.getDialogPane();
        // pane.setStyle removed
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox(10);
        content.setPadding(new Insets(16));
        // content.setStyle removed

        Label pathLabel = new Label("Default Workspace Path:");
        pathLabel.setStyle("-fx-font-size: 12px;");

        TextField pathField = new TextField(loadDefaultWorkspacePath());
        pathField.setStyle("-fx-font-family: monospace;");
        pathField.setPrefWidth(480);

        Button browseBtn = new Button("Browse…");
        browseBtn.getStyleClass().add("button-secondary");
        browseBtn.setOnAction(e -> {
            javafx.stage.DirectoryChooser dc = new javafx.stage.DirectoryChooser();
            dc.setTitle("Select Default Workspace Folder");
            java.io.File f = dc.showDialog(primaryStage);
            if (f != null) pathField.setText(f.getAbsolutePath());
        });

        HBox pathRow = new HBox(8, pathField, browseBtn);
        pathRow.setAlignment(Pos.CENTER_LEFT);

        Label hint = new Label("ℹ  The folder should contain sub-folders: mt-to-mx/, mx-to-mt/, enrichment/, transformers/");
        hint.setStyle("-fx-font-size: 11px;");
        hint.setWrapText(true);

        content.getChildren().addAll(pathLabel, pathRow, hint);
        pane.setContent(content);

        dialog.setResultConverter(btn -> btn == ButtonType.OK ? pathField.getText() : null);

        dialog.showAndWait().ifPresent(path -> {
            if (path != null && !path.isBlank()) {
                saveDefaultWorkspacePath(path);
                java.io.File dir = new java.io.File(path);
                if (dir.exists() && dir.isDirectory()) {
                    loadWorkspace(dir);
                    logSuccess("Workspace path updated and loaded: " + path);
                } else {
                    logError("Path does not exist: " + path, null);
                }
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────
    // HELP DIALOG — full feature guide
    // ─────────────────────────────────────────────────────────────────────
    private void showHelpDialog() {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(primaryStage);
        popup.setTitle("📖 Fuel Station Playground — Interactive Help Manual & Reference Book");
        
        BorderPane layout = new BorderPane();
        // layout.setStyle removed
        
        // --- Header Title ---
        VBox header = new VBox(5);
        header.setPadding(new Insets(15, 20, 15, 20));
        // header.setStyle removed
        
        Label titleLogo = new Label("⚡ FUEL STATION PLAYGROUND");
        titleLogo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label subtitle = new Label("Interactive Developer Guide & Integration Reference Manual");
        subtitle.setStyle("-fx-font-size: 12px;");
        header.getChildren().addAll(titleLogo, subtitle);
        layout.setTop(header);
        
        // --- Table of Contents (Left) ---
        VBox toc = new VBox(6);
        toc.setPadding(new Insets(15));
        toc.setPrefWidth(220);
        // toc.setStyle removed
        
        Label tocHeader = new Label("📖 CHAPTERS");
        tocHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 0 0 10 0;");
        toc.getChildren().add(tocHeader);
        
        // --- Content Pane (Right) ---
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-padding: 20px;");
        
        VBox contentBox = new VBox(15);
        // contentBox.setStyle removed
        scrollPane.setContent(contentBox);
        layout.setCenter(scrollPane);
        
        // TOC Buttons click logic
        Runnable[] loadChapter = new Runnable[7];
        Button[] tocButtons = new Button[7];
        
        loadChapter[0] = () -> {
            contentBox.getChildren().clear();
            
            Label chTitle = new Label("Chapter 1: Introduction & Architecture");
            chTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            
            Label body1 = new Label("Welcome to the Fuel Station Playground. This desktop application provides an integrated, zero-infrastructure development environment for designing, testing, and simulating Enterprise Integration Pattern (EIP) transformations.\n\n"
                    + "Architectural Principles:\n"
                    + "• Zero Infrastructure: All conversion engines are embedded directly within the JVM. No active Docker engines, databases, or message queues are required to execute routes.\n"
                    + "• Real-Time Processing: Features like the SWIFT MT block-parser compile and update payload configurations instantly as you type.\n"
                    + "• Multi-Engine Pipeline: Dispatches parsing tasks seamlessly to Saxon-HE XSLT 2.0/3.0, Apache Groovy scripts, JSLT JSON pipelines, and FreeMarker formatting templates.");
            body1.setWrapText(true);
            body1.setStyle("-fx-font-size: 13px; -fx-line-spacing: 1.4;");
            
            VBox noteBox = new VBox(5);
            noteBox.setPadding(new Insets(10));
            // noteBox.setStyle removed
            Label noteTitle = new Label("💡 Architecture Tip");
            noteTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
            Label noteText = new Label("All file reading and transformation code remains completely client-side inside the desktop window workspace, ensuring low latency and maximum confidentiality.");
            noteText.setStyle("-fx-font-size: 12px;");
            noteText.setWrapText(true);
            noteBox.getChildren().addAll(noteTitle, noteText);
            
            contentBox.getChildren().addAll(chTitle, body1, noteBox);
        };
        
        loadChapter[1] = () -> {
            contentBox.getChildren().clear();
            
            Label chTitle = new Label("Chapter 2: The Studio Environments");
            chTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            
            Label body1 = new Label("The playground houses four custom-tailored environments built for specific integration patterns:\n\n"
                    + "1. XML / MX Enrichment Studio (Studio 1)\n"
                    + "   • Designed to merge a base truncated message with a reference document.\n"
                    + "   • Loads 'original.xml' and 'truncated.xml' into dual-tabs on the left, merging them into: \n"
                    + "     <envelope><original>...</original><truncated>...</truncated></envelope>.\n"
                    + "   • XSLT stylesheets query this hierarchy directly to copy structures and resolve missing tags.\n\n"
                    + "2. MT to MX Studio (Studio 2)\n"
                    + "   • Transforms legacy SWIFT MT FIN messages (like MT103, MT202) into structured ISO 20022 XML formats.\n"
                    + "   • Features a dual-tab viewer showing the raw flat text and the internal live XML parsed representation side-by-side.\n\n"
                    + "3. MX to MT Studio (Studio 3)\n"
                    + "   • Reverts structured XML documents to flat SWIFT FIN format. Maps tags (like Creditor Agent BIC) into block structures.\n\n"
                    + "4. Transformer Studio (Studio 4)\n"
                    + "   • General-purpose polyglot transformation lab. Instantly auto-detects the engine from the file extension (.groovy, .jslt, .ftl, .xslt).");
            body1.setWrapText(true);
            body1.setStyle("-fx-font-size: 13px; -fx-line-spacing: 1.4;");
            
            contentBox.getChildren().addAll(chTitle, body1);
        };
        
        loadChapter[2] = () -> {
            contentBox.getChildren().clear();
            
            Label chTitle = new Label("Chapter 3: Apache Camel Integration");
            chTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            
            Label body1 = new Label("The transformations and scripts defined here map 1:1 to Apache Camel integration component endpoints.\n\n"
                    + "To view and copy the integration code for the active script:\n"
                    + "1. Locate the middle editor panel in any studio.\n"
                    + "2. Click the Code icon (</>) at the top-right toolbar actions.\n"
                    + "3. A popup will reveal the XML/YAML Route DSL code, Java DSL configuration, and the necessary Maven/Gradle dependencies.");
            body1.setWrapText(true);
            body1.setStyle("-fx-font-size: 13px; -fx-line-spacing: 1.4;");
            
            VBox codeBox = new VBox(5);
            codeBox.setPadding(new Insets(10));
            // codeBox.setStyle removed
            Label codeLabel = new Label("# YAML DSL Endpoint Example\n- to: \"xslt-saxon:sample-scenarios/mt-to-mx/mapping.xslt\"");
            codeLabel.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
            codeBox.getChildren().add(codeLabel);
            
            contentBox.getChildren().addAll(chTitle, body1, codeBox);
        };
        
        loadChapter[3] = () -> {
            contentBox.getChildren().clear();
            
            Label chTitle = new Label("Chapter 4: Multi-Engine Transformer DSL");
            chTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            
            Label body1 = new Label("The Transformer Studio (Studio 4) dispatches processing tasks based on scripting DSL rules:\n\n"
                    + "• Apache Groovy Scripting (.groovy):\n"
                    + "  Inline code block. Automatically injects 'input' (raw string), 'xml' (via XmlSlurper), and 'json' (via JsonSlurper) variables. Returns the final mapped string.\n\n"
                    + "• JSLT JSON Transformer (.jslt):\n"
                    + "  Declarative JSON transformation engine. Ideal for selecting, renaming, and nesting properties in API payloads.\n\n"
                    + "• Apache FreeMarker Template (.ftl):\n"
                    + "  Binds incoming XML root tags and JSON properties as context variables, outputting generated documents (like HTML reports).");
            body1.setWrapText(true);
            body1.setStyle("-fx-font-size: 13px; -fx-line-spacing: 1.4;");
            
            contentBox.getChildren().addAll(chTitle, body1);
        };
        
        loadChapter[4] = () -> {
            contentBox.getChildren().clear();
            
            Label chTitle = new Label("Chapter 5: Code Templates & Workspace Layout");
            chTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            
            Label body1 = new Label("The workspace directory is fully customizable. You can configure and store your own compliance transformations locally using this directory structure:\n\n"
                    + "• /mt-to-mx/  → Folder containing MT to MX files (source.mt + mapping.xslt).\n"
                    + "• /mx-to-mt/  → Folder containing MX to MT files (source.xml + mapping.xslt).\n"
                    + "• /enrichment/ → Folder containing XML enrichment files (original.xml + truncated.xml + mapping.xslt).\n"
                    + "• /transformers/groovy/ → Folder containing Groovy scripts.\n"
                    + "• /transformers/jslt/   → Folder containing JSLT specifications.");
            body1.setWrapText(true);
            body1.setStyle("-fx-font-size: 13px; -fx-line-spacing: 1.4;");
            
            contentBox.getChildren().addAll(chTitle, body1);
        };
        
        loadChapter[5] = () -> {
            contentBox.getChildren().clear();
            
            Label chTitle = new Label("Chapter 6: Troubleshooting & FAQs");
            chTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            
            Label body1 = new Label("Q: Why does my transformation fail with an empty message?\n"
                    + "A: Check the top of the middle editor and ensure that you have loaded both the source payload and script/stylesheet. If any of them are empty, the engine aborts the run.\n\n"
                    + "Q: How do I read Groovy runtime script errors?\n"
                    + "A: Look at the console pane at the bottom of the playground. Script errors print the complete Java exception stack trace in red. Click the console's arrow icon to expand it.");
            body1.setWrapText(true);
            body1.setStyle("-fx-font-size: 13px; -fx-line-spacing: 1.4;");
            
            contentBox.getChildren().addAll(chTitle, body1);
        };
        
        loadChapter[6] = () -> {
            contentBox.getChildren().clear();
            
            Label chTitle = new Label("Chapter 7: About");
            chTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            
            Label body1 = new Label("Fuel Station Playground\n\n"
                    + "An industrial-grade Zero-Infrastructure Transformer Studio for Enterprise Integration Patterns, SWIFT MT/MX parsing, and polyglot mapping validations.\n\n"
                    + "Developed by: Pratyush Ranjan Mishra");
            body1.setWrapText(true);
            body1.setStyle("-fx-font-size: 13px; -fx-line-spacing: 1.4;");
            
            contentBox.getChildren().addAll(chTitle, body1);
        };

        String[] titles = {
            "📘 Chapter 1: Introduction",
            "📘 Chapter 2: Studio Panels",
            "📘 Chapter 3: Apache Camel",
            "📘 Chapter 4: DSL Guide",
            "📘 Chapter 5: Templates",
            "📘 Chapter 6: FAQs & Tips",
            "📘 Chapter 7: About"
        };
        
        for (int i = 0; i < 7; i++) {
            final int idx = i;
            Button btn = new Button(titles[i]);
            btn.setAlignment(Pos.CENTER_LEFT);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setStyle("-fx-cursor: hand; -fx-padding: 8px; -fx-alignment: center-left; -fx-font-size: 12px;");
            
            btn.hoverProperty().addListener((obs, o, n) -> {
                if (!btn.getStyle().contains("-fx-text-fill: #3b82f6;")) {
                    btn.setStyle("-fx-cursor: hand; -fx-padding: 8px; -fx-alignment: center-left; -fx-font-size: 12px;");
                }
            });
            btn.focusedProperty().addListener((obs, o, n) -> {
                if (!n && !btn.getStyle().contains("-fx-text-fill: #3b82f6;")) {
                    btn.setStyle("-fx-cursor: hand; -fx-padding: 8px; -fx-alignment: center-left; -fx-font-size: 12px;");
                }
            });
            
            btn.setOnAction(e -> {
                for (Button b : tocButtons) {
                    b.setStyle("-fx-cursor: hand; -fx-padding: 8px; -fx-alignment: center-left; -fx-font-size: 12px;");
                }
                btn.setStyle("-fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8px; -fx-alignment: center-left; -fx-font-size: 12px;");
                loadChapter[idx].run();
            });
            
            tocButtons[i] = btn;
            toc.getChildren().add(btn);
        }
        
        layout.setLeft(toc);
        
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(10, 20, 10, 20));
        footer.getStyleClass().add("status-bar-container");
        Button closeBtn = new Button("Close Book");
        closeBtn.getStyleClass().add("button-primary");
        closeBtn.setOnAction(e -> popup.close());
        footer.getChildren().add(closeBtn);
        layout.setBottom(footer);
        
        // Load Chapter 1 by default
        tocButtons[0].fire();
        
        Scene scene = new Scene(layout, 850, 520);
        scene.getStylesheets().add(App.class.getResource("/styles-dark.css").toExternalForm());
        popup.setScene(scene);
        popup.showAndWait();
    }

    private void showCamelCodePopup() {
        int studioIdx = studioTabPane.getSelectionModel().getSelectedIndex();
        EditorPanel activeMiddle = getActiveMiddleEditor();
        File loadedFile = activeMiddle.getCurrentFile();
        
        String relativePath = "com/acme/transform.xsl";
        String extension = "xslt";
        
        if (loadedFile != null) {
            if (currentWorkspace != null) {
                try {
                    relativePath = currentWorkspace.toPath().relativize(loadedFile.toPath()).toString().replace('\\', '/');
                } catch (Exception e) {
                    relativePath = loadedFile.getName();
                }
            } else {
                relativePath = loadedFile.getName();
            }
            String name = loadedFile.getName().toLowerCase();
            int dot = name.lastIndexOf('.');
            if (dot > 0) {
                extension = name.substring(dot + 1);
            }
        } else {
            if (studioIdx == 0) {
                relativePath = "sample-scenarios/enrichment/Pacs008-Enrichment/mapping.xslt";
                extension = "xslt";
            } else if (studioIdx == 1) {
                relativePath = "sample-scenarios/mt-to-mx/MT202-To-Pacs009/mapping.xslt";
                extension = "xslt";
            } else if (studioIdx == 2) {
                relativePath = "sample-scenarios/mx-to-mt/Pacs009-To-MT202/mapping.xslt";
                extension = "xslt";
            } else {
                relativePath = "sample-scenarios/transformers/groovy/Sanction-Screen/mapping.groovy";
                extension = "groovy";
            }
        }
        
        String camelUri;
        String dependency;
        String description;
        
        if (extension.equals("xslt") || extension.equals("xsl")) {
            camelUri = "xslt-saxon:" + relativePath;
            dependency = "org.apache.camel:camel-xslt-saxon:4.4.0";
            description = "Saxon-HE XSLT 2.0/3.0 Engine. Required for schema-aware stylesheets.";
        } else if (extension.equals("groovy")) {
            camelUri = "groovy:" + relativePath;
            dependency = "org.apache.camel:camel-groovy:4.4.0";
            description = "Groovy Script Engine. Executes modular groovy scripts directly.";
        } else if (extension.equals("jslt")) {
            camelUri = "jslt:" + relativePath;
            dependency = "org.apache.camel:camel-jslt:4.4.0";
            description = "JSLT Engine. Perform declarative JSON-to-JSON structure reshaping.";
        } else if (extension.equals("ftl") || extension.equals("freemarker")) {
            camelUri = "freemarker:" + relativePath;
            dependency = "org.apache.camel:camel-freemarker:4.4.0";
            description = "Apache FreeMarker template engine. Renders reports, XML, and text dynamically.";
        } else if (extension.equals("jolt")) {
            camelUri = "jolt:" + relativePath;
            dependency = "org.apache.camel:camel-jolt:4.4.0";
            description = "Jolt Engine. Re-shapes JSON structures using specs.";
        } else if (extension.equals("jsonata")) {
            camelUri = "jsonata:" + relativePath;
            dependency = "org.apache.camel:camel-jsonata:4.4.0";
            description = "JSONata Engine. Query and transform JSON structures using JSONata syntax.";
        } else if (relativePath.contains("flatpack") || extension.equals("pzmap") || relativePath.endsWith("pzmap.xml")) {
            camelUri = "flatpack:fixed:" + relativePath;
            dependency = "org.apache.camel:camel-flatpack:4.4.0";
            description = "Flatpack Engine. Parses fixed-width and delimited mainframe files.";
        } else if (relativePath.contains("smooks")) {
            camelUri = "smooks:" + relativePath;
            dependency = "org.apache.camel:camel-smooks:4.4.0";
            description = "Smooks Engine. Performs EDI/XML transformations and multi-step pipeline actions.";
        } else if (extension.equals("xq") || extension.equals("xquery")) {
            camelUri = "xquery:" + relativePath;
            dependency = "org.apache.camel:camel-saxon:4.4.0";
            description = "XQuery Saxon Engine. Executes XQuery statements over XML payloads.";
        } else if (extension.equals("xsd")) {
            camelUri = "validator:" + relativePath;
            dependency = "org.apache.camel:camel-validator:4.4.0";
            description = "XML Schema Validator. Checks XML payloads against schemas.";
        } else if (extension.equals("adm")) {
            camelUri = "atlasmap:" + relativePath;
            dependency = "org.apache.camel:camel-atlasmap:4.4.0";
            description = "AtlasMap Engine. Visual data mapping engine for XML/JSON/Java structures.";
        } else if (extension.equals("dozer") || relativePath.contains("dozer")) {
            camelUri = "dozer:myMapping?mappingFile=" + relativePath;
            dependency = "org.apache.camel:camel-dozer:4.4.0";
            description = "Dozer Engine. Map Java Beans, XML, and complex objects to one another.";
        } else if (extension.equals("vm") || extension.equals("velocity")) {
            camelUri = "velocity:" + relativePath;
            dependency = "org.apache.camel:camel-velocity:4.4.0";
            description = "Velocity Engine. General-purpose template engine.";
        } else if (extension.equals("mustache")) {
            camelUri = "mustache:" + relativePath;
            dependency = "org.apache.camel:camel-mustache:4.4.0";
            description = "Mustache Engine. Zero-dependency logic-less template renderer.";
        } else {
            camelUri = "xslt-saxon:" + relativePath;
            dependency = "org.apache.camel:camel-xslt-saxon:4.4.0";
            description = "Default Saxon-HE transformation processor.";
        }
        
        String yamlCode = "- from:\n"
                + "    uri: \"direct:start-transformation\"\n"
                + "    steps:\n"
                + "      - to:\n"
                + "          uri: \"" + camelUri + "\"\n";
                
        String javaCode = "from(\"direct:start-transformation\")\n"
                + "    .to(\"" + camelUri + "\");";
                
        String[] depParts = dependency.split(":");
        String mavenDep = "<dependency>\n"
                + "    <groupId>" + depParts[0] + "</groupId>\n"
                + "    <artifactId>" + depParts[1] + "</artifactId>\n"
                + "    <version>" + depParts[2] + "</version>\n"
                + "</dependency>";
                
        String gradleDep = "implementation '" + dependency + "'";
        
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(primaryStage);
        popup.setTitle("Camel Configuration — " + (loadedFile != null ? loadedFile.getName() : "Template"));
        
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        // layout.setStyle removed
        
        Label title = new Label("🐫 Apache Camel Integration Config");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        Label desc = new Label(description);
        desc.setWrapText(true);
        desc.setStyle("-fx-font-size: 13px;");
        
        Label uriBadge = new Label("to(\"" + camelUri + "\")");
        uriBadge.setStyle("-fx-padding: 4px 8px; -fx-font-family: monospace; -fx-font-size: 12px;");
        
        TabPane tabs = new TabPane();
        tabs.getStyleClass().add("editor-tab-pane");
        VBox.setVgrow(tabs, Priority.ALWAYS);
        
        // Tab 1: YAML DSL
        TextArea yamlArea = new TextArea(yamlCode);
        yamlArea.setEditable(false);
        yamlArea.setStyle("-fx-control-inner-background: #1e293b; -fx-font-family: monospace; -fx-font-size: 12px;");
        Button copyYamlBtn = new Button("📋 Copy YAML");
        copyYamlBtn.setStyle("-fx-cursor: hand;");
        copyYamlBtn.setOnAction(e -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(yamlCode);
            clipboard.setContent(content);
        });
        VBox yamlBox = new VBox(8, yamlArea, copyYamlBtn);
        VBox.setVgrow(yamlArea, Priority.ALWAYS);
        Tab yamlTab = new Tab("YAML Route DSL", yamlBox);
        yamlTab.setClosable(false);
        
        // Tab 2: Java DSL
        TextArea javaArea = new TextArea(javaCode);
        javaArea.setEditable(false);
        javaArea.setStyle("-fx-control-inner-background: #1e293b; -fx-font-family: monospace; -fx-font-size: 12px;");
        Button copyJavaBtn = new Button("📋 Copy Java DSL");
        copyJavaBtn.setStyle("-fx-cursor: hand;");
        copyJavaBtn.setOnAction(e -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(javaCode);
            clipboard.setContent(content);
        });
        VBox javaBox = new VBox(8, javaArea, copyJavaBtn);
        VBox.setVgrow(javaArea, Priority.ALWAYS);
        Tab javaTab = new Tab("Java DSL", javaBox);
        javaTab.setClosable(false);
        
        // Tab 3: Dependencies
        TextArea depArea = new TextArea("<!-- Maven Dependency -->\n" + mavenDep + "\n\n// Gradle Dependency\n" + gradleDep);
        depArea.setEditable(false);
        depArea.setStyle("-fx-control-inner-background: #1e293b; -fx-font-family: monospace; -fx-font-size: 12px;");
        Button copyDepBtn = new Button("📋 Copy Dependencies");
        copyDepBtn.setStyle("-fx-cursor: hand;");
        copyDepBtn.setOnAction(e -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(mavenDep + "\n\n" + gradleDep);
            clipboard.setContent(content);
        });
        VBox depBox = new VBox(8, depArea, copyDepBtn);
        VBox.setVgrow(depArea, Priority.ALWAYS);
        Tab depTab = new Tab("Maven & Gradle", depBox);
        depTab.setClosable(false);
        
        tabs.getTabs().addAll(yamlTab, javaTab, depTab);
        
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_RIGHT);
        Button closeBtn = new Button("Close");
        closeBtn.getStyleClass().add("button-primary");
        closeBtn.setOnAction(e -> popup.close());
        footer.getChildren().add(closeBtn);
        
        layout.getChildren().addAll(title, desc, uriBadge, tabs, footer);
        
        Scene scene = new Scene(layout, 550, 420);
        scene.getStylesheets().add(App.class.getResource("/styles-dark.css").toExternalForm());
        popup.setScene(scene);
        popup.showAndWait();
    }

    private void setupMiddleEditorCodeIcons() {
        String codeIconSvg = "M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4"; // slash with brackets
        
        Button btn1 = middleEditor1.createIconButton(codeIconSvg, "Show Apache Camel Endpoint Code", false);
        btn1.setOnAction(e -> showCamelCodePopup());
        middleEditor1.addHeaderAction(btn1);

        Button btn2 = middleEditor2.createIconButton(codeIconSvg, "Show Apache Camel Endpoint Code", false);
        btn2.setOnAction(e -> showCamelCodePopup());
        middleEditor2.addHeaderAction(btn2);

        Button btn3 = middleEditor3.createIconButton(codeIconSvg, "Show Apache Camel Endpoint Code", false);
        btn3.setOnAction(e -> showCamelCodePopup());
        middleEditor3.addHeaderAction(btn3);

        Button btn4 = middleEditor4.createIconButton(codeIconSvg, "Show Apache Camel Endpoint Code", false);
        btn4.setOnAction(e -> showCamelCodePopup());
        middleEditor4.addHeaderAction(btn4);
    }


    private void safeWriteFile(java.io.File file, String content) throws java.io.IOException {
        if (!file.exists()) {
            java.nio.file.Files.writeString(file.toPath(), content);
        }
    }

    private void generateSampleData() {
        File baseDir = new File(loadDefaultWorkspacePath());
        if (!baseDir.exists()) {
            baseDir.mkdirs();
        }

        logInfo("Generating default scenario library under " + baseDir.getAbsolutePath());

        // Category 1: MT to MX
        File mtToMxGroup = new File(baseDir, "mt-to-mx");
        File scenMTToMX = new File(mtToMxGroup, "MT103-To-Pacs008");
        scenMTToMX.mkdirs();

        // Category 2: MX to MT
        File mxToMtGroup = new File(baseDir, "mx-to-mt");
        File scenMXToMT = new File(mxToMtGroup, "Pacs008-To-MT103");
        scenMXToMT.mkdirs();

        // Category 3: Enrichment
        File enrichmentGroup = new File(baseDir, "enrichment");
        File scenEnrichment = new File(enrichmentGroup, "Pain001-To-Pacs008");
        scenEnrichment.mkdirs();

        String pacsToMtXslt = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<xsl:stylesheet version=\"2.0\"\n" +
                "                xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\"\n" +
                "                xmlns:pacs=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\"\n" +
                "                exclude-result-prefixes=\"pacs\">\n" +
                "    \n" +
                "    <xsl:output method=\"text\" encoding=\"UTF-8\"/>\n" +
                "    \n" +
                "    <xsl:template match=\"/\">\n" +
                "        <xsl:text>{1:F01}</xsl:text>\n" +
                "        <xsl:value-of select=\"/pacs:Document/pacs:FIToFICstmrCdtTrf/pacs:CdtTrfTxInf/pacs:DbtrAgt/pacs:FinInstnId/pacs:BICFI\"/>\n" +
                "        <xsl:text>AXXX0000000000}</xsl:text>\n" +
                "        <xsl:text>&#10;{2:I103}</xsl:text>\n" +
                "        <xsl:value-of select=\"/pacs:Document/pacs:FIToFICstmrCdtTrf/pacs:CdtTrfTxInf/pacs:CdtrAgt/pacs:FinInstnId/pacs:BICFI\"/>\n" +
                "        <xsl:text>N}</xsl:text>\n" +
                "        <xsl:text>&#10;{4:&#10;</xsl:text>\n" +
                "        <xsl:text>:20:</xsl:text><xsl:value-of select=\"substring(/pacs:Document/pacs:FIToFICstmrCdtTrf/pacs:CdtTrfTxInf/pacs:PmtId/pacs:EndToEndId, 1, 16)\"/><xsl:text>&#10;</xsl:text>\n" +
                "        <xsl:text>:32A:260521</xsl:text>\n" +
                "        <xsl:value-of select=\"/pacs:Document/pacs:FIToFICstmrCdtTrf/pacs:CdtTrfTxInf/pacs:IntrBkSttlmAmt/@Ccy\"/>\n" +
                "        <xsl:value-of select=\"translate(format-number(/pacs:Document/pacs:FIToFICstmrCdtTrf/pacs:CdtTrfTxInf/pacs:IntrBkSttlmAmt, '0.00'), '.', ',')\"/><xsl:text>&#10;</xsl:text>\n" +
                "        <xsl:text>:50K:/</xsl:text><xsl:value-of select=\"/pacs:Document/pacs:FIToFICstmrCdtTrf/pacs:CdtTrfTxInf/pacs:DbtrAcct/pacs:Id/pacs:IBAN\"/><xsl:text>&#10;</xsl:text>\n" +
                "        <xsl:value-of select=\"/pacs:Document/pacs:FIToFICstmrCdtTrf/pacs:CdtTrfTxInf/pacs:Dbtr/pacs:Nm\"/><xsl:text>&#10;</xsl:text>\n" +
                "        <xsl:text>:59:/</xsl:text><xsl:value-of select=\"/pacs:Document/pacs:FIToFICstmrCdtTrf/pacs:CdtTrfTxInf/pacs:CdtrAcct/pacs:Id/pacs:IBAN\"/><xsl:text>&#10;</xsl:text>\n" +
                "        <xsl:value-of select=\"/pacs:Document/pacs:FIToFICstmrCdtTrf/pacs:CdtTrfTxInf/pacs:Cdtr/pacs:Nm\"/><xsl:text>&#10;</xsl:text>\n" +
                "        <xsl:text>:71A:SHA&#10;</xsl:text>\n" +
                "        <xsl:text>:121:</xsl:text><xsl:value-of select=\"/pacs:Document/pacs:FIToFICstmrCdtTrf/pacs:CdtTrfTxInf/pacs:PmtId/pacs:UETR\"/><xsl:text>&#10;</xsl:text>\n" +
                "        <xsl:text>-}</xsl:text>\n" +
                "    </xsl:template>\n" +
                "</xsl:stylesheet>";

        String mt103Raw = "{1:F01ACMEBANKAXXX0000000000}{2:I103BARCGB22XXXXN}{4:\n" +
                ":20:E2E-REF-MT103\n" +
                ":32A:260521EUR50000,00\n" +
                ":50K:/DE89370400440532013000\n" +
                "ACME CORPORATION\n" +
                ":59:/GB29BARC20201599887766\n" +
                "GLOBAL SUPPLIES LTD\n" +
                ":71A:SHA\n" +
                ":121:d3a8e9f2-2b81-42cb-84aa-b715a3df149b\n" +
                "-}";

        String mtToPacsXslt = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<xsl:stylesheet version=\"2.0\"\n" +
                "                xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\"\n" +
                "                xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\">\n" +
                "    <xsl:output method=\"xml\" indent=\"yes\" encoding=\"UTF-8\"/>\n" +
                "    \n" +
                "    <xsl:template match=\"/\">\n" +
                "        <Document>\n" +
                "            <FIToFICstmrCdtTrf>\n" +
                "                <GrpHdr>\n" +
                "                    <MsgId>PACS-FROM-MT103</MsgId>\n" +
                "                    <CreDtTm>2026-05-21T11:00:00Z</CreDtTm>\n" +
                "                    <NbOfTxs>1</NbOfTxs>\n" +
                "                    <SttlmInf>\n" +
                "                        <SttlmMtd>CLRG</SttlmMtd>\n" +
                "                    </SttlmInf>\n" +
                "                </GrpHdr>\n" +
                "                <CdtTrfTxInf>\n" +
                "                    <PmtId>\n" +
                "                        <EndToEndId><xsl:value-of select=\"normalize-space(//tag[name='20']/value)\"/></EndToEndId>\n" +
                "                        <UETR><xsl:value-of select=\"normalize-space(//tag[name='121']/value)\"/></UETR>\n" +
                "                    </PmtId>\n" +
                "                    <IntrBkSttlmAmt Ccy=\"EUR\">\n" +
                "                        <xsl:variable name=\"val\" select=\"normalize-space(//tag[name='32A']/value)\"/>\n" +
                "                        <xsl:variable name=\"amtPart\" select=\"substring($val, 10)\"/>\n" +
                "                        <xsl:value-of select=\"translate($amtPart, ',', '.')\"/>\n" +
                "                    </IntrBkSttlmAmt>\n" +
                "                    <Dbtr>\n" +
                "                        <Nm>\n" +
                "                            <xsl:variable name=\"val50\" select=\"//tag[name='50K']/value\"/>\n" +
                "                            <xsl:value-of select=\"substring-after($val50, '&#10;')\"/>\n" +
                "                        </Nm>\n" +
                "                    </Dbtr>\n" +
                "                    <DbtrAcct>\n" +
                "                        <Id>\n" +
                "                            <IBAN>\n" +
                "                                <xsl:variable name=\"val50\" select=\"//tag[name='50K']/value\"/>\n" +
                "                                <xsl:value-of select=\"substring-before(substring-after($val50, '/'), '&#10;')\"/>\n" +
                "                            </IBAN>\n" +
                "                        </Id>\n" +
                "                    </DbtrAcct>\n" +
                "                    <Cdtr>\n" +
                "                        <Nm>\n" +
                "                            <xsl:variable name=\"val59\" select=\"//tag[name='59']/value\"/>\n" +
                "                            <xsl:value-of select=\"substring-after($val59, '&#10;')\"/>\n" +
                "                        </Nm>\n" +
                "                    </Cdtr>\n" +
                "                    <CdtrAcct>\n" +
                "                        <Id>\n" +
                "                            <IBAN>\n" +
                "                                <xsl:variable name=\"val59\" select=\"//tag[name='59']/value\"/>\n" +
                "                                <xsl:value-of select=\"substring-before(substring-after($val59, '/'), '&#10;')\"/>\n" +
                "                            </IBAN>\n" +
                "                        </Id>\n" +
                "                    </CdtrAcct>\n" +
                "                </CdtTrfTxInf>\n" +
                "            </FIToFICstmrCdtTrf>\n" +
                "        </Document>\n" +
                "    </xsl:template>\n" +
                "</xsl:stylesheet>";

        String pacsXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\">\n" +
                "    <FIToFICstmrCdtTrf>\n" +
                "        <GrpHdr>\n" +
                "            <MsgId>PACS-MSG-991122</MsgId>\n" +
                "            <CreDtTm>2026-05-21T10:15:30Z</CreDtTm>\n" +
                "        </GrpHdr>\n" +
                "        <CdtTrfTxInf>\n" +
                "            <PmtId>\n" +
                "                <EndToEndId>E2E-REF-7722</EndToEndId>\n" +
                "                <UETR>b2f8a3d4-4a81-42cb-84aa-b715a3df149b</UETR>\n" +
                "            </PmtId>\n" +
                "            <IntrBkSttlmAmt Ccy=\"EUR\">250000.00</IntrBkSttlmAmt>\n" +
                "            <Dbtr>\n" +
                "                <Nm>EUROPEAN CHEMICALS GMBH</Nm>\n" +
                "            </Dbtr>\n" +
                "            <DbtrAcct>\n" +
                "                <Id>\n" +
                "                    <IBAN>DE89370400440532013000</IBAN>\n" +
                "                </Id>\n" +
                "            </DbtrAcct>\n" +
                "            <DbtrAgt>\n" +
                "                <FinInstnId>\n" +
                "                    <BICFI>DEUTDEDDFXX</BICFI>\n" +
                "                </FinInstnId>\n" +
                "            </DbtrAgt>\n" +
                "            <CdtrAgt>\n" +
                "                <FinInstnId>\n" +
                "                    <BICFI>BARCGB22XXX</BICFI>\n" +
                "                </FinInstnId>\n" +
                "            </CdtrAgt>\n" +
                "            <Cdtr>\n" +
                "                <Nm>LONDON TRADING LTD</Nm>\n" +
                "            </Cdtr>\n" +
                "            <CdtrAcct>\n" +
                "                <Id>\n" +
                "                    <IBAN>GB29BARC20201599887766</IBAN>\n" +
                "                </Id>\n" +
                "            </CdtrAcct>\n" +
                "        </CdtTrfTxInf>\n" +
                "    </FIToFICstmrCdtTrf>\n" +
                "</Document>";

        try {
            safeWriteFile(new File(scenMXToMT, "source.xml"), pacsXml);
            safeWriteFile(new File(scenMXToMT, "mapping.xslt"), pacsToMtXslt);

            safeWriteFile(new File(scenMTToMX, "source.mt"), mt103Raw);
            safeWriteFile(new File(scenMTToMX, "mapping.xslt"), mtToPacsXslt);

            // Enrichment scenario: original.xml (full pacs.008), truncated.xml (partial), mapping.xslt
            String enrichOriginal = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                    + "<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\">\n"
                    + "  <FIToFICstmrCdtTrf>\n"
                    + "    <GrpHdr>\n"
                    + "      <MsgId>PACS-ORIG-20260521</MsgId>\n"
                    + "      <CreDtTm>2026-05-21T08:00:00Z</CreDtTm>\n"
                    + "      <NbOfTxs>1</NbOfTxs>\n"
                    + "      <SttlmInf><SttlmMtd>CLRG</SttlmMtd></SttlmInf>\n"
                    + "    </GrpHdr>\n"
                    + "    <CdtTrfTxInf>\n"
                    + "      <PmtId>\n"
                    + "        <EndToEndId>E2E-ENRICH-001</EndToEndId>\n"
                    + "        <UETR>c1d2e3f4-aaaa-bbbb-cccc-d5e6f7a8b9c0</UETR>\n"
                    + "      </PmtId>\n"
                    + "      <IntrBkSttlmAmt Ccy=\"EUR\">75000.00</IntrBkSttlmAmt>\n"
                    + "      <Dbtr><Nm>ACME INDUSTRIES GMBH</Nm></Dbtr>\n"
                    + "      <DbtrAcct><Id><IBAN>DE89370400440532013000</IBAN></Id></DbtrAcct>\n"
                    + "      <DbtrAgt><FinInstnId><BICFI>DEUTDEDDFXX</BICFI></FinInstnId></DbtrAgt>\n"
                    + "      <CdtrAgt><FinInstnId><BICFI>BARCGB22XXX</BICFI></FinInstnId></CdtrAgt>\n"
                    + "      <Cdtr><Nm>GLOBAL PARTNERS LTD</Nm></Cdtr>\n"
                    + "      <CdtrAcct><Id><IBAN>GB29BARC20201599887766</IBAN></Id></CdtrAcct>\n"
                    + "      <RmtInf><Ustrd>INV-2026-00512 FULL PAYMENT</Ustrd></RmtInf>\n"
                    + "    </CdtTrfTxInf>\n"
                    + "  </FIToFICstmrCdtTrf>\n"
                    + "</Document>";

            String enrichTruncated = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                    + "<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\">\n"
                    + "  <FIToFICstmrCdtTrf>\n"
                    + "    <GrpHdr>\n"
                    + "      <MsgId>PACS-TRUNC-20260521</MsgId>\n"
                    + "      <CreDtTm>2026-05-21T08:00:00Z</CreDtTm>\n"
                    + "    </GrpHdr>\n"
                    + "    <CdtTrfTxInf>\n"
                    + "      <PmtId>\n"
                    + "        <EndToEndId>E2E-ENRICH-001</EndToEndId>\n"
                    + "      </PmtId>\n"
                    + "      <IntrBkSttlmAmt Ccy=\"EUR\">75000.00</IntrBkSttlmAmt>\n"
                    + "      <Dbtr><Nm>ACME INDUSTRIES GMBH</Nm></Dbtr>\n"
                    + "      <Cdtr><Nm>GLOBAL PARTNERS LTD</Nm></Cdtr>\n"
                    + "    </CdtTrfTxInf>\n"
                    + "  </FIToFICstmrCdtTrf>\n"
                    + "</Document>";

            String enrichXslt = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                    + "<xsl:stylesheet version=\"2.0\"\n"
                    + "                xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\"\n"
                    + "                xmlns:p=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\"\n"
                    + "                xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\"\n"
                    + "                exclude-result-prefixes=\"p\">\n"
                    + "  <xsl:output method=\"xml\" indent=\"yes\" encoding=\"UTF-8\"/>\n"
                    + "  <!-- Reads from /envelope/original and /envelope/truncated -->\n"
                    + "  <xsl:variable name=\"orig\" select=\"/envelope/original/p:Document/p:FIToFICstmrCdtTrf\"/>\n"
                    + "  <xsl:variable name=\"trunc\" select=\"/envelope/truncated/p:Document/p:FIToFICstmrCdtTrf\"/>\n"
                    + "  <xsl:template match=\"/\">\n"
                    + "    <Document>\n"
                    + "      <FIToFICstmrCdtTrf>\n"
                    + "        <GrpHdr>\n"
                    + "          <!-- Take MsgId from original, rest from truncated header -->\n"
                    + "          <MsgId>ENRICHED-<xsl:value-of select=\"$orig/p:GrpHdr/p:MsgId\"/></MsgId>\n"
                    + "          <CreDtTm><xsl:value-of select=\"$orig/p:GrpHdr/p:CreDtTm\"/></CreDtTm>\n"
                    + "          <NbOfTxs><xsl:value-of select=\"$orig/p:GrpHdr/p:NbOfTxs\"/></NbOfTxs>\n"
                    + "          <SttlmInf><SttlmMtd><xsl:value-of select=\"$orig/p:GrpHdr/p:SttlmInf/p:SttlmMtd\"/></SttlmMtd></SttlmInf>\n"
                    + "        </GrpHdr>\n"
                    + "        <CdtTrfTxInf>\n"
                    + "          <PmtId>\n"
                    + "            <EndToEndId><xsl:value-of select=\"$trunc/p:CdtTrfTxInf/p:PmtId/p:EndToEndId\"/></EndToEndId>\n"
                    + "            <!-- UETR enriched from original -->\n"
                    + "            <UETR><xsl:value-of select=\"$orig/p:CdtTrfTxInf/p:PmtId/p:UETR\"/></UETR>\n"
                    + "          </PmtId>\n"
                    + "          <IntrBkSttlmAmt Ccy=\"{$orig/p:CdtTrfTxInf/p:IntrBkSttlmAmt/@Ccy}\">\n"
                    + "            <xsl:value-of select=\"$orig/p:CdtTrfTxInf/p:IntrBkSttlmAmt\"/>\n"
                    + "          </IntrBkSttlmAmt>\n"
                    + "          <Dbtr><Nm><xsl:value-of select=\"$trunc/p:CdtTrfTxInf/p:Dbtr/p:Nm\"/></Nm></Dbtr>\n"
                    + "          <!-- DbtrAcct enriched from original -->\n"
                    + "          <DbtrAcct><Id><IBAN><xsl:value-of select=\"$orig/p:CdtTrfTxInf/p:DbtrAcct/p:Id/p:IBAN\"/></IBAN></Id></DbtrAcct>\n"
                    + "          <DbtrAgt><FinInstnId><BICFI><xsl:value-of select=\"$orig/p:CdtTrfTxInf/p:DbtrAgt/p:FinInstnId/p:BICFI\"/></BICFI></FinInstnId></DbtrAgt>\n"
                    + "          <CdtrAgt><FinInstnId><BICFI><xsl:value-of select=\"$orig/p:CdtTrfTxInf/p:CdtrAgt/p:FinInstnId/p:BICFI\"/></BICFI></FinInstnId></CdtrAgt>\n"
                    + "          <Cdtr><Nm><xsl:value-of select=\"$trunc/p:CdtTrfTxInf/p:Cdtr/p:Nm\"/></Nm></Cdtr>\n"
                    + "          <CdtrAcct><Id><IBAN><xsl:value-of select=\"$orig/p:CdtTrfTxInf/p:CdtrAcct/p:Id/p:IBAN\"/></IBAN></Id></CdtrAcct>\n"
                    + "          <!-- RmtInf enriched from original -->\n"
                    + "          <RmtInf><Ustrd><xsl:value-of select=\"$orig/p:CdtTrfTxInf/p:RmtInf/p:Ustrd\"/></Ustrd></RmtInf>\n"
                    + "        </CdtTrfTxInf>\n"
                    + "      </FIToFICstmrCdtTrf>\n"
                    + "    </Document>\n"
                    + "  </xsl:template>\n"
                    + "</xsl:stylesheet>";

            safeWriteFile(new File(scenEnrichment, "original.xml"), enrichOriginal);
            safeWriteFile(new File(scenEnrichment, "truncated.xml"), enrichTruncated);
            safeWriteFile(new File(scenEnrichment, "mapping.xslt"), enrichXslt);

            // Additional MT-to-MX Scenario: MT202 to Pacs009
            File scenMTToMX2 = new File(mtToMxGroup, "MT202-To-Pacs009");
            scenMTToMX2.mkdirs();
            String mt202Raw = "{1:F01ACMEBANKAXXX0000000000}{2:I202BARCGB22XXXXN}{4:\n"
                    + ":20:TR-998822\n"
                    + ":21:REL-1122\n"
                    + ":32A:260521USD1500000,00\n"
                    + ":52A:/11223344\n"
                    + "BARCGB22XXX\n"
                    + ":58A:/88776655\n"
                    + "DEUTDEDDFXX\n"
                    + "-}";
            String mt202ToPacs009Xslt = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                    + "<xsl:stylesheet version=\"2.0\"\n"
                    + "                xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\"\n"
                    + "                xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.009.001.08\">\n"
                    + "    <xsl:output method=\"xml\" indent=\"yes\" encoding=\"UTF-8\"/>\n"
                    + "    <xsl:template match=\"/\">\n"
                    + "        <Document>\n"
                    + "            <FICdtTrf>\n"
                    + "                <GrpHdr>\n"
                    + "                    <MsgId>PACS-009-<xsl:value-of select=\"normalize-space(//tag[name='20']/value)\"/></MsgId>\n"
                    + "                    <CreDtTm>2026-05-21T12:00:00Z</CreDtTm>\n"
                    + "                    <NbOfTxs>1</NbOfTxs>\n"
                    + "                    <SttlmInf>\n"
                    + "                        <SttlmMtd>CLRG</SttlmMtd>\n"
                    + "                    </SttlmInf>\n"
                    + "                </GrpHdr>\n"
                    + "                <CdtTrfTxInf>\n"
                    + "                    <PmtId>\n"
                    + "                        <EndToEndId><xsl:value-of select=\"normalize-space(//tag[name='20']/value)\"/></EndToEndId>\n"
                    + "                    </PmtId>\n"
                    + "                    <IntrBkSttlmAmt Ccy=\"USD\">\n"
                    + "                        <xsl:variable name=\"val\" select=\"normalize-space(//tag[name='32A']/value)\"/>\n"
                    + "                        <xsl:variable name=\"amtPart\" select=\"substring($val, 10)\"/>\n"
                    + "                        <xsl:value-of select=\"translate($amtPart, ',', '.')\"/>\n"
                    + "                    </IntrBkSttlmAmt>\n"
                    + "                    <Dbtr>\n"
                    + "                        <FinInstnId>\n"
                    + "                            <BICFI><xsl:value-of select=\"normalize-space(//tag[name='52A']/value)\"/></BICFI>\n"
                    + "                        </FinInstnId>\n"
                    + "                    </Dbtr>\n"
                    + "                    <Cdtr>\n"
                    + "                        <FinInstnId>\n"
                    + "                            <BICFI><xsl:value-of select=\"normalize-space(//tag[name='58A']/value)\"/></BICFI>\n"
                    + "                        </FinInstnId>\n"
                    + "                    </Cdtr>\n"
                    + "                </CdtTrfTxInf>\n"
                    + "            </FICdtTrf>\n"
                    + "        </Document>\n"
                    + "    </xsl:template>\n"
                    + "</xsl:stylesheet>";
            safeWriteFile(new File(scenMTToMX2, "source.mt"), mt202Raw);
            safeWriteFile(new File(scenMTToMX2, "mapping.xslt"), mt202ToPacs009Xslt);

            // Additional MX-to-MT Scenario: Pacs009 to MT202
            File scenMXToMT2 = new File(mxToMtGroup, "Pacs009-To-MT202");
            scenMXToMT2.mkdirs();
            String pacs009Xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                    + "<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.009.001.08\">\n"
                    + "    <FICdtTrf>\n"
                    + "        <GrpHdr>\n"
                    + "            <MsgId>PACS009-MSG-112233</MsgId>\n"
                    + "            <CreDtTm>2026-05-21T12:00:00Z</CreDtTm>\n"
                    + "        </GrpHdr>\n"
                    + "        <CdtTrfTxInf>\n"
                    + "            <PmtId>\n"
                    + "                <EndToEndId>E2E-FI-9988</EndToEndId>\n"
                    + "            </PmtId>\n"
                    + "            <IntrBkSttlmAmt Ccy=\"USD\">1500000.00</IntrBkSttlmAmt>\n"
                    + "            <Dbtr>\n"
                    + "                <FinInstnId>\n"
                    + "                    <BICFI>BARCGB22XXX</BICFI>\n"
                    + "                </FinInstnId>\n"
                    + "            </Dbtr>\n"
                    + "            <Cdtr>\n"
                    + "                <FinInstnId>\n"
                    + "                    <BICFI>DEUTDEDDFXX</BICFI>\n"
                    + "                </FinInstnId>\n"
                    + "            </Cdtr>\n"
                    + "        </CdtTrfTxInf>\n"
                    + "    </FICdtTrf>\n"
                    + "</Document>";
            String pacs009ToMt202Xslt = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                    + "<xsl:stylesheet version=\"2.0\"\n"
                    + "                xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\"\n"
                    + "                xmlns:pacs=\"urn:iso:std:iso:20022:tech:xsd:pacs.009.001.08\"\n"
                    + "                exclude-result-prefixes=\"pacs\">\n"
                    + "    <xsl:output method=\"text\" encoding=\"UTF-8\"/>\n"
                    + "    <xsl:template match=\"/\">\n"
                    + "        <xsl:text>{1:F01}</xsl:text>\n"
                    + "        <xsl:value-of select=\"/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:Dbtr/pacs:FinInstnId/pacs:BICFI\"/>\n"
                    + "        <xsl:text>AXXX0000000000}</xsl:text>\n"
                    + "        <xsl:text>&#10;{2:I202}</xsl:text>\n"
                    + "        <xsl:value-of select=\"/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:Cdtr/pacs:FinInstnId/pacs:BICFI\"/>\n"
                    + "        <xsl:text>N}</xsl:text>\n"
                    + "        <xsl:text>&#10;{4:&#10;</xsl:text>\n"
                    + "        <xsl:text>:20:</xsl:text><xsl:value-of select=\"substring(/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:PmtId/pacs:EndToEndId, 1, 16)\"/><xsl:text>&#10;</xsl:text>\n"
                    + "        <xsl:text>:21:NONREF&#10;</xsl:text>\n"
                    + "        <xsl:text>:32A:260521USD</xsl:text>\n"
                    + "        <xsl:value-of select=\"translate(format-number(/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:IntrBkSttlmAmt, '0.00'), '.', ',')\"/><xsl:text>&#10;</xsl:text>\n"
                    + "        <xsl:text>:52A:/</xsl:text><xsl:value-of select=\"/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:Dbtr/pacs:FinInstnId/pacs:BICFI\"/><xsl:text>&#10;</xsl:text>\n"
                    + "        <xsl:text>:58A:/</xsl:text><xsl:value-of select=\"/pacs:Document/pacs:FICdtTrf/pacs:CdtTrfTxInf/pacs:Cdtr/pacs:FinInstnId/pacs:BICFI\"/><xsl:text>&#10;</xsl:text>\n"
                    + "        <xsl:text>-}</xsl:text>\n"
                    + "    </xsl:template>\n"
                    + "</xsl:stylesheet>";
            safeWriteFile(new File(scenMXToMT2, "source.xml"), pacs009Xml);
            safeWriteFile(new File(scenMXToMT2, "mapping.xslt"), pacs009ToMt202Xslt);

            // Additional Enrichment Scenario: Pacs008-Enrichment
            File scenEnrichment2 = new File(enrichmentGroup, "Pacs008-Enrichment");
            scenEnrichment2.mkdirs();
            String enrichTruncated2 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                    + "<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\">\n"
                    + "  <FIToFICstmrCdtTrf>\n"
                    + "    <GrpHdr>\n"
                    + "      <MsgId>PACS-TRUNC-889900</MsgId>\n"
                    + "      <CreDtTm>2026-05-21T08:00:00Z</CreDtTm>\n"
                    + "    </GrpHdr>\n"
                    + "    <CdtTrfTxInf>\n"
                    + "      <PmtId>\n"
                    + "        <EndToEndId>E2E-ENRICH-8899</EndToEndId>\n"
                    + "      </PmtId>\n"
                    + "      <IntrBkSttlmAmt Ccy=\"EUR\">45000.00</IntrBkSttlmAmt>\n"
                    + "      <Dbtr><Nm>ACME MANUFACTURING</Nm></Dbtr>\n"
                    + "      <Cdtr><Nm>VELOCITY SUPPLIERS</Nm></Cdtr>\n"
                    + "    </CdtTrfTxInf>\n"
                    + "  </FIToFICstmrCdtTrf>\n"
                    + "</Document>";
            String enrichOriginal2 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                    + "<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\">\n"
                    + "  <FIToFICstmrCdtTrf>\n"
                    + "    <GrpHdr>\n"
                    + "      <MsgId>PACS-ORIG-889900</MsgId>\n"
                    + "      <CreDtTm>2026-05-21T08:00:00Z</CreDtTm>\n"
                    + "      <NbOfTxs>1</NbOfTxs>\n"
                    + "    </GrpHdr>\n"
                    + "    <CdtTrfTxInf>\n"
                    + "      <PmtId>\n"
                    + "        <EndToEndId>E2E-ENRICH-8899</EndToEndId>\n"
                    + "        <UETR>a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d</UETR>\n"
                    + "      </PmtId>\n"
                    + "      <IntrBkSttlmAmt Ccy=\"EUR\">45000.00</IntrBkSttlmAmt>\n"
                    + "      <Dbtr>\n"
                    + "        <Nm>ACME MANUFACTURING</Nm>\n"
                    + "        <PstlAdr>\n"
                    + "          <StrtNm>Industriestrasse</StrtNm>\n"
                    + "          <BldgNb>42</BldgNb>\n"
                    + "          <PstCd>8000</PstCd>\n"
                    + "          <TwnNm>Munich</TwnNm>\n"
                    + "          <Ctry>DE</Ctry>\n"
                    + "        </PstlAdr>\n"
                    + "      </Dbtr>\n"
                    + "      <DbtrAcct>\n"
                    + "        <Id><IBAN>DE89370400440532013000</IBAN></Id>\n"
                    + "      </DbtrAcct>\n"
                    + "      <DbtrAgt>\n"
                    + "        <FinInstnId><BICFI>DEUTDEDDFXX</BICFI></FinInstnId>\n"
                    + "      </DbtrAgt>\n"
                    + "      <CdtrAgt>\n"
                    + "        <FinInstnId><BICFI>BARCGB22XXX</BICFI></FinInstnId>\n"
                    + "      </CdtrAgt>\n"
                    + "      <Cdtr>\n"
                    + "        <Nm>VELOCITY SUPPLIERS</Nm>\n"
                    + "        <PstlAdr>\n"
                    + "          <StrtNm>High Street</StrtNm>\n"
                    + "          <BldgNb>105</BldgNb>\n"
                    + "          <PstCd>EC1A 1BB</PstCd>\n"
                    + "          <TwnNm>London</TwnNm>\n"
                    + "          <Ctry>GB</Ctry>\n"
                    + "        </PstlAdr>\n"
                    + "      </Cdtr>\n"
                    + "      <CdtrAcct>\n"
                    + "        <Id><IBAN>GB29BARC20201599887766</IBAN></Id>\n"
                    + "      </CdtrAcct>\n"
                    + "      <RmtInf>\n"
                    + "        <Ustrd>INVOICE-8899 DEBT CLEARANCE</Ustrd>\n"
                    + "      </RmtInf>\n"
                    + "    </CdtTrfTxInf>\n"
                    + "  </FIToFICstmrCdtTrf>\n"
                    + "</Document>";
            String enrichXslt2 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                    + "<xsl:stylesheet version=\"2.0\"\n"
                    + "                xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\"\n"
                    + "                xmlns:p=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\"\n"
                    + "                xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\"\n"
                    + "                exclude-result-prefixes=\"p\">\n"
                    + "  <xsl:output method=\"xml\" indent=\"yes\" encoding=\"UTF-8\"/>\n"
                    + "  <xsl:variable name=\"orig\" select=\"/envelope/original/p:Document/p:FIToFICstmrCdtTrf\"/>\n"
                    + "  <xsl:variable name=\"trunc\" select=\"/envelope/truncated/p:Document/p:FIToFICstmrCdtTrf\"/>\n"
                    + "  <xsl:template match=\"/\">\n"
                    + "    <Document>\n"
                    + "      <FIToFICstmrCdtTrf>\n"
                    + "        <GrpHdr>\n"
                    + "          <MsgId>PACS-ENRICHED-<xsl:value-of select=\"$orig/p:GrpHdr/p:MsgId\"/></MsgId>\n"
                    + "          <CreDtTm><xsl:value-of select=\"$orig/p:GrpHdr/p:CreDtTm\"/></CreDtTm>\n"
                    + "          <NbOfTxs><xsl:value-of select=\"$orig/p:GrpHdr/p:NbOfTxs\"/></NbOfTxs>\n"
                    + "        </GrpHdr>\n"
                    + "        <CdtTrfTxInf>\n"
                    + "          <PmtId>\n"
                    + "            <EndToEndId><xsl:value-of select=\"$trunc/p:CdtTrfTxInf/p:PmtId/p:EndToEndId\"/></EndToEndId>\n"
                    + "            <UETR><xsl:value-of select=\"$orig/p:CdtTrfTxInf/p:PmtId/p:UETR\"/></UETR>\n"
                    + "          </PmtId>\n"
                    + "          <IntrBkSttlmAmt Ccy=\"{$trunc/p:CdtTrfTxInf/p:IntrBkSttlmAmt/@Ccy}\">\n"
                    + "            <xsl:value-of select=\"$trunc/p:CdtTrfTxInf/p:IntrBkSttlmAmt\"/>\n"
                    + "          </IntrBkSttlmAmt>\n"
                    + "          <Dbtr>\n"
                    + "            <Nm><xsl:value-of select=\"$trunc/p:CdtTrfTxInf/p:Dbtr/p:Nm\"/></Nm>\n"
                    + "            <PstlAdr>\n"
                    + "              <xsl:copy-of select=\"$orig/p:CdtTrfTxInf/p:Dbtr/p:PstlAdr/*\"/>\n"
                    + "            </PstlAdr>\n"
                    + "          </Dbtr>\n"
                    + "          <DbtrAcct>\n"
                    + "            <xsl:copy-of select=\"$orig/p:CdtTrfTxInf/p:DbtrAcct/*\"/>\n"
                    + "          </DbtrAcct>\n"
                    + "          <DbtrAgt>\n"
                    + "            <xsl:copy-of select=\"$orig/p:CdtTrfTxInf/p:DbtrAgt/*\"/>\n"
                    + "          </DbtrAgt>\n"
                    + "          <CdtrAgt>\n"
                    + "            <xsl:copy-of select=\"$orig/p:CdtTrfTxInf/p:CdtrAgt/*\"/>\n"
                    + "          </CdtrAgt>\n"
                    + "          <Cdtr>\n"
                    + "            <Nm><xsl:value-of select=\"$trunc/p:CdtTrfTxInf/p:Cdtr/p:Nm\"/></Nm>\n"
                    + "            <PstlAdr>\n"
                    + "              <xsl:copy-of select=\"$orig/p:CdtTrfTxInf/p:Cdtr/p:PstlAdr/*\"/>\n"
                    + "            </PstlAdr>\n"
                    + "          </Cdtr>\n"
                    + "          <CdtrAcct>\n"
                    + "            <xsl:copy-of select=\"$orig/p:CdtTrfTxInf/p:CdtrAcct/*\"/>\n"
                    + "          </CdtrAcct>\n"
                    + "          <RmtInf>\n"
                    + "            <xsl:copy-of select=\"$orig/p:CdtTrfTxInf/p:RmtInf/*\"/>\n"
                    + "          </RmtInf>\n"
                    + "        </CdtTrfTxInf>\n"
                    + "      </FIToFICstmrCdtTrf>\n"
                    + "    </Document>\n"
                    + "  </xsl:template>\n"
                    + "</xsl:stylesheet>";
            safeWriteFile(new File(scenEnrichment2, "truncated.xml"), enrichTruncated2);
            safeWriteFile(new File(scenEnrichment2, "original.xml"), enrichOriginal2);
            safeWriteFile(new File(scenEnrichment2, "mapping.xslt"), enrichXslt2);

            // Category 4: Transformers
            File transformersDir = new File(baseDir, "transformers");
            transformersDir.mkdirs();

            // 1. XSLT
            File xsltDir = new File(transformersDir, "xslt/xslt-camel-xslt");
            xsltDir.mkdirs();
            safeWriteFile(new File(xsltDir, "source.xml"), 
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<payment>\n    <id>PMT-1001</id>\n    <amount>2500.00</amount>\n    <currency>USD</currency>\n</payment>");
            safeWriteFile(new File(xsltDir, "transform.xsl"), 
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">\n    <xsl:output method=\"xml\" indent=\"yes\"/>\n    <xsl:template match=\"/\">\n        <transaction id=\"{/payment/id}\">\n            <charge currency=\"{/payment/currency}\"><xsl:value-of select=\"/payment/amount\"/></charge>\n        </transaction>\n    </xsl:template>\n</xsl:stylesheet>");

            // 2. XSLT-SAXON
            File xsltSaxonDir = new File(transformersDir, "xslt-saxon/xslt-saxon-camel-xslt-saxon");
            xsltSaxonDir.mkdirs();
            safeWriteFile(new File(xsltSaxonDir, "source.xml"), 
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<payment>\n    <id>PMT-1002</id>\n    <amount>3500.00</amount>\n    <currency>EUR</currency>\n</payment>");
            safeWriteFile(new File(xsltSaxonDir, "transform.saxon.xsl"), 
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<xsl:stylesheet version=\"3.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">\n    <xsl:output method=\"xml\" indent=\"yes\"/>\n    <xsl:template match=\"/\">\n        <transaction id=\"{/payment/id}\" engine=\"saxon-he\">\n            <charge currency=\"{/payment/currency}\"><xsl:value-of select=\"format-number(/payment/amount, '#,##0.00')\"/></charge>\n        </transaction>\n    </xsl:template>\n</xsl:stylesheet>");

            // 3. JSLT
            File jsltDir = new File(transformersDir, "jslt/jslt-camel-jslt");
            jsltDir.mkdirs();
            safeWriteFile(new File(jsltDir, "source.json"), 
                "{\n  \"id\": \"JSLT-101\",\n  \"sender\": \"Alice\",\n  \"receiver\": \"Bob\",\n  \"value\": 450.00\n}");
            safeWriteFile(new File(jsltDir, "spec.jslt"), 
                "{\n  \"transaction_id\" : .id,\n  \"from\" : .sender,\n  \"to\" : .receiver,\n  \"amount\" : .value,\n  \"status\" : \"PROCESSED\"\n}");

            // 4. JOLT
            File joltDir = new File(transformersDir, "jolt/jolt-camel-jolt");
            joltDir.mkdirs();
            safeWriteFile(new File(joltDir, "source.json"), 
                "{\n  \"id\": \"JOLT-202\",\n  \"clientName\": \"John Doe\",\n  \"amount\": 99.99\n}");
            safeWriteFile(new File(joltDir, "spec.jolt"), 
                "[\n  {\n    \"operation\": \"shift\",\n    \"spec\": {\n      \"id\": \"ref\",\n      \"clientName\": \"customer\",\n      \"amount\": \"payment.value\"\n    }\n  }\n]");

            // 5. JSONATA
            File jsonataDir = new File(transformersDir, "jsonata/jsonata-camel-jsonata");
            jsonataDir.mkdirs();
            safeWriteFile(new File(jsonataDir, "source.json"), 
                "{\n  \"firstName\": \"John\",\n  \"lastName\": \"Smith\",\n  \"age\": 25,\n  \"address\": {\n    \"streetAddress\": \"21 2nd Street\",\n    \"city\": \"New York\"\n  },\n  \"phoneNumbers\": [\n    {\n      \"type\": \"home\",\n      \"number\": \"212 555-1234\"\n    },\n    {\n      \"type\": \"office\",\n      \"number\": \"646 555-4567\"\n    }\n  ]\n}");
            safeWriteFile(new File(jsonataDir, "spec.jsonata"), 
                "{\n  \"name\": firstName & \" \" & lastName,\n  \"city\": address.city,\n  \"homePhone\": phoneNumbers[type='home'].number\n}");

            // 6. FLATPACK
            File flatpackDir = new File(transformersDir, "flatpack/flatpack-camel-flatpack");
            flatpackDir.mkdirs();
            safeWriteFile(new File(flatpackDir, "source.txt"), 
                "John      Doe       035\nJane      Smith     028");
            safeWriteFile(new File(flatpackDir, "mapping.pzmap.xml"), 
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<file-format>\n    <column name=\"firstName\" length=\"10\"/>\n    <column name=\"lastName\" length=\"10\"/>\n    <column name=\"age\" length=\"3\"/>\n</file-format>");

            // 7. SMOOKS
            File smooksDir = new File(transformersDir, "smooks/smooks-camel-smooks");
            smooksDir.mkdirs();
            safeWriteFile(new File(smooksDir, "source.csv"), 
                "John,Doe,35\nJane,Smith,28");
            safeWriteFile(new File(smooksDir, "smooks-config.xml"), 
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<smooks-resource-list xmlns=\"https://www.smooks.org/xsd/smooks-2.0.xsd\"\n                      xmlns:csv=\"https://www.smooks.org/xsd/smooks/csv-2.0.xsd\">\n    <csv:parser fields=\"firstName,lastName,age\" />\n</smooks-resource-list>");

            // 8. XQUERY
            File xqueryDir = new File(transformersDir, "xquery/xquery-camel-saxon");
            xqueryDir.mkdirs();
            safeWriteFile(new File(xqueryDir, "source.xml"), 
                "<books>\n    <book><title>Camel in Action</title><author>Claus Ibsen</author></book>\n    <book><title>JavaFX in Action</title><author>John Smith</author></book>\n</books>");
            safeWriteFile(new File(xqueryDir, "transform.xq"), 
                "<result>\n  {\n    for $b in /books/book\n    return <title>{$b/title/text()}</title>\n  }\n</result>");

            // 9. VALIDATOR
            File validatorDir = new File(transformersDir, "validator/validator-camel-validator");
            validatorDir.mkdirs();
            safeWriteFile(new File(validatorDir, "source.xml"), 
                "<user>\n    <name>Alice</name>\n    <email>alice@example.com</email>\n</user>");
            safeWriteFile(new File(validatorDir, "schema.xsd"), 
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n    <xs:element name=\"user\">\n        <xs:complexType>\n            <xs:sequence>\n                <xs:element name=\"name\" type=\"xs:string\"/>\n                <xs:element name=\"email\" type=\"xs:string\"/>\n            </xs:sequence>\n        </xs:complexType>\n    </xs:element>\n</xs:schema>");

            // 10. ATLASMAP
            File atlasmapDir = new File(transformersDir, "atlasmap/atlasmap-camel-atlasmap");
            atlasmapDir.mkdirs();
            safeWriteFile(new File(atlasmapDir, "source.json"), 
                "{\n  \"firstName\": \"Pratyush\",\n  \"lastName\": \"Sharma\",\n  \"emailAddress\": \"pratyush@acme.com\"\n}");
            safeWriteFile(new File(atlasmapDir, "mapping.adm"), 
                "AtlasMap Mapping Spec v1\nSource: JSON (firstName, lastName, emailAddress)\nTarget: JSON (first_name, last_name, email_address)\nMode: Snake_Case Converter");

            // 11. DOZER
            File dozerDir = new File(transformersDir, "dozer/dozer-camel-dozer");
            dozerDir.mkdirs();
            safeWriteFile(new File(dozerDir, "source.xml"), 
                "<person>\n    <firstName>John</firstName>\n    <lastName>Doe</lastName>\n    <birthDate>2026-05-21</birthDate>\n</person>");
            safeWriteFile(new File(dozerDir, "mapping.dozer.xml"), 
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<mappings xmlns=\"http://dozermapper.github.io/schema/bean-mapping\"\n          xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n          xsi:schemaLocation=\"http://dozermapper.github.io/schema/bean-mapping http://dozermapper.github.io/schema/bean-mapping.xsd\">\n    <mapping>\n        <class-a>Person</class-a>\n        <class-b>User</class-b>\n        <field>\n            <a>firstName</a>\n            <b>first_name</b>\n        </field>\n        <field>\n            <a>lastName</a>\n            <b>last_name</b>\n        </field>\n    </mapping>\n</mappings>");

            // 12. VELOCITY
            File velocityDir = new File(transformersDir, "velocity/velocity-camel-velocity");
            velocityDir.mkdirs();
            safeWriteFile(new File(velocityDir, "source.json"), 
                "{\n  \"name\": \"Jane\",\n  \"role\": \"Lead Architect\"\n}");
            safeWriteFile(new File(velocityDir, "template.vm"), 
                "Hello $name!\nYou have been assigned the role of $role.\nWelcome to the team!");

            // 13. FREEMARKER
            File freemarkerDir = new File(transformersDir, "freemarker/freemarker-camel-freemarker");
            freemarkerDir.mkdirs();
            safeWriteFile(new File(freemarkerDir, "source.json"), 
                "{\n  \"customerName\": \"Acme Corp\",\n  \"balance\": 15000\n}");
            safeWriteFile(new File(freemarkerDir, "template.ftl"), 
                "Dear ${customerName},\nYour account balance is ${balance}.\nThank you for your business.");

            // 14. MUSTACHE
            File mustacheDir = new File(transformersDir, "mustache/mustache-camel-mustache");
            mustacheDir.mkdirs();
            safeWriteFile(new File(mustacheDir, "source.json"), 
                "{\n  \"product\": \"Fuel Station\",\n  \"version\": \"Playground 2.0\"\n}");
            safeWriteFile(new File(mustacheDir, "template.mustache"), 
                "Welcome to {{product}} version {{version}}!\nEnjoy dynamic polyglot integrations.");

            // 15. STRING-TEMPLATE
            File stDir = new File(transformersDir, "string-template/stringtemplate-camel-stringtemplate");
            stDir.mkdirs();
            safeWriteFile(new File(stDir, "source.json"), 
                "{\n  \"item\": \"Laptop\",\n  \"price\": 1200\n}");
            safeWriteFile(new File(stDir, "template.st"), 
                "Order Summary:\nItem: <item>\nPrice: <price> USD");

            // 16. JTE
            File jteDir = new File(transformersDir, "jte/jte-camel-jte");
            jteDir.mkdirs();
            safeWriteFile(new File(jteDir, "source.json"), 
                "{\n  \"user\": \"Pratyush\",\n  \"activity\": \"Workspace Config\"\n}");
            safeWriteFile(new File(jteDir, "template.jte"), 
                "@param String user\n@param String activity\nUser: ${user} completed activity: ${activity} successfully!");

            // 17. QUTE
            File quteDir = new File(transformersDir, "qute/qute-camel-qute");
            quteDir.mkdirs();
            safeWriteFile(new File(quteDir, "source.json"), 
                "{\n  \"engine\": \"Qute\",\n  \"speed\": \"Ultra Fast\"\n}");
            safeWriteFile(new File(quteDir, "template.qute.html"), 
                "<h1>Engine: {engine}</h1>\n<p>Performance status is: {speed}</p>");

            // 18. GROOVY (Inline)
            File groovyInlineDir = new File(transformersDir, "groovy/groovy-inline-camel-groovy");
            groovyInlineDir.mkdirs();
            safeWriteFile(new File(groovyInlineDir, "source.txt"), 
                "make this sentence upper case");
            safeWriteFile(new File(groovyInlineDir, "script.groovy"), 
                "request.body.toUpperCase()");

            // 19. GROOVY (Classpath)
            File groovyClasspathDir = new File(transformersDir, "groovy-classpath/groovy-classpath-camel-groovy");
            groovyClasspathDir.mkdirs();
            safeWriteFile(new File(groovyClasspathDir, "source.txt"), 
                "acme,500,active");
            safeWriteFile(new File(groovyClasspathDir, "my-script.groovy"), 
                "def parts = body.split(',')\nreturn \"Acme Account status is: ${parts[2].toUpperCase()} with value $parts[1]\"");

            // 20. JOOR (Inline)
            File joorInlineDir = new File(transformersDir, "joor/joor-inline-camel-joor");
            joorInlineDir.mkdirs();
            safeWriteFile(new File(joorInlineDir, "source.txt"), 
                "joor dynamic compilation");
            safeWriteFile(new File(joorInlineDir, "script.java"), 
                "body.toUpperCase()");

            if (currentWorkspace == null || currentWorkspace.getAbsolutePath().equals(baseDir.getAbsolutePath())) {
                loadWorkspace(baseDir);
                showStatus("Structured scenarios generated and loaded!", false);
            } else {
                showStatus("Samples generated at: " + baseDir.getAbsolutePath(), false);
            }

            logSuccess("Three-tier folder architecture generated successfully.");
        } catch (IOException e) {
            showStatus("Error generating samples: " + e.getMessage(), true);
            logError("Error generating sample scenarios", e);
        }
    }
}
