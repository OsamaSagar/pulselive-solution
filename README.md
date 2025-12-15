Build
- Standard Maven project.
- Dependencies:
    - Apache Commons Lang (String utilities used for basic validation).
    - JUnit 6 (unit tests).

Assumptions and design notes
- I treated the provided models as out of scope to modify, so aggregation updates are implemented using immutable model
  logic (LeagueTableEntry instances are re-created and overwritten in the map as match results are processed).
- The goalDifference field comment mentions “average” and “absolute”. I interpreted goal difference using the standard
  football definition: cumulative signed goal difference (goalsFor - goalsAgainst). This aligns with common league table
  conventions and the required sorting tie-breakers. An “average” would also be inconsistent with an int field type.
- Team names are used as-is as map keys (no case-normalization). I assumed team names are provided consistently and
  should be treated as identifiers.
- Basic input validation is included (non-blank team names, non-negative scores), and invalid matches are filtered out.
  This is purely for demo purposes. In a production system, this would be handled via explicit error
  reporting/exceptions and configurable logging rather than silent filtering.
- A small JUnit test suite is included to validate aggregation and ordering rules, including tie-break scenarios and
  repeated matches.

AI use
- AI was used to supply initial unit test case structure, based on scenarios that I provided. Expected statistics were
  verified and corrected manually.
