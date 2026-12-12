package com.synnera.core.auth

import androidx.annotation.StringRes
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.UserRole

@StringRes
fun SessionBlockReason.toMessageStringRes(appType: SynneraAppType): Int = when (this) {
    SessionBlockReason.NOT_PROVISIONED -> R.string.auth_error_not_provisioned
    SessionBlockReason.UNRECOGNIZED_ROLE -> R.string.auth_error_unrecognized_role
    SessionBlockReason.PERMISSION_DENIED -> R.string.auth_error_permission_denied
    SessionBlockReason.NETWORK -> R.string.auth_error_profile_network
    SessionBlockReason.UNKNOWN -> R.string.auth_error_profile_unknown
    SessionBlockReason.WRONG_APP -> when (appType) {
        SynneraAppType.PARTY -> R.string.auth_error_wrong_app_party
        SynneraAppType.ADMIN -> R.string.auth_error_wrong_app_admin
        SynneraAppType.SALES -> R.string.auth_error_wrong_app_sales
        SynneraAppType.EMPLOYEE -> R.string.auth_error_wrong_app_employee
    }
}

@StringRes
fun UserRole.toLabelStringRes(): Int = when (this) {
    UserRole.ADMIN -> R.string.auth_role_admin
    UserRole.PARTY -> R.string.auth_role_party
    UserRole.SALESPERSON -> R.string.auth_role_salesperson
    UserRole.EMPLOYEE -> R.string.auth_role_employee
}
