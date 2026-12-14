package com.camsen.ui;

import com.camsen.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** Left navigation rail. */
public class Sidebar extends VBox {
    private final Map<NavItem, Button> buttons = new EnumMap<>(NavItem.class);

    public Sidebar(User user, Consumer<NavItem> onNavigate, Runnable onLogout) {
        super(6);
        getStyleClass().add("sidebar");
        setPrefWidth(244);
        setMinWidth(244);
        setPadding(new Insets(24, 16, 18, 16));

        Brand brand = new Brand(false);
        VBox.setMargin(brand, new Insets(0, 0, 26, 6));
        getChildren().add(brand);

        Label workspace = UI.text("WORKSPACE", "nav-section");
        VBox.setMargin(workspace, new Insets(0, 0, 6, 12));
        getChildren().add(workspace);

        for (NavItem item : NavItem.values()) {
            Button button = new Button(item.getLabel());
            button.setGraphic(Icons.view(item.getIcon(), 18));
            button.getStyleClass().add("nav-item");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setFocusTraversable(false);

            boolean allowed = !item.isAdminOnly() || user.canManageUsers();
            button.setDisable(!allowed);
            if (!allowed) {
                button.setTooltip(new Tooltip("Administrator access required"));
            }
            button.setOnAction(event -> {
                setActive(item);
                onNavigate.accept(item);
            });
            buttons.put(item, button);
            getChildren().add(button);
        }
        setActive(NavItem.DASHBOARD);

        Region grow = new Region();
        VBox.setVgrow(grow, Priority.ALWAYS);
        getChildren().add(grow);

        VBox system = new VBox(6,
                UI.row(8,
                        dot("dot-green"),
                        UI.text("All systems online", "sidebar-status-title")),
                UI.text("Wi-Fi sensing is active", "sidebar-status-sub"));
        system.getStyleClass().add("sidebar-status");
        system.setPadding(new Insets(12));
        VBox.setMargin(system, new Insets(0, 0, 10, 0));
        getChildren().add(system);

        Button logout = new Button("Logout");
        logout.setGraphic(Icons.view("logout", 18));
        logout.getStyleClass().addAll("nav-item", "logout-item");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setAlignment(Pos.CENTER_LEFT);
        logout.setFocusTraversable(false);
        logout.setOnAction(event -> onLogout.run());
        getChildren().add(logout);
    }

    public void setActive(NavItem active) {
        buttons.forEach((item, button) -> {
            button.getStyleClass().remove("active");
            if (item == active) {
                button.getStyleClass().add("active");
            }
        });
    }

    private static Region dot(String styleClass) {
        Region dot = new Region();
        dot.getStyleClass().addAll("dot", styleClass);
        dot.setMinSize(8, 8);
        dot.setPrefSize(8, 8);
        dot.setMaxSize(8, 8);
        return dot;
    }
}
