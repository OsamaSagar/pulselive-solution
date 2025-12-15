package com.pulselive.demo;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LeagueTableTest {

    @ParameterizedTest
    @MethodSource("matchCases")
    public void testLeagueTable_shouldReturnCorrectOrder(List<Match> inputMatches, List<LeagueTableEntry> expectedOutput) {
        LeagueTable leagueTable = new LeagueTable(inputMatches);
        List<LeagueTableEntry> result = leagueTable.getTableEntries();

        assertEquals(expectedOutput, result, String.format("Test failed. Expected %s but was %s!", expectedOutput, result));
    }

    private static Stream<Arguments> matchCases() {
        return Stream.of(

                // Case 1: No ties needed (basic win/draw/loss + overall ordering)
                Arguments.of(
                        List.of(
                                new Match("Falcons", "Tigers", 2, 0),     // Falcons win
                                new Match("Dolphins", "Falcons", 1, 1),   // draw
                                new Match("Tigers", "Dolphins", 3, 1)     // Tigers win
                        ),
                        List.of(
                                new LeagueTableEntry("Falcons", 2, 1, 1, 0, 3, 1, 2, 4),
                                new LeagueTableEntry("Tigers", 2, 1, 0, 1, 3, 3, 0, 3),
                                new LeagueTableEntry("Dolphins", 2, 0, 1, 1, 2, 4, -2, 1)
                        )
                ),

                // Case 2: Tie on points -> goal difference decides
                // Alphas and Betas both 4 points; Betas have better GD, so Betas first.
                Arguments.of(
                        List.of(
                                new Match("Alphas", "Comets", 1, 0),   // Alphas win
                                new Match("Betas", "Comets", 2, 0),    // Betas win
                                new Match("Alphas", "Betas", 0, 0)     // draw
                        ),
                        List.of(
                                new LeagueTableEntry("Betas", 2, 1, 1, 0, 2, 0, 2, 4),
                                new LeagueTableEntry("Alphas", 2, 1, 1, 0, 1, 0, 1, 4),
                                new LeagueTableEntry("Comets", 2, 0, 0, 2, 0, 3, -3, 0)
                        )
                ),

                // Case 3: Tie on points + GD -> goalsFor decides
                // Alphas and Betas both 4 points and GD +1; Alphas have more GF, so Alphas first.
                Arguments.of(
                        List.of(
                                new Match("Alphas", "Comets", 2, 1),  // Alphas win
                                new Match("Betas", "Comets", 1, 0),   // Betas win
                                new Match("Alphas", "Betas", 0, 0)    // draw
                        ),
                        List.of(
                                new LeagueTableEntry("Alphas", 2, 1, 1, 0, 2, 1, 1, 4),
                                new LeagueTableEntry("Betas", 2, 1, 1, 0, 1, 0, 1, 4),
                                new LeagueTableEntry("Comets", 2, 0, 0, 2, 1, 3, -2, 0)
                        )
                ),

                // Case 4: Tie on points + GD + GF -> team name alphabetical decides
                // Alphas and Betas end identical -> "Alphas" should come before "Betas".
                Arguments.of(
                        List.of(
                                new Match("Alphas", "Comets", 0, 0),  // draw
                                new Match("Betas", "Comets", 0, 0),   // draw
                                new Match("Alphas", "Betas", 0, 0)    // draw
                        ),
                        List.of(
                                new LeagueTableEntry("Alphas", 2, 0, 2, 0, 0, 0, 0, 2),
                                new LeagueTableEntry("Betas", 2, 0, 2, 0, 0, 0, 0, 2),
                                new LeagueTableEntry("Comets", 2, 0, 2, 0, 0, 0, 0, 2)
                        )
                ),

                // Case 5: Same teams play multiple times (overwrite/update correctness)
                Arguments.of(
                        List.of(
                                new Match("Falcons", "Tigers", 2, 0),  // Falcons win
                                new Match("Falcons", "Tigers", 1, 3),  // Tigers win
                                new Match("Falcons", "Tigers", 2, 2)   // draw
                        ),
                        List.of(
                                new LeagueTableEntry("Falcons", 3, 1, 1, 1, 5, 5,  0, 4),
                                new LeagueTableEntry("Tigers",  3, 1, 1, 1, 5, 5,  0, 4)
                        )
                ),

                // Case 6: Repeated head-to-head + additional team affects ordering
                Arguments.of(
                        List.of(
                                new Match("Falcons", "Tigers", 2, 0),   // Falcons
                                new Match("Falcons", "Tigers", 0, 1),   // Tigers
                                new Match("Falcons", "Tigers", 3, 3),   // both
                                new Match("Dolphins", "Falcons", 0, 2)  // Falcons
                        ),
                        List.of(
                                new LeagueTableEntry("Falcons", 4, 2, 1, 1, 7, 4,  3, 7),
                                new LeagueTableEntry("Tigers",  3, 1, 1, 1, 4, 5, -1, 4),
                                new LeagueTableEntry("Dolphins",1, 0, 0, 1, 0, 2, -2, 0)
                        )
                )
        );
    }
}
