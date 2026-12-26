package com.example.backend_pj4.infrastructure.database.specifications;

import java.util.ArrayList;
import java.util.Locale;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import com.example.backend_pj4.domain.repository.filter.ReportFilter;
import com.example.backend_pj4.infrastructure.database.entities.ReportJpaEntity;

public final class ReportSpecifications {
    private ReportSpecifications() {}
    public static Specification<ReportJpaEntity> matching(ReportFilter filter) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            if (filter.reporterId() != null) predicates.add(cb.equal(root.get("reporter").get("id"), filter.reporterId()));
            if (filter.status() != null) predicates.add(cb.equal(root.get("status"), filter.status()));
            if (filter.targetType() != null) predicates.add(cb.equal(root.get("targetType"), filter.targetType()));
            if (filter.search() != null && !filter.search().isBlank())
                predicates.add(cb.like(cb.lower(root.get("description")), "%" + filter.search().toLowerCase(Locale.ROOT) + "%"));
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
