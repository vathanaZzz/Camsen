package com.camsen.ui;

import com.camsen.AppContext;
import com.camsen.model.User;
import com.camsen.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;

/** Main shell: sidebar, header and the currently selected page. */
public class MainView extends BaseView {
    private final AppContext context;
    private final User user;
    private final StringProperty title = new SimpleStringProperty("Dashboard");
    private final StringProperty subtitle = new SimpleStringProperty("Wi-Fi presence and control room");
    private final StackPane content = new StackPane();
    private final Map<NavItem, AppPage> pages = new EnumMap<>(NavItem.class);
    private final Sidebar sidebar;
    private AppPage currentPage;

    public MainView(AppContext context) {
        this.context = context;
        this.user = SessionManager.getInstance().getCurrentUser();
        this.sidebar = new Sidebar(user, this::showPage, this::logout);
    }

    @Override
    protected Parent build() {
        pages.put(NavItem.DASHBOARD, new DashboardPage(context));
        pages.put(NavItem.USERS, new UserManagementPage(context));
        pages.put(NavItem.ACTIVITY, new ActivityLogPage(context));
        pages.put(NavItem.SETTINGS, new SettingsPage(context));

        HeaderBar header = new HeaderBar(title, subtitle, user,
                context.activityService().unreadAlertsProperty(),
                () -> {
                    context.activityService().markAlertsRead();
                    showPage(NavItem.ACTIVITY);
                });

        VBox main = new VBox(header, content);
        VBox.setVgrow(content, Priority.ALWAYS);
        content.getStyleClass().add("content-host");

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setLeft(sidebar);
        root.setCenter(main);
        showPage(NavItem.DASHBOARD);
        return root;
    }

    @Override
    public void onShow() {
        context.sensingService().start();
        if (currentPage != null) {
            currentPage.onShow();
        }
    }

    @Override
    public void onHide() {
        if (currentPage != null) {
            currentPage.onHide();
        }
        context.sensingService().stop();
    }

    private void showPage(NavItem item) {
        AppPage page = pages.get(item);
        if (page == null || (item.isAdminOnly() && !user.canManageUsers())) {
            return;
        }
        if (currentPage != null) {
            currentPage.onHide();
        }
        currentPage = page;
        title.set(page.title());
        subtitle.set(page.subtitle());
        content.getChildren().setAll(page.getRoot());
        sidebar.setActive(item);
        page.onShow();
    }

    private void logout() {
        boolean confirmed = UI.confirm("Log out of CAMSEN?",
                "Live sensing will stop and this session will be closed.");
        if (!confirmed) {
            return;
        }
        context.sensingService().stop();
        SessionManager.getInstance().end();
        SceneManager.getInstance().show(new LoginView(context));
    }
}
