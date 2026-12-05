package io.appfactory.ironrack.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import io.appfactory.ironrack.R

data class LegalExternalLink(val label: String, val url: String)

object IronRackLegalCopy {
    fun privacyPolicyLinks(context: Context): List<LegalExternalLink> = listOf(
        LegalExternalLink(
            label = context.getString(R.string.legal_privacy_policy_link_label),
            url = context.getString(R.string.legal_privacy_policy_url),
        ),
        LegalExternalLink(
            label = context.getString(R.string.legal_delete_account_link_label),
            url = context.getString(R.string.legal_delete_account_url),
        ),
    )

    fun openExternalUrl(context: Context, url: String): Result<Unit> = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun privacyPolicySections(context: Context): List<Pair<String, String>> = listOf(
        context.getString(R.string.legal_privacy_1_title) to context.getString(R.string.legal_privacy_1_body),
        context.getString(R.string.legal_privacy_2_title) to context.getString(R.string.legal_privacy_2_body),
        context.getString(R.string.legal_privacy_3_title) to context.getString(R.string.legal_privacy_3_body),
        context.getString(R.string.legal_privacy_4_title) to context.getString(R.string.legal_privacy_4_body),
    )

    fun termsOfServiceSections(context: Context): List<Pair<String, String>> = listOf(
        context.getString(R.string.legal_terms_1_title) to context.getString(R.string.legal_terms_1_body),
        context.getString(R.string.legal_terms_2_title) to context.getString(R.string.legal_terms_2_body),
        context.getString(R.string.legal_terms_3_title) to context.getString(R.string.legal_terms_3_body),
    )

    fun openSourceLicenses(context: Context): List<Pair<String, String>> = listOf(
        context.getString(R.string.legal_license_1_title) to context.getString(R.string.legal_license_1_body),
        context.getString(R.string.legal_license_2_title) to context.getString(R.string.legal_license_2_body),
        context.getString(R.string.legal_license_3_title) to context.getString(R.string.legal_license_3_body),
        context.getString(R.string.legal_license_4_title) to context.getString(R.string.legal_license_4_body),
    )
}
