package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CatalogSectionFilter
import com.example.model.ElectricalProduct
import com.example.model.ElectricalService
import com.example.model.ProductCategory
import com.example.model.ServiceCategory
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecBadgePill
import com.example.viewmodel.AryaElectricUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    uiState: AryaElectricUiState,
    onSelectSection: (CatalogSectionFilter) -> Unit,
    onSelectServiceCategory: (ServiceCategory) -> Unit,
    onSelectProductCategory: (ProductCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenServiceDetail: (String) -> Unit,
    onRequestQuoteForService: (ElectricalService) -> Unit,
    onOpenProductSheet: (ElectricalProduct?) -> Unit,
    onInquireProduct: (ElectricalProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    val showServices = uiState.catalogSectionFilter != CatalogSectionFilter.PRODUCTS
    val showProducts = uiState.catalogSectionFilter != CatalogSectionFilter.SERVICES
    val services = if (showServices) uiState.filteredServices else emptyList()
    val products = if (showProducts) uiState.filteredProducts else emptyList()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Services & Solutions Catalog",
                subtitle = "Residential, Commercial, PV Solar & certified electrical hardware"
            )
        }

        // Unified Search
        item {
            OutlinedTextField(
                value = uiState.serviceSearchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search commercial, PV solar, panels, EV, NEC...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search catalog"
                    )
                },
                trailingIcon = {
                    if (uiState.serviceSearchQuery.isNotEmpty()) {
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
                    .testTag("catalog_search_input")
            )
        }

        // Section Segmented Switcher (All | Services | Products)
        item {
            val sections = CatalogSectionFilter.entries
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                sections.forEachIndexed { index, section ->
                    SegmentedButton(
                        selected = uiState.catalogSectionFilter == section,
                        onClick = { onSelectSection(section) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = sections.size),
                        modifier = Modifier.testTag("catalog_section_${section.name.lowercase()}")
                    ) {
                        Text(section.label, maxLines = 1)
                    }
                }
            }
        }

        // Specialty Category Filters
        if (showServices) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ServiceCategory.entries) { category ->
                        FilterChip(
                            selected = uiState.selectedServiceCategory == category,
                            onClick = { onSelectServiceCategory(category) },
                            label = { Text(category.label) },
                            modifier = Modifier.testTag("catalog_service_chip_${category.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (uiState.catalogSectionFilter == CatalogSectionFilter.PRODUCTS) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProductCategory.entries) { category ->
                        FilterChip(
                            selected = uiState.selectedProductCategory == category,
                            onClick = { onSelectProductCategory(category) },
                            label = { Text(category.label) },
                            modifier = Modifier.testTag("catalog_product_chip_${category.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Professional Services Section
        if (showServices) {
            item {
                SectionHeader(
                    title = "Professional Electrical Services",
                    subtitle = "${services.size} services • Complete customer scope, warranties & permits"
                )
            }

            if (services.isEmpty()) {
                item {
                    CatalogEmptyCard(
                        message = "No matching services found. Try selecting 'All' or clearing your search."
                    )
                }
            } else {
                items(services, key = { it.id }) { service ->
                    CatalogServiceCard(
                        service = service,
                        onOpenDetail = { onOpenServiceDetail(service.id) },
                        onRequestQuote = { onRequestQuoteForService(service) }
                    )
                }
            }
        }

        // Electrical Product Solutions Section
        if (showProducts) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeader(
                    title = "Electrical Product Solutions",
                    subtitle = "${products.size} UL-listed systems • Hardware + turnkey installation"
                )
            }

            if (uiState.catalogSectionFilter == CatalogSectionFilter.ALL) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ProductCategory.entries) { category ->
                            FilterChip(
                                selected = uiState.selectedProductCategory == category,
                                onClick = { onSelectProductCategory(category) },
                                label = { Text(category.label) },
                                modifier = Modifier.testTag("catalog_product_chip_${category.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (products.isEmpty()) {
                item {
                    CatalogEmptyCard(
                        message = "No matching product solutions found. Try resetting the category filter."
                    )
                }
            } else {
                items(products, key = { it.id }) { product ->
                    CatalogProductCard(
                        product = product,
                        onClick = { onOpenProductSheet(product) }
                    )
                }
            }

            item {
                Text(
                    text = "*Installed estimates include standard permit & panel tie-in; custom roof/trench runs finalized during site audit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    // Product Technical Datasheet Modal Sheet
    val activeProduct = uiState.activeProductSheet
    if (activeProduct != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { onOpenProductSheet(null) },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SpecBadgePill(
                    text = "${activeProduct.brand.uppercase()} • ${activeProduct.category.label.uppercase()}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = activeProduct.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = activeProduct.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Technical Specifications",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        activeProduct.technicalSpecs.forEach { (key, value) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Installed Estimate",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = activeProduct.installedPriceEstimate,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Text(
                    text = "Ideal For: ${activeProduct.idealFor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = { onInquireProduct(activeProduct) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("product_sheet_inquire_button")
                ) {
                    Text("Request Installation Quote")
                }
            }
        }
    }
}

@Composable
private fun CatalogServiceCard(
    service: ElectricalService,
    onOpenDetail: () -> Unit,
    onRequestQuote: () -> Unit
) {
    var showCustomerDetails by rememberSaveable(service.id) { mutableStateOf(false) }

    val badgeContainer = when (service.category) {
        ServiceCategory.COMMERCIAL -> MaterialTheme.colorScheme.secondaryContainer
        ServiceCategory.PV_SOLAR -> MaterialTheme.colorScheme.tertiaryContainer
        ServiceCategory.EMERGENCY -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val badgeContent = when (service.category) {
        ServiceCategory.COMMERCIAL -> MaterialTheme.colorScheme.secondary
        ServiceCategory.PV_SOLAR -> MaterialTheme.colorScheme.tertiary
        ServiceCategory.EMERGENCY -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("catalog_service_${service.id}")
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
                    text = service.category.label.uppercase(),
                    containerColor = badgeContainer,
                    contentColor = badgeContent
                )
                Text(
                    text = service.priceRange,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = service.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = service.shortSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Key Customer Metadata Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpecBadgePill(
                    text = service.typicalDuration,
                    icon = Icons.Filled.Schedule
                )
                SpecBadgePill(
                    text = service.warranty,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.tertiary,
                    icon = Icons.Filled.Verified
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Gavel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${service.codeStandard} • " +
                            if (service.permitsIncluded) "Permits Included" else "Permit Check",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { showCustomerDetails = !showCustomerDetails }
                        .padding(vertical = 4.dp, horizontal = 6.dp)
                        .testTag("toggle_details_${service.id}")
                ) {
                    Text(
                        text = if (showCustomerDetails) "Hide Details" else "Customer Info",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Icon(
                        imageVector = if (showCustomerDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showCustomerDetails) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = service.fullDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Scope Included:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        service.includedSteps.forEach { step ->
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
                                    text = step,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (service.customerPrepChecklist.isNotEmpty()) {
                            Text(
                                text = "Customer Prep: ${service.customerPrepChecklist.joinToString(" • ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDetail,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("catalog_full_scope_${service.id}")
                ) {
                    Text("Full Details")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Button(
                    onClick = onRequestQuote,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("catalog_quote_${service.id}")
                ) {
                    Text("Get Quote")
                }
            }
        }
    }
}

@Composable
private fun CatalogProductCard(
    product: ElectricalProduct,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("catalog_product_${product.id}")
    ) {
        Column {
            if (product.imageRes != null) {
                Image(
                    painter = painterResource(id = product.imageRes),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .clip(MaterialTheme.shapes.large)
                )
            }
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${product.brand.uppercase()} • ${product.category.label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = product.installedPriceEstimate,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = product.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpecBadgePill(text = product.specBadge)
                    SpecBadgePill(
                        text = "${product.hardwareWarranty} Warranty",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.tertiary,
                        icon = Icons.Filled.Verified
                    )
                }

                Text(
                    text = "Ideal for: ${product.idealFor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CatalogEmptyCard(message: String) {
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
