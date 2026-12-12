package com.synnera.core.auth

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.synnera.core.domain.RoleGate
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.UserRole

@Composable
fun resolveSessionBlockedMessage(
    appType: SynneraAppType,
    reason: SessionBlockReason,
    blockedRole: UserRole? = null,
): String {
    if (reason == SessionBlockReason.ACCOUNT_INACTIVE) {
        val role = blockedRole ?: RoleGate.requiredRoleFor(appType)
        val roleWord = stringResource(id = role.toSentenceRoleWordStringRes())
        return stringResource(id = R.string.auth_error_account_inactive, roleWord)
    }
    return stringResource(id = reason.toMessageStringRes(appType))
}

@StringRes
fun SessionBlockReason.toMessageStringRes(appType: SynneraAppType): Int = when (this) {
    SessionBlockReason.NOT_PROVISIONED -> R.string.auth_error_not_provisioned
    SessionBlockReason.UNRECOGNIZED_ROLE -> R.string.auth_error_unrecognized_role
    SessionBlockReason.ACCOUNT_INACTIVE -> R.string.auth_error_account_inactive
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

@StringRes
fun UserRole.toSentenceRoleWordStringRes(): Int = when (this) {
    UserRole.ADMIN -> R.string.auth_role_word_admin
    UserRole.PARTY -> R.string.auth_role_word_party
    UserRole.SALESPERSON -> R.string.auth_role_word_salesperson
    UserRole.EMPLOYEE -> R.string.auth_role_word_employee
}
