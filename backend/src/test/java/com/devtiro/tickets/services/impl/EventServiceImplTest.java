package com.devtiro.tickets.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.devtiro.tickets.domain.entities.Event;
import com.devtiro.tickets.domain.entities.EventStatusEnum;
import com.devtiro.tickets.exceptions.EventFilterException;
import com.devtiro.tickets.repositories.EventRepository;
import com.devtiro.tickets.repositories.UserRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class EventServiceImplTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private EventRepository eventRepository;

  @InjectMocks
  private EventServiceImpl eventService;

  private final Pageable pageable = PageRequest.of(0, 10);

  @Test
  void filterPublishedEventsWithoutFiltersUsesPublishedList() {
    Page<Event> expected = Page.empty(pageable);
    when(eventRepository.findByStatus(
        EventStatusEnum.PUBLISHED, pageable
    )).thenReturn(expected);

    Page<Event> actual = eventService.filterPublishedEvents(null, null, null, null, pageable);

    assertSame(expected, actual);
    verify(eventRepository).findByStatus(EventStatusEnum.PUBLISHED, pageable);
    verify(eventRepository, never()).findAll(any(Specification.class), eq(pageable));
  }

  @Test
  void filterPublishedEventsByVenue() {
    Page<Event> expected = Page.empty(pageable);
    when(eventRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expected);

    Page<Event> actual = eventService.filterPublishedEvents(null, null, null, "Harbor", pageable);

    assertSame(expected, actual);
    verify(eventRepository).findAll(any(Specification.class), eq(pageable));
  }

  @Test
  void filterPublishedEventsByDateRange() {
    Page<Event> expected = Page.empty(pageable);
    when(eventRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expected);

    Page<Event> actual = eventService.filterPublishedEvents(
        null, LocalDate.parse("2026-06-01"), LocalDate.parse("2026-06-30"), null, pageable
    );

    assertSame(expected, actual);
    verify(eventRepository).findAll(any(Specification.class), eq(pageable));
  }

  @Test
  void filterPublishedEventsWithCombinedFilters() {
    Page<Event> expected = Page.empty(pageable);
    when(eventRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expected);

    Page<Event> actual = eventService.filterPublishedEvents(
        "concert", LocalDate.parse("2026-06-01"), LocalDate.parse("2026-06-30"),
        "Harbor", pageable
    );

    assertSame(expected, actual);
    verify(eventRepository).findAll(any(Specification.class), eq(pageable));
  }

  @Test
  void filterPublishedEventsRejectsReversedDateRange() {
    assertThrows(EventFilterException.class, () -> eventService.filterPublishedEvents(
        null, LocalDate.parse("2026-06-30"), LocalDate.parse("2026-06-01"), null, pageable
    ));

    verifyNoInteractions(eventRepository);
  }

  @Test
  void filterPublishedEventsReturnsEmptyPageWhenNothingMatches() {
    Page<Event> empty = Page.empty(pageable);
    when(eventRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(empty);

    Page<Event> actual = eventService.filterPublishedEvents(null, null, null, "unknown", pageable);

    assertEquals(0, actual.getTotalElements());
    assertEquals(0, actual.getNumberOfElements());
  }

  @Test
  void qOnlySearchPreservesExistingFullTextQueryPath() {
    Page<Event> expected = Page.empty(pageable);
    when(eventRepository.searchEvents("concert", pageable)).thenReturn(expected);

    Page<Event> actual = eventService.filterPublishedEvents("concert", null, null, null, pageable);

    assertSame(expected, actual);
    verify(eventRepository).searchEvents("concert", pageable);
  }
}
