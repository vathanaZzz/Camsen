package com.camsen.ui;

import com.camsen.AppContext;
import com.camsen.model.ActivityType;
import com.camsen.model.Permission;
import com.camsen.model.Role;
import com.camsen.model.Room;
import com.camsen.model.Severity;
import com.camsen.model.User;
import com.camsen.model.UserStatus;
import com.camsen.util.SessionManager;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

/** Administrator screen for team members, room access and permissions. */
public class UserManagementPage extends AppPage {
    private final AppContext context;
    private final VBox userList = new VBox(4);
    private final VBox roomAccessBox = new VBox(4);
    private final VBox detailBox = new VBox(14);
    private final TextField search = new TextField();
    private final ComboBox<String> roleFilter = new ComboBox<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private User selectedUser;
    private boolean syncingRooms;
    private boolean userListenerAdded;

    public UserManagementPage(AppContext context) {
        this.context = context;
        this.selectedUser = context.userService().getUsers().size() > 1
                ? context.userService().getUsers().get(1)
                : context.userService().getUsers().get(0);
    }

    @Override
    public String title() {
        return "User Management";
    }

    @Override
    public String subtitle() {
        return "Care team, room access and permissions";
    }

    @Override
    protected javafx.scene.Parent build() {
        VBox page = new VBox(18);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(24, 26, 28, 26));
        page.getChildren().addAll(buildToolbar(), buildColumns());

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        return scroll;
    }

    private Node buildToolbar() {
        search.setPromptText("Search by name or email");
        search.getStyleClass().add("search-field");
        search.textProperty().addListener((observable, oldValue, newValue) -> rebuildUsers());
        HBox searchBox = new HBox(8, Icons.view("search", 16), search);
        searchBox.getStyleClass().add("search-box");
        searchBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(search, Priority.ALWAYS);

        roleFilter.getItems().addAll("All roles", "Admin", "Caregiver");
        roleFilter.setValue("All roles");
        roleFilter.getStyleClass().add("filter-combo");
        roleFilter.valueProperty().addListener((observable, oldValue, newValue) -> rebuildUsers());

        statusFilter.getItems().addAll("All statuses", "Active", "Invited", "Offline");
        statusFilter.setValue("All statuses");
        statusFilter.getStyleClass().add("filter-combo");
        statusFilter.valueProperty().addListener((observable, oldValue, newValue) -> rebuildUsers());

        Button add = UI.button("Add user", "primary-button");
        add.setGraphic(Icons.view("plus", 16, "icon-white"));
        add.setOnAction(event -> showAddUserDialog());

        HBox toolbar = new HBox(10, searchBox, roleFilter, statusFilter, UI.spacer(), add);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        return toolbar;
    }

    private Node buildColumns() {
        userList.getStyleClass().add("list-box");

        VBox listCard = card("Team members", "Everyone with access to this home");
        listCard.getChildren().add(userList);
        VBox.setVgrow(userList, Priority.ALWAYS);
        HBox.setHgrow(listCard, Priority.ALWAYS);
        listCard.setMinWidth(330);

        VBox roomsCard = card("Room access", "Choose which rooms this person can see");
        roomsCard.setPrefWidth(246);
        roomsCard.setMinWidth(226);
        roomsCard.getChildren().add(roomAccessBox);

        roomAccessBox.setFillWidth(true);

        VBox detailCard = new VBox(14);
        detailCard.getStyleClass().add("card");
        detailCard.setPadding(new Insets(18));
        detailCard.setPrefWidth(342);
        detailCard.setMinWidth(320);
        detailCard.getChildren().add(detailBox);
        HBox.setHgrow(detailCard, Priority.NEVER);

        HBox columns = new HBox(16, listCard, roomsCard, detailCard);
        columns.setAlignment(Pos.TOP_LEFT);
        return columns;
    }

    private VBox card(String title, String subtitle) {
        VBox box = new VBox(12);
        box.getStyleClass().add("card");
        box.setPadding(new Insets(18));
        box.getChildren().add(new VBox(2,
                UI.text(title, "card-title"),
                UI.text(subtitle, "card-subtitle")));
        return box;
    }

    @Override
    public void onShow() {
        rebuildUsers();
        rebuildDetail();
        rebuildRoomAccess();
        if (!userListenerAdded) {
            context.userService().getUsers().addListener(
                    (ListChangeListener<User>) change -> {
                        rebuildUsers();
                        if (!context.userService().getUsers().contains(selectedUser)) {
                            selectedUser = context.userService().getUsers().stream()
                                    .findFirst().orElse(null);
                            rebuildDetail();
                            rebuildRoomAccess();
                        }
                    });
            userListenerAdded = true;
        }
    }

    private void rebuildUsers() {
        if (userList == null) {
            return;
        }
        userList.getChildren().clear();
        String query = search.getText() == null ? "" : search.getText().trim().toLowerCase();
        String role = roleFilter.getValue();
        String status = statusFilter.getValue();

        List<User> filtered = context.userService().getUsers().stream()
                .filter(user -> query.isEmpty()
                        || user.getFullName().toLowerCase().contains(query)
                        || user.getEmail().toLowerCase().contains(query))
                .filter(user -> role == null || role.equals("All roles")
                        || user.getRole().getLabel().equals(role))
                .filter(user -> status == null || status.equals("All statuses")
                        || user.getStatus().getLabel().equals(status))
                .toList();

        if (filtered.isEmpty()) {
            userList.getChildren().add(UI.text("No team members match this search.",
                    "empty-state"));
            return;
        }

        for (User user : filtered) {
            HBox row = userRow(user);
            row.setOnMouseClicked(event -> {
                selectedUser = user;
                rebuildUsers();
                rebuildDetail();
                rebuildRoomAccess();
            });
            userList.getChildren().add(row);
        }
    }

    private HBox userRow(User user) {
        Avatar avatar = new Avatar(user.getFullName(), 40);
        Label name = UI.text(user.getFullName(), "user-name");
        Label email = UI.text(user.getEmail(), "user-email");
        VBox text = new VBox(1, name, email);

        Label role = UI.chip(user.getRole().getLabel(),
                user.getRole() == Role.ADMIN ? "chip-purple" : "chip-blue");
        Label status = UI.chip(user.getStatus().getLabel(), user.getStatus().getStyleClass());

        HBox row = new HBox(10, avatar, text, UI.spacer(), role, status,
                Icons.view("chevron-right", 16));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("user-row");
        if (user == selectedUser) {
            row.getStyleClass().add("user-row-selected");
        }
        return row;
    }

    private void rebuildDetail() {
        detailBox.getChildren().clear();
        if (selectedUser == null) {
            detailBox.getChildren().add(UI.text("Select a team member", "empty-state"));
            return;
        }
        User user = selectedUser;
        Label header = UI.text("Selected user", "eyebrow");
        Avatar avatar = new Avatar(user.getFullName(), 54);
        Label name = UI.text(user.getFullName(), "detail-name");
        Label email = UI.text(user.getEmail(), "user-email");
        HBox roleStatus = new HBox(6,
                UI.chip(user.getRole().getLabel(),
                        user.getRole() == Role.ADMIN ? "chip-purple" : "chip-blue"),
                UI.chip(user.getStatus().getLabel(), user.getStatus().getStyleClass()));
        VBox identity = new VBox(3, name, email, roleStatus);
        HBox person = new HBox(12, avatar, identity);
        person.setAlignment(Pos.CENTER_LEFT);

        Label permissions = UI.text("Permissions", "card-title");
        Label permissionSub = UI.text("Decide what this person can access", "card-subtitle");
        VBox permissionRows = new VBox(4);
        for (Permission permission : Permission.values()) {
            permissionRows.getChildren().add(permissionRow(user, permission));
        }

        Button remove = UI.button("Remove user", "danger-button");
        remove.setDisable(user == SessionManager.getInstance().getCurrentUser());
        remove.setMaxWidth(Double.MAX_VALUE);
        remove.setOnAction(event -> removeUser(user));
        if (remove.isDisabled()) {
            remove.setTooltip(new Tooltip("You cannot remove your own account"));
        }

        detailBox.getChildren().addAll(header, person,
                new javafx.scene.control.Separator(),
                new VBox(2, permissions, permissionSub),
                permissionRows,
                new javafx.scene.control.Separator(),
                remove);
    }

    private HBox permissionRow(User user, Permission permission) {
        StackPane icon = new StackPane(Icons.view(permission.getIcon(), 16));
        icon.getStyleClass().add("permission-icon");
        Label label = UI.text(permission.getLabel(), "permission-title");
        Label description = UI.text(permission.getDescription(), "permission-sub");
        VBox text = new VBox(0, label, description);

        ToggleSwitch toggle = new ToggleSwitch();
        toggle.setSelected(user.hasPermission(permission));
        toggle.selectedProperty().bindBidirectional(user.permissionProperty(permission));

        HBox row = new HBox(9, icon, text, UI.spacer(), toggle);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("permission-row");
        return row;
    }

    private void rebuildRoomAccess() {
        roomAccessBox.getChildren().clear();
        if (selectedUser == null) {
            return;
        }
        User user = selectedUser;
        List<Room> rooms = context.deviceService().getRooms();
        long allowed = rooms.stream().filter(room -> user.hasRoomAccess(room.getId())).count();

        CheckBox all = new CheckBox("All rooms");
        all.getStyleClass().add("access-check");
        all.setSelected(allowed == rooms.size());
        syncingRooms = true;
        all.setSelected(allowed == rooms.size());
        syncingRooms = false;
        all.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (syncingRooms) {
                return;
            }
            syncingRooms = true;
            for (Room room : rooms) {
                user.setRoomAccess(room.getId(), newValue);
            }
            syncingRooms = false;
            rebuildRoomAccess();
        });
        roomAccessBox.getChildren().add(all);

        for (Room room : rooms) {
            CheckBox check = new CheckBox();
            check.getStyleClass().add("access-check");
            check.setSelected(user.hasRoomAccess(room.getId()));
            check.selectedProperty().addListener((observable, oldValue, newValue) -> {
                user.setRoomAccess(room.getId(), newValue);
                rebuildRoomAccess();
            });
            String state = user.getStatus() == UserStatus.INVITED ? "Invited"
                    : user.hasRoomAccess(room.getId()) ? "Live" : "No access";
            Label stateLabel = UI.text(state, "access-state");
            HBox row = new HBox(7, check, Icons.view("home", 15),
                    UI.text(room.getName(), "access-room"), UI.spacer(), stateLabel);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("access-row");
            roomAccessBox.getChildren().add(row);
        }
    }

    private void removeUser(User user) {
        if (!UI.confirm("Remove " + user.getFullName() + "?",
                "They will immediately lose access to this home.")) {
            return;
        }
        context.userService().remove(user);
        context.activityService().add(ActivityType.SECURITY, Severity.WARNING,
                "User removed", user.getFullName() + " · access revoked", "Team");
    }

    private void showAddUserDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Invite a team member");
        dialog.setHeaderText("Add someone to this CAMSEN home");

        TextField name = new TextField();
        name.setPromptText("Full name");
        name.getStyleClass().add("dialog-field");
        TextField email = new TextField();
        email.setPromptText("name@example.com");
        email.getStyleClass().add("dialog-field");
        ComboBox<String> role = new ComboBox<>();
        role.getItems().addAll("Caregiver", "Admin");
        role.setValue("Caregiver");
        role.getStyleClass().add("dialog-field");

        VBox content = new VBox(9,
                UI.text("Full name", "field-label"), name,
                UI.text("Email", "field-label"), email,
                UI.text("Role", "field-label"), role,
                UI.text("They will receive an invitation to join this home.", "muted-small"));
        content.setPadding(new Insets(8, 4, 0, 4));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialog.getDialogPane().getStylesheets().add(SceneManager.getInstance().stylesheet());
        dialog.getDialogPane().getStyleClass().add("camsen-dialog");

        dialog.showAndWait().ifPresent(type -> {
            if (type.getButtonData() != ButtonBar.ButtonData.OK_DONE) {
                return;
            }
            String fullName = name.getText() == null ? "" : name.getText().trim();
            String mail = email.getText() == null ? "" : email.getText().trim();
            if (fullName.isEmpty() || !mail.contains("@") || mail.length() < 5) {
                UI.info("Check the details", "Enter a full name and a valid email address.");
                return;
            }
            if (context.userService().emailExists(mail, null)) {
                UI.info("Already invited", "That email address is already on the team.");
                return;
            }
            Role selectedRole = "Admin".equals(role.getValue()) ? Role.ADMIN : Role.CAREGIVER;
            User invited = context.userService().invite(fullName, mail, selectedRole);
            selectedUser = invited;
            rebuildUsers();
            rebuildDetail();
            rebuildRoomAccess();
            context.activityService().add(ActivityType.SECURITY, Severity.INFO,
                    "Invitation sent to " + fullName,
                    mail + " · " + selectedRole.getLabel(), "Team");
        });
    }
}
