package com.devtiro.tickets.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.devtiro.tickets.domain.dtos.GetTicketResponseDto;
import com.devtiro.tickets.domain.entities.Event;
import com.devtiro.tickets.domain.entities.Ticket;
import com.devtiro.tickets.domain.entities.TicketStatusEnum;
import com.devtiro.tickets.domain.entities.TicketType;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class TicketMapperTest {

  private final TicketMapper ticketMapper = Mappers.getMapper(TicketMapper.class);

  @Test
  void ticketDetailsIncludeTicketTypeNameAndDescriptionSeparately() {
    Event event = new Event();
    event.setName("Summer Concert");
    event.setVenue("Main Hall");

    TicketType ticketType = new TicketType();
    ticketType.setName("Balcony");
    ticketType.setDescription("Upper-level seating");
    ticketType.setPrice(45.0);
    ticketType.setEvent(event);

    Ticket ticket = new Ticket();
    ticket.setStatus(TicketStatusEnum.PURCHASED);
    ticket.setTicketType(ticketType);

    GetTicketResponseDto response = ticketMapper.toGetTicketResponseDto(ticket);

    assertEquals("Balcony", response.getTicketTypeName());
    assertEquals("Upper-level seating", response.getDescription());
  }
}
