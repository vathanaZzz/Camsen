package com.camsen.ui;

import com.camsen.AppContext;
import com.camsen.model.User;
import com.camsen.service.AuthenticationException;
import com.camsen.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/** Sign-in screen with demo account shortcuts. */
public class LoginView extends BaseView {
    private final AppContext context;
    private final TextField emailField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label errorLabel = UI.text("", "error-label");

    public LoginView(AppContext context) {
        this.context = context;
    }

    @Override
    protected Parent build() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("login-root");

        VBox hero = buildHero();
        VBox card = buildCard();
        HBox content = new HBox(72, hero, card);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(40, 80, 60, 80));
        HBox.setHgrow(hero, javafx.scene.layout.Priority.ALWAYS);
        root.setCenter(content);

        Label footer = UI.text("Wi-Fi sensing · privacy-first presence and wellness", "login-footer");
        BorderPane.setAlignment(footer, Pos.CENTER);
        BorderPane.setMargin(footer, new Insets(0, 0, 24, 0));
        root.setBottom(footer);
        return root;
    }

    private VBox buildHero() {
        Brand brand = new Brand(true);
        Region topSpace = new Region();
        VBox.setVgrow(topSpace, javafx.scene.layout.Priority.ALWAYS);

        Label eyebrow = UI.text("PRESENCE INTELLIGENCE", "login-eyebrow");
        Label title = UI.text("Login into\nyour account", "login-title");
        Label subtitle = UI.text("CAMSEN reads "
                + "Wi-Fi signals to know when someone is in a room — without a camera.", "login-subtitle");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(470);

        VBox copy = new VBox(14, eyebrow, title, subtitle);
        copy.setMaxWidth(500);
        VBox.setVgrow(copy, javafx.scene.layout.Priority.ALWAYS);

        HBox middle = new HBox(30, copy, buildOrb());
        middle.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(middle, javafx.scene.layout.Priority.ALWAYS);
        return new VBox(30, brand, middle, topSpace);
    }

    private VBox buildCard() {
        Label heading = UI.text("Welcome back", "login-card-title");
        Label sub = UI.text("Sign in to your CAMSEN workspace", "login-card-subtitle");

        Label emailLabel = UI.text("Email", "field-label");
        emailField.setPromptText("you@camsen.app");
        emailField.getStyleClass().add("login-field");

        Label passwordLabel = UI.text("Password", "field-label");
        passwordField.setPromptText("Enter your password");
        passwordField.getStyleClass().add("login-field");
        passwordField.setOnAction(event -> handleLogin());

        Hyperlink forgot = new Hyperlink("Forgot your password?");
        forgot.getStyleClass().add("link-button");
        forgot.setOnAction(event -> UI.info("Password reset",
                "Ask your CAMSEN administrator to send a new invitation link."));

        errorLabel.setWrapText(true);

        Button login = UI.button("Login", "primary-button", "login-button");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setDefaultButton(true);
        login.setOnAction(event -> handleLogin());

        Label demoTitle = UI.text("DEMO ACCOUNTS", "demo-title");
        Button adminDemo = UI.button("Admin · admin@camsen.app / admin123", "demo-chip");
        adminDemo.setMaxWidth(Double.MAX_VALUE);
        adminDemo.setOnAction(event -> fillDemo("admin@camsen.app", "admin123"));
        Button careDemo = UI.button("Caregiver · sok.dara@camsen.app / care123", "demo-chip");
        careDemo.setMaxWidth(Double.MAX_VALUE);
        careDemo.setOnAction(event -> fillDemo("sok.dara@camsen.app", "care123"));
        VBox demoRow = new VBox(6, adminDemo, careDemo);

        VBox card = new VBox(9,
                heading, sub, UI.vSpacer(),
                emailLabel, emailField,
                passwordLabel, passwordField,
                errorLabel,
                forgot,
                login,
                demoTitle, demoRow);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(34, 34, 30, 34));
        card.setPrefWidth(430);
        card.setMaxWidth(430);
        card.setMinWidth(430);
        VBox.setMargin(sub, new Insets(0, 0, 12, 0));
        VBox.setMargin(forgot, new Insets(0, 0, 4, 0));
        VBox.setMargin(login, new Insets(0, 0, 14, 0));
        VBox.setMargin(demoRow, new Insets(0, 0, 0, 0));
        return card;
    }

    private StackPane buildOrb() {
        StackPane orb = new StackPane();
        orb.getStyleClass().add("login-orb");
        orb.setMinSize(210, 300);
        orb.setPrefSize(210, 300);

        Circle outer = new Circle(92);
        outer.getStyleClass().add("orb-ring");
        Circle middle = new Circle(66);
        middle.getStyleClass().add("orb-ring");
        Circle inner = new Circle(40);
        inner.getStyleClass().add("orb-core");
        StackPane wifi = new StackPane(Icons.view("wifi", 34, "icon-white"));
        wifi.getStyleClass().add("orb-icon");

        Label label = UI.text("Sensing", "orb-label");
        StackPane.setAlignment(label, Pos.BOTTOM_CENTER);
        StackPane.setMargin(label, new Insets(0, 0, 14, 0));
        orb.getChildren().addAll(outer, middle, inner, wifi, label);
        return orb;
    }

    private void fillDemo(String email, String password) {
        emailField.setText(email);
        passwordField.setText(password);
        errorLabel.setText("");
        passwordField.requestFocus();
    }

    private void handleLogin() {
        try {
            User user = context.authService().authenticate(
                    emailField.getText(), passwordField.getText());
            SessionManager.getInstance().start(user);
            SceneManager.getInstance().show(new MainView(context));
        } catch (AuthenticationException exception) {
            errorLabel.setText(exception.getMessage());
            passwordField.clear();
        }
    }
}
