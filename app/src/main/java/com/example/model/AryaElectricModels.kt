package com.example.model

import androidx.annotation.DrawableRes

enum class CatalogSectionFilter(val label: String) {
    ALL("All"),
    SERVICES("Services"),
    PRODUCTS("Products")
}

enum class ServiceCategory(val label: String) {
    ALL("All"),
    RESIDENTIAL("Residential"),
    COMMERCIAL("Commercial"),
    PV_SOLAR("PV Solar"),
    EV_SMART("EV & Smart"),
    EMERGENCY("Emergency")
}

data class ElectricalService(
    val id: String,
    val title: String,
    val category: ServiceCategory,
    val shortSummary: String,
    val fullDescription: String,
    val priceRange: String,
    val startingPrice: Int,
    val typicalDuration: String,
    val warranty: String,
    val codeStandard: String,
    val permitsIncluded: Boolean,
    val includedSteps: List<String>,
    val customerPrepChecklist: List<String>,
    val isFeatured: Boolean = false
)

enum class ProductCategory(val label: String) {
    ALL("All"),
    PANELS("Panels & Surge"),
    EV_CHARGING("EV Chargers"),
    SOLAR_STORAGE("Solar & Backup"),
    SMART_CONTROLS("Smart Controls")
}

data class ElectricalProduct(
    val id: String,
    val name: String,
    val brand: String,
    val category: ProductCategory,
    val specBadge: String,
    val installedPriceEstimate: String,
    val hardwareWarranty: String,
    val summary: String,
    val technicalSpecs: Map<String, String>,
    val idealFor: String,
    @DrawableRes val imageRes: Int? = null
)

data class LoadApplianceOption(
    val id: String,
    val name: String,
    val ampsAt240V: Int,
    val watts: Int,
    val estimatedInstallCostMin: Int,
    val estimatedInstallCostMax: Int,
    val note: String
)

enum class SafetyGuideCategory(val label: String) {
    ALL("All"),
    OUTAGES("Outages"),
    BREAKERS("Tripped Breakers"),
    HAZARDS("Urgent Hazards"),
    PREVENTION("Prevention")
}

data class SafetyProcedure(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: SafetyGuideCategory,
    val badgeLabel: String,
    val steps: List<String>,
    val criticalWarning: String
)

data class SafetyTip(
    val id: String,
    val title: String,
    val category: SafetyGuideCategory,
    val urgencyLabel: String,
    val description: String,
    val actionChecklist: List<String>,
    val whenToCallPro: String
)

enum class SupportTopicFilter(val label: String) {
    ALL("All"),
    TROUBLESHOOTING("Troubleshooting"),
    PRICING("Pricing & Quotes"),
    PERMITS("Permits & Code"),
    EV_SOLAR("EV & PV Solar"),
    WARRANTY("Warranty & Service")
}

data class TroubleshootingGuide(
    val id: String,
    val symptom: String,
    val severityLabel: String,
    val likelyCauses: List<String>,
    val safeDiyChecks: List<String>,
    val whenToCall: String
)

data class FaqItem(
    val id: String,
    val category: String,
    val filter: SupportTopicFilter,
    val question: String,
    val answer: String
)

data class ServiceAreaInfo(
    val regionName: String,
    val responseTime: String,
    val citiesCovered: String
)

data class CompanyProfile(
    val name: String,
    val tagline: String,
    val phoneDisplay: String,
    val phoneDial: String,
    val email: String,
    val smsNumber: String,
    val streetAddress: String,
    val cityStateZip: String,
    val licenseNumber: String,
    val bondAndInsurance: String,
    val weekdayHours: String,
    val weekendHours: String,
    val emergencyHours: String,
    val guarantees: List<String>,
    val serviceAreas: List<ServiceAreaInfo>
)

data class QuoteInquiryRecord(
    val id: String,
    val customerName: String,
    val contactInfo: String,
    val serviceAddress: String,
    val propertyType: String,
    val panelRating: String,
    val selectedServiceTitles: List<String>,
    val serviceTopic: String,
    val estimatedRangeLabel: String,
    val timeframe: String,
    val notes: String,
    val submittedAtLabel: String
)
