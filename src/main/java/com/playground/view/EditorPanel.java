package com.playground.view;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;
import javafx.stage.FileChooser;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.transform.*;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

public class EditorPanel extends VBox {

    // Shared thread pool for async syntax highlighting (kept small — 1 thread per panel)
    private final ExecutorService highlightExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "syntax-highlighter");
        t.setDaemon(true);
        return t;
    });

    private final String titleText;
    private final Label titleLabel;
    private final Label subtitleLabel;
    private CodeArea codeArea; // Standard editor or raw MT editor
    private CodeArea rawMtArea;
    private CodeArea parsedXmlArea;
    private boolean isDualMtTab = false;
    private TabPane mtTabPane;

    // Dual-XML (Enrichment) mode fields
    private boolean isDualXmlTab = false;
    private CodeArea originalXmlArea;
    private CodeArea truncatedXmlArea;
    private TabPane xmlTabPane;
    private File truncatedFile = null;

    private final Label infoLabel;
    private final Label caretLabel;
    private File currentFile = null;
    private HBox actionsContainer;
    private Button mapBtn;
    
    // Editor highlighting mode: "xml" or "mt"
    private String currentMode = "xml";

    // Regular expressions for syntax highlighting
    private static final Pattern XML_PATTERN = Pattern.compile(
            "(?<ELEMENT></?[a-zA-Z_:][a-zA-Z0-9.:-]*\\b)|" +
            "(?<ATTRNAME>\\b[a-zA-Z_:][a-zA-Z0-9.:-]*\\b)(?=\\s*=)|" +
            "(?<ATTRVAL>\"[^\"]*\"|'[^']*')|" +
            "(?<COMMENT><!--.*?-->)|" +
            "(?<TAGEND>/?>)|" +
            "(?<DECLARATION><\\?xml.*\\?>)"
    );

    /**
     * SWIFT MT FIN message tokeniser.
     * Order matters: longer / more specific alternatives must come before shorter ones.
     *
     *  TRAILER   — the closing block-4 trailer  "-}"  (must precede BLOCKEND)
     *  BLOCK     — block start like {1: {2: {3: {4: {5:
     *  SUBBLOCK  — inner tag block {108: {MIR: etc.
     *  BLOCKEND  — any standalone "}"
     *  FIELDTAG  — SWIFT field tag :20: :32A: :50K: (2 digits + optional letter)
     *  FIELDVAL  — rest of content on a field-tag line (up to the next newline)
     */
    private static final Pattern MT_PATTERN = Pattern.compile(
            "(?<TRAILER>-\\})|" +
            "(?<BLOCK>\\{[1-9]:|\\{0:)|" +
            "(?<SUBBLOCK>\\{[A-Z0-9]+:)|" +
            "(?<BLOCKEND>\\})|" +
            "(?<FIELDTAG>:\\d{2}[A-Z]?:)|" +
            "(?<FIELDVAL>[^\n\r{:}][^\n\r]*)"
    );

    public EditorPanel(String title, boolean readOnly) {
        this(title, readOnly, false, false);
    }

    public EditorPanel(String title, boolean readOnly, boolean isDualMtTab) {
        this(title, readOnly, isDualMtTab, false);
    }

    public EditorPanel(String title, boolean readOnly, boolean isDualMtTab, boolean isDualXmlTab) {
        this.titleText = title;
        this.isDualMtTab = isDualMtTab;
        this.isDualXmlTab = isDualXmlTab;
        getStyleClass().add("editor-container");
        VBox.setVgrow(this, Priority.ALWAYS);

        // --- HEADER ---
        VBox header = new VBox();
        header.getStyleClass().add("editor-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(8);

        VBox titleArea = new VBox();
        titleLabel = new Label(title);
        titleLabel.getStyleClass().add("editor-header-title");
        subtitleLabel = new Label("No file loaded");
        subtitleLabel.getStyleClass().add("editor-header-subtitle");
        titleArea.getChildren().addAll(titleLabel, subtitleLabel);

        // Header Actions
        actionsContainer = new HBox();
        actionsContainer.setSpacing(6);
        actionsContainer.setAlignment(Pos.CENTER_LEFT);

        // SVGs for Feather/Lucide Icons
        String loadSvg = "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4 M12 3v12 M8 11l4 4 4-4";
        String saveSvg = "M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z M17 21v-8H7v8 M7 3v5h8";
        String formatSvg = "M16 18l6-6-6-6 M8 6l-6 6 6 6";
        String clearSvg = "M3 6h18 M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6 M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2";
        String copySvg = "M9 15H5a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h6a2 2 0 0 1 2 2v4 M9 9h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H9a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2z";
        String mapSvg = "M1 6v16l7-4 8 4 7-4V2l-7 4-8-4-7 4z M8 2v16 M16 6v16";

        if (!readOnly) {
            Button loadBtn = createIconButton(loadSvg, "Load File (Import)", false);
            loadBtn.setOnAction(e -> browseAndOpenFile());

            Button saveBtn = createIconButton(saveSvg, "Save File", false);
            saveBtn.setOnAction(e -> saveFile());

            // Save As — always opens a file picker regardless of current file
            String saveAsSvg = "M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z M14 2v6h6 M12 18v-6 M9 15h6";
            Button saveAsBtn = createIconButton(saveAsSvg, "Save As... (new file)", false);
            saveAsBtn.setOnAction(e -> saveAs());

            Button formatBtn = createIconButton(formatSvg, "Format XML Content", false);
            formatBtn.setOnAction(e -> formatXmlContent());

            Button clearBtn = createIconButton(clearSvg, "Clear Editor", false);
            clearBtn.setOnAction(e -> clear());

            actionsContainer.getChildren().addAll(loadBtn, saveBtn, saveAsBtn, formatBtn, clearBtn);

            if ("XSLT Transformation (XML)".equals(title) || "Transform Script / Template".equals(title)) {
                mapBtn = createIconButton(mapSvg, "Visual Map Diagram", true);
                mapBtn.setOnAction(e -> {
                    String text = getText();
                    if (isXsltContent(text)) {
                        com.playground.service.XsltVisualizer.showMap(text);
                    } else {
                        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                        alert.setTitle("Invalid Mapping Type");
                        alert.setHeaderText(null);
                        alert.setContentText("The loaded content is not an XSLT mapping. Visual map diagram is only supported for XSLT.");
                        alert.showAndWait();
                    }
                });
                actionsContainer.getChildren().add(mapBtn);
            }
        } else {
            Button formatBtn = createIconButton(formatSvg, "Format XML Content", false);
            formatBtn.setOnAction(e -> formatXmlContent());

            Button copyBtn = createIconButton(copySvg, "Copy to Clipboard", true);
            copyBtn.setOnAction(e -> copyToClipboard());

            actionsContainer.getChildren().addAll(formatBtn, copyBtn);
        }

        header.getChildren().addAll(titleArea, actionsContainer);

        // --- FOOTER ---
        HBox footer = new HBox();
        footer.getStyleClass().add("status-bar");
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(4, 12, 4, 12));

        infoLabel = new Label("0 chars");
        infoLabel.getStyleClass().add("label-muted");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        caretLabel = new Label("Ln 1, Col 1");
        caretLabel.getStyleClass().add("label-muted");

        footer.getChildren().addAll(infoLabel, spacer, caretLabel);

        // --- CODE AREA LAYOUT ---
        if (isDualMtTab) {
            rawMtArea = configureCodeArea(new CodeArea(), false);
            VirtualizedScrollPane<CodeArea> rawScroll = new VirtualizedScrollPane<>(rawMtArea);
            rawScroll.getStyleClass().add("virtualized-scroll-pane");

            parsedXmlArea = configureCodeArea(new CodeArea(), true);
            VirtualizedScrollPane<CodeArea> parsedScroll = new VirtualizedScrollPane<>(parsedXmlArea);
            parsedScroll.getStyleClass().add("virtualized-scroll-pane");

            mtTabPane = new TabPane();
            mtTabPane.getStyleClass().add("editor-tab-pane");
            Tab rawTab = new Tab("Raw MT FIN", rawScroll);
            rawTab.setClosable(false);
            Tab xmlTab = new Tab("Parsed XML", parsedScroll);
            xmlTab.setClosable(false);
            mtTabPane.getTabs().addAll(rawTab, xmlTab);
            VBox.setVgrow(mtTabPane, Priority.ALWAYS);

            // MT highlighting — subscribe fires on FX thread so getText() is safe here;
            // computation is offloaded to the daemon executor pool.
            rawMtArea.multiPlainChanges()
                .successionEnds(Duration.ofMillis(80))
                .subscribe(ignore -> {
                    final String snapshot = rawMtArea.getText();  // FX thread — safe
                    highlightExecutor.submit(() -> {
                        StyleSpans<Collection<String>> spans = computeMtHighlighting(snapshot);
                        Platform.runLater(() -> safeApplySpans(rawMtArea, spans));
                    });
                });

            rawMtArea.textProperty().addListener((obs, oldText, newText) -> {
                if (mtTabPane.getSelectionModel().getSelectedIndex() == 0) {
                    infoLabel.setText(newText.length() + " chars | " + newText.split("\n", -1).length + " lines");
                }
                if (newText != null && !newText.trim().isEmpty()) {
                    try {
                        com.prowidesoftware.swift.model.mt.AbstractMT mt = com.prowidesoftware.swift.model.mt.AbstractMT.parse(newText);
                        if (mt != null && mt.xml() != null) {
                            parsedXmlArea.replaceText(formatXml(mt.xml()));
                        } else {
                            parsedXmlArea.replaceText("Failed to parse SWIFT MT message.");
                        }
                    } catch (Exception e) {
                        parsedXmlArea.replaceText("PARSING ERROR:\n\n" + e.getMessage());
                    }
                } else {
                    parsedXmlArea.replaceText("");
                }
            });

            parsedXmlArea.textProperty().addListener((obs, oldText, newText) -> {
                if (mtTabPane.getSelectionModel().getSelectedIndex() == 1) {
                    infoLabel.setText(newText.length() + " chars | " + newText.split("\n", -1).length + " lines");
                }
            });

            subscribeXmlHighlighting(parsedXmlArea);

            rawMtArea.caretPositionProperty().addListener((obs, o, n) -> updateCaretPos(rawMtArea, n.intValue()));
            parsedXmlArea.caretPositionProperty().addListener((obs, o, n) -> updateCaretPos(parsedXmlArea, n.intValue()));

            // Re-apply highlighting when switching tabs (CodeArea can lose style spans on visibility change)
            mtTabPane.getSelectionModel().selectedIndexProperty().addListener((obs, o, n) -> {
                if (n.intValue() == 0) {
                    String t = rawMtArea.getText();
                    if (!t.isEmpty()) applyHighlightingFor(rawMtArea, t, "mt");
                    infoLabel.setText(t.length() + " chars | " + t.split("\n", -1).length + " lines");
                } else {
                    String t = parsedXmlArea.getText();
                    if (!t.isEmpty()) applyHighlightingFor(parsedXmlArea, t, "xml");
                    infoLabel.setText(t.length() + " chars | " + t.split("\n", -1).length + " lines");
                }
            });

            getChildren().addAll(header, mtTabPane, footer);
            this.codeArea = rawMtArea;

        } else if (isDualXmlTab) {
            originalXmlArea = configureCodeArea(new CodeArea(), false);
            VirtualizedScrollPane<CodeArea> origScroll = new VirtualizedScrollPane<>(originalXmlArea);
            origScroll.getStyleClass().add("virtualized-scroll-pane");

            truncatedXmlArea = configureCodeArea(new CodeArea(), false);
            VirtualizedScrollPane<CodeArea> truncScroll = new VirtualizedScrollPane<>(truncatedXmlArea);
            truncScroll.getStyleClass().add("virtualized-scroll-pane");

            xmlTabPane = new TabPane();
            xmlTabPane.getStyleClass().add("editor-tab-pane");
            Tab origTab = new Tab("Original MX", origScroll);
            origTab.setClosable(false);
            Tab truncTab = new Tab("Truncated MX", truncScroll);
            truncTab.setClosable(false);
            xmlTabPane.getTabs().addAll(origTab, truncTab);
            VBox.setVgrow(xmlTabPane, Priority.ALWAYS);

            subscribeXmlHighlighting(originalXmlArea);
            subscribeXmlHighlighting(truncatedXmlArea);

            originalXmlArea.textProperty().addListener((obs, o, n) -> {
                if (xmlTabPane.getSelectionModel().getSelectedIndex() == 0)
                    infoLabel.setText(n.length() + " chars | " + n.split("\n", -1).length + " lines");
            });
            truncatedXmlArea.textProperty().addListener((obs, o, n) -> {
                if (xmlTabPane.getSelectionModel().getSelectedIndex() == 1)
                    infoLabel.setText(n.length() + " chars | " + n.split("\n", -1).length + " lines");
            });

            // Update status bar when user SWITCHES tabs (text doesn't change, so text listeners alone are not enough)
            xmlTabPane.getSelectionModel().selectedIndexProperty().addListener((obs, o, n) -> {
                CodeArea active = (n.intValue() == 0) ? originalXmlArea : truncatedXmlArea;
                String text = active.getText();
                infoLabel.setText(text.length() + " chars | " + text.split("\n", -1).length + " lines");
                updateCaretPos(active, active.getCaretPosition());
            });

            originalXmlArea.caretPositionProperty().addListener((obs, o, n) -> updateCaretPos(originalXmlArea, n.intValue()));
            truncatedXmlArea.caretPositionProperty().addListener((obs, o, n) -> updateCaretPos(truncatedXmlArea, n.intValue()));

            getChildren().addAll(header, xmlTabPane, footer);
            this.codeArea = originalXmlArea;

        } else {
            codeArea = configureCodeArea(new CodeArea(), readOnly);
            VirtualizedScrollPane<CodeArea> scrollPane = new VirtualizedScrollPane<>(codeArea);
            scrollPane.getStyleClass().add("virtualized-scroll-pane");
            VBox.setVgrow(scrollPane, Priority.ALWAYS);

            codeArea.textProperty().addListener((obs, oldText, newText) -> {
                infoLabel.setText(newText.length() + " chars | " + newText.split("\n", -1).length + " lines");
                if (readOnly) {
                    String trimmed = newText.trim();
                    currentMode = (trimmed.startsWith("{") || (trimmed.contains("\n:") && trimmed.contains("\n-}"))) ? "mt" : "xml";
                }
                if (mapBtn != null) {
                    mapBtn.setDisable(!isXsltContent(newText));
                }
            });

            if ("xml".equals(currentMode)) {
                subscribeXmlHighlighting(codeArea);
            } else {
                subscribeMtHighlighting(codeArea);
            }

            codeArea.caretPositionProperty().addListener((obs, o, n) -> updateCaretPos(codeArea, n.intValue()));
            getChildren().addAll(header, scrollPane, footer);
        }
    }

    /** Shared CodeArea factory — applies consistent VS Code styling and line numbers. */
    private CodeArea configureCodeArea(CodeArea area, boolean editorReadOnly) {
        area.getStyleClass().add("code-area");
        area.setEditable(!editorReadOnly);
        area.setParagraphGraphicFactory(LineNumberFactory.get(area));
        // VS Code-style tab size
        area.setStyle("-fx-tab-size: 2;");

        javafx.scene.control.ContextMenu contextMenu = new javafx.scene.control.ContextMenu();
        javafx.scene.control.MenuItem copyItem = new javafx.scene.control.MenuItem("Copy");
        copyItem.setOnAction(e -> area.copy());
        javafx.scene.control.MenuItem selectAllItem = new javafx.scene.control.MenuItem("Select All");
        selectAllItem.setOnAction(e -> area.selectAll());

        if (!editorReadOnly) {
            javafx.scene.control.MenuItem cutItem = new javafx.scene.control.MenuItem("Cut");
            cutItem.setOnAction(e -> area.cut());
            javafx.scene.control.MenuItem pasteItem = new javafx.scene.control.MenuItem("Paste");
            pasteItem.setOnAction(e -> area.paste());
            contextMenu.getItems().addAll(cutItem, copyItem, pasteItem, new javafx.scene.control.SeparatorMenuItem(), selectAllItem);
        } else {
            contextMenu.getItems().addAll(copyItem, new javafx.scene.control.SeparatorMenuItem(), selectAllItem);
        }
        area.setContextMenu(contextMenu);

        return area;
    }

    /**
     * Builds a JavaFX Task that computes syntax highlighting off the FX thread.
     * Used by supplyTask so RichTextFX can manage cancellation automatically.
     */
    private javafx.concurrent.Task<StyleSpans<Collection<String>>> buildHighlightTask(
            String text, String mode) {
        javafx.concurrent.Task<StyleSpans<Collection<String>>> task =
                new javafx.concurrent.Task<>() {
            @Override
            protected StyleSpans<Collection<String>> call() {
                return "mt".equals(mode)
                        ? computeMtHighlighting(text)
                        : computeXmlHighlighting(text);
            }
        };
        highlightExecutor.submit(task);   // kick off execution on our daemon pool
        return task;
    }

    /**
     * Subscribes async XML syntax highlighting.
     * The subscribe callback fires on the FX thread, so getText() is safe.
     * The actual span computation is offloaded to the daemon executor.
     * safeApplySpans guards against the rare case where text changed during computation.
     */
    private void subscribeXmlHighlighting(CodeArea area) {
        area.multiPlainChanges()
            .successionEnds(Duration.ofMillis(80))
            .subscribe(ignore -> {
                final String snapshot = area.getText();  // FX thread — safe
                highlightExecutor.submit(() -> {
                    StyleSpans<Collection<String>> spans = computeXmlHighlighting(snapshot);
                    Platform.runLater(() -> safeApplySpans(area, spans));
                });
            });
    }

    /** Same pattern for SWIFT MT FIN highlighting. */
    private void subscribeMtHighlighting(CodeArea area) {
        area.multiPlainChanges()
            .successionEnds(Duration.ofMillis(80))
            .subscribe(ignore -> {
                final String snapshot = area.getText();  // FX thread — safe
                highlightExecutor.submit(() -> {
                    StyleSpans<Collection<String>> spans = computeMtHighlighting(snapshot);
                    Platform.runLater(() -> safeApplySpans(area, spans));
                });
            });
    }

    /**
     * Applies StyleSpans on the FX thread, guarding against length mismatch.
     * If mismatch (rare race), recomputes from current text using the correct mode
     * (XML for parsedXml/output areas, MT for rawMtArea).
     */
    private void safeApplySpans(CodeArea area, StyleSpans<Collection<String>> spans) {
        try {
            if (spans.length() == area.getLength()) {
                area.setStyleSpans(0, spans);
            } else {
                // Rare race: text changed while computing — recompute from current text
                String current = area.getText();
                if (!current.isEmpty()) {
                    // Determine mode by checking if this is the rawMtArea
                    boolean isMt = (area == rawMtArea);
                    StyleSpans<Collection<String>> fresh = isMt
                            ? computeMtHighlighting(current)
                            : computeXmlHighlighting(current);
                    if (fresh.length() == area.getLength()) {
                        area.setStyleSpans(0, fresh);
                    }
                }
            }
        } catch (Exception ignored) { }
    }

    private void updateCaretPos(CodeArea area, int caretPos) {
        String text = area.getText();
        int line = 1;
        int col = 1;
        for (int i = 0; i < caretPos && i < text.length(); i++) {
            if (text.charAt(i) == '\n') {
                line++;
                col = 1;
            } else {
                col++;
            }
        }
        caretLabel.setText("Ln " + line + ", Col " + col);
    }

    public void addHeaderAction(Button button) {
        if (actionsContainer != null) {
            actionsContainer.getChildren().add(0, button);
        }
    }

    public Button createIconButton(String svgPathContent, String tooltipText, boolean isPrimary) {
        Button button = new Button();
        button.getStyleClass().clear();
        button.getStyleClass().add("button");
        if (isPrimary) {
            button.getStyleClass().add("button-primary");
        } else {
            button.getStyleClass().add("button-secondary");
        }
        
        button.setPadding(new Insets(6, 8, 6, 8));

        SVGPath icon = new SVGPath();
        icon.setContent(svgPathContent);
        icon.setFill(javafx.scene.paint.Color.TRANSPARENT);
        
        String defaultColor = isPrimary ? "#ffffff" : "#94a3b8";
        String hoverColor = "#ffffff";
        
        icon.setStroke(javafx.scene.paint.Color.web(defaultColor));
        icon.setStrokeWidth(1.6);
        icon.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        icon.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);

        button.setGraphic(icon);

        button.hoverProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                icon.setStroke(javafx.scene.paint.Color.web(hoverColor));
            } else {
                icon.setStroke(javafx.scene.paint.Color.web(defaultColor));
            }
        });

        Tooltip tooltip = new Tooltip(tooltipText);
        tooltip.setShowDelay(javafx.util.Duration.millis(150));
        Tooltip.install(button, tooltip);

        return button;
    }

    public String getText() {
        return codeArea.getText();
    }

    private boolean isXsltContent(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        return text.contains("<xsl:stylesheet") || text.contains("<xsl:transform");
    }

    /**
     * For transformations:
     * - MT mode: returns Prowide-parsed XML
     * - Enrichment (dual XML) mode: returns combined <envelope> wrapping both tabs
     * - Standard mode: returns raw text
     */
    public String getTransformInput() {
        if (isDualMtTab && parsedXmlArea != null) {
            return parsedXmlArea.getText();
        }
        if (isDualXmlTab) {
            return getCombinedEnrichmentInput();
        }
        return getText();
    }

    /**
     * Wraps Original and Truncated XML tabs into a single envelope for XSLT processing.
     * The XSLT can then address /envelope/original/* and /envelope/truncated/*
     */
    public String getCombinedEnrichmentInput() {
        String orig = originalXmlArea != null ? originalXmlArea.getText().trim() : "";
        String trunc = truncatedXmlArea != null ? truncatedXmlArea.getText().trim() : "";
        // Strip XML declaration from inner docs before embedding
        orig = orig.replaceAll("<\\?xml[^?]*\\?>", "").trim();
        trunc = trunc.replaceAll("<\\?xml[^?]*\\?>", "").trim();
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<envelope>\n"
                + "<original>\n" + orig + "\n</original>\n"
                + "<truncated>\n" + trunc + "\n</truncated>\n"
                + "</envelope>";
    }

    /** Returns the raw text of the Original XML tab (Enrichment mode). */
    public String getOriginalXml() {
        return originalXmlArea != null ? originalXmlArea.getText() : "";
    }

    /** Returns the raw text of the Truncated XML tab (Enrichment mode). */
    public String getTruncatedXml() {
        return truncatedXmlArea != null ? truncatedXmlArea.getText() : "";
    }

    /** Loads a file into the Truncated XML tab (Enrichment mode). */
    public void loadTruncatedFile(File file) {
        if (!isDualXmlTab || truncatedXmlArea == null) return;
        try {
            String content = Files.readString(file.toPath());
            truncatedXmlArea.replaceText(content);
            // Immediately colour the newly loaded content
            applyHighlightingFor(truncatedXmlArea, content, "xml");
            this.truncatedFile = file;
            subtitleLabel.setText(currentFile != null ? currentFile.getName() + " | " + file.getName() : file.getName());
        } catch (IOException e) {
            subtitleLabel.setText("Error loading truncated: " + e.getMessage());
        }
    }

    public void setText(String text) {
        codeArea.replaceText(text);
    }

    public void setFile(File file) {
        this.currentFile = file;
        if (file != null) {
            subtitleLabel.setText(file.getName());
            subtitleLabel.getStyleClass().remove("label-muted");
        } else {
            subtitleLabel.setText("No file loaded");
            subtitleLabel.getStyleClass().add("label-muted");
        }
    }

    public File getCurrentFile() {
        return currentFile;
    }

    public void loadFile(File file) {
        try {
            String content = Files.readString(file.toPath());

            String nameLower = file.getName().toLowerCase();
            if (nameLower.endsWith(".xml") || nameLower.endsWith(".xslt") || nameLower.endsWith(".xsl")) {
                currentMode = "xml";
            } else if (nameLower.endsWith(".txt") || nameLower.endsWith(".mt") || content.trim().startsWith("{1:")) {
                currentMode = "mt";
            } else {
                currentMode = "xml";
            }

            setText(content);
            setFile(file);

            // For dual-MT tab: select the raw tab first, THEN apply highlighting.
            // JavaFX can clear CodeArea style spans when a tab becomes visible,
            // so the apply must happen AFTER the tab switch.
            if (isDualMtTab && mtTabPane != null) {
                mtTabPane.getSelectionModel().select(0);
                applyHighlightingFor(rawMtArea, content, "mt");
            } else {
                // Standard / Enrichment editor: apply immediately on FX thread.
                applyHighlightingFor(codeArea, content, currentMode);
            }
        } catch (IOException e) {
            subtitleLabel.setText("Error loading: " + e.getMessage());
            subtitleLabel.getStyleClass().add("label-danger");
        }
    }

    private void browseAndOpenFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open SWIFT Message / XSLT File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("XML Files (*.xml, *.mx)", "*.xml", "*.mx"),
                new FileChooser.ExtensionFilter("XSLT Files (*.xslt, *.xsl)", "*.xslt", "*.xsl"),
                new FileChooser.ExtensionFilter("MT Text Files (*.txt, *.mt)", "*.txt", "*.mt")
        );
        File file = fileChooser.showOpenDialog(getScene().getWindow());
        if (file != null) {
            loadFile(file);
        }
    }

    public void saveAs() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save File As");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("XML Files (*.xml)", "*.xml"),
                new FileChooser.ExtensionFilter("XSLT Files (*.xslt, *.xsl)", "*.xslt", "*.xsl"),
                new FileChooser.ExtensionFilter("Groovy Scripts (*.groovy)", "*.groovy"),
                new FileChooser.ExtensionFilter("JSLT Files (*.jslt)", "*.jslt"),
                new FileChooser.ExtensionFilter("Freemarker Templates (*.ftl)", "*.ftl"),
                new FileChooser.ExtensionFilter("MT Text Files (*.mt, *.txt)", "*.mt", "*.txt"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        if (currentFile != null) {
            fileChooser.setInitialFileName(currentFile.getName());
            fileChooser.setInitialDirectory(currentFile.getParentFile());
        }
        File file = fileChooser.showSaveDialog(getScene().getWindow());
        if (file == null) return;
        try {
            Files.writeString(file.toPath(), getText());
            currentFile = file;
            setFile(currentFile);
        } catch (IOException e) {
            subtitleLabel.setText("Save As failed: " + e.getMessage());
        }
    }

    /** Sets the subtitle label to a custom string (e.g. engine badge). */
    public void setSubtitleText(String text) {
        subtitleLabel.setText(text);
    }

    private void saveFile() {
        if (currentFile == null) {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save File As");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("XML Files (*.xml, *.mx)", "*.xml", "*.mx"),
                    new FileChooser.ExtensionFilter("XSLT Files (*.xslt, *.xsl)", "*.xslt", "*.xsl"),
                    new FileChooser.ExtensionFilter("MT Text Files (*.txt, *.mt)", "*.txt", "*.mt"),
                    new FileChooser.ExtensionFilter("All Files", "*.*")
            );
            File file = fileChooser.showSaveDialog(getScene().getWindow());
            if (file == null) return;
            currentFile = file;
        }
        try {
            Files.writeString(currentFile.toPath(), getText());
            setFile(currentFile);
        } catch (IOException e) {
            subtitleLabel.setText("Error saving: " + e.getMessage());
            subtitleLabel.getStyleClass().add("label-danger");
        }
    }

    private void copyToClipboard() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(getText());
        clipboard.setContent(content);
    }

    public void clear() {
        setText("");
        setFile(null);
        if (isDualMtTab && parsedXmlArea != null) {
            parsedXmlArea.replaceText("");
        }
        if (isDualXmlTab) {
            if (originalXmlArea != null) originalXmlArea.replaceText("");
            if (truncatedXmlArea != null) truncatedXmlArea.replaceText("");
        }
    }

    private void formatXmlContent() {
        if (isDualMtTab) {
            return; // Formatting not available on raw MT editor directly
        }
        String input = getText();
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        try {
            setText(formatXml(input));
        } catch (Exception e) {
            // Keep original on format error
        }
    }

    public static String formatXml(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }
        try {
            Source xmlInput = new StreamSource(new StringReader(input));
            StringWriter stringWriter = new StringWriter();
            StreamResult xmlOutput = new StreamResult(stringWriter);
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            try {
                transformerFactory.setAttribute("indent-number", 4);
            } catch (Exception ignored) {
            }
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.transform(xmlInput, xmlOutput);
            return xmlOutput.getWriter().toString();
        } catch (Exception e) {
            return input;
        }
    }

    // Legacy synchronous highlight method kept for one-shot re-highlight after file load
    private void applyHighlightingFor(CodeArea area, String text, String mode) {
        if (text == null || text.isEmpty()) return;
        try {
            StyleSpans<Collection<String>> spans =
                    "mt".equals(mode) ? computeMtHighlighting(text) : computeXmlHighlighting(text);
            // Must be invoked on the JavaFX Application Thread
            if (Platform.isFxApplicationThread()) {
                if (spans.length() == area.getLength()) area.setStyleSpans(0, spans);
            } else {
                final StyleSpans<Collection<String>> fSpans = spans;
                Platform.runLater(() -> {
                    if (fSpans.length() == area.getLength()) area.setStyleSpans(0, fSpans);
                });
            }
        } catch (Exception ignored) { }
    }

    private static StyleSpans<Collection<String>> computeXmlHighlighting(String text) {
        Matcher matcher = XML_PATTERN.matcher(text);
        int lastKwEnd = 0;
        StyleSpansBuilder<Collection<String>> spansBuilder = new StyleSpansBuilder<>();
        
        while (matcher.find()) {
            String styleClass =
                    matcher.group("ELEMENT") != null ? "xml-element" :
                    matcher.group("ATTRNAME") != null ? "xml-attrname" :
                    matcher.group("ATTRVAL") != null ? "xml-attrval" :
                    matcher.group("COMMENT") != null ? "xml-comment" :
                    matcher.group("TAGEND") != null ? "xml-tagend" :
                    matcher.group("DECLARATION") != null ? "xml-declaration" :
                    null;
            
            if (styleClass != null) {
                int gap = matcher.start() - lastKwEnd;
                if (gap > 0) {
                    spansBuilder.add(Collections.emptyList(), gap);
                }
                int matchLen = matcher.end() - matcher.start();
                if (matchLen > 0) {
                    spansBuilder.add(Collections.singleton(styleClass), matchLen);
                }
                lastKwEnd = matcher.end();
            }
        }
        
        int remaining = text.length() - lastKwEnd;
        if (remaining > 0) {
            spansBuilder.add(Collections.emptyList(), remaining);
        }
        
        return spansBuilder.create();
    }

    private static StyleSpans<Collection<String>> computeMtHighlighting(String text) {
        Matcher matcher = MT_PATTERN.matcher(text);
        int lastKwEnd = 0;
        StyleSpansBuilder<Collection<String>> spansBuilder = new StyleSpansBuilder<>();

        while (matcher.find()) {
            String styleClass;
            if      (matcher.group("TRAILER")  != null) styleClass = "mt-trailer";
            else if (matcher.group("BLOCK")    != null) styleClass = "mt-block";
            else if (matcher.group("SUBBLOCK") != null) styleClass = "mt-subblock";
            else if (matcher.group("BLOCKEND") != null) styleClass = "mt-blockend";
            else if (matcher.group("FIELDTAG") != null) styleClass = "mt-field";
            else if (matcher.group("FIELDVAL") != null) styleClass = "mt-value";
            else styleClass = null;

            if (styleClass != null) {
                int gap = matcher.start() - lastKwEnd;
                if (gap > 0) spansBuilder.add(Collections.emptyList(), gap);
                int matchLen = matcher.end() - matcher.start();
                if (matchLen > 0) spansBuilder.add(Collections.singleton(styleClass), matchLen);
                lastKwEnd = matcher.end();
            }
        }

        int remaining = text.length() - lastKwEnd;
        if (remaining > 0) spansBuilder.add(Collections.emptyList(), remaining);

        return spansBuilder.create();
    }
}
