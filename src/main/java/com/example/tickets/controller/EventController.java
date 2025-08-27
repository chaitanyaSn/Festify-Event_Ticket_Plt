package com.example.tickets.controller;


import com.example.tickets.domain.Entity.Event;
import com.example.tickets.domain.dto.CreateEventRequest;
import com.example.tickets.domain.dto.CreateEventRequestDto;
import com.example.tickets.domain.dto.CreateEventResponseDto;
import com.example.tickets.domain.dto.ListEventResponseDto;
import com.example.tickets.mapper.EventMapper;
import com.example.tickets.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/events")
@RequiredArgsConstructor
public class EventController {
    private final EventMapper eventMapper;
    private final EventService eventService;
    @PostMapping
    public ResponseEntity<CreateEventResponseDto> createEvent(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateEventRequestDto createEventRequestDto) {
// Convert DTO to domain object
        CreateEventRequest createEventRequest = eventMapper.fromDto(createEventRequestDto);
// Extract user ID from JWT
        UUID userId = UUID.fromString(jwt.getSubject());
// Create the event
        Event createdEvent = eventService.createEvent(userId, createEventRequest);
// Convert response to DTO
        CreateEventResponseDto createEventResponseDto = eventMapper.toDto(createdEvent);
        return new ResponseEntity<>(createEventResponseDto, HttpStatus.CREATED);
    }
    @GetMapping
    public ResponseEntity<Page<ListEventResponseDto>> listEvents(
            @AuthenticationPrincipal Jwt jwt, Pageable pageable
    ) {
        UUID userId = parseUserId(jwt);
        Page<Event> events = eventService.listEventsForOrganizer(userId, pageable);
        return ResponseEntity.ok(
                events.map(eventMapper::toListEventResponseDto)
        );
    }

    private UUID parseUserId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null) {
            throw new IllegalArgumentException("Invalid JWT: subject is missing");
        }
        return UUID.fromString(jwt.getSubject());
    }
}
