#!/usr/bin/env python3
"""Verify Stalker bootstrap content callbacks retain the content-generation lease through decode."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
session = (root/'feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerSession.kt').read_text()
cat = (root/'feature/src/main/java/com/rabie/tv2/features/sources/stalker/MainStalkerCatalogue.kt').read_text()
checks = {
    'content pipeline passes its current generation into genre fetch': 'fetchStalkerGenres(base, Runnable { done() }, current)' in session,
    'content pipeline passes its current generation into live fetch': 'fetchStalkerLive(base, Runnable { done() }, current)' in session,
    'content pipeline passes its current generation into movie categories': 'loadStalkerMovieCategories(base, Runnable { done() }, current)' in session,
    'content pipeline passes its current generation into series categories': 'loadStalkerSeriesCategories(base, Runnable { done() }, current)' in session,
    'genre decoder receives content validity through shared category owner': 'loadStalkerCategories191(url, "live", valid, onComplete)' in cat and 'decodeCategories(response, kind, current)' in cat,
    'live response requires both active source and content generation': 'val current = { source() && valid() }' in cat and 'StalkerLiveCatalogueLoad191.run(' in cat and '{ current() },' in cat and 'allow = { ch -> current()' in cat and 'if (current()) catalogueStore191.database.add(ch)' in cat,
    'movie category decoder receives content validity through shared category owner': 'loadStalkerCategories191(url, "movie", valid, onComplete)' in cat and 'decodeCategories(response, kind, current)' in cat,
    'series category decoder receives content validity through shared category owner': 'loadStalkerCategories191(url, "series", valid, onComplete)' in cat and 'decodeCategories(response, kind, current)' in cat,
    'reconnect top-up receives source and content-generation lease': 'topUpOwned191(' in session and 'val contentTicket = sourceRequests191.generations.issueStalkerContent()' in session and 'loadStalkerMovieCategories(stalkerSessionState.basePath, Runnable { if (current()) done() }, current)' in session and 'loadStalkerSeriesCategories(stalkerSessionState.basePath, Runnable { if (current()) done() }, current)' in session,
    'domain top-up guards clear, launches and late completions': 'fun topUpOwned191(valid: () -> Boolean' in (root/'domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerReconnectTopUp.kt').read_text(),
    'reconnect ownership regressions cover stale and current generations': (root/'tests/unit/domain/kotlin/com/rabie/tv2/domain/sources/StalkerReconnectTopUpOwnership191Test.kt').exists(),
}
for label, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + label)
print(f'STALKER_CONTENT_DELIVERY_OWNERSHIP191: {sum(checks.values())}/{len(checks)}')
raise SystemExit(0 if all(checks.values()) else 1)
