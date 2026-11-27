package kz.iitu.springlab.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    BookRepository repository;

    @Autowired
    TestEntityManager em;

    @Test
    void shouldFindOnlyAvailableBooksOfThatAuthor() {
        Book availableBook = new Book(null, "Dune", "Herbert", 1965);
        em.persist(availableBook);

        Book unavailableBook = new Book(null, "Dune Messiah", "Herbert", 1969);
        unavailableBook.setAvailable(false);
        em.persist(unavailableBook);

        em.flush();
        em.clear(); 

        var found = repository.findByAuthorAndAvailableTrue("Herbert");

        assertThat(found).extracting(Book::getTitle)
                .containsExactly("Dune");
    }

    @Test
    void shouldNotFindBooksOfOtherAuthors() {
        Book book = new Book(null, "Dune", "Herbert", 1965);
        em.persist(book);
        
        em.flush();
        em.clear();

        var found = repository.findByAuthorAndAvailableTrue("Tolkien");

        assertThat(found).isEmpty();
    }
}
