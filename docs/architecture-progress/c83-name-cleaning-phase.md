# C83 catalogue name-cleaning integration

Ported CatalogueNameCleaning191 and its four tests and wired MainSearch.cleanAllNames to the shared reference-identity pass. This replaces identityHashCode-based deduplication, which could skip distinct objects on hash collisions. It retains the existing database/live/movie traversal and cleanChName logic. This is a focused structural/correctness improvement, not a complete C83 merge. Domain tests, app debug build and project audit passed; no device/provider test.
