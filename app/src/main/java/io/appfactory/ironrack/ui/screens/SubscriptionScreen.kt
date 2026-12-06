package io.appfactory.ironrack.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.BuildConfig
import io.appfactory.ironrack.R
import io.appfactory.ironrack.platform.AppTier
import io.appfactory.ironrack.platform.BackupShareHelper
import io.appfactory.ironrack.platform.DistributionInfo
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.theme.CastIronGraphite
import io.appfactory.ironrack.ui.theme.PlateEmerald
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularMetricStyle
import io.appfactory.ironrack.ui.theme.TabularSmallStyle
import io.appfactory.ironrack.ui.theme.accentPrimaryTextColor

private enum class BillingPlanOption(
    val tag: String,
    @StringRes val titleRes: Int,
    @StringRes val priceRes: Int,
    @StringRes val subtitleRes: Int,
    @StringRes val badgeRes: Int?,
) {
    MONTHLY(
        "plan_monthly",
        R.string.sub_option_monthly_title,
        R.string.sub_option_monthly_price,
        R.string.sub_option_monthly_desc,
        null,
    ),
    YEARLY(
        "plan_yearly",
        R.string.sub_option_yearly_title,
        R.string.sub_option_yearly_price,
        R.string.sub_option_yearly_desc,
        R.string.sub_option_yearly_badge,
    ),
    LIFETIME(
        "plan_lifetime",
        R.string.sub_option_lifetime_title,
        R.string.sub_option_lifetime_price,
        R.string.sub_option_lifetime_desc,
        R.string.sub_option_lifetime_badge,
    ),
}

@Composable
fun SubscriptionScreen(state: IronRackUiState, onAction: (IronRackAction) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var selectedPlan by rememberSaveable { mutableStateOf(BillingPlanOption.YEARLY.name) }
    var activeLegalDoc by rememberSaveable { mutableStateOf<String?>(null) }
    val currentPlan = BillingPlanOption.valueOf(selectedPlan)

    BackHandler { onAction(IronRackAction.CloseOverlay) }

    Surface(
        modifier = modifier.fillMaxSize().testTag("subscription_screen"),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SubscriptionTopBar(onBack = { onAction(IronRackAction.CloseOverlay) })
            CurrentPlanStatusCard(isPro = state.isPro)
            FreeVsProComparisonCard()

            if (!DistributionInfo.IS_FOSS) {
                PlanSelectionSection(
                    selected = currentPlan,
                    onSelect = { selectedPlan = it.name },
                )
            }

            SubscriptionActionButtons(
                isPro = state.isPro,
                selectedPlan = currentPlan,
                onActivatePro = { onAction(IronRackAction.SetTier(AppTier.PRO)) },
                onSwitchFree = { onAction(IronRackAction.SetTier(AppTier.FREE)) },
                onRestore = { onAction(IronRackAction.RestorePurchases) },
                onManagePlay = {
                    BackupShareHelper.openExternalUrl(
                        context,
                        "https://play.google.com/store/account/subscriptions",
                    )
                },
            )

            SubscriptionLegalRow(
                onTerms = { activeLegalDoc = "terms" },
                onPrivacy = { activeLegalDoc = "privacy" },
            )
        }
    }

    when (activeLegalDoc) {
        "privacy" ->
            LegalDocumentDialog(
                title = stringResource(R.string.privacy_policy_title),
                sections = IronRackLegalCopy.privacyPolicySections(context),
                onDismiss = { activeLegalDoc = null },
            )
        "terms" ->
            LegalDocumentDialog(
                title = stringResource(R.string.terms_of_service_title),
                sections = IronRackLegalCopy.termsOfServiceSections(context),
                onDismiss = { activeLegalDoc = null },
            )
    }
}

