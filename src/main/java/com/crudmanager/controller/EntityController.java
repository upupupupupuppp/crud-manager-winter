
package com.crudmanager.controller;

import com.crudmanager.model.Entity;
import com.crudmanager.service.EntityService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EntityController {

    private final EntityService service = new EntityService();

    private final TableView<Entity> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final Pagination pagination = new Pagination();

    private final int PAGE_SIZE = 8;

    private List<Entity> allEntities = List.of();

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public VBox createView() {

        Label title = new Label("CRUD Manager");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        Label subtitle = new Label("Управление записями");

        // Поиск
        searchField.setPromptText("Поиск по названию или описанию...");
        searchField.setPrefWidth(350);

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> refreshTable()
        );

        // Кнопки
        Button addButton = new Button(" Добавить");
        Button editButton = new Button(" Редактировать");
        Button deleteButton = new Button(" Удалить");
        Button refreshButton = new Button(" Обновить");

        addButton.setOnAction(event -> addEntity());
        editButton.setOnAction(event -> editEntity());
        deleteButton.setOnAction(event -> deleteEntity());
        refreshButton.setOnAction(event -> loadEntities());

        addButton.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white;"
        );

        HBox buttons = new HBox(10,
                addButton, editButton, deleteButton, refreshButton);

        HBox searchBox = new HBox(10, searchField);
        searchBox.setPadding(new Insets(10, 0, 10, 0));

        createColumns();

        pagination.setPageFactory(this::createPage);
        pagination.setMaxPageIndicatorCount(5);

        VBox root = new VBox(15);
        root.setPadding(new Insets(25));
        root.getChildren().addAll(
                title,
                subtitle,
                searchBox,
                buttons,
                table,
                pagination
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        loadEntities();

        return root;
    }

    // Создание столбцов таблицы
    private void createColumns() {

        TableColumn<Entity, String> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getId().toString()
                )
        );

        TableColumn<Entity, String> nameColumn =
                new TableColumn<>("Название");

        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name")
        );

        TableColumn<Entity, String> descriptionColumn =
                new TableColumn<>("Описание");

        descriptionColumn.setCellValueFactory(
                new PropertyValueFactory<>("description")
        );

        TableColumn<Entity, String> createdColumn =
                new TableColumn<>("Создано");

        createdColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getCreatedAt().format(formatter)
                )
        );

        TableColumn<Entity, String> updatedColumn =
                new TableColumn<>("Изменено");

        updatedColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getUpdatedAt().format(formatter)
                )
        );

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                descriptionColumn,
                createdColumn,
                updatedColumn
        );

        idColumn.setPrefWidth(230);
        nameColumn.setPrefWidth(140);
        descriptionColumn.setPrefWidth(200);
        createdColumn.setPrefWidth(145);
        updatedColumn.setPrefWidth(145);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
    }

    // Загрузка данных из базы
    private void loadEntities() {

        try {
            allEntities = service.getAllEntities();
            refreshTable();

        } catch (SQLException e) {
            showError("Не удалось загрузить записи: " + e.getMessage());
        }
    }

    // Поиск и пагинация
    private void refreshTable() {

        String query = searchField.getText()
                .trim().toLowerCase();

        List<Entity> filtered = allEntities.stream()
                .filter(entity ->
                        entity.getName().toLowerCase().contains(query)
                                || (entity.getDescription() != null
                                && entity.getDescription().toLowerCase().contains(query))
                )
                .sorted(Comparator.comparing(Entity::getCreatedAt).reversed())
                .collect(Collectors.toList());

        int pageCount = Math.max(
                1,
                (int) Math.ceil((double) filtered.size() / PAGE_SIZE)
        );

        pagination.setPageCount(pageCount);

        int page = Math.min(
                pagination.getCurrentPageIndex(),
                pageCount - 1
        );

        int from = page * PAGE_SIZE;
        int to = Math.min(from + PAGE_SIZE, filtered.size());

        if (from > filtered.size()) {
            from = 0;
            to = Math.min(PAGE_SIZE, filtered.size());
        }

        ObservableList<Entity> pageItems =
                FXCollections.observableArrayList(
                        filtered.subList(from, to)
                );

        table.setItems(pageItems);
    }

    private VBox createPage(int pageIndex) {
        refreshTable();
        return new VBox();
    }

    // Форма добавления и редактирования
    private void showEntityDialog(Entity selected) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(selected == null
                ? "Добавление записи"
                : "Редактирование записи");

        ButtonType saveButton = new ButtonType(
                "Сохранить",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField nameField = new TextField();
        TextArea descriptionField = new TextArea();

        nameField.setPromptText("Название (3–50 символов)");
        descriptionField.setPromptText("Описание (до 255 символов)");
        descriptionField.setPrefRowCount(4);

        if (selected != null) {
            nameField.setText(selected.getName());
            descriptionField.setText(selected.getDescription());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Описание:"), 0, 1);
        grid.add(descriptionField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Button save = (Button) dialog.getDialogPane()
                .lookupButton(saveButton);

        save.addEventFilter(
                javafx.event.ActionEvent.ACTION,
                event -> {
                    try {
                        com.crudmanager.service.EntityValidator.validate(
                                nameField.getText(),
                                descriptionField.getText()
                        );
                    } catch (IllegalArgumentException e) {
                        event.consume();
                        showError(e.getMessage());
                    }
                }
        );

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == saveButton) {

            try {
                if (selected == null) {
                    service.createEntity(
                            nameField.getText(),
                            descriptionField.getText()
                    );
                } else {
                    service.updateEntity(
                            selected.getId(),
                            nameField.getText(),
                            descriptionField.getText()
                    );
                }

                loadEntities();

            } catch (Exception e) {
                showError("Ошибка сохранения: " + e.getMessage());
            }
        }
    }

    // Добавление
    private void addEntity() {
        showEntityDialog(null);
    }

    // Редактирование
    private void editEntity() {

        Entity selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showError("Сначала выберите запись в таблице!");
            return;
        }

        showEntityDialog(selected);
    }

    // Удаление
    private void deleteEntity() {

        Entity selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showError("Сначала выберите запись в таблице!");
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Подтверждение удаления");
        confirmation.setHeaderText("Удалить запись?");
        confirmation.setContentText(selected.getName());

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {
                service.deleteEntity(selected.getId());
                loadEntities();

            } catch (SQLException e) {
                showError("Ошибка удаления: " + e.getMessage());
            }
        }
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Сообщение");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

