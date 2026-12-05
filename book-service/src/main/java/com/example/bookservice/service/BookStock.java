package com.example.bookservice.service;

import com.example.bookservice.domain.Book;
import com.example.bookservice.repo.BookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookStock {
    private final BookRepository books;

    public BookStock(BookRepository books) {
        this.books = books;
    }

    @Transactional
    public Book borrow(long id) {
        Book book = books.findByIdForUpdate(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable"));
        book.borrowCopy();
        return book;
    }
}
