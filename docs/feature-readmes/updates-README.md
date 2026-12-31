# Updates — تحديثات التطبيق

- سياسة التحديث وإثبات الحزمة والبوابات المشتركة مملوكة لـDomain.
- إجراءات التنزيل والتثبيت وFirebase/Activity integration تبقى App-host code لأنها تعتمد على موارد Android والمضيف.
- حالات الشاشة أصبحت ضمن مالكيها: `HomeUpdateState191` و`HomeUpdateBinding191` في `:feature:home`، و`LoginUpdateState191` و`LoginContinuation191` في `:feature:login`.
- أزيلت وحدة `:feature:updates` المستقلة بعد توزيع كل حالة على ميزة الشاشة المالكة؛ لا توجد وحدة Gradle فارغة أو اعتماد sibling زائد.
