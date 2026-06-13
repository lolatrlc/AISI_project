package com.example.controller;

import com.example.MainApp;
import com.example.model.Book;
import com.example.service.AuthService;
import com.example.service.BookService;
import com.example.service.DatabaseService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;

public class BookController {

    //references to FXML components
    @FXML private TableView<Book> booksTable;
    @FXML private TableColumn<Book, Long> colId;
    @FXML private TableColumn<Book, String> colTitle;
    @FXML private TableColumn<Book, String> colAuthor;
    @FXML private TableColumn<Book, String> colCategory;
    @FXML private TableColumn<Book, Double> colPrice;
    @FXML private TableColumn<Book, Double> colRating;
    @FXML private TableColumn<Book, LocalDate> colDate;

    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextField categoryField;
    @FXML private TextField priceField;
    @FXML private TextField ratingField;
    @FXML private DatePicker datePicker;
    @FXML private Label statusLabel;

    // ObservableList : "reactive list" (when modified, TableView updated)
    private ObservableList<Book> bookList = FXCollections.observableArrayList();

    // initialize() ==> auto called by JavaFX when every @FXML injected
    @FXML
    public void initialize() {
        //tableview linked to the ObservableList
        booksTable.setItems(bookList);

        loadBooks();
    }

    //load the books from the backend and fill the tab
    private void loadBooks() {
        List<Book> books = BookService.getInstance().getAllBooks();
        // setAll() : clears the list then fills it
        bookList.setAll(books);
    }

    //when user click on a line, form auto pre-filled
    @FXML
    private void handleTableClick() {
        Book selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            titleField.setText(selected.getBookTitle());
            authorField.setText(selected.getAuthorName());
            categoryField.setText(selected.getCategory());
            priceField.setText(String.valueOf(selected.getPrice()));
            ratingField.setText(String.valueOf(selected.getRating()));
            datePicker.setValue(selected.getPublishDate());
        }
    }

    //create a new book the the form's data
    @FXML
    private void handleAdd() {
        Book book = buildBookFromForm();
        if (book == null) return;

        Book created = BookService.getInstance().createBook(book);
        if (created != null) {
            bookList.add(created); // adds to the list
            clearForm();
            showSuccess("Book added successfully!");
        } else {
            showError("Failed to add book.");
        }
    }

    @FXML
    private void handleUpdate() {
        Book selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a book to update.");
            return;
        }

        Book book = buildBookFromForm();
        if (book == null) return;

        Book updated = BookService.getInstance().updateBook(selected.getId(), book);
        if (updated != null) {
            //replaces old object by the new one
            int index = bookList.indexOf(selected);
            bookList.set(index, updated);
            clearForm();
            showSuccess("Book updated successfully!");
        } else {
            showError("Failed to update book.");
        }
    }

    @FXML
    private void handleDelete() {
        Book selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a book to delete.");
            return;
        }

        //confirmation
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setContentText("Delete \"" + selected.getBookTitle() + "\"?");

        // showAndWait() : blocks until user answer
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = BookService.getInstance().deleteBook(selected.getId());
                if (success) {
                    bookList.remove(selected);
                    clearForm();
                    showSuccess("Book deleted.");
                } else {
                    showError("Failed to delete book.");
                }
            }
        });
    }

    //reload of the list
    @FXML
    private void handleRefresh() {
        loadBooks();
        showSuccess("List refreshed.");
    }

    @FXML
    private void handleBackup() {
        String result = DatabaseService.getInstance().backup();
        if (result != null) {
            showSuccess(result);
        } else {
            showError("Backup failed.");
        }
    }

    @FXML
    private void handleRestore() {
        String result = DatabaseService.getInstance().restore();
        if (result != null) {
            loadBooks(); // On recharge le tableau après la restauration
            showSuccess(result);
        } else {
            showError("Restore failed.");
        }
    }

    @FXML
    private void handleLogout() {
        AuthService.getInstance().logout();
        try {
            MainApp.showLoginScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Book buildBookFromForm() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String category = categoryField.getText().trim();

        if (title.isEmpty() || author.isEmpty()) {
            showError("Title and Author are required.");
            return null;
        }

        double price = 0;
        double rating = 0;

        try {
            if (!priceField.getText().isEmpty())
                price = Double.parseDouble(priceField.getText().trim());
            if (!ratingField.getText().isEmpty())
                rating = Double.parseDouble(ratingField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Price and Rating must be numbers.");
            return null;
        }

        Book book = new Book();
        book.setBookTitle(title);
        book.setAuthorName(author);
        book.setCategory(category);
        book.setPrice(price);
        book.setRating(rating);
        book.setPublishDate(datePicker.getValue());
        return book;
    }

    private void clearForm() {
        titleField.clear();
        authorField.clear();
        categoryField.clear();
        priceField.clear();
        ratingField.clear();
        datePicker.setValue(null);
    }

    private void showSuccess(String message) {
        statusLabel.setStyle("-fx-text-fill: green;");
        statusLabel.setText(message);
    }

    private void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: red;");
        statusLabel.setText(message);
    }
}