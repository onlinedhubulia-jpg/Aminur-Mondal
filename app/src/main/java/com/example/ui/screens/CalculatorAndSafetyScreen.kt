package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LoadApplianceOption
import com.example.model.SupportTopicFilter
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecBadgePill
import com.example.viewmodel.AryaElectricUiState
import com.example.viewmodel.LoadCalculatorResult
import com.example.viewmodel.PanelRecommendationStatus

@Composable
fun CalculatorAndSafetyScreen(
    uiState: AryaElectricUiState,
    onSelectSubTab: (Int) -> Unit,
    onSelectPanelAmps: (Int) -> Unit,
    onToggleAppliance: (String) -> Unit,
    onSendEstimateToQuote: () -> Unit,
    onOpenSafetyScreen: () -> Unit,
    onSearchFaqChange: (String) -> Unit,
    onSelectSupportTopic: (SupportTopicFilter) -> Unit,
    onToggleTroubleshooting: (String) -> Unit,
    onToggleFaq: (String) -> Unit,
    onAskSupportQuestion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val subTabs = listOf("Load Estimator", "FAQs & Troubleshooting")

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            subTabs.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = uiState.calculatorSubTab == index,
                    onClick = { onSelectSubTab(index) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = subTabs.size),
                    modifier = Modifier.testTag("calculator_subtab_$index")
                ) {
                    Text(label, maxLines = 1)
                }
            }
        }

        if (uiState.calculatorSubTab == 0) {
            LoadEstimatorContent(
                selectedPanelAmps = uiState.selectedPanelAmps,
                selectedApplianceIds = uiState.selectedApplianceIds,
                appliances = uiState.applianceOptions,
                result = uiState.calculatorResult,
                onSelectPanelAmps = onSelectPanelAmps,
                onToggleAppliance = onToggleAppliance,
                onSendEstimateToQuote = onSendEstimateToQuote
            )
        } else {
            FaqAndTroubleshootingContent(
                uiState = uiState,
                onSearchQueryChange = onSearchFaqChange,
                onSelectTopic = onSelectSupportTopic,
                onToggleTroubleshooting = onToggleTroubleshooting,
                onToggleFaq = onToggleFaq,
                onAskQuestion = onAskSupportQuestion,
                onOpenSafetyScreen = onOpenSafetyScreen
            )
        }
    }
}

@Composable
private fun LoadEstimatorContent(
    selectedPanelAmps: Int,
    selectedApplianceIds: Set<String>,
    appliances: List<LoadApplianceOption>,
    result: LoadCalculatorResult,
    onSelectPanelAmps: (Int) -> Unit,
    onToggleAppliance: (String) -> Unit,
    onSendEstimateToQuote: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = result.utilizationRatio.coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "loadGauge"
    )

    val statusColor = when (result.status) {
        PanelRecommendationStatus.COMFORTABLE -> MaterialTheme.colorScheme.tertiary
        PanelRecommendationStatus.NEAR_LIMIT -> MaterialTheme.colorScheme.primary
        PanelRecommendationStatus.UPGRADE_RECOMMENDED -> MaterialTheme.colorScheme.error
    }

    val statusContainer = when (result.status) {
        PanelRecommendationStatus.COMFORTABLE -> MaterialTheme.colorScheme.tertiaryContainer
        PanelRecommendationStatus.NEAR_LIMIT -> MaterialTheme.colorScheme.primaryContainer
        PanelRecommendationStatus.UPGRADE_RECOMMENDED -> MaterialTheme.colorScheme.errorContainer
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Panel Load & Cost Estimator",
                subtitle = "Plan EV chargers, heat pumps & appliances against NEC 80% capacity"
            )
        }

        // Live Telemetry Result Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SpecBadgePill(
                            text = result.recommendationTitle,
                            containerColor = statusContainer,
                            contentColor = statusColor,
                            icon = if (result.status == PanelRecommendationStatus.UPGRADE_RECOMMENDED) {
                                Icons.Filled.Warning
                            } else {
                                Icons.Filled.CheckCircle
                            }
                        )
                        Text(
                            text = "${result.totalDemandAmps}A / ${result.panelAmps}A",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = statusColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(MaterialTheme.shapes.small)
                    )

                    Text(
                        text = result.recommendationDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Added Continuous Draw",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "+${result.addedApplianceAmps}A (${String.format("%.1f", result.totalAddedWatts / 1000f)} kW)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Estimated Project Range",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (result.maxEstimatedCost == 0) {
                                    "Select items below"
                                } else {
                                    "$${result.minEstimatedCost} – $${result.maxEstimatedCost}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Button(
                        onClick = onSendEstimateToQuote,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("calculator_send_to_quote_button")
                    ) {
                        Text("Send This Spec to Arya Electric Quote")
                    }
                }
            }
        }

        // Panel Amperage Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "1. Your Current Main Panel Rating",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(100, 150, 200, 400).forEach { amps ->
                        FilterChip(
                            selected = selectedPanelAmps == amps,
                            onClick = { onSelectPanelAmps(amps) },
                            label = { Text("${amps}A") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("panel_amps_chip_$amps")
                        )
                    }
                }
            }
        }

        // Appliance Checklist
        item {
            Text(
                text = "2. Select Planned Upgrades or Circuits",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(appliances, key = { it.id }) { option ->
            val checked = option.id in selectedApplianceIds
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleAppliance(option.id) }
                    .testTag("appliance_toggle_${option.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleAppliance(option.id) }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = option.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (option.ampsAt240V > 0) "+${option.ampsAt240V}A" else "0A",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$${option.estimatedInstallCostMin}+",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
