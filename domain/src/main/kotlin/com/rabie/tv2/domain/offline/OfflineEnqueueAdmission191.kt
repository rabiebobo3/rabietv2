package com.rabie.tv2.domain.offline

/** Android-free admission and presentation-safety policy for a new offline download. */
object OfflineEnqueueAdmission191 {
    enum class Decision { PROCEED, ALREADY_PRESENT, PREVIOUS_FAILED }

    const val MAX_STORED_TITLE_LENGTH = 240
    const val GENERIC_FAILURE = "تعذر بدء التنزيل؛ تحقق من الاتصال أو صلاحية الرابط"

    /**
     * A key with no record proceeds. A recorded key blocks the new request: as already present when the
     * platform still reports a non-failed download, otherwise as a previous failure (including an unknown state).
     */
    fun decide(hasExistingRecord: Boolean, existingStatus: OfflineDownloadStatus191?): Decision = when {
        !hasExistingRecord -> Decision.PROCEED
        existingStatus != null && existingStatus != OfflineDownloadStatus191.FAILED -> Decision.ALREADY_PRESENT
        else -> Decision.PREVIOUS_FAILED
    }

    fun storedTitle(title: String): String = title.take(MAX_STORED_TITLE_LENGTH)

    private val SAFE_MESSAGES = setOf("مساحة التنزيل غير متاحة", "تعذر إنشاء مجلد التنزيل", "العنصر موجود في تنزيلاتي بالفعل", "يوجد تنزيل فاشل سابق؛ احذفه من تنزيلاتي ثم أعد المحاولة برابط جديد", "المساحة المتاحة لا تكفي لهذا التنزيل", "تم إلغاء عملية التنزيل")

    /** Never surface messages that may embed a URL or credential; fall back to the generic failure text. */
    fun userMessage(raw: String?): String =
        raw?.takeIf { it in SAFE_MESSAGES } ?: GENERIC_FAILURE
}
