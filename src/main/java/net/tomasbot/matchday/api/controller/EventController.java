/*
 * Copyright (c) 2022.
 *
 * This file is part of Matchday.
 *
 * Matchday is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Matchday is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Matchday.  If not, see <http://www.gnu.org/licenses/>.
 */

package net.tomasbot.matchday.api.controller;

import static net.tomasbot.matchday.common.Constants.LinkRelations.NEXT_LINK;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import net.tomasbot.matchday.api.resource.EventsResource;
import net.tomasbot.matchday.api.resource.EventsResource.EventsModeller;
import net.tomasbot.matchday.api.service.EventService;
import net.tomasbot.matchday.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
public class EventController {

  private final EventService eventService;
  private final EventsModeller eventAssembler;

  EventController(EventService eventService, EventsModeller eventAssembler) {
    this.eventService = eventService;
    this.eventAssembler = eventAssembler;
  }

  @ResponseBody
  @RequestMapping(
      value = {"", "/"},
      method = RequestMethod.GET)
  public ResponseEntity<EventsResource> fetchAllEvents(
      @RequestParam(name = "page", defaultValue = "0") int page,
      @RequestParam(name = "size", defaultValue = "16") int size) {
    Page<Event> events = eventService.fetchAllPaged(page, size);
    EventsResource resource = eventAssembler.toModel(events.getContent());

    if (events.hasNext())
      resource.add(
          linkTo(methodOn(EventController.class).fetchAllEvents(events.getNumber() + 1, size))
              .withRel(NEXT_LINK));

    return ResponseEntity.ok(resource);
  }
}
