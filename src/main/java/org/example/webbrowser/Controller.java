package org.example.webbrowser;

import javafx.beans.Observable;
import javafx.collections.ObservableList;
import javafx.concurrent.Worker;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebHistory;
import javafx.scene.web.WebView;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;
import java.util.ResourceBundle;

public class Controller implements Initializable {

    @FXML
    private WebView webView;

    @FXML
    private TextField textField;

    @FXML
    private WebEngine webEngine;

    @FXML
    private Button homeBtn;

    @FXML
    private Button loadBtn;

    @FXML
    private Button forwardBtn;

    @FXML
    private Button backBtn;

    @FXML
    private Button reloadBtn;


    @FXML
    private Button devModeBtn;

    private String homePage;
    private WebHistory history;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        homePage = "https://www.google.com";
        reloadBtn.setGraphic(new FontIcon(FontAwesomeSolid.SYNC));
        loadBtn.setGraphic(new FontIcon(FontAwesomeSolid.SEARCH));
        homeBtn.setGraphic(new FontIcon(FontAwesomeSolid.HOME));
        forwardBtn.setGraphic(new FontIcon(FontAwesomeSolid.ARROW_RIGHT));
        backBtn.setGraphic(new FontIcon(FontAwesomeSolid.ARROW_LEFT));
        devModeBtn.setGraphic(new FontIcon(FontAwesomeSolid.CODE));
        webEngine = webView.getEngine();
        webEngine.setJavaScriptEnabled(true);
        webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                webEngine.executeScript("alert('Page loaded successfully!');");
            }
        });
        homePage();
    }

    @FXML
    void loadPage() {
        String input = textField.getText().trim();

        if (input.isEmpty()) return;

        if (input.matches("^(https?://).*")) {
            webEngine.load(input);
            return;
        }

        if (input.matches("^(localhost|127(?:\\.[0-9]{1,3}){3})(:\\d+)?(/.*)?$")) {
            webEngine.load("http://" + input);
            return;
        }

        if (input.matches("^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(/.*)?$")) {
            webEngine.load("http://" + input);
            return;
        }

        String search = input.replace(" ", "+");
        webEngine.load("https://www.google.com/search?q=" + search);
    }

    @FXML
    void homePage() {
        textField.setText(homePage);
        webEngine.load(homePage);
    }

    @FXML
    void reloadPage() {
        webEngine.reload();
    }

    @FXML
    void back() {
        history = webEngine.getHistory();
        ObservableList<WebHistory.Entry> entries = history.getEntries();
        history.go(-1);
    }

    @FXML
    void forward() {
        history = webEngine.getHistory();
        ObservableList<WebHistory.Entry> entries = history.getEntries();
        history.go(1);
    }

    @FXML
    void devMode() {
        webEngine.executeScript("""
        (function() {
            if (window.eruda) {
                // If already loaded, toggle visibility
                if (eruda._isInit) {
                    eruda.destroy();
                    console.log("🧩 Eruda closed");
                } else {
                    eruda.init();
                    console.log("🧩 Eruda reopened");
                }
            } else {
                // Inject Eruda dynamically
                var script = document.createElement('script');
                script.src = 'https://cdn.jsdelivr.net/npm/eruda';
                script.onload = function() {
                    eruda.init();
                    console.log("🧩 Eruda loaded and opened");
                };
                document.body.appendChild(script);
            }
        })();
    """);
    }
}
