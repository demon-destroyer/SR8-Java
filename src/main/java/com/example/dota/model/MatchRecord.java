package com.example.dota.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "matches")
public class MatchRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Вкажіть команду Radiant")
    @Column(name = "radiant_team", nullable = false)
    private String radiantTeam;

    @NotBlank(message = "Вкажіть команду Dire")
    @Column(name = "dire_team", nullable = false)
    private String direTeam;

    @Min(0)
    @Column(name = "radiant_score", nullable = false)
    private int radiantScore;

    @Min(0)
    @Column(name = "dire_score", nullable = false)
    private int direScore;

    @NotBlank(message = "Вкажіть переможця")
    @Column(nullable = false)
    private String winner;

    @Min(value = 10, message = "Мінімум 10 хв")
    @Max(value = 240, message = "Максимум 240 хв")
    @Column(name = "duration_min", nullable = false)
    private int durationMin;

    @Column(name = "radiant_picks")
    private String radiantPicks;

    @Column(name = "dire_picks")
    private String direPicks;

    @Column(name = "radiant_bans")
    private String radiantBans;

    @Column(name = "dire_bans")
    private String direBans;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tournament_id")
    private Tournament tournament;

    public Long getId() { return id; }
    public String getRadiantTeam() { return radiantTeam; }
    public void setRadiantTeam(String radiantTeam) { this.radiantTeam = radiantTeam; }
    public String getDireTeam() { return direTeam; }
    public void setDireTeam(String direTeam) { this.direTeam = direTeam; }
    public int getRadiantScore() { return radiantScore; }
    public void setRadiantScore(int radiantScore) { this.radiantScore = radiantScore; }
    public int getDireScore() { return direScore; }
    public void setDireScore(int direScore) { this.direScore = direScore; }
    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }
    public int getDurationMin() { return durationMin; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }
    public String getRadiantPicks() { return radiantPicks; }
    public void setRadiantPicks(String radiantPicks) { this.radiantPicks = radiantPicks; }
    public String getDirePicks() { return direPicks; }
    public void setDirePicks(String direPicks) { this.direPicks = direPicks; }
    public String getRadiantBans() { return radiantBans; }
    public void setRadiantBans(String radiantBans) { this.radiantBans = radiantBans; }
    public String getDireBans() { return direBans; }
    public void setDireBans(String direBans) { this.direBans = direBans; }
    public Tournament getTournament() { return tournament; }
    public void setTournament(Tournament tournament) { this.tournament = tournament; }
}