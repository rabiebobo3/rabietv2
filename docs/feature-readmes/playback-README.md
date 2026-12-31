# Playback / Player — التشغيل

- `:feature:playback` يملك جلسة التشغيل لكل شاشة وعقد الوصول الذي يحتاجه المشغّل لطلبات المصادر (`PlaybackSourceRuntimeAccess191`). App composition ينفّذ العقد فوق مالك Sources الحالي؛ لا يمرّر Player إلى `SourceRequests191` أو `Ultimate187Host` مباشرة.
- `:playback` يملك محركات وموارد Media3 المشتركة.
- ملفات `app/.../features/player` التي تتعامل مع Activity/Views/Media3 callbacks هي موائمات مضيف، وتبقى عند App؛ ليست سياسة مستقلة تُنقل لمجرد تقليل عدّاد الملفات.
- السياسات المحايدة للمنصة في `domain/.../playback`.
