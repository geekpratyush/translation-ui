package com.playground.service;

import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class XsltVisualizer {
    public static String currentContext = "Visual Mapping Diagram";

    public static void showMap(String xslt) {
        String html;
        if (xslt.contains("PACS-FROM-MT103")) {
            html = getDemoDrawflowHtml();
        } else {
            html = getDynamicDrawflowHtml(xslt);
        }

        javafx.application.Platform.runLater(() -> {
            try {
                WebView webView = new WebView();
                webView.getEngine().loadContent(html);
                
                StackPane root = new StackPane(webView);
                root.setStyle("-fx-background-color: #0b0f19;");
                
                Stage stage = new Stage();
                stage.setTitle(currentContext + " - Data Mapper Visualizer");
                stage.setScene(new Scene(root, 1100, 800));
                stage.show();
            } catch (Exception e) {
                System.err.println("Failed to open visualizer: " + e.getMessage());
            }
        });
    }

    private static String escapeJs(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("'", "\\'")
                  .replace("\"", "\\\"")
                  .replace("\n", " ")
                  .replace("\r", "");
    }

    private static String getDynamicDrawflowHtml(String xslt) {
        StringBuilder scripts = new StringBuilder();

        Matcher m = Pattern.compile("<([A-Za-z0-9_:]+)[^>]*>\\s*<xsl:value-of select=\"([^\"]+)\"\\s*/?>").matcher(xslt);
        int id = 1;
        int yOffset = 50;
        
        while (m.find()) {
            String targetNode = m.group(1);
            String xpath = m.group(2);
            
            String cleanSource = xpath.replace("normalize-space(", "").replace(")", "").replace("//tag[name='", "Tag :").replace("']/value", ":").replace("substring-after(", "").replace("substring-before(", "").replace("substring(", "").replace("translate(", "");
            cleanSource = escapeJs(cleanSource);
            if (cleanSource.length() > 25) cleanSource = cleanSource.substring(0, 25) + "...";
            
            targetNode = escapeJs(targetNode);
            
            String functionName = "copy";
            if (xpath.contains("normalize-space")) functionName = "normalize()";
            if (xpath.contains("substring")) functionName = "substring()";
            if (xpath.contains("translate")) functionName = "translate()";
            
            scripts.append(String.format("var s%d = editor.addNode('src%d', 0, 1, 50, %d, 'source-node', {}, '<b>Source:</b><br/>%s');\n", id, id, yOffset, cleanSource));
            scripts.append(String.format("var f%d = editor.addNode('fun%d', 1, 1, 400, %d, 'func-node', {}, '<b>%s</b>');\n", id, id, yOffset, functionName));
            scripts.append(String.format("var t%d = editor.addNode('tgt%d', 1, 0, 750, %d, 'tgt-node', {}, '<b>Target:</b><br/>%s');\n", id, id, yOffset, targetNode));
            
            scripts.append(String.format("editor.addConnection(s%d, f%d, 'output_1', 'input_1');\n", id, id));
            scripts.append(String.format("editor.addConnection(f%d, t%d, 'output_1', 'input_1');\n", id, id));
            
            yOffset += 100;
            id++;
        }

        Matcher mLoop = Pattern.compile("<xsl:for-each select=\"([^\"]+)\">").matcher(xslt);
        while (mLoop.find()) {
            String xpath = mLoop.group(1);
            String cleanSource = xpath;
            cleanSource = escapeJs(cleanSource);
            if (cleanSource.length() > 25) cleanSource = cleanSource.substring(0, 25) + "...";
            
            scripts.append(String.format("var s%d = editor.addNode('src%d', 0, 1, 50, %d, 'source-node', {}, '<b>Source:</b><br/>%s');\n", id, id, yOffset, cleanSource));
            scripts.append(String.format("var f%d = editor.addNode('fun%d', 1, 1, 400, %d, 'loop-node', {}, '<b>Loop:</b><br/>for-each');\n", id, id, yOffset));
            scripts.append(String.format("var t%d = editor.addNode('tgt%d', 1, 0, 750, %d, 'tgt-node', {}, '<b>Target Block</b>');\n", id, id, yOffset));
            
            scripts.append(String.format("editor.addConnection(s%d, f%d, 'output_1', 'input_1');\n", id, id));
            scripts.append(String.format("editor.addConnection(f%d, t%d, 'output_1', 'input_1');\n", id, id));
            
            yOffset += 100;
            id++;
        }

        Matcher mCond = Pattern.compile("<xsl:if test=\"([^\"]+)\">").matcher(xslt);
        while (mCond.find()) {
            String xpath = mCond.group(1);
            String cleanSource = xpath;
            cleanSource = escapeJs(cleanSource);
            if (cleanSource.length() > 25) cleanSource = cleanSource.substring(0, 25) + "...";
            
            scripts.append(String.format("var s%d = editor.addNode('src%d', 0, 1, 50, %d, 'source-node', {}, '<b>Condition:</b><br/>%s');\n", id, id, yOffset, cleanSource));
            scripts.append(String.format("var f%d = editor.addNode('fun%d', 1, 1, 400, %d, 'cond-node', {}, '<b>If Condition</b>');\n", id, id, yOffset));
            scripts.append(String.format("var t%d = editor.addNode('tgt%d', 1, 0, 750, %d, 'tgt-node', {}, '<b>Conditional Block</b>');\n", id, id, yOffset));
            
            scripts.append(String.format("editor.addConnection(s%d, f%d, 'output_1', 'input_1');\n", id, id));
            scripts.append(String.format("editor.addConnection(f%d, t%d, 'output_1', 'input_1');\n", id, id));
            
            yOffset += 100;
            id++;
        }
        
        if (id == 1) {
            return getDemoDrawflowHtml();
        }

        return getDrawflowHtmlTemplate(scripts.toString());
    }

    private static String getDemoDrawflowHtml() {
        String script = 
            "var t20 = editor.addNode('t20', 0, 1, 50, 50, 'source-node', {}, '<b>Tag :20:</b><br/>Sender Ref');\n" +
            "var t121 = editor.addNode('t121', 0, 1, 50, 150, 'source-node', {}, '<b>Tag :121:</b><br/>UETR');\n" +
            "var t32 = editor.addNode('t32', 0, 1, 50, 250, 'source-node', {}, '<b>Tag :32A:</b><br/>Amt');\n" +
            "var t50 = editor.addNode('t50', 0, 1, 50, 350, 'source-node', {}, '<b>Tag :50K:</b><br/>Ordering Cust');\n" +
            "var t59 = editor.addNode('t59', 0, 1, 50, 480, 'source-node', {}, '<b>Tag :59:</b><br/>Beneficiary');\n" +
            "var h1 = editor.addNode('h1', 0, 1, 50, 600, 'hc-node', {}, '<b>Constant:</b><br/>PACS-FROM-MT103');\n" +
            "var h2 = editor.addNode('h2', 0, 1, 50, 700, 'hc-node', {}, '<b>Constant:</b><br/>2026-05-21T11...');\n" +
            "var hc = editor.addNode('hc', 0, 1, 50, 800, 'hc-node', {}, '<b>Constant:</b><br/>EUR');\n" +
            
            "var f1 = editor.addNode('f1', 1, 1, 400, 50, 'func-node', {}, '<b>normalize-space()</b>');\n" +
            "var f2 = editor.addNode('f2', 1, 1, 400, 150, 'func-node', {}, '<b>normalize-space()</b>');\n" +
            "var f3 = editor.addNode('f3', 1, 1, 400, 250, 'func-node', {}, '<b>translate()</b><br/>, to .');\n" +
            "var f4 = editor.addNode('f4', 1, 1, 400, 350, 'func-node', {}, '<b>extract name</b>');\n" +
            "var f5 = editor.addNode('f5', 1, 1, 400, 420, 'func-node', {}, '<b>extract IBAN</b>');\n" +
            "var f6 = editor.addNode('f6', 1, 1, 400, 480, 'func-node', {}, '<b>extract name</b>');\n" +
            "var f7 = editor.addNode('f7', 1, 1, 400, 550, 'func-node', {}, '<b>extract IBAN</b>');\n" +
            
            "var mx1 = editor.addNode('mx1', 1, 0, 750, 50, 'tgt-node', {}, '<b>EndToEndId</b>');\n" +
            "var mx2 = editor.addNode('mx2', 1, 0, 750, 150, 'tgt-node', {}, '<b>UETR</b>');\n" +
            "var mx3 = editor.addNode('mx3', 1, 0, 750, 250, 'tgt-node', {}, '<b>IntrBkSttlmAmt</b>');\n" +
            "var mx4 = editor.addNode('mx4', 1, 0, 750, 350, 'tgt-node', {}, '<b>Dbtr/Nm</b>');\n" +
            "var mx5 = editor.addNode('mx5', 1, 0, 750, 420, 'tgt-node', {}, '<b>DbtrAcct/IBAN</b>');\n" +
            "var mx6 = editor.addNode('mx6', 1, 0, 750, 480, 'tgt-node', {}, '<b>Cdtr/Nm</b>');\n" +
            "var mx7 = editor.addNode('mx7', 1, 0, 750, 550, 'tgt-node', {}, '<b>CdtrAcct/IBAN</b>');\n" +
            "var mx8 = editor.addNode('mx8', 1, 0, 750, 600, 'tgt-node', {}, '<b>GrpHdr/MsgId</b>');\n" +
            "var mx9 = editor.addNode('mx9', 1, 0, 750, 700, 'tgt-node', {}, '<b>GrpHdr/CreDtTm</b>');\n" +
            "var mx10 = editor.addNode('mx10', 1, 0, 750, 800, 'tgt-node', {}, '<b>@Ccy</b>');\n" +
            
            "editor.addConnection(t20, f1, 'output_1', 'input_1');\n" +
            "editor.addConnection(f1, mx1, 'output_1', 'input_1');\n" +
            "editor.addConnection(t121, f2, 'output_1', 'input_1');\n" +
            "editor.addConnection(f2, mx2, 'output_1', 'input_1');\n" +
            "editor.addConnection(t32, f3, 'output_1', 'input_1');\n" +
            "editor.addConnection(f3, mx3, 'output_1', 'input_1');\n" +
            "editor.addConnection(t50, f4, 'output_1', 'input_1');\n" +
            "editor.addConnection(f4, mx4, 'output_1', 'input_1');\n" +
            "editor.addConnection(t50, f5, 'output_1', 'input_1');\n" +
            "editor.addConnection(f5, mx5, 'output_1', 'input_1');\n" +
            "editor.addConnection(t59, f6, 'output_1', 'input_1');\n" +
            "editor.addConnection(f6, mx6, 'output_1', 'input_1');\n" +
            "editor.addConnection(t59, f7, 'output_1', 'input_1');\n" +
            "editor.addConnection(f7, mx7, 'output_1', 'input_1');\n" +
            "editor.addConnection(h1, mx8, 'output_1', 'input_1');\n" +
            "editor.addConnection(h2, mx9, 'output_1', 'input_1');\n" +
            "editor.addConnection(hc, mx10, 'output_1', 'input_1');\n";
            
        return getDrawflowHtmlTemplate(script);
    }

    private static String getDrawflowHtmlTemplate(String drawflowScript) {
        return "<!DOCTYPE html>\n" +
            "<html>\n" +
            "<head>\n" +
            "  <link rel=\"stylesheet\" href=\"https://cdn.jsdelivr.net/gh/jerosoler/Drawflow/dist/drawflow.min.css\">\n" +
            "  <script src=\"https://cdn.jsdelivr.net/gh/jerosoler/Drawflow/dist/drawflow.min.js\"></script>\n" +
            "  <link href=\"https://fonts.googleapis.com/css2?family=Inter:wght@400;600&display=swap\" rel=\"stylesheet\">\n" +
            "  <style>\n" +
            "    body { background-color: #0b0f19; color: #f8fafc; font-family: 'Inter', sans-serif; margin: 0; overflow: auto; }\n" +
            "    #header { padding: 15px; text-align: center; background: #0f172a; border-bottom: 1px solid #1e293b; position: fixed; top: 0; width: 100%; z-index: 100; box-sizing: border-box; }\n" +
            "    h2 { margin: 0 0 5px 0; font-weight: 600; font-size: 20px; }\n" +
            "    .context-title { color: #94a3b8; font-weight: 400; font-size: 14px; }\n" +
            "    #drawflow { width: 3000px; height: 2000px; position: relative; top: 60px; }\n" +
            "    .drawflow { background: #0b0f19; background-size: 25px 25px; background-image: linear-gradient(to right, #1e293b 1px, transparent 1px), linear-gradient(to bottom, #1e293b 1px, transparent 1px); }\n" +
            "    .drawflow-node { background: #1e293b; color: #f8fafc; border: 1px solid #334155; border-radius: 8px; box-shadow: 0 4px 6px rgba(0,0,0,0.3); padding: 15px; width: auto; min-width: 150px; text-align: center; }\n" +
            "    .drawflow-node:hover { border: 1px solid #3b82f6; cursor: grab; }\n" +
            "    .drawflow-node.selected { border: 2px solid #3b82f6; background: #1e293b; }\n" +
            "    .drawflow-node .input, .drawflow-node .output { background: #334155; border: 2px solid #0f172a; width: 16px; height: 16px; border-radius: 50%; }\n" +
            "    .drawflow-node .input:hover, .drawflow-node .output:hover { background: #3b82f6; }\n" +
            "    .drawflow-node.source-node { background: linear-gradient(135deg, #f59e0b, #d97706); border-color: #b45309; }\n" +
            "    .drawflow-node.func-node { background: linear-gradient(135deg, #10b981, #059669); border-color: #047857; border-radius: 20px; }\n" +
            "    .drawflow-node.tgt-node { background: linear-gradient(135deg, #3b82f6, #2563eb); border-color: #1d4ed8; }\n" +
            "    .drawflow-node.loop-node { background: linear-gradient(135deg, #8b5cf6, #6d28d9); border-color: #4c1d95; border-radius: 20px; }\n" +
            "    .drawflow-node.cond-node { background: linear-gradient(135deg, #ef4444, #b91c1c); border-color: #7f1d1d; border-radius: 20px; }\n" +
            "    .drawflow-node.hc-node { background: #475569; border: 1px dashed #94a3b8; }\n" +
            "    .drawflow .connection .main-path { stroke: #64748b; stroke-width: 3px; }\n" +
            "    .drawflow .connection .main-path:hover { stroke: #94a3b8; }\n" +
            "    .drawflow-node b { color: white; display:block; margin-bottom: 5px; font-size: 14px; }\n" +
            "  </style>\n" +
            "</head>\n" +
            "<body>\n" +
            "  <div id=\"header\">\n" +
            "    <h2>Data Mapper Visualizer</h2>\n" +
            "    <div class=\"context-title\">" + currentContext + "</div>\n" +
            "  </div>\n" +
            "  <div id=\"drawflow\"></div>\n" +
            "  <script>\n" +
            "    var id = document.getElementById('drawflow');\n" +
            "    const editor = new Drawflow(id);\n" +
            "    editor.reroute = true;\n" +
            "    editor.start();\n" +
            "    // editor.translate(0, 80);\n" + 
            drawflowScript +
            "  </script>\n" +
            "</body>\n" +
            "</html>";
    }
}
