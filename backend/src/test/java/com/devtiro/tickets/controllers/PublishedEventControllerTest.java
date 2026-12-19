package com.devtiro.tickets.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devtiro.tickets.exceptions.EventFilterException;
import com.devtiro.tickets.mappers.EventMapper;
import com.devtiro.tickets.repositories.UserRepository;
import com.devtiro.tickets.services.EventService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PublishedEventController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class PublishedEventControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private EventService eventService;

  @MockitoBean
  private EventMapper eventMapper;

  @MockitoBean
  private UserRepository userRepository;

  @Test
  void listPublishedEventsParsesAndPassesFiltersAndPageable() throws Exception {
    when(eventService.filterPublishedEvents(
        eq("concert"),
        eq(LocalDate.parse("2026-06-01")),
        eq(LocalDate.parse("2026-06-30")),
        eq("Hall"),
        any(Pageable.class)
    )).thenReturn(Page.empty());

    mockMvc.perform(get("/api/v1/published-events")
            .param("q", "concert")
            .param("from", "2026-06-01")
            .param("to", "2026-06-30")
            .param("venue", "Hall")
            .param("page", "2")
            .param("size", "7"))
        .andExpect(status().isOk());

    verify(eventService).filterPublishedEvents(
        eq("concert"),
        eq(LocalDate.parse("2026-06-01")),
        eq(LocalDate.parse("2026-06-30")),
        eq("Hall"),
        org.mockito.ArgumentMatchers.argThat(pageable ->
            pageable.getPageNumber() == 2 && pageable.getPageSize() == 7
        )
    );
  }

  @Test
  void listPublishedEventsDefaultsOptionalFiltersToNull() throws Exception {
    when(eventService.filterPublishedEvents(
        eq(null), eq(null), eq(null), eq(null), any(Pageable.class)
    )).thenReturn(Page.empty());

    mockMvc.perform(get("/api/v1/published-events"))
        .andExpect(status().isOk());

    verify(eventService).filterPublishedEvents(
        eq(null), eq(null), eq(null), eq(null),
        org.mockito.ArgumentMatchers.argThat(pageable ->
            pageable.getPageNumber() == 0 && pageable.getPageSize() == 20
        )
    );
  }

  @Test
  void reversedDateRangeReturnsBadRequestErrorDto() throws Exception {
    doThrow(new EventFilterException("'from' date must be on or before 'to' date"))
        .when(eventService)
        .filterPublishedEvents(
            eq(null),
            eq(LocalDate.parse("2026-06-30")),
            eq(LocalDate.parse("2026-06-01")),
            eq(null),
            any(Pageable.class)
        );

    mockMvc.perform(get("/api/v1/published-events")
            .param("from", "2026-06-30")
            .param("to", "2026-06-01"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value(
            "'from' date must be on or before 'to' date"
        ));
  }
}
