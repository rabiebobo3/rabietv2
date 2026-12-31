# Login feature ownership

`:feature:login` owns login presentation and typed App-resource contract, session preferences, Firebase authentication orchestration/providers, notification-permission capability, offline-entry contracts, and the Login update workflow/state/result handling. Login presentation and Android screen lifecycle are composed by App, which supplies the themed update-dialog builder, Firebase database reference, navigation to Downloads/Home, and app resources through narrow adapters.

Update policy and archive verification remain in `:domain` and `:core`; the Login feature owns the screen flow that consumes them. Login session and update state behavior is covered by module-local tests.
