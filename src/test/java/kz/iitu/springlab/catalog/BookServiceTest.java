package kz.iitu.springlab.catalog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    BookRepository repository;

    @InjectMocks
    BookService service;

    // 1. Happy path
    @Test
    void returnsTheBookWhenItExists() {
        given(repository.findById(1L)).willReturn(Optional.of(new Book(1L, "Dune", "Herbert", 1965)));

        Book found = service.findById(1L);

        assertThat(found.getTitle()).isEqualTo("Dune");
    }

    // 2. Not-found path
    @Test
    void throwsNotFoundWhenTheBookDoesNotExist() {
        given(repository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("Book with id 99 not found");
    }

    // 3. Interaction check with ArgumentCaptor
    @Test
    void archivingABookStoresItAsUnavailable() {
        given(repository.findById(1L)).willReturn(Optional.of(new Book(1L, "Dune", "Herbert", 1965)));

        service.archive(1L);

        var saved = ArgumentCaptor.forClass(Book.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().isAvailable()).isFalse();
    }

    // 4. Variant 8 branch: search with no results
    @Test
    void searchWithNoMatchesReturnsAnEmptyList() {
        given(repository.findByTitleContainingIgnoreCase("Unknown")).willReturn(List.of());

        var result = service.search("Unknown");

        assertThat(result).isEmpty();
    }
}