@Composable
private fun SubscriptionTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("btn_subscription_back")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.sub_title),
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.sub_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CurrentPlanStatusCard(isPro: Boolean) {
    val borderColor = if (isPro) PlateGold else MaterialTheme.colorScheme.outline
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text =
                if (isPro) {
                    stringResource(R.string.sub_plan_pro_title)
                } else {
                    stringResource(R.string.sub_plan_free_title)
                },
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Text(
                text =
                if (isPro) {
                    stringResource(R.string.badge_pro_active)
                } else {
                    stringResource(R.string.badge_free)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isPro) CastIronGraphite else MaterialTheme.colorScheme.onSecondaryContainer,
                modifier =
                Modifier
                    .background(
                        if (isPro) PlateGold else MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(6.dp),
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("subscription_plan_badge"),
            )
        }
        Text(
            text =
            if (isPro) {
                stringResource(R.string.sub_plan_pro_body)
            } else {
                stringResource(R.string.sub_plan_free_body)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FreeVsProComparisonCard() {
    val freeFeatures =
        listOf(
            stringResource(R.string.sub_free_feat_1),
            stringResource(R.string.sub_free_feat_2),
            stringResource(R.string.sub_free_feat_3),
            stringResource(R.string.sub_free_feat_4),
            stringResource(R.string.sub_free_feat_5),
        )
    val proFeatures =
        listOf(
            stringResource(R.string.sub_pro_feat_1),
            stringResource(R.string.sub_pro_feat_2),
            stringResource(R.string.sub_pro_feat_3),
            stringResource(R.string.sub_pro_feat_4),
            stringResource(R.string.sub_pro_feat_5),
        )

    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.sub_free_header), style = MaterialTheme.typography.titleMedium)
        freeFeatures.forEach { feature -> ComparisonLine(text = feature, highlightPro = false) }
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text(
            text = stringResource(R.string.sub_pro_header),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.tertiary,
        )
        proFeatures.forEach { feature -> ComparisonLine(text = feature, highlightPro = true) }
    }
}

@Composable
private fun ComparisonLine(text: String, highlightPro: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = if (highlightPro) PlateGold else PlateEmerald,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PlanSelectionSection(selected: BillingPlanOption, onSelect: (BillingPlanOption) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.sub_choose_plan), style = MaterialTheme.typography.titleLarge)
        BillingPlanOption.entries.forEach { option ->
            val isSelected = selected == option
            val border = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            Row(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
                    .border(if (isSelected) 1.5.dp else 1.dp, border, RoundedCornerShape(12.dp))
                    .clickable { onSelect(option) }
                    .padding(14.dp)
                    .testTag(option.tag),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(stringResource(option.titleRes), style = MaterialTheme.typography.titleMedium)
                        option.badgeRes?.let { badgeRes ->
                            Text(
                                text = stringResource(badgeRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = CastIronGraphite,
                                modifier =
                                Modifier
                                    .background(PlateGold, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = stringResource(option.subtitleRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(option.priceRes),
                    style = TabularMetricStyle,
                    color = accentPrimaryTextColor(),
                )
            }
        }
    }
}

@Composable
private fun SubscriptionActionButtons(
    isPro: Boolean,
    selectedPlan: BillingPlanOption,
    onActivatePro: () -> Unit,
    onSwitchFree: () -> Unit,
    onRestore: () -> Unit,
    onManagePlay: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!isPro) {
            if (BuildConfig.BILLING_ENABLED || BuildConfig.DEBUG) {
                Button(
                    onClick = onActivatePro,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_subscription_upgrade"),
                ) {
                    Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    val label =
                        if (DistributionInfo.IS_FOSS) {
                            stringResource(R.string.sub_btn_enable_foss)
                        } else if (BuildConfig.BILLING_ENABLED) {
                            stringResource(
                                R.string.sub_btn_continue_billing,
                                stringResource(selectedPlan.titleRes),
                                stringResource(selectedPlan.priceRes),
                            )
                        } else {
                            stringResource(R.string.sub_btn_try_pro)
                        }
                    Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        } else if (BuildConfig.DEBUG) {
            OutlinedButton(
                onClick = onSwitchFree,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_subscription_downgrade"),
            ) {
                Text(stringResource(R.string.sub_btn_return_free), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        if (!DistributionInfo.IS_FOSS) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onRestore,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("btn_restore_purchases"),
                ) {
                    Text(stringResource(R.string.sub_btn_restore), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onManagePlay,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("btn_manage_subscription"),
                ) {
                    Text(stringResource(R.string.sub_btn_manage_play), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun SubscriptionLegalRow(onTerms: () -> Unit, onPrivacy: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onTerms, modifier = Modifier.testTag("btn_sub_terms")) {
            Text(
                stringResource(R.string.terms_of_service_title),
                style = TabularSmallStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = onPrivacy, modifier = Modifier.testTag("btn_sub_privacy")) {
            Text(
                stringResource(R.string.privacy_policy_title),
                style = TabularSmallStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
