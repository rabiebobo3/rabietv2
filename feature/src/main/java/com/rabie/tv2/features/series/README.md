# Series feature ownership

Series browsing currently shares the catalogue navigation and paging state while source adapters own provider-specific season/episode handling. Common catalogue/search state remains in `features/catalogue` and `domain/catalogue`; this package is the target for series-only presentation/orchestration after that shared state is separated behind contracts.
