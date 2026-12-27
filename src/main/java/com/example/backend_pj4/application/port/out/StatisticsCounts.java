package com.example.backend_pj4.application.port.out;

import java.time.Instant;

public interface StatisticsCounts {
    long users();
    long movies();
    long episodes();
    long qualifiedViews(Instant from, Instant toExclusive);
}
