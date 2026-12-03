package com.example.dota.repo;

import com.example.dota.model.Tournament;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
    Optional<Tournament> findByName(String name);
}