package com.camsen;

import com.camsen.ui.LoginView;
import com.camsen.ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/** CAMSEN desktop application entry point. */
public class Main extends Application {
    private AppContext context;

    @Override
    public void start(Stage stage) {
        context = new AppContext();
        stage.setTitle("CAMSEN — Smart Security");
        stage.setMinWidth(1240);
        stage.setMinHeight(760);
        SceneManager.getInstance().init(stage);
        SceneManager.getInstance().show(new LoginView(context));
        stage.show();
    }

    @Override
    public void stop() {
        if (context != null) {
            context.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
