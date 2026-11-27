package kz.iitu.springlab.catalog;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> findAll(String author) {
        if (author == null || author.isBlank()) {
            return repository.findAll();
        }
        return repository.findAll().stream()
                .filter(b -> b.getAuthor().equalsIgnoreCase(author))
                .toList();
    }

    // Вариант 8: Поиск по названию (может вернуть пустой список)
    public List<Book> search(String title) {
        if (title == null || title.isBlank()) {
            return repository.findAll();
        }
        return repository.findByTitleContainingIgnoreCase(title);
    }

    public Book findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    public Book create(Book book) {
        return repository.save(book);
    }

    public void archive(long id) {
        Book book = repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        book.setAvailable(false);
        repository.save(book);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long id) {
        repository.deleteById(id);
    }
}
