# DLNA feature

`:feature:dlna` owns control, relay, and media-transport implementations. Redirect/status handling in `DlnaMediaHttp191` stays beside the DLNA proxy adapter; its tests are module-local. It depends on Domain redirect policy and Data's shared origin/header policy. App retains screen, Activity, and Main composition adapters.
