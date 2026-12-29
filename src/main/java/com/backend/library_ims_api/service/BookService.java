package com.backend.library_ims_api.service;

import com.backend.library_ims_api.dto.BookRequest;
import com.backend.library_ims_api.dto.BookResponse;
import com.backend.library_ims_api.entity.Book;
import com.backend.library_ims_api.entity.Category;
import com.backend.library_ims_api.exception.ConflictException;
import com.backend.library_ims_api.exception.ResourceNotFoundException;
import com.backend.library_ims_api.repository.BookRepository;
import com.backend.library_ims_api.repository.CategoryRepository;
import com.backend.library_ims_api.repository.LoanRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final LoanRepository loanRepository;

    public BookService(BookRepository bookRepository,
                       CategoryRepository categoryRepository,
                       LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        String isbn = request.isbn().trim();

        if (bookRepository.existsByIsbn(isbn)) {
            throw new ConflictException("Buku dengan ISBN " + isbn + " sudah ada");
        }

        Category category = getCategory(request.categoryId());
        Integer stock = request.stock() == null ? 0 : request.stock();

        Book book = new Book();
        applyRequest(book, request, category, isbn, stock);

        return toResponse(bookRepository.save(book));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findAll() {
        return bookRepository.findAll(Sort.by(Sort.Direction.ASC, "bookId"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Long bookId) {
        return toResponse(getBook(bookId));
    }

    @Transactional
    public BookResponse update(Long bookId, BookRequest request) {
        Book book = getBook(bookId);
        String isbn = request.isbn().trim();

        bookRepository.findByIsbn(isbn)
                .filter(existing -> !existing.getBookId().equals(bookId))
                .ifPresent(existing -> {
                    throw new ConflictException("Buku dengan ISBN " + isbn + " sudah ada");
                });

        Category category = getCategory(request.categoryId());
        Integer stock = request.stock() == null ? book.getStock() : request.stock();

        applyRequest(book, request, category, isbn, stock);

        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long bookId) {
        Book book = getBook(bookId);

        if (loanRepository.existsByBook_BookId(bookId)) {
            throw new ConflictException("Buku tidak dapat dihapus karena memiliki riwayat peminjaman");
        }

        bookRepository.delete(book);
    }

    private Book getBook(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Buku tidak ditemukan dengan id: " + bookId));
    }

    private Category getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Kategori tidak ditemukan dengan id: " + categoryId));
    }

    private void applyRequest(Book book, BookRequest request, Category category, String isbn, Integer stock) {
        book.setCategory(category);
        book.setIsbn(isbn);
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setPublisher(normalizeNullable(request.publisher()));
        book.setPublicationYear(request.publicationYear());
        book.setStock(stock);
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getBookId(),
                book.getCategory().getCategoryId(),
                book.getCategory().getCategoryName(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublisher(),
                book.getPublicationYear(),
                book.getStock()
        );
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
