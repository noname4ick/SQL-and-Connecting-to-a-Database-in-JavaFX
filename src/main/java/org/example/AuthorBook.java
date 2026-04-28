package org.example;

public class AuthorBook {
    private String firstName;
    private String lastName;
    private String isbn;
    private String title;

    public AuthorBook(String firstName, String lastName, String isbn, String title){
        this.firstName = firstName;
        this.lastName = lastName;
        this.isbn = isbn;
        this.title = title;
    }

    public String getIsbn() {
        return this.isbn;
    }

    public String getTitle() {
        return this.title;
    }

    public String getLastName() {
        return this.lastName;
    }

    public String getFirstName() {
        return this.firstName;
    }
}
