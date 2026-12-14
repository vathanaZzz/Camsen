package com.camsen.ui;

import com.camsen.model.User;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Top application bar shared by every page. */
public class HeaderBar extends HBox {
    public HeaderBar(StringProperty title, StringProperty subtitle, User user,
                     ReadOnlyIntegerProperty unreadAlerts, Runnable onBell) {
        super(16);
        getStyleClass().add("header-bar");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(18, 28, 18, 28));

        Label titleLabel = UI.text("", "header-title");
        titleLabel.textProperty().bind(title);
        Label subtitleLabel = UI.text("", "header-subtitle");
        subtitleLabel.textProperty().bind(subtitle);
        VBox titles = new VBox(2, titleLabel, subtitleLabel);

        StackPane bell = new StackPane();
        Button bellButton = UI.iconButton("bell", "Open activity log", "icon-button");
        bellButton.setOnAction(event -> onBell.run());

        Label badge = UI.text("", "notification-badge");
        badge.textProperty().bind(unreadAlerts.asString());
        badge.visibleProperty().bind(unreadAlerts.greaterThan(0));
        badge.managedProperty().bind(unreadAlerts.greaterThan(0));
        StackPane.setAlignment(badge, Pos.TOP_RIGHT);
        StackPane.setMargin(badge, new Insets(-2, -2, 0, 0));
        bell.getChildren().addAll(bellButton, badge);

        Avatar avatar = new Avatar(user.getFullName(), 38);
        Label greeting = UI.text("", "header-greeting");
        greeting.textProperty().bind(javafx.beans.binding.Bindings.concat("Hi, ",
                user.fullNameProperty()));
        Label role = UI.text(user.getRole().getLabel(), "header-role");
        VBox person = new VBox(1, greeting, role);
        person.setAlignment(Pos.CENTER_LEFT);

        RegionSpacer spacer = new RegionSpacer();
        getChildren().addAll(titles, spacer, bell, UI.text("", "header-divider"), avatar, person);
    }

    private static final class RegionSpacer extends javafx.scene.layout.Region {
        private RegionSpacer() {
            HBox.setHgrow(this, javafx.scene.layout.Priority.ALWAYS);
        }
    }
}
