
package com.crudmanager;

import com.crudmanager.controller.EntityController;
import com.crudmanager.database.DatabaseConnection;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        // Подключаем базу данных
        DatabaseConnection.initializeDatabase();

        // Создаём контроллер
        EntityController controller = new EntityController();

        // Получаем интерфейс
        VBox root = controller.createView();

        // Создаём окно
        Scene scene = new Scene(root, 1000, 650);

        stage.setTitle("CRUD Manager");
        stage.setMinWidth(850);
        stage.setMinHeight(550);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
