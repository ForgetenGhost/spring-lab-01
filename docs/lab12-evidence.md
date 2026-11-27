# Lab 12 — evidence

Variant 8 (CatalogueService -> in this project BookService.search). Branch: search with no results. Package reported: kz.iitu.springlab.catalog.

## Docker
```
 Server Version: 24.0.5
```

## ./mvnw clean verify — before the extra test
```
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
```

## ./mvnw clean verify — after the extra test
```
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
```

## Testcontainers log (PostgreSQL container started during the build)
```
14:25:02.128 [main] INFO tc.testcontainers/ryuk:0.14.0 -- Creating container for image: testcontainers/ryuk:0.14.0
14:25:03.071 [main] INFO tc.testcontainers/ryuk:0.14.0 -- Container testcontainers/ryuk:0.14.0 started in PT0.94180308S
14:25:03.503 [main] INFO tc.postgres:17-alpine -- Creating container for image: postgres:17-alpine
14:25:03.563 [main] INFO tc.postgres:17-alpine -- Container postgres:17-alpine is starting: 414f10556aaac85865ac3f57de94e33b3e7a33a077d20b83e352ea2537619dcc
```

## JaCoCo: BEFORE (yellow line = only one way through the condition was taken)
```
package kz.iitu.springlab.catalog: line 76.2% (32/42), branch 37.5% (3/8)
  YELLOW line 17: if (author == null || author.isBlank()) {   (branches covered 1, missed 3)
  RED    line 20: return repository.findAll().stream()
  RED    line 21: .filter(b -> b.getAuthor().equalsIgnoreCase(author))
  RED    line 22: .toList();
  YELLOW line 27: if (title == null || title.isBlank()) {   (branches covered 2, missed 2)
  RED    line 28: return repository.findAll();
  RED    line 44: .orElseThrow(() -> new BookNotFoundException(id));
  RED    line 51: repository.deleteById(id);
  RED    line 52: }
```

## JaCoCo: AFTER the parameterized test BookServiceBlankSearchTest
```
package kz.iitu.springlab.catalog: line 78.6% (33/42), branch 62.5% (5/8)
  YELLOW line 17: if (author == null || author.isBlank()) {   (branches covered 1, missed 3)
  RED    line 20: return repository.findAll().stream()
  RED    line 21: .filter(b -> b.getAuthor().equalsIgnoreCase(author))
  RED    line 22: .toList();
  RED    line 44: .orElseThrow(() -> new BookNotFoundException(id));
  RED    line 51: repository.deleteById(id);
  RED    line 52: }
```

The search() condition was yellow (2 of 4 branches); the new test takes the null / empty / blank way, so the line is green.

## Uncovered branch (my answer)
BookService.findAll(author) with a non-blank author is still not covered by any test. It should be tested: it is real filtering logic reachable through ?author=, and testing it would also show it filters in memory instead of in the database.

## Decisions
- Slice test security: @WithMockUser(roles = ADMIN) plus csrf() on the POST; security was not switched off.
- Integration test: HTTP Basic (admin / admin123) against the real PostgreSQL container with Flyway migrations enabled. The API got httpBasic and CSRF is ignored for /api/**.
- H2 is used in @DataJpaTest (embedded) and in contextLoads (src/test/resources/application.properties). It is NOT used by the integration test.
