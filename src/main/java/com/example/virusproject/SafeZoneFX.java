package com.example.virusproject;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class SafeZoneFX extends Application {

    private List<String> alertLog = new ArrayList<>();
    private ListView<HBox> listView = new ListView<>();

    // ---------- Data Ingestion (simulated) ----------
    private List<String> ingestTweets() {
        return Arrays.asList(
                "Heavy rain flooding in Chennai",
                "Earthquake tremors felt in Delhi",
                "Cyclone warning issued near Odisha",
                "People panic due to sudden floods in Mumbai"
        );
    }

    private List<String> ingestSensors() {
        return Arrays.asList(
                "Sensor: Water level rising in Kolkata",
                "Sensor: Seismic activity detected near Assam"
        );
    }

    private List<String> ingestAPIs() {
        return Arrays.asList(
                "API: Cyclone forecast near Andhra Pradesh",
                "API: No abnormal activity detected"
        );
    }

    // ---------- Classification ----------
    private DisasterReport classifyReport(String text) {
        text = text.toLowerCase();

        double riskScore = 0.0;
        String type = "UNKNOWN";

        // Keywords
        String[] flood = {"flood", "rain", "waterlogging", "storm surge"};
        String[] earthquake = {"earthquake", "tremor", "richter"};
        String[] cyclone = {"cyclone", "hurricane", "typhoon", "tornado"};

        // Panic words (boost severity)
        String[] panic = {"panic", "danger", "help", "emergency"};

        if (containsKeyword(text, flood)) { type = "FLOOD"; riskScore += 0.7; }
        if (containsKeyword(text, earthquake)) { type = "EARTHQUAKE"; riskScore += 0.8; }
        if (containsKeyword(text, cyclone)) { type = "CYCLONE"; riskScore += 0.9; }
        if (containsKeyword(text, panic)) { riskScore += 0.4; }

        String severity = "LOW";
        boolean alert = false;

        if (riskScore >= 0.9) { severity = "CRITICAL"; alert = true; }
        else if (riskScore >= 0.7) { severity = "HIGH"; alert = true; }
        else if (riskScore >= 0.4) { severity = "MODERATE"; }

        String location = extractLocation(text);

        return new DisasterReport(type, location, riskScore, severity, alert, text);
    }

    private boolean containsKeyword(String text, String[] words) {
        for (String w : words) {
            if (text.contains(w)) return true;
        }
        return false;
    }

    // ---------- Improved Location Extraction ----------
    private String extractLocation(String text) {
        String[] words = text.split("\\s+");

        // Keywords that usually precede a location
        String[] locationIndicators = {"in", "near", "at", "around", "from"};

        for (int i = 0; i < words.length - 1; i++) {
            for (String indicator : locationIndicators) {
                if (words[i].equalsIgnoreCase(indicator)) {
                    // Take the word after the indicator
                    String candidate = words[i + 1].replaceAll("[^a-zA-Z]", "");
                    if (!candidate.isEmpty()) {
                        // Capitalize for display
                        return Character.toUpperCase(candidate.charAt(0)) + candidate.substring(1);
                    }
                }
            }
        }

        // Fallback: Capitalized words
        for (String word : words) {
            if (word.length() > 0 && Character.isUpperCase(word.charAt(0))) {
                return word.replaceAll("[^a-zA-Z]", "");
            }
        }

        return "Unknown";
    }

    // ---------- GUI ----------
    @Override
    public void start(Stage stage) {
        TextField input = new TextField();
        input.setPromptText("Enter report manually...");
        Button classifyBtn = new Button("Classify Report");
        Button ingestBtn = new Button("Ingest Data");
        Button exportBtn = new Button("Export Alerts");

        classifyBtn.setOnAction(e -> {
            DisasterReport report = classifyReport(input.getText());
            displayReport(report);
            if (report.alertRequired) {
                showPopupAlert(report);
                sendStubNotification(report);
            }
            alertLog.add(report.toLogString());
        });

        ingestBtn.setOnAction(e -> {
            List<String> allData = new ArrayList<>();
            allData.addAll(ingestTweets());
            allData.addAll(ingestSensors());
            allData.addAll(ingestAPIs());

            for (String data : allData) {
                DisasterReport report = classifyReport(data);
                displayReport(report);
                if (report.alertRequired) {
                    showPopupAlert(report);
                    sendStubNotification(report);
                }
                alertLog.add(report.toLogString());
            }
        });

        exportBtn.setOnAction(e -> exportAlerts());

        VBox root = new VBox(10, input, classifyBtn, ingestBtn, listView, exportBtn);
        Scene scene = new Scene(root, 700, 500);
        stage.setScene(scene);
        stage.setTitle("Disaster Detection & Alerting System");
        stage.show();
    }

    // ---------- Display ----------
    private void displayReport(DisasterReport report) {
        Text text = new Text(report.toString());
        text.setFill(getColor(report.severityLevel));
        HBox row = new HBox(text);
        listView.getItems().add(row);
    }

    private Color getColor(String severity) {
        return switch (severity) {
            case "CRITICAL" -> Color.RED;
            case "HIGH" -> Color.ORANGE;
            case "MODERATE" -> Color.GOLD;
            default -> Color.GREEN;
        };
    }

    // ---------- Alerts ----------
    private void showPopupAlert(DisasterReport report) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Disaster Alert!");
        alert.setHeaderText("Immediate Action Required");
        alert.setContentText(report.toString());
        alert.show();
    }

    private void sendStubNotification(DisasterReport report) {
        System.out.println("Sending alert to agencies: " + report.toString());
    }

    // ---------- Export ----------
    private void exportAlerts() {
        try (FileWriter writer = new FileWriter("alerts.txt")) {
            for (String alert : alertLog) {
                writer.write(alert + "\n\n");
            }
            System.out.println("Alerts exported to alerts.txt");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------- Report Class ----------
    static class DisasterReport {
        String type;
        String location;
        double riskScore;
        String severityLevel;
        boolean alertRequired;
        String rawText;

        DisasterReport(String type, String location, double riskScore, String severityLevel, boolean alertRequired, String rawText) {
            this.type = type;
            this.location = location;
            this.riskScore = riskScore;
            this.severityLevel = severityLevel;
            this.alertRequired = alertRequired;
            this.rawText = rawText;
        }

        @Override
        public String toString() {
            return "Report: " + rawText + "\n" +
                    "Detected Disaster Type: " + type + "\n" +
                    "Location: " + location + "\n" +
                    "Risk Score: " + String.format("%.2f", riskScore) + "\n" +
                    "Severity Level: " + severityLevel + "\n" +
                    (alertRequired ? "Alert Required!" : "No alert required.");
        }

        public String toLogString() {
            return toString();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
