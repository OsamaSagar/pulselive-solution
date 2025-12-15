package com.pulselive.demo;

import org.apache.commons.lang3.StringUtils;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LeagueTable {

    private final Map<String, LeagueTableEntry> leagueTableEntries;

    public LeagueTable(final List<Match> matches) {
        leagueTableEntries = new HashMap<>();

        matches.stream()
                .filter(this::isValidMatch)
                .forEach(this::aggregateTeamStats);
    }

    public List<LeagueTableEntry> getTableEntries() {
        Comparator<LeagueTableEntry> comparator = Comparator.comparingInt(LeagueTableEntry::getPoints)
                .thenComparingInt(LeagueTableEntry::getGoalDifference)
                .thenComparingInt(LeagueTableEntry::getGoalsFor)
                .reversed()
                .thenComparing(LeagueTableEntry::getTeamName);

        return leagueTableEntries.values().stream()
                .sorted(comparator)
                .toList();
    }

    private void aggregateTeamStats(Match match) {
        updateTeamStats(match.getHomeTeam(), match.getHomeScore(), match.getAwayScore());
        updateTeamStats(match.getAwayTeam(), match.getAwayScore(), match.getHomeScore());
    }

    private void updateTeamStats(String teamName, int matchGoalsFor, int matchGoalsAgainst) {
        LeagueTableEntry teamEntry = leagueTableEntries.computeIfAbsent(
                teamName,
                k -> new LeagueTableEntry(k, 0, 0, 0, 0, 0, 0, 0, 0)
        );

        int played = teamEntry.getPlayed() + 1;
        int goalsFor = teamEntry.getGoalsFor() + matchGoalsFor;
        int goalsAgainst = teamEntry.getGoalsAgainst() + matchGoalsAgainst;
        int goalDifference = goalsFor - goalsAgainst;

        int won = teamEntry.getWon();
        int drawn = teamEntry.getDrawn();
        int lost = teamEntry.getLost();
        int points = teamEntry.getPoints();
        if (matchGoalsFor > matchGoalsAgainst) {
            won++;
            points += 3;
        } else if (matchGoalsFor == matchGoalsAgainst) {
            drawn++;
            points++;
        } else {
            lost++;
        }

        leagueTableEntries.put(
                teamName, new LeagueTableEntry(
                        teamName,
                        played,
                        won,
                        drawn,
                        lost,
                        goalsFor,
                        goalsAgainst,
                        goalDifference,
                        points
                )
        );
    }

    private boolean isValidMatch(Match match) {
        return StringUtils.isNotBlank(match.getHomeTeam())
                && StringUtils.isNotBlank(match.getAwayTeam())
                && match.getHomeScore() >= 0
                && match.getAwayScore() >= 0;
    }
}