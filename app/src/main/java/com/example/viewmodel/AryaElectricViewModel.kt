package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.AryaElectricRepository
import com.example.model.CatalogSectionFilter
import com.example.model.CompanyProfile
import com.example.model.ElectricalProduct
import com.example.model.ElectricalService
import com.example.model.FaqItem
import com.example.model.LoadApplianceOption
import com.example.model.ProductCategory
import com.example.model.QuoteInquiryRecord
import com.example.model.SafetyGuideCategory
import com.example.model.SafetyProcedure
import com.example.model.SafetyTip
import com.example.model.ServiceCategory
import com.example.model.SupportTopicFilter
import com.example.model.TroubleshootingGuide
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class PanelRecommendationStatus {
    COMFORTABLE,
    NEAR_LIMIT,
    UPGRADE_RECOMMENDED
}

data class LoadCalculatorResult(
    val panelAmps: Int,
    val baseLoadAmps: Int,
    val addedApplianceAmps: Int,
    val totalDemandAmps: Int,
    val necSafeContinuousLimitAmps: Int,
    val utilizationRatio: Float,
    val totalAddedWatts: Int,
    val minEstimatedCost: Int,
    val maxEstimatedCost: Int,
    val status: PanelRecommendationStatus,
    val recommendationTitle: String,
    val recommendationDetail: String
)

data class QuoteFormState(
    val customerName: String = "",
    val contactInfo: String = "",
    val serviceAddress: String = "",
    val propertyType: String = "Residential",
    val panelRating: String = "200A",
    val selectedServiceIds: Set<String> = setOf("srv_panel_200a"),
    val serviceTopic: String = "200A / 400A Main Panel Upgrade",
    val timeframe: String = "This Week",
    val notes: String = "",
    val nameError: String? = null,
    val contactError: String? = null,
    val serviceSelectionError: String? = null,
    val lastSubmittedBanner: String? = null,
    val latestSubmittedQuote: QuoteInquiryRecord? = null,
    val downloadStatusMessage: String? = null
)

data class AryaElectricUiState(
    val company: CompanyProfile = AryaElectricRepository.companyProfile,
    val catalogSectionFilter: CatalogSectionFilter = CatalogSectionFilter.ALL,
    val allServices: List<ElectricalService> = AryaElectricRepository.services,
    val selectedServiceCategory: ServiceCategory = ServiceCategory.ALL,
    val serviceSearchQuery: String = "",
    val allProducts: List<ElectricalProduct> = AryaElectricRepository.products,
    val selectedProductCategory: ProductCategory = ProductCategory.ALL,
    val activeProductSheet: ElectricalProduct? = null,
    val selectedPanelAmps: Int = 200,
    val selectedApplianceIds: Set<String> = setOf("app_ev_48a", "app_surge"),
    val applianceOptions: List<LoadApplianceOption> = AryaElectricRepository.calculatorAppliances,
    val calculatorSubTab: Int = 0,
    val safetyProcedures: List<SafetyProcedure> = AryaElectricRepository.safetyProcedures,
    val safetyTips: List<SafetyTip> = AryaElectricRepository.safetyTips,
    val selectedSafetyCategory: SafetyGuideCategory = SafetyGuideCategory.ALL,
    val completedProcedureSteps: Set<String> = emptySet(),
    val troubleshootingGuides: List<TroubleshootingGuide> = AryaElectricRepository.troubleshootingGuides,
    val expandedTroubleshootingIds: Set<String> = setOf("ts_dead_outlets"),
    val faqs: List<FaqItem> = AryaElectricRepository.faqs,
    val expandedFaqIds: Set<String> = setOf("faq_1"),
    val faqSearchQuery: String = "",
    val selectedSupportTopic: SupportTopicFilter = SupportTopicFilter.ALL,
    val quoteForm: QuoteFormState = QuoteFormState(),
    val submittedInquiries: List<QuoteInquiryRecord> = emptyList()
) {
    val filteredServices: List<ElectricalService>
        get() = allServices.filter { service ->
            val matchesCategory = selectedServiceCategory == ServiceCategory.ALL ||
                service.category == selectedServiceCategory
            val query = serviceSearchQuery.trim().lowercase()
            val matchesQuery = query.isEmpty() ||
                service.title.lowercase().contains(query) ||
                service.shortSummary.lowercase().contains(query) ||
                service.codeStandard.lowercase().contains(query) ||
                service.category.label.lowercase().contains(query)
            matchesCategory && matchesQuery
        }

    val filteredProducts: List<ElectricalProduct>
        get() = allProducts.filter { product ->
            val matchesCategory = selectedProductCategory == ProductCategory.ALL ||
                product.category == selectedProductCategory
            val query = serviceSearchQuery.trim().lowercase()
            val matchesQuery = query.isEmpty() ||
                product.name.lowercase().contains(query) ||
                product.brand.lowercase().contains(query) ||
                product.specBadge.lowercase().contains(query) ||
                product.summary.lowercase().contains(query)
            matchesCategory && matchesQuery
        }

    val filteredSafetyProcedures: List<SafetyProcedure>
        get() = safetyProcedures.filter { proc ->
            selectedSafetyCategory == SafetyGuideCategory.ALL ||
                proc.category == selectedSafetyCategory
        }

    val filteredSafetyTips: List<SafetyTip>
        get() = safetyTips.filter { tip ->
            selectedSafetyCategory == SafetyGuideCategory.ALL ||
                tip.category == selectedSafetyCategory
        }

    val filteredTroubleshootingGuides: List<TroubleshootingGuide>
        get() {
            if (selectedSupportTopic != SupportTopicFilter.ALL &&
                selectedSupportTopic != SupportTopicFilter.TROUBLESHOOTING
            ) {
                return emptyList()
            }
            val query = faqSearchQuery.trim().lowercase()
            return troubleshootingGuides.filter { guide ->
                query.isEmpty() ||
                    guide.symptom.lowercase().contains(query) ||
                    guide.whenToCall.lowercase().contains(query) ||
                    guide.likelyCauses.any { it.lowercase().contains(query) } ||
                    guide.safeDiyChecks.any { it.lowercase().contains(query) }
            }
        }

    val filteredFaqs: List<FaqItem>
        get() {
            if (selectedSupportTopic == SupportTopicFilter.TROUBLESHOOTING) {
                return emptyList()
            }
            val query = faqSearchQuery.trim().lowercase()
            return faqs.filter { faq ->
                val matchesTopic = selectedSupportTopic == SupportTopicFilter.ALL ||
                    faq.filter == selectedSupportTopic
                val matchesQuery = query.isEmpty() ||
                    faq.question.lowercase().contains(query) ||
                    faq.answer.lowercase().contains(query) ||
                    faq.category.lowercase().contains(query)
                matchesTopic && matchesQuery
            }
        }

    val calculatorResult: LoadCalculatorResult
        get() {
            val baseLoad = when (selectedPanelAmps) {
                100 -> 42
                150 -> 50
                200 -> 58
                else -> 80
            }
            val selectedItems = applianceOptions.filter { it.id in selectedApplianceIds }
            val addedAmps = selectedItems.sumOf { it.ampsAt240V }
            val addedWatts = selectedItems.sumOf { it.watts }
            val totalDemand = baseLoad + addedAmps
            val safeLimit = (selectedPanelAmps * 0.80f).toInt()
            val ratio = (totalDemand.toFloat() / selectedPanelAmps.toFloat()).coerceIn(0f, 1.35f)
            val minCost = selectedItems.sumOf { it.estimatedInstallCostMin }
            val maxCost = selectedItems.sumOf { it.estimatedInstallCostMax }

            val status = when {
                totalDemand <= safeLimit -> PanelRecommendationStatus.COMFORTABLE
                totalDemand <= selectedPanelAmps -> PanelRecommendationStatus.NEAR_LIMIT
                else -> PanelRecommendationStatus.UPGRADE_RECOMMENDED
            }

            val (title, detail) = when (status) {
                PanelRecommendationStatus.COMFORTABLE ->
                    "Panel Capacity Healthy" to
                        "Your ${selectedPanelAmps}A panel remains within the NEC 80% continuous safety threshold (${safeLimit}A max continuous)."
                PanelRecommendationStatus.NEAR_LIMIT ->
                    "Approaching Panel Capacity" to
                        "Load is between 80%–100% of ${selectedPanelAmps}A. Consider a smart load-management relay or scheduling off-peak charging."
                PanelRecommendationStatus.UPGRADE_RECOMMENDED ->
                    "Panel Upgrade or Smart Load Sharing Advised" to
                        "Combined demand (${totalDemand}A) exceeds ${selectedPanelAmps}A rated capacity. A 200A/400A heavy-up or SPAN smart panel prevents main trips."
            }

            return LoadCalculatorResult(
                panelAmps = selectedPanelAmps,
                baseLoadAmps = baseLoad,
                addedApplianceAmps = addedAmps,
                totalDemandAmps = totalDemand,
                necSafeContinuousLimitAmps = safeLimit,
                utilizationRatio = ratio,
                totalAddedWatts = addedWatts,
                minEstimatedCost = minCost,
                maxEstimatedCost = maxCost,
                status = status,
                recommendationTitle = title,
                recommendationDetail = detail
            )
        }
}

class AryaElectricViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AryaElectricUiState())
    val uiState: StateFlow<AryaElectricUiState> = _uiState.asStateFlow()

    fun selectCatalogSection(section: CatalogSectionFilter) {
        _uiState.update { it.copy(catalogSectionFilter = section) }
    }

    fun selectServiceCategory(category: ServiceCategory) {
        _uiState.update { it.copy(selectedServiceCategory = category) }
    }

    fun updateServiceSearchQuery(query: String) {
        _uiState.update { it.copy(serviceSearchQuery = query) }
    }

    fun selectProductCategory(category: ProductCategory) {
        _uiState.update { it.copy(selectedProductCategory = category) }
    }

    fun openProductDetails(product: ElectricalProduct?) {
        _uiState.update { it.copy(activeProductSheet = product) }
    }

    fun selectPanelAmps(amps: Int) {
        _uiState.update { it.copy(selectedPanelAmps = amps) }
    }

    fun toggleAppliance(applianceId: String) {
        _uiState.update { state ->
            val updated = if (applianceId in state.selectedApplianceIds) {
                state.selectedApplianceIds - applianceId
            } else {
                state.selectedApplianceIds + applianceId
            }
            state.copy(selectedApplianceIds = updated)
        }
    }

    fun selectCalculatorSubTab(tabIndex: Int) {
        _uiState.update { it.copy(calculatorSubTab = tabIndex) }
    }

    fun selectSafetyCategory(category: SafetyGuideCategory) {
        _uiState.update { it.copy(selectedSafetyCategory = category) }
    }

    fun toggleProcedureStep(procedureId: String, stepIndex: Int) {
        val stepKey = "${procedureId}_$stepIndex"
        _uiState.update { state ->
            val updated = if (stepKey in state.completedProcedureSteps) {
                state.completedProcedureSteps - stepKey
            } else {
                state.completedProcedureSteps + stepKey
            }
            state.copy(completedProcedureSteps = updated)
        }
    }

    fun resetProcedureSteps(procedureId: String) {
        _uiState.update { state ->
            state.copy(
                completedProcedureSteps = state.completedProcedureSteps
                    .filterNot { it.startsWith("${procedureId}_") }
                    .toSet()
            )
        }
    }

    fun updateFaqSearchQuery(query: String) {
        _uiState.update { it.copy(faqSearchQuery = query) }
    }

    fun selectSupportTopic(topic: SupportTopicFilter) {
        _uiState.update { it.copy(selectedSupportTopic = topic) }
    }

    fun toggleTroubleshooting(guideId: String) {
        _uiState.update { state ->
            val updated = if (guideId in state.expandedTroubleshootingIds) {
                state.expandedTroubleshootingIds - guideId
            } else {
                state.expandedTroubleshootingIds + guideId
            }
            state.copy(expandedTroubleshootingIds = updated)
        }
    }

    fun toggleFaq(faqId: String) {
        _uiState.update { state ->
            val updated = if (faqId in state.expandedFaqIds) {
                state.expandedFaqIds - faqId
            } else {
                state.expandedFaqIds + faqId
            }
            state.copy(expandedFaqIds = updated)
        }
    }

    fun toggleQuoteServiceSelection(serviceId: String) {
        _uiState.update { state ->
            val currentIds = state.quoteForm.selectedServiceIds
            val updatedIds = if (serviceId in currentIds) currentIds - serviceId else currentIds + serviceId
            val updatedTopic = state.allServices
                .filter { it.id in updatedIds }
                .joinToString(", ") { it.title }
                .ifBlank { state.quoteForm.serviceTopic }
            state.copy(
                quoteForm = state.quoteForm.copy(
                    selectedServiceIds = updatedIds,
                    serviceTopic = updatedTopic,
                    serviceSelectionError = null
                )
            )
        }
    }

    fun setQuoteDownloadStatus(message: String?) {
        _uiState.update { state ->
            state.copy(quoteForm = state.quoteForm.copy(downloadStatusMessage = message))
        }
    }

    fun prefillQuoteWithQuestion(questionText: String) {
        _uiState.update { state ->
            state.copy(
                quoteForm = state.quoteForm.copy(
                    selectedServiceIds = setOf("srv_emergency_247"),
                    serviceTopic = "Customer Question / Troubleshooting",
                    notes = questionText.trim(),
                    lastSubmittedBanner = null,
                    downloadStatusMessage = null
                )
            )
        }
    }

    fun getServiceById(serviceId: String): ElectricalService? {
        return _uiState.value.allServices.firstOrNull { it.id == serviceId }
    }

    fun prefillQuoteForService(serviceTitle: String) {
        val matchedId = _uiState.value.allServices
            .firstOrNull { it.title.equals(serviceTitle, ignoreCase = true) }
            ?.id
        _uiState.update { state ->
            state.copy(
                quoteForm = state.quoteForm.copy(
                    selectedServiceIds = if (matchedId != null) setOf(matchedId) else state.quoteForm.selectedServiceIds,
                    serviceTopic = serviceTitle,
                    serviceSelectionError = null,
                    lastSubmittedBanner = null,
                    downloadStatusMessage = null
                )
            )
        }
    }

    fun prefillQuoteForProduct(product: ElectricalProduct) {
        val mappedServiceIds = when (product.category) {
            ProductCategory.PANELS -> setOf("srv_panel_200a")
            ProductCategory.EV_CHARGING -> setOf("srv_ev_charger")
            ProductCategory.SOLAR_STORAGE -> setOf("srv_pv_solar_residential", "srv_solar_battery")
            ProductCategory.SMART_CONTROLS -> setOf("srv_smart_panel")
            ProductCategory.ALL -> _uiState.value.quoteForm.selectedServiceIds
        }
        _uiState.update { state ->
            state.copy(
                activeProductSheet = null,
                quoteForm = state.quoteForm.copy(
                    selectedServiceIds = mappedServiceIds,
                    serviceTopic = "Equipment Install: ${product.name}",
                    notes = "Interested in ${product.brand} ${product.name} (${product.installedPriceEstimate}).",
                    serviceSelectionError = null,
                    lastSubmittedBanner = null,
                    downloadStatusMessage = null
                )
            )
        }
    }

    fun prefillQuoteFromCalculator() {
        val state = _uiState.value
        val result = state.calculatorResult
        val selectedNames = state.applianceOptions
            .filter { it.id in state.selectedApplianceIds }
            .joinToString(", ") { it.name }
            .ifEmpty { "General Panel Evaluation" }

        val summaryNote = buildString {
            append("Current Panel: ${result.panelAmps}A | ")
            append("Est. Total Demand: ${result.totalDemandAmps}A. ")
            append("Planned additions: $selectedNames. ")
            if (result.maxEstimatedCost > 0) {
                append("App Estimate: \$${result.minEstimatedCost}–\$${result.maxEstimatedCost}.")
            }
        }

        val suggestedServiceIds = buildSet {
            if (result.status == PanelRecommendationStatus.UPGRADE_RECOMMENDED) {
                add("srv_panel_200a")
            }
            if ("app_ev_48a" in state.selectedApplianceIds) {
                add("srv_ev_charger")
            }
            if ("app_lighting_zone" in state.selectedApplianceIds) {
                add("srv_recessed_lighting")
            }
            if (isEmpty()) add("srv_panel_200a")
        }

        _uiState.update {
            it.copy(
                quoteForm = it.quoteForm.copy(
                    panelRating = "${result.panelAmps}A",
                    selectedServiceIds = suggestedServiceIds,
                    serviceTopic = if (result.status == PanelRecommendationStatus.UPGRADE_RECOMMENDED) {
                        "Panel Upgrade + Load Additions"
                    } else {
                        "Dedicated Circuit / Equipment Install"
                    },
                    notes = summaryNote,
                    serviceSelectionError = null,
                    lastSubmittedBanner = null,
                    downloadStatusMessage = null
                )
            )
        }
    }

    fun updateQuoteForm(transform: (QuoteFormState) -> QuoteFormState) {
        _uiState.update { state ->
            state.copy(quoteForm = transform(state.quoteForm))
        }
    }

    fun submitQuoteInquiry(): QuoteInquiryRecord? {
        val state = _uiState.value
        val current = state.quoteForm
        val trimmedName = current.customerName.trim()
        val trimmedContact = current.contactInfo.trim()

        val nameError = if (trimmedName.length < 2) "Please enter your name" else null
        val contactError = if (trimmedContact.length < 5) "Enter a valid phone number or email" else null
        val selectionError = if (current.selectedServiceIds.isEmpty() && current.serviceTopic.isBlank()) {
            "Select at least one service type"
        } else null

        if (nameError != null || contactError != null || selectionError != null) {
            _uiState.update {
                it.copy(
                    quoteForm = it.quoteForm.copy(
                        nameError = nameError,
                        contactError = contactError,
                        serviceSelectionError = selectionError
                    )
                )
            }
            return null
        }

        val chosenServices = state.allServices.filter { it.id in current.selectedServiceIds }
        val selectedTitles = chosenServices.map { it.title }
        val estimatedRange = when {
            chosenServices.size == 1 -> chosenServices.first().priceRange
            chosenServices.size > 1 -> {
                val startingTotal = chosenServices.sumOf { it.startingPrice }
                "From \$$startingTotal+ (${chosenServices.size} services)"
            }
            else -> "Custom Flat-Rate Quote"
        }

        val topicSummary = if (selectedTitles.isNotEmpty()) {
            selectedTitles.joinToString(", ")
        } else {
            current.serviceTopic.trim()
        }

        val record = QuoteInquiryRecord(
            id = "AEQ-${1000 + state.submittedInquiries.size + 1}",
            customerName = trimmedName,
            contactInfo = trimmedContact,
            serviceAddress = current.serviceAddress.trim(),
            propertyType = current.propertyType,
            panelRating = current.panelRating,
            selectedServiceTitles = selectedTitles,
            serviceTopic = topicSummary,
            estimatedRangeLabel = estimatedRange,
            timeframe = current.timeframe,
            notes = current.notes.trim().ifEmpty { "Standard site evaluation requested." },
            submittedAtLabel = "Submitted just now"
        )

        _uiState.update { currentUi ->
            currentUi.copy(
                submittedInquiries = listOf(record) + currentUi.submittedInquiries,
                quoteForm = QuoteFormState(
                    selectedServiceIds = current.selectedServiceIds,
                    serviceTopic = topicSummary,
                    propertyType = current.propertyType,
                    panelRating = current.panelRating,
                    timeframe = current.timeframe,
                    lastSubmittedBanner = "Quote ${record.id} submitted! You can now download your PDF estimate or send it directly.",
                    latestSubmittedQuote = record,
                    downloadStatusMessage = null
                )
            )
        }
        return record
    }
}
