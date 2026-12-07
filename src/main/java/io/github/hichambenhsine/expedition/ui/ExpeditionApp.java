package io.github.hichambenhsine.expedition.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ExpeditionApp extends Application {

    @Override
    public void start(Stage stage) {
        MainController controller = new MainController();
        Scene scene = new Scene(controller.creerVue(), 1280, 820);
        stage.setTitle("Gestion des expéditions de colis");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        io.github.hichambenhsine.expedition.aspect.AuditLogService.vider();
        io.github.hichambenhsine.expedition.security.ContexteSecurite.deconnecter();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
