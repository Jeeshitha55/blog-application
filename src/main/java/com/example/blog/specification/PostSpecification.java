package com.example.blog.specification;

import com.example.blog.entity.Post;
import com.example.blog.entity.Tags;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PostSpecification {
    public static Specification<Post> filterPosts(
            String keyword,
            String author,
            List<Long> tagIds,
            LocalDateTime startDate,
            LocalDateTime endDate
          //  String filterType
    ) {

        return (root, query, cb) -> {
            query.distinct(true);
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {

                String search = "%" + keyword.trim().toLowerCase() + "%";

                Join<Post, Tags> keywordTagJoin =
                        root.join("tags", JoinType.LEFT);

                Predicate keywordPredicate = cb.or(
                        cb.like(cb.lower(root.get("title")), search),
                        cb.like(cb.lower(root.get("content")), search),
                        cb.like(cb.lower(root.get("author")), search),
                        cb.like(cb.lower(root.get("excerpt")), search),
                        cb.like(cb.lower(keywordTagJoin.get("name")), search)
                );

                predicates.add(keywordPredicate);
            }


            if (author != null && !author.isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("author")),
                                "%" + author.trim().toLowerCase() + "%"
                        )
                );
            }

            if (tagIds != null && !tagIds.isEmpty()) {

                Join<Post, Tags> tagJoin =
                        root.join("tags", JoinType.INNER);

                predicates.add(tagJoin.get("id").in(tagIds));
            }


            if (startDate != null && endDate != null) {
                predicates.add(
                        cb.between(
                                root.get("publishedAt"),
                                startDate,
                                endDate
                        )
                );
            } else if (startDate != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("publishedAt"),
                                startDate
                        )
                );
            } else if (endDate != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("publishedAt"),
                                endDate
                        )
                );
            }


            // 5. Combine active filters
            if (predicates.isEmpty()) {
                return cb.conjunction();
            }
//            if ("OR".equalsIgnoreCase(filterType)) {
//                return cb.or(
//                        predicates.toArray(new Predicate[0])
//                );
//            }
            return cb.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}

