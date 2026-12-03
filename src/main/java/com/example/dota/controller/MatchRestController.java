package com.example.dota.controller;

import com.example.dota.model.MatchRecord;
import com.example.dota.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchRestController {
    private final MatchService service;

    public MatchRestController(MatchService service) {
        this.service = service;
    }

    @Operation(summary = "Отримати всі матчі")
    @GetMapping
    public List<MatchRecord> getAll() {
        return service.getAllMatches();
    }

    @Operation(summary = "Додати новий матч (лише ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatchRecord create(@Valid @RequestBody MatchRecord match, @RequestParam Long tournamentId) {
        return service.saveMatch(match, tournamentId);
    }

    @Operation(summary = "Видалити матч (лише ADMIN)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteMatch(id);
    }
}