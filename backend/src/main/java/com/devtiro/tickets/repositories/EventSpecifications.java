package com.devtiro.tickets.repositories;

import com.devtiro.tickets.domain.entities.Event;
import com.devtiro.tickets.domain.entities.EventStatusEnum;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public final class EventSpecifications {

  private EventSpecifications() {
  }

  public static Specification<Event> publishedEvents(
      String query,
      LocalDate from,
      LocalDate to,
      String venue
  ) {
    return (root, criteriaQuery, criteriaBuilder) -> {
      List<Predicate> predicates = new ArrayList<>();
      predicates.add(criteriaBuilder.equal(
          root.<EventStatusEnum>get("status"), EventStatusEnum.PUBLISHED
      ));

      if (query != null && !query.trim().isEmpty()) {
        for (String term : query.trim().split("\\s+")) {
          String searchPattern = likePattern(term);
          predicates.add(criteriaBuilder.or(
              criteriaBuilder.like(
                  criteriaBuilder.lower(root.<String>get("name")),
                  searchPattern,
                  '\\'
              ),
              criteriaBuilder.like(
                  criteriaBuilder.lower(root.<String>get("venue")),
                  searchPattern,
                  '\\'
              )
          ));
        }
      }

      if (from != null) {
        LocalDateTime fromStart = from.atStartOfDay();
        predicates.add(criteriaBuilder.or(
            criteriaBuilder.greaterThanOrEqualTo(
                root.<LocalDateTime>get("end"), fromStart
            ),
            criteriaBuilder.and(
                criteriaBuilder.isNull(root.<LocalDateTime>get("end")),
                criteriaBuilder.greaterThanOrEqualTo(
                    root.<LocalDateTime>get("start"), fromStart
                )
            )
        ));
      }

      if (to != null) {
        LocalDateTime toExclusive = to.plusDays(1).atStartOfDay();
        predicates.add(criteriaBuilder.lessThan(root.<LocalDateTime>get("start"), toExclusive));
      }

      if (from != null || to != null) {
        predicates.add(criteriaBuilder.isNotNull(root.<LocalDateTime>get("start")));
      }

      if (venue != null && !venue.trim().isEmpty()) {
        predicates.add(criteriaBuilder.like(
            criteriaBuilder.lower(root.<String>get("venue")),
            likePattern(venue.trim()),
            '\\'
        ));
      }

      return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
    };
  }

  private static String likePattern(String value) {
    String escaped = value.toLowerCase(Locale.ROOT)
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_");
    return "%" + escaped + "%";
  }
}
