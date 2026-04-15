package com.epam.rd.autocode.spring.project.repo.spec;

import com.epam.rd.autocode.spring.project.dto.filter.BookFilter;
import com.epam.rd.autocode.spring.project.model.Book;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class BookSpecification {

    public static Specification<Book> withFilter(BookFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getName() != null && !filter.getName().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")),
                        "%" + filter.getName().toLowerCase() + "%"));
            }
            if (filter.getGenre() != null) {
                predicates.add(cb.equal(root.get("genre"), filter.getGenre()));
            }
            if (filter.getAuthor() != null && !filter.getAuthor().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("author")),
                        "%" + filter.getAuthor().toLowerCase() + "%"));
            }
            if (filter.getAgeGroup() != null) {
                predicates.add(cb.equal(root.get("ageGroup"), filter.getAgeGroup()));
            }
            if (filter.getLanguage() != null) {
                predicates.add(cb.equal(root.get("language"), filter.getLanguage()));
            }
            if (filter.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
            }
            if (filter.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
            }
            if (filter.getPublicationDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("publicationDate"), filter.getPublicationDateFrom()));
            }
            if (filter.getPublicationDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("publicationDate"), filter.getPublicationDateTo()));
            }
            if (filter.getMinPages() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("pages"), filter.getMinPages()));
            }
            if (filter.getMaxPages() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("pages"), filter.getMaxPages()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
