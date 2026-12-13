package com.example

import com.example.model.SafetyGuideCategory
import com.example.model.ServiceCategory
import com.example.model.SupportTopicFilter
import com.example.viewmodel.AryaElectricViewModel
import com.example.viewmodel.PanelRecommendationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AryaElectricViewModelTest {

    @Test
    fun `service search and category filters narrow results accurately`() {
        val vm = AryaElectricViewModel()
        vm.selectServiceCategory(ServiceCategory.PV_SOLAR)
        val solarServices = vm.uiState.value.filteredServices
        assertTrue(solarServices.isNotEmpty())
        assertTrue(solarServices.all { it.category == ServiceCategory.PV_SOLAR })

        vm.selectServiceCategory(ServiceCategory.COMMERCIAL)
        val commercialServices = vm.uiState.value.filteredServices
        assertTrue(commercialServices.size >= 2)
        assertTrue(commercialServices.all { it.category == ServiceCategory.COMMERCIAL })

        vm.selectServiceCategory(ServiceCategory.ALL)
        vm.updateServiceSearchQuery("Level 2 EV")
        assertEquals(1, vm.uiState.value.filteredServices.size)
        assertEquals("srv_ev_charger", vm.uiState.value.filteredServices.first().id)

        vm.updateServiceSearchQuery("Enphase")
        assertTrue(vm.uiState.value.filteredProducts.isNotEmpty())
    }

    @Test
    fun `load calculator flags upgrade when demand exceeds 100A panel`() {
        val vm = AryaElectricViewModel()
        vm.selectPanelAmps(100)
        // Default has app_ev_48a (60A) + base load (42A) = 102A > 100A
        val result = vm.uiState.value.calculatorResult
        assertEquals(PanelRecommendationStatus.UPGRADE_RECOMMENDED, result.status)
        assertTrue(result.totalDemandAmps > 100)
    }

    @Test
    fun `quote validation rejects blank inputs and saves valid inquiry`() {
        val vm = AryaElectricViewModel()
        val invalid = vm.submitQuoteInquiry()
        assertNull(invalid)
        assertNotNull(vm.uiState.value.quoteForm.nameError)
        assertNotNull(vm.uiState.value.quoteForm.contactError)

        vm.updateQuoteForm {
            it.copy(
                customerName = "Rohan Patel",
                contactInfo = "rohan@example.com",
                notes = "Need 200A panel upgrade quote"
            )
        }
        val valid = vm.submitQuoteInquiry()
        assertNotNull(valid)
        assertEquals(1, vm.uiState.value.submittedInquiries.size)
    }

    @Test
    fun `safety category filter and emergency procedure step toggles work`() {
        val vm = AryaElectricViewModel()
        vm.selectSafetyCategory(SafetyGuideCategory.OUTAGES)
        assertTrue(vm.uiState.value.filteredSafetyProcedures.all { it.category == SafetyGuideCategory.OUTAGES })
        assertTrue(vm.uiState.value.filteredSafetyTips.all { it.category == SafetyGuideCategory.OUTAGES })

        vm.toggleProcedureStep("proc_power_outage", 0)
        assertTrue("proc_power_outage_0" in vm.uiState.value.completedProcedureSteps)

        vm.resetProcedureSteps("proc_power_outage")
        assertFalse("proc_power_outage_0" in vm.uiState.value.completedProcedureSteps)
    }

    @Test
    fun `faq and troubleshooting search and topic filters work accurately`() {
        val vm = AryaElectricViewModel()
        assertEquals("(850) 983-8169", vm.uiState.value.company.phoneDisplay)

        vm.updateFaqSearchQuery("flicker")
        assertTrue(vm.uiState.value.filteredTroubleshootingGuides.any { it.id == "ts_flickering_lights" })

        vm.updateFaqSearchQuery("")
        vm.selectSupportTopic(SupportTopicFilter.EV_SOLAR)
        assertTrue(vm.uiState.value.filteredTroubleshootingGuides.isEmpty())
        assertTrue(vm.uiState.value.filteredFaqs.isNotEmpty())
        assertTrue(vm.uiState.value.filteredFaqs.all { it.filter == SupportTopicFilter.EV_SOLAR })
    }

    @Test
    fun `multi-service estimate request tracks selected services and latest submitted quote`() {
        val vm = AryaElectricViewModel()
        // Default has srv_panel_200a selected; toggle it off and verify validation catches empty selection
        vm.toggleQuoteServiceSelection("srv_panel_200a")
        vm.updateQuoteForm { it.copy(serviceTopic = "") }
        val missingServices = vm.submitQuoteInquiry()
        assertNull(missingServices)
        assertNotNull(vm.uiState.value.quoteForm.serviceSelectionError)

        // Select two services: 200A panel ($2850) + EV charger ($690)
        vm.toggleQuoteServiceSelection("srv_panel_200a")
        vm.toggleQuoteServiceSelection("srv_ev_charger")
        vm.updateQuoteForm {
            it.copy(
                customerName = "Maya Lin",
                contactInfo = "(850) 983-8169",
                serviceAddress = "1240 Elm St, San Jose",
                panelRating = "150A",
                notes = "Need 200A upgrade plus garage Level 2 EV charger"
            )
        }

        val record = vm.submitQuoteInquiry()
        assertNotNull(record)
        assertEquals("AEQ-1001", record?.id)
        assertEquals(2, record?.selectedServiceTitles?.size)
        assertTrue(record?.estimatedRangeLabel?.contains("2 services") == true)
        assertEquals("150A", record?.panelRating)
        assertEquals("1240 Elm St, San Jose", record?.serviceAddress)
        assertEquals(record, vm.uiState.value.quoteForm.latestSubmittedQuote)

        vm.setQuoteDownloadStatus("Saved to Downloads/AryaElectric_Quote_AEQ-1001.pdf")
        assertEquals(
            "Saved to Downloads/AryaElectric_Quote_AEQ-1001.pdf",
            vm.uiState.value.quoteForm.downloadStatusMessage
        )
    }
}
