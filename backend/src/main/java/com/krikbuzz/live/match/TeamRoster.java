package com.krikbuzz.live.match;

import java.util.List;

public final class TeamRoster {

    private TeamRoster() {}

    public static final List<String> INDIA_BATTERS = List.of(
            "R. Sharma", "Y. Jaiswal", "V. Kohli", "S. Yadav", "H. Pandya",
            "R. Pant", "R. Jadeja", "A. Patel", "J. Bumrah", "M. Siraj", "A. Singh"
    );

    public static final List<String> INDIA_BOWLERS = List.of(
            "J. Bumrah", "M. Siraj", "A. Singh", "H. Pandya", "R. Jadeja", "A. Patel"
    );

    public static final List<String> AUSTRALIA_BATTERS = List.of(
            "T. Head", "M. Marsh", "S. Smith", "G. Maxwell", "M. Stoinis",
            "J. Inglis", "T. David", "P. Cummins", "M. Starc", "A. Zampa", "J. Hazlewood"
    );

    public static final List<String> AUSTRALIA_BOWLERS = List.of(
            "M. Starc", "P. Cummins", "J. Hazlewood", "A. Zampa", "G. Maxwell", "M. Stoinis"
    );

    public static List<String> battersFor(String matchId, int inningsNumber) {
        return inningsNumber == 1 ? INDIA_BATTERS : AUSTRALIA_BATTERS;
    }

    public static List<String> bowlersFor(String matchId, int inningsNumber) {
        return inningsNumber == 1 ? AUSTRALIA_BOWLERS : INDIA_BOWLERS;
    }
}
