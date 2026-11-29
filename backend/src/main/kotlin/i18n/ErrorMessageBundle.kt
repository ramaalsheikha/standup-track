package com.standuptrack.app.i18n

/**
 * Localized error message bundles for the Ktor backend.
 *
 * Add new keys to both [english] and [arabic] maps to keep them in sync.
 * Keys are deliberately simple snake_case strings so they can be referenced
 * safely from anywhere in the codebase without risk of typos.
 */
object ErrorMessageBundle {

    // ── English ───────────────────────────────────────────────────────────────
    val english: Map<String, String> = mapOf(

        // Auth
        "invalid_credentials"        to "Invalid email or password",
        "token_expired"              to "Your session has expired. Please log in again",
        "token_invalid"              to "Invalid authentication token",
        "unauthorized"               to "Unauthorized. Please log in",
        "forbidden"                  to "You don't have permission to perform this action",

        // User management
        "user_not_found"             to "User not found",
        "email_already_exists"       to "An account with this email already exists",
        "cannot_delete_owner"        to "Cannot delete another OWNER",
        "cannot_change_owner_role"   to "Cannot change the role of an OWNER",
        "cannot_assign_owner_role"   to "Cannot assign the OWNER role",
        "different_organisation"     to "Cannot access a user from a different organisation",
        "invalid_user_id"            to "Invalid user ID format",
        "failed_to_delete_user"      to "Failed to delete user",
        "failed_to_update_role"      to "Failed to update role",
        "failed_to_create_user"      to "Failed to create user",
        "invalid_request_body"       to "Invalid request body",
        "user_id_required"           to "User ID is required",

        // Organisation
        "org_not_found"              to "Organisation not found",
        "org_name_required"          to "Organisation name is required",
        "org_name_too_short"         to "Organisation name must be at least 3 characters",
        "org_name_too_long"          to "Organisation name is too long (max 50 characters)",

        // Reports
        "report_not_found"           to "Report not found",
        "duplicate_report"           to "You have already submitted a report for today",
        "failed_to_submit_report"    to "Failed to submit report",
        "failed_to_update_report"    to "Failed to update report",
        "failed_to_delete_report"    to "Failed to delete report",
        "invalid_hours"              to "Productive hours must be between 0 and 24",
        "hours_required"             to "Productive hours is required",

        // OTP / Password
        "otp_invalid"                to "Invalid or expired OTP. Please request a new one",
        "otp_not_found"              to "OTP not found. Please request a new code",
        "password_too_short"         to "Password must be at least 6 characters",
        "password_mismatch"          to "Passwords do not match",
        "email_not_found"            to "Email not found. Please check and try again",

        // Generic
        "bad_request"                to "Invalid request. Please check your input",
        "not_found"                  to "The requested resource was not found",
        "conflict"                   to "This action conflicts with existing data",
        "unprocessable"              to "Invalid data provided",
        "too_many_requests"          to "Too many requests. Please try again later",
        "internal_error"             to "Server error. Please try again later",
        "service_unavailable"        to "Service temporarily unavailable. Please try again later",
        "timeout"                    to "Request timeout. Please check your connection",
        "unknown_error"              to "An unknown error occurred"
    )

    // ── Arabic ────────────────────────────────────────────────────────────────
    val arabic: Map<String, String> = mapOf(

        // Auth
        "invalid_credentials"        to "البريد الإلكتروني أو كلمة المرور غير صحيحة",
        "token_expired"              to "انتهت صلاحية جلستك. يرجى تسجيل الدخول مجدداً",
        "token_invalid"              to "رمز المصادقة غير صالح",
        "unauthorized"               to "غير مصرح. يرجى تسجيل الدخول",
        "forbidden"                  to "ليس لديك صلاحية للقيام بهذا الإجراء",

        // User management
        "user_not_found"             to "المستخدم غير موجود",
        "email_already_exists"       to "يوجد حساب بهذا البريد الإلكتروني بالفعل",
        "cannot_delete_owner"        to "لا يمكن حذف مالك آخر",
        "cannot_change_owner_role"   to "لا يمكن تغيير دور المالك",
        "cannot_assign_owner_role"   to "لا يمكن تعيين دور المالك",
        "different_organisation"     to "لا يمكن الوصول إلى مستخدم من مؤسسة مختلفة",
        "invalid_user_id"            to "تنسيق معرّف المستخدم غير صالح",
        "failed_to_delete_user"      to "فشل حذف المستخدم",
        "failed_to_update_role"      to "فشل تحديث الدور",
        "failed_to_create_user"      to "فشل إنشاء المستخدم",
        "invalid_request_body"       to "جسم الطلب غير صالح",
        "user_id_required"           to "معرّف المستخدم مطلوب",

        // Organisation
        "org_not_found"              to "المؤسسة غير موجودة",
        "org_name_required"          to "اسم المؤسسة مطلوب",
        "org_name_too_short"         to "يجب أن يكون اسم المؤسسة 3 أحرف على الأقل",
        "org_name_too_long"          to "اسم المؤسسة طويل جداً (الحد الأقصى 50 حرفاً)",

        // Reports
        "report_not_found"           to "التقرير غير موجود",
        "duplicate_report"           to "لقد أرسلت تقريراً لهذا اليوم بالفعل",
        "failed_to_submit_report"    to "فشل إرسال التقرير",
        "failed_to_update_report"    to "فشل تحديث التقرير",
        "failed_to_delete_report"    to "فشل حذف التقرير",
        "invalid_hours"              to "يجب أن تكون ساعات الإنتاج بين 0 و24",
        "hours_required"             to "ساعات الإنتاج مطلوبة",

        // OTP / Password
        "otp_invalid"                to "رمز OTP غير صالح أو منتهي الصلاحية. اطلب رمزاً جديداً",
        "otp_not_found"              to "لم يُعثر على رمز OTP. اطلب رمزاً جديداً",
        "password_too_short"         to "يجب أن تكون كلمة المرور 6 أحرف على الأقل",
        "password_mismatch"          to "كلمتا المرور غير متطابقتين",
        "email_not_found"            to "البريد الإلكتروني غير موجود. تحقق وحاول مجدداً",

        // Generic
        "bad_request"                to "طلب غير صالح. يرجى التحقق من المدخلات",
        "not_found"                  to "المورد المطلوب غير موجود",
        "conflict"                   to "يتعارض هذا الإجراء مع بيانات موجودة",
        "unprocessable"              to "بيانات غير صالحة",
        "too_many_requests"          to "طلبات كثيرة جداً. حاول مرة أخرى لاحقاً",
        "internal_error"             to "خطأ في الخادم. حاول مرة أخرى لاحقاً",
        "service_unavailable"        to "الخدمة غير متاحة مؤقتاً. حاول مرة أخرى لاحقاً",
        "timeout"                    to "انتهت مهلة الطلب. تحقق من اتصالك",
        "unknown_error"              to "حدث خطأ غير معروف"
    )

    /** Retrieve the bundle for the given language code. Defaults to English. */
    fun bundleFor(langCode: String): Map<String, String> =
        if (langCode.startsWith("ar")) arabic else english
}