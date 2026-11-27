package kz.iitu.springlab.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    // Метод для Task 3 (DataJpaTest) - ищем книги автора, которые доступны
    List<Book> findByAuthorAndAvailableTrue(String author);
    
    // Метод для твоего 8-го варианта (CatalogueService - поиск без результатов)
    List<Book> findByTitleContainingIgnoreCase(String title);
}
