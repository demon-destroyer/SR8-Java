package com.example.dota.service;

import com.example.dota.model.MatchRecord;
import com.example.dota.model.Tournament;
import com.example.dota.repo.MatchRepository;
import com.example.dota.repo.TournamentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
public class MatchService {
    private final MatchRepository matchRepo;
    private final TournamentRepository tournamentRepo;
    private final RestClient restClient = RestClient.create("https://api.opendota.com/api");

    public MatchService(MatchRepository matchRepo, TournamentRepository tournamentRepo) {
        this.matchRepo = matchRepo;
        this.tournamentRepo = tournamentRepo;
    }

    public List<MatchRecord> getAllMatches() {
        return matchRepo.findAll();
    }

    public List<Tournament> getAllTournaments() {
        return tournamentRepo.findAll();
    }

    public MatchRecord saveMatch(MatchRecord match, Long tournamentId) {
        Tournament tournament = tournamentRepo.findById(tournamentId)
                .orElseThrow(() -> new IllegalArgumentException("Турнір не знайдено"));
        match.setTournament(tournament);
        return matchRepo.save(match);
    }

    public void deleteMatch(Long id) {
        matchRepo.deleteById(id);
    }

    public int importLatestProMatches(int limit) {
        RestClient api = RestClient.builder()
                .baseUrl("https://api.opendota.com/api")
                .defaultHeader("User-Agent", "DotaTrackerStudentApp/1.0")
                .build();

        // 1. Завантажуємо довідник героїв
        Map<Integer, String> heroNames = new HashMap<>();
        JsonNode heroes = api.get().uri("/heroes").retrieve().body(JsonNode.class);
        if (heroes != null && heroes.isArray()) {
            for (JsonNode h : heroes) {
                heroNames.put(h.path("id").asInt(), h.path("localized_name").asText("Unknown"));
            }
        }

        // 2. Отримуємо список останніх про-матчів
        JsonNode matches = api.get().uri("/proMatches").retrieve().body(JsonNode.class);
        if (matches == null || !matches.isArray() || matches.isEmpty()) {
            throw new IllegalStateException("OpenDota API не повернуло матчів");
        }

        int importedCount = 0;

        // Перебираємо список, доки не знайдемо `limit` матчів із розпарсеним драфтом
        for (int i = 0; i < matches.size() && importedCount < limit; i++) {
            JsonNode summary = matches.get(i);
            long matchId = summary.path("match_id").asLong();

            try {
                // Невелика пауза, щоб не впиратися в ліміт запитів OpenDota
                Thread.sleep(250);

                JsonNode details = api.get().uri("/matches/" + matchId).retrieve().body(JsonNode.class);
                if (details == null || !details.has("picks_bans") || !details.get("picks_bans").isArray()
                        || details.get("picks_bans").isEmpty()) {
                    continue; // Пропускаємо матч, якщо реплей ще не розпарсений на OpenDota
                }

                List<String> rPicks = new ArrayList<>();
                List<String> dPicks = new ArrayList<>();
                List<String> rBans = new ArrayList<>();
                List<String> dBans = new ArrayList<>();

                for (JsonNode pb : details.get("picks_bans")) {
                    boolean isPick = pb.path("is_pick").asBoolean();
                    int team = pb.path("team").asInt(); // 0 = Radiant, 1 = Dire
                    int heroId = pb.path("hero_id").asInt();
                    String hero = heroNames.getOrDefault(heroId, "Hero #" + heroId);

                    if (isPick) {
                        if (team == 0) rPicks.add(hero);
                        else dPicks.add(hero);
                    } else {
                        if (team == 0) rBans.add(hero);
                        else dBans.add(hero);
                    }
                }

                String leagueName = summary.path("league_name").asText("Pro Tournament");
                if (leagueName.isBlank()) leagueName = "Pro Tournament";

                String radiant = summary.path("radiant_name").asText("Radiant");
                String dire = summary.path("dire_name").asText("Dire");

                // Беремо точний рахунок саме з деталей матчу
                int radiantScore = details.path("radiant_score").asInt(0);
                int direScore = details.path("dire_score").asInt(0);
                boolean radiantWin = details.path("radiant_win").asBoolean(summary.path("radiant_win").asBoolean());
                int durationMin = Math.max(10, details.path("duration").asInt(1800) / 60);

                final String finalLeague = leagueName;
                Tournament tournament = tournamentRepo.findByName(finalLeague)
                        .orElseGet(() -> {
                            Tournament t = new Tournament();
                            t.setName(finalLeague);
                            t.setTier("Pro Live");
                            return tournamentRepo.save(t);
                        });

                MatchRecord record = new MatchRecord();
                record.setRadiantTeam(radiant.isBlank() ? "Radiant" : radiant);
                record.setDireTeam(dire.isBlank() ? "Dire" : dire);
                record.setRadiantScore(radiantScore);
                record.setDireScore(direScore);
                record.setWinner(radiantWin ? record.getRadiantTeam() : record.getDireTeam());
                record.setDurationMin(durationMin);
                record.setRadiantPicks(String.join(", ", rPicks));
                record.setDirePicks(String.join(", ", dPicks));
                record.setRadiantBans(rBans.isEmpty() ? "—" : String.join(", ", rBans));
                record.setDireBans(dBans.isEmpty() ? "—" : String.join(", ", dBans));
                record.setTournament(tournament);

                matchRepo.save(record);
                importedCount++;
            } catch (Exception e) {
                System.err.println("Не вдалося завантажити деталі матчу " + matchId + ": " + e.getMessage());
            }
        }
        return importedCount;
    }
}