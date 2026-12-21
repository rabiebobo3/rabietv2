# Login feature ownership

`:feature:login` owns the `fb_session` SharedPreferences adapter. Authentication UI, Firebase admission orchestration, and screen lifecycle remain in `:app` because they integrate app-owned providers and host navigation. Session key behavior is covered by module-local tests.
