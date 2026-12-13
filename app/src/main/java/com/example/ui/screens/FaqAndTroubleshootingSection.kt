package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FaqItem
import com.example.model.SupportTopicFilter
import com.example.model.TroubleshootingGuide
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecBadgePill
import com.example.ui.components.launchDialer
import com.example.viewmodel.AryaElectricUiState

@Composable
fun FaqAndTroubleshootingContent(
    uiState: AryaElectricUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectTopic: (SupportTopicFilter) -> Unit,
    onToggleTroubleshooting: (String) -> Unit,
    onToggleFaq: (String) -> Unit,
    onAskQuestion: (String) -> Unit,
    onOpenSafetyScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val guides = uiState.filteredTroubleshootingGuides
    val faqs = uiState.filteredFaqs
    val phoneDial = uiState.company.phoneDial
    val phoneDisplay = uiState.company.phoneDisplay

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "FAQs & Troubleshooting",
                subtitle = "Search symptoms, breaker fixes, permits, pricing & solar answers"
            )
        }

        // Real-time Search Field
        item {
            OutlinedTextField(
                value = uiState.faqSearchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search flickering lights, GFCI, EV, solar, permits...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search FAQs and troubleshooting"
                    )
                },
                trailingIcon = {
                    if (uiState.faqSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("faq_search_input")
            )
        }

        // Topic Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SupportTopicFilter.entries) { topic ->
                    FilterChip(
                        selected = uiState.selectedSupportTopic == topic,
                        onClick = { onSelectTopic(topic) },
                        label = { Text(topic.label) },
                        modifier = Modifier.testTag("support_topic_${topic.name.lowercase()}")
                    )
                }
            }
        }

        // Empty Search Result Fallback
        if (guides.isEmpty() && faqs.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No matching answers found",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Ask our licensed team directly or call $phoneDisplay for immediate electrical advice.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { launchDialer(context, phoneDial) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("faq_empty_call_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call Now")
                            }
                            Button(
                                onClick = {
                                    onAskQuestion(
                                        uiState.faqSearchQuery.ifBlank { "General question for Arya Electric" }
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("faq_empty_ask_button")
                            ) {
                                Text("Ask Us")
                            }
                        }
                    }
                }
            }
        }

        // Common Troubleshooting Guides
        if (guides.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Common Troubleshooting",
                    subtitle = "${guides.size} symptom guides • Safe checks before calling"
                )
            }

            items(guides, key = { it.id }) { guide ->
                TroubleshootingGuideCard(
                    guide = guide,
                    expanded = guide.id in uiState.expandedTroubleshootingIds,
                    phoneDisplay = phoneDisplay,
                    onToggle = { onToggleTroubleshooting(guide.id) },
                    onCall = { launchDialer(context, phoneDial) },
                    onRequestService = { onAskQuestion("Troubleshooting help: ${guide.symptom}") }
                )
            }
        }

        // Customer FAQs
        if (faqs.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
                SectionHeader(
                    title = "Customer FAQs",
                    subtitle = "${faqs.size} questions • Pricing, permits, EV/PV solar & warranties"
                )
            }

            items(faqs, key = { it.id }) { faq ->
                FaqAccordionCard(
                    faq = faq,
                    expanded = faq.id in uiState.expandedFaqIds,
                    onToggle = { onToggleFaq(faq.id) }
                )
            }
        }

        // Quick link to full Emergency & Safety Procedures
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.38f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSafetyScreen)
                    .testTag("faq_open_safety_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Safety procedures",
                        tint = MaterialTheme.colorScheme.error
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dealing with an Outage or Tripped Breaker?",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Open our step-by-step Safety & Emergency Procedures.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun TroubleshootingGuideCard(
    guide: TroubleshootingGuide,
    expanded: Boolean,
    phoneDisplay: String,
    onToggle: () -> Unit,
    onCall: () -> Unit,
    onRequestService: () -> Unit
) {
    val isUrgent = guide.severityLabel.contains("URGENT") || guide.severityLabel.contains("FAULT")

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isUrgent) MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("troubleshooting_card_${guide.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpecBadgePill(
                    text = guide.severityLabel,
                    containerColor = if (isUrgent) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (isUrgent) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.secondary,
                    icon = if (isUrgent) Icons.Filled.Warning else Icons.Filled.BuildCircle
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse troubleshooting" else "Expand troubleshooting",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = guide.symptom,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Likely Causes",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        guide.likelyCauses.forEach { cause ->
                            Text(
                                text = "• $cause",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Safe Checks You Can Try",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            guide.safeDiyChecks.forEach { check ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(14.dp)
                                    )
                                    Text(
                                        text = check,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = guide.whenToCall,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCall,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ts_call_${guide.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(phoneDisplay)
                        }
                        Button(
                            onClick = onRequestService,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ts_book_${guide.id}")
                        ) {
                            Text("Book Repair")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FaqAccordionCard(
    faq: FaqItem,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("faq_item_${faq.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = faq.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = faq.question,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse answer" else "Expand answer",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = faq.answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
