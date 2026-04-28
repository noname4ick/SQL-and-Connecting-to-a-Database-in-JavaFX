package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TitleBrowser extends Application {
    TableView<AuthorBook> tableView = new TableView<>();
    @Override
    public void start(Stage primaryStage){
        TableColumn<AuthorBook, String> firstCol = new TableColumn<>("First Name");
        firstCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<AuthorBook, String> lastCol = new TableColumn<>("Last Name");
        lastCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        TableColumn<AuthorBook, String>  isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));

        TableColumn<AuthorBook, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        titleCol.setPrefWidth(230);
        tableView.getColumns().addAll(firstCol, lastCol, isbnCol, titleCol);
        TextField txtf = new TextField();
        Button btn = new Button("Search");
        btn.setOnAction(event -> loadData(txtf.getText().trim()));

        VBox root = new VBox(10);
        root.getChildren().addAll(tableView,txtf,btn);
        root.setPadding(new Insets(15));


        Scene scene = new Scene(root,640,400);
        primaryStage.setTitle("Titles Browser");
        primaryStage.setScene(scene);
        primaryStage.show();

        loadData("");

    }

    private Connection connect() throws SQLException {
        return DatabaseUtil.getConnection();
    }

    private void loadData(String prefix) {

        List<AuthorBook> list = new ArrayList<>();
        try (
                Connection connection = connect();
                PreparedStatement statement =
                        connection.prepareStatement("SELECT a.FirstName, a.LastName, t.ISBN, t.Title " +
                                "FROM Authors a " +
                                "INNER JOIN AuthorISBN ai " +
                                "ON a.AuthorID = ai.AuthorID " +
                                "INNER JOIN Titles t " +
                                "ON ai.ISBN = t.ISBN " +
                                "WHERE a.LastName LIKE ? " +
                                "ORDER BY a.LastName, a.FirstName ");
        ) {
            statement.setString(1,prefix+"%");
            ResultSet resultSet =
                    statement.executeQuery();

            while (resultSet.next()) {
                String first =
                        resultSet.getString("FirstName");
                String last =
                        resultSet.getString("LastName");
                String isbn =
                        resultSet.getString("ISBN");
                String title =
                        resultSet.getString("Title");
                list.add(new AuthorBook(first,last,isbn,title));
            }

            tableView.getItems().setAll(list);

        } catch (SQLException ex) {
            System.out.println("Database error: " + ex.getMessage());
        }
    }
}
