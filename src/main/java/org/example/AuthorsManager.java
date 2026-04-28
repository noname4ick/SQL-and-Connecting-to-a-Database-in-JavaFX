package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthorsManager extends Application {

    private TableView<Author> tableView;

    private TextField firstNameField;
    private TextField lastNameField;

    @Override
    public void start(Stage stage) {

        tableView = new TableView<>();

        TableColumn<Author, Integer> idColumn =
                new TableColumn<>("AuthorID");
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("authorID")
        );
        idColumn.setPrefWidth(100);

        TableColumn<Author, String> firstNameColumn =
                new TableColumn<>("FirstName");
        firstNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("firstName")
        );
        firstNameColumn.setPrefWidth(200);

        TableColumn<Author, String> lastNameColumn =
                new TableColumn<>("LastName");
        lastNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("lastName")
        );
        lastNameColumn.setPrefWidth(200);

        tableView.getColumns().addAll(
                idColumn,
                firstNameColumn,
                lastNameColumn
        );

        firstNameField = new TextField();
        firstNameField.setPromptText("First Name");

        lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");

        Button addButton = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");

        addButton.setOnAction(e -> addAuthor());
        updateButton.setOnAction(e -> updateAuthor());
        deleteButton.setOnAction(e -> deleteAuthor());

        tableView.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldValue, selected) -> {
                    if (selected != null) {
                        firstNameField.setText(selected.getFirstName());
                        lastNameField.setText(selected.getLastName());
                    }
                });

        HBox controls = new HBox(
                10,
                firstNameField,
                lastNameField,
                addButton,
                updateButton,
                deleteButton
        );

        VBox root = new VBox(10, tableView, controls);
        root.setPadding(new Insets(15));

        loadAuthors();

        Scene scene = new Scene(root, 550, 400);

        stage.setTitle("Authors Manager");
        stage.setScene(scene);
        stage.show();
    }

    private Connection connect() throws SQLException {
        return DatabaseUtil.getConnection();
    }

    private void loadAuthors() {

        List<Author> list = new ArrayList<>();

        String sql = "SELECT * FROM Authors";

        try (
                Connection connection = connect();
                Statement statement =
                        connection.createStatement();
                ResultSet resultSet =
                        statement.executeQuery(sql)
        ) {

            while (resultSet.next()) {

                int id =
                        resultSet.getInt("AuthorID");
                String first =
                        resultSet.getString("FirstName");
                String last =
                        resultSet.getString("LastName");

                list.add(new Author(id, first, last));
            }

            tableView.getItems().setAll(list);

        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void addAuthor() {

        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();

        if (first.isEmpty() || last.isEmpty()) {
            showError("Enter first and last name.");
            return;
        }

        String sql =
                "INSERT INTO Authors (FirstName, LastName) VALUES (?, ?)";

        try (
                Connection connection = connect();
                PreparedStatement ps =
                        connection.prepareStatement(sql)
        ) {

            ps.setString(1, first);
            ps.setString(2, last);
            ps.executeUpdate();

            clearFields();
            loadAuthors();

        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateAuthor() {

        Author selected =
                tableView.getSelectionModel()
                        .getSelectedItem();

        if (selected == null) {
            showError("Select an author to update.");
            return;
        }

        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();

        String sql =
                "UPDATE Authors SET FirstName=?, LastName=? WHERE AuthorID=?";

        try (
                Connection connection = connect();
                PreparedStatement ps =
                        connection.prepareStatement(sql)
        ) {

            ps.setString(1, first);
            ps.setString(2, last);
            ps.setInt(3, selected.getAuthorID());

            ps.executeUpdate();

            clearFields();
            loadAuthors();

        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteAuthor() {

        Author selected =
                tableView.getSelectionModel()
                        .getSelectedItem();

        if (selected == null) {
            showError("Select an author to delete.");
            return;
        }

        String sql =
                "DELETE FROM Authors WHERE AuthorID=?";

        try (
                Connection connection = connect();
                PreparedStatement ps =
                        connection.prepareStatement(sql)
        ) {

            ps.setInt(1, selected.getAuthorID());
            ps.executeUpdate();

            clearFields();
            loadAuthors();

        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void clearFields() {
        firstNameField.clear();
        lastNameField.clear();
    }

    private void showError(String message) {
        Alert alert =
                new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}