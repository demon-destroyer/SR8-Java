package com.example.dota.repo;

import com.example.dota.model.MatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository extends JpaRepository<MatchRecord, Long> {}