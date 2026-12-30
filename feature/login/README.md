# Login feature ownership

`:feature:login` owns the `fb_session` SharedPreferences adapter and the platform-neutral `LoginAuthUi191` port implemented by App's Android login screen. Firebase admission orchestration and screen lifecycle remain in `:app` because they integrate app-owned providers and host navigation. Session key behavior is covered by module-local tests.
