package com.example.bookservice.web;

import com.example.bookservice.domain.Book;
import com.example.bookservice.repo.BookRepository;
import com.example.bookservice.service.BookStock;
import com.example.bookservice.service.PricingClient;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class BookController {
    private final BookRepository books;
    private final BookStock stock;
    private final PricingClient pricing;
    private final String port;

    public BookController(BookRepository books, BookStock stock, PricingClient pricing,
                          @Value("${server.port}") String port) {
        this.books = books;
        this.stock = stock;
        this.pricing = pricing;
        this.port = port;
    }

    @GetMapping("/api/books")
    public List<Book> list() {
        return books.findAll();
    }

    @PostMapping("/api/books")
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@Valid @RequestBody NewBook input) {
        try {
            return books.saveAndFlush(new Book(input.title(), input.author(), input.stock()));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Titre déjà utilisé", exception);
        }
    }

    @PostMapping("/api/books/{id}/borrow")
    public BorrowResult borrow(@PathVariable long id,
                               @RequestParam(defaultValue = "false") boolean failPrice) {
        Book book = stock.borrow(id);
        return new BorrowResult(id, book.getTitle(), book.getStock(), pricing.price(id, failPrice));
    }

    @GetMapping("/api/debug/instance")
    public String instance() {
        return "instance=" + System.getenv().getOrDefault("HOSTNAME", "local") + " internalPort=" + port;
    }

    public record NewBook(@NotBlank @Size(max = 120) String title,
                          @NotBlank @Size(max = 80) String author,
                          @NotNull @PositiveOrZero Integer stock) { }
    public record BorrowResult(long id, String title, int stockLeft, double price) { }
}
