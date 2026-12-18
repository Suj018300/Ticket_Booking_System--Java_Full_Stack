package com.devtiro.tickets.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.devtiro.tickets.domain.entities.Event;
import com.devtiro.tickets.domain.entities.EventStatusEnum;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@DataJpaTest
class EventRepositoryTest {

  @Autowired
  private EventRepository eventRepository;

  @BeforeEach
  void seedEvents() {
    eventRepository.deleteAll();
    eventRepository.saveAll(List.of(
        event("North Hall Concert", "Grand North Hall", EventStatusEnum.PUBLISHED,
            "2026-06-10T18:00:00", "2026-06-10T22:00:00"),
        event("North Festival", "North Park", EventStatusEnum.PUBLISHED,
            "2026-06-20T10:00:00", "2026-06-21T23:00:00"),
        event("Later Concert", "Grand North Hall", EventStatusEnum.PUBLISHED,
            "2026-07-10T18:00:00", "2026-07-10T22:00:00"),
        event("Draft Concert", "Grand North Hall", EventStatusEnum.DRAFT,
            "2026-06-12T18:00:00", "2026-06-12T22:00:00")
    ));
  }

  @Test
  void publishedSpecificationCombinesCaseInsensitiveVenueAndOverlappingDates() {
    Page<Event> results = eventRepository.findAll(
        EventSpecifications.publishedEvents(
            "festival",
            LocalDate.parse("2026-06-15"),
            LocalDate.parse("2026-06-20"),
            "nOrTh"
        ),
        PageRequest.of(0, 10)
    );

    assertEquals(1, results.getTotalElements());
    assertEquals("North Festival", results.getContent().get(0).getName());
  }

  @Test
  void publishedSpecificationDoesNotReturnDraftEvents() {
    Page<Event> results = eventRepository.findAll(
        EventSpecifications.publishedEvents(
            null,
            LocalDate.parse("2026-06-10"),
            LocalDate.parse("2026-06-12"),
            "Grand North Hall"
        ),
        PageRequest.of(0, 10)
    );

    assertEquals(1, results.getTotalElements());
    assertEquals("North Hall Concert", results.getContent().get(0).getName());
  }

  @Test
  void publishedSpecificationFiltersVenueWithoutDates() {
    Page<Event> results = eventRepository.findAll(
        EventSpecifications.publishedEvents(null, null, null, "nOrTh"),
        PageRequest.of(0, 10)
    );

    assertEquals(3, results.getTotalElements());
  }

  @Test
  void publishedSpecificationSupportsFromOnly() {
    Page<Event> results = eventRepository.findAll(
        EventSpecifications.publishedEvents(
            "festival", LocalDate.parse("2026-06-15"), null, null
        ),
        PageRequest.of(0, 10)
    );

    assertEquals(1, results.getTotalElements());
    assertEquals("North Festival", results.getContent().get(0).getName());
  }

  @Test
  void publishedSpecificationSupportsToOnly() {
    Page<Event> results = eventRepository.findAll(
        EventSpecifications.publishedEvents(
            null, null, LocalDate.parse("2026-06-10"), null
        ),
        PageRequest.of(0, 10)
    );

    assertEquals(1, results.getTotalElements());
    assertEquals("North Hall Concert", results.getContent().get(0).getName());
  }

  private Event event(
      String name,
      String venue,
      EventStatusEnum status,
      String start,
      String end
  ) {
    LocalDateTime now = LocalDateTime.parse("2026-01-01T00:00:00");
    Event event = new Event();
    event.setName(name);
    event.setVenue(venue);
    event.setStatus(status);
    event.setStart(LocalDateTime.parse(start));
    event.setEnd(LocalDateTime.parse(end));
    event.setCreatedAt(now);
    event.setUpdatedAt(now);
    return event;
  }
}
