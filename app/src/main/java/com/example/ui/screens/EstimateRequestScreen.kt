package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ElectricalService
import com.example.model.QuoteInquiryRecord
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecBadgePill
import com.example.ui.components.launchDialer
import com.example.ui.components.launchEmail
import com.example.ui.components.launchSms
import com.example.util.QuoteDownloadResult
import com.example.util.QuotePdfGenerator
import com.example.viewmodel.AryaElectricUiState
import com.example.viewmodel.QuoteFormState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstimateRequestScreen(
    uiState: AryaElectricUiState,
    onBack: () -> Unit,
    onToggleServiceSelection: (String) -> Unit,
    onUpdateQuoteForm: ((QuoteFormState) -> QuoteFormState) -> Unit,
    onSubmitQuote: () -> QuoteInquiryRecord?,
    onDownloadStatusChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val company = uiState.company
    val form = uiState.quoteForm

    var pendingSaveRecord by remember { mutableStateOf<QuoteInquiryRecord?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val targetRecord = pendingSaveRecord
        if (uri != null && targetRecord != null) {
            QuotePdfGenerator.writeQuotePdfToUri(context, uri, company, targetRecord)
                .onSuccess {
                    onDownloadStatusChange(
                        "Downloaded ${QuotePdfGenerator.suggestedFileName(targetRecord)}"
                    )
                }
                .onFailure { err ->
                    onDownloadStatusChange("Download failed: ${err.message ?: "Unable to save"}")
                }
        }
        pendingSaveRecord = null
    }

    fun handleDownloadQuote(record: QuoteInquiryRecord) {
        when (val result = QuotePdfGenerator.downloadQuotePdf(context, company, record)) {
            is QuoteDownloadResult.SavedToDownloads -> {
                onDownloadStatusChange("Saved to Downloads/${result.fileName}")
            }
            is QuoteDownloadResult.NeedsPickerSave -> {
                pendingSaveRecord = record
                createDocumentLauncher.launch(result.suggestedFileName)
            }
            is QuoteDownloadResult.Error -> {
                onDownloadStatusChange("Could not save PDF: ${result.message}")
            }
        }
    }

    val selectedServices = uiState.allServices.filter { it.id in form.selectedServiceIds }
    val estimatedStartingTotal = selectedServices.sumOf { it.startingPrice }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Estimate Request",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("estimate_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { launchDialer(context, company.phoneDial) },
                        modifier = Modifier.testTag("estimate_call_action")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Call Arya Electric"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Submitted Quote Confirmation & Instant PDF Download Card
            val latestQuote = form.latestSubmittedQuote
            if (latestQuote != null) {
                item {
                    SubmittedQuoteConfirmationCard(
                        record = latestQuote,
                        downloadStatusMessage = form.downloadStatusMessage,
                        onDownloadPdf = { handleDownloadQuote(latestQuote) },
                        onSharePdf = {
                            val shareUri = QuotePdfGenerator.createSharePdfUri(context, company, latestQuote)
                            if (shareUri != null) {
                                QuotePdfGenerator.sharePdf(context, shareUri, latestQuote.id)
                            } else {
                                onDownloadStatusChange("Unable to prepare PDF for sharing.")
                            }
                        },
                        onSendEmail = {
                            launchEmail(
                                context,
                                company.email,
                                "Quote Request ${latestQuote.id}: ${latestQuote.serviceTopic}",
                                buildQuoteDispatchText(latestQuote)
                            )
                        },
                        onSendSms = {
                            launchSms(
                                context,
                                company.smsNumber,
                                buildQuoteDispatchText(latestQuote)
                            )
                        }
                    )
                }
            }

            // Header & Live Estimate Summary Bar
            item {
                SectionHeader(
                    title = "Build Your Project Estimate",
                    subtitle = "Select service types, add site details, submit & download your quote PDF"
                )
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selectedServices.size} Service Type(s) Selected",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedServices.isEmpty()) {
                                    "Choose one or more services below"
                                } else {
                                    selectedServices.joinToString(" • ") { it.category.label }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (selectedServices.isEmpty()) {
                                "--"
                            } else if (selectedServices.size == 1) {
                                selectedServices.first().priceRange
                            } else {
                                "From \$$estimatedStartingTotal+"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Section 1: Multi-Select Service Types
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "1. Select Service Type(s)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (form.serviceSelectionError != null) {
                        Text(
                            text = form.serviceSelectionError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            items(uiState.allServices, key = { it.id }) { service ->
                val isSelected = service.id in form.selectedServiceIds
                ServiceSelectableRow(
                    service = service,
                    selected = isSelected,
                    onToggle = { onToggleServiceSelection(service.id) }
                )
            }

            // Section 2: Project & Site Details
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "2. Project & Site Details",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "Property Type",
                            style = MaterialTheme.typography.labelLarge
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("Residential", "Commercial", "Multi-Family / HOA")) { prop ->
                                FilterChip(
                                    selected = form.propertyType == prop,
                                    onClick = { onUpdateQuoteForm { it.copy(propertyType = prop) } },
                                    label = { Text(prop) },
                                    modifier = Modifier.testTag("estimate_property_${prop.lowercase().replace(" ", "_")}")
                                )
                            }
                        }

                        Text(
                            text = "Existing Main Panel Rating",
                            style = MaterialTheme.typography.labelLarge
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("100A", "150A", "200A", "400A", "Not Sure")) { amps ->
                                FilterChip(
                                    selected = form.panelRating == amps,
                                    onClick = { onUpdateQuoteForm { it.copy(panelRating = amps) } },
                                    label = { Text(amps) },
                                    modifier = Modifier.testTag("estimate_panel_${amps.lowercase().replace(" ", "_")}")
                                )
                            }
                        }

                        Text(
                            text = "Desired Timeframe",
                            style = MaterialTheme.typography.labelLarge
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("Emergency Today", "This Week", "Within 30 Days", "Planning Only")) { tf ->
                                FilterChip(
                                    selected = form.timeframe == tf,
                                    onClick = { onUpdateQuoteForm { it.copy(timeframe = tf) } },
                                    label = { Text(tf) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = form.serviceAddress,
                            onValueChange = { value ->
                                onUpdateQuoteForm { it.copy(serviceAddress = value) }
                            },
                            label = { Text("Service Street Address / City (Optional)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("estimate_address_input")
                        )

                        OutlinedTextField(
                            value = form.notes,
                            onValueChange = { value ->
                                onUpdateQuoteForm { it.copy(notes = value) }
                            },
                            label = { Text("Project Scope, Roof/Garage Distance, or Equipment Notes") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("estimate_notes_input")
                        )
                    }
                }
            }

            // Section 3: Customer Contact Info & Submit
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "3. Your Contact Information",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = form.customerName,
                            onValueChange = { value ->
                                onUpdateQuoteForm { it.copy(customerName = value, nameError = null) }
                            },
                            label = { Text("Full Name *") },
                            isError = form.nameError != null,
                            supportingText = form.nameError?.let { err -> { Text(err) } },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("estimate_name_input")
                        )

                        OutlinedTextField(
                            value = form.contactInfo,
                            onValueChange = { value ->
                                onUpdateQuoteForm { it.copy(contactInfo = value, contactError = null) }
                            },
                            label = { Text("Phone Number or Email *") },
                            isError = form.contactError != null,
                            supportingText = form.contactError?.let { err -> { Text(err) } },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("estimate_contact_input")
                        )

                        Button(
                            onClick = { onSubmitQuote() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("estimate_submit_button")
                        ) {
                            Text("Submit Quote Request")
                        }
                    }
                }
            }

            // Previous Submitted Quote Requests with Download PDF
            if (uiState.submittedInquiries.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Your Submitted Quote Requests",
                        subtitle = "Download PDF copies or dispatch anytime"
                    )
                }
                items(uiState.submittedInquiries, key = { it.id }) { inquiry ->
                    SubmittedQuoteHistoryCard(
                        record = inquiry,
                        onDownloadPdf = { handleDownloadQuote(inquiry) },
                        onSendEmail = {
                            launchEmail(
                                context,
                                company.email,
                                "Estimate Request ${inquiry.id}: ${inquiry.serviceTopic}",
                                buildQuoteDispatchText(inquiry)
                            )
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ServiceSelectableRow(
    service: ElectricalService,
    selected: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("estimate_service_option_${service.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggle() }
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${service.category.label} • ${service.typicalDuration}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = service.priceRange,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SubmittedQuoteConfirmationCard(
    record: QuoteInquiryRecord,
    downloadStatusMessage: String?,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onSendEmail: () -> Unit,
    onSendSms: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("estimate_confirmation_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Quote submitted",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "Quote Request Ready",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                SpecBadgePill(
                    text = record.id,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "${record.customerName} • ${record.propertyType} (${record.panelRating}) • Est: ${record.estimatedRangeLabel}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Services: ${record.serviceTopic}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (downloadStatusMessage != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("estimate_download_status")
                ) {
                    Text(
                        text = downloadStatusMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Button(
                onClick = onDownloadPdf,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("estimate_download_quote_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = "Download quote PDF",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download Quote PDF")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSharePdf,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("estimate_share_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share PDF",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share PDF")
                }
                OutlinedButton(
                    onClick = onSendEmail,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("estimate_email_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = "Send Email",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Email")
                }
                OutlinedButton(
                    onClick = onSendSms,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("estimate_sms_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Sms,
                        contentDescription = "Send SMS",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SMS")
                }
            }
        }
    }
}

@Composable
private fun SubmittedQuoteHistoryCard(
    record: QuoteInquiryRecord,
    onDownloadPdf: () -> Unit,
    onSendEmail: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("submitted_quote_card_${record.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpecBadgePill(
                    text = record.id,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = record.estimatedRangeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = record.serviceTopic,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${record.customerName} • ${record.propertyType} (${record.panelRating}) • ${record.timeframe}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDownloadPdf,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("history_download_${record.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download PDF")
                }
                OutlinedButton(
                    onClick = onSendEmail,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Email")
                }
            }
        }
    }
}

private fun buildQuoteDispatchText(record: QuoteInquiryRecord): String {
    return buildString {
        appendLine("Arya Electric Estimate Request (${record.id})")
        appendLine("Name: ${record.customerName}")
        appendLine("Contact: ${record.contactInfo}")
        if (record.serviceAddress.isNotBlank()) {
            appendLine("Address: ${record.serviceAddress}")
        }
        appendLine("Property: ${record.propertyType} | Panel: ${record.panelRating}")
        appendLine("Services: ${record.serviceTopic}")
        appendLine("Estimated Range: ${record.estimatedRangeLabel}")
        appendLine("Timeframe: ${record.timeframe}")
        appendLine("Details: ${record.notes}")
    }
}
