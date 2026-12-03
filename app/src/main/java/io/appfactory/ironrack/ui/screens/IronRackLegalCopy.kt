package io.appfactory.ironrack.ui.screens

import android.content.Context
import io.appfactory.ironrack.R

object IronRackLegalCopy {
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
