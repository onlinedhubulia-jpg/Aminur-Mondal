package com.example.data

import com.example.R
import com.example.model.CompanyProfile
import com.example.model.ElectricalProduct
import com.example.model.ElectricalService
import com.example.model.FaqItem
import com.example.model.LoadApplianceOption
import com.example.model.ProductCategory
import com.example.model.SafetyGuideCategory
import com.example.model.SafetyProcedure
import com.example.model.SafetyTip
import com.example.model.ServiceAreaInfo
import com.example.model.ServiceCategory
import com.example.model.SupportTopicFilter
import com.example.model.TroubleshootingGuide

object AryaElectricRepository {

    val companyProfile = CompanyProfile(
        name = "Arya Electric",
        tagline = "Precision Power, Smart Living & Certified Safety",
        phoneDisplay = "(850) 983-8169",
        phoneDial = "+18509838169",
        email = "hello@aryaelectric.com",
        smsNumber = "+18509838169",
        streetAddress = "418Volt Innovation Way, Suite 102",
        cityStateZip = "San Jose, CA 95112",
        licenseNumber = "C-10 Electrical #1094821",
        bondAndInsurance = "$2M General Liability • Workers' Comp • Bonded",
        weekdayHours = "Mon – Fri: 7:00 AM – 7:00 PM",
        weekendHours = "Sat: 8:00 AM – 5:00 PM • Sun: Emergency Only",
        emergencyHours = "24/7 Rapid Dispatch (< 60 min target)",
        guarantees = listOf(
            "Upfront flat-rate quotes before work begins",
            "5-year workmanship warranty on all installations",
            "City permits & utility coordination handled in-house",
            "Drop-cloth clean site & NEC 2023 code compliance"
        ),
        serviceAreas = listOf(
            ServiceAreaInfo(
                regionName = "South Bay Core",
                responseTime = "35–45 min",
                citiesCovered = "San Jose, Santa Clara, Campbell, Cupertino, Sunnyvale"
            ),
            ServiceAreaInfo(
                regionName = "Peninsula & West Valley",
                responseTime = "45–60 min",
                citiesCovered = "Saratoga, Los Gatos, Mountain View, Palo Alto, Los Altos"
            ),
            ServiceAreaInfo(
                regionName = "East Bay Corridor",
                responseTime = "50–75 min",
                citiesCovered = "Milpitas, Fremont, Newark, Union City"
            )
        )
    )

    val services: List<ElectricalService> = listOf(
        ElectricalService(
            id = "srv_panel_200a",
            title = "200A / 400A Main Panel Upgrade",
            category = ServiceCategory.RESIDENTIAL,
            shortSummary = "Replace aging fuse boxes or overloaded 100A panels with modern copper-bus load centers.",
            fullDescription = "A full heavy-up electrical service upgrade designed for modern high-draw homes adding EV chargers, heat pumps, induction ranges, or ADUs. Includes utility disconnect/reconnect coordination, new grounding electrode system, and whole-home surge protection.",
            priceRange = "$2,850 – $4,600",
            startingPrice = 2850,
            typicalDuration = "1 Day (6–8 hrs)",
            warranty = "10-Year Panel / 5-Year Labor",
            codeStandard = "NEC 2023 Art. 230 & 250",
            permitsIncluded = true,
            includedSteps = listOf(
                "Load calculation & utility service request filing",
                "Removal of legacy panel & installation of 200A copper-bus panel",
                "Dual 8-ft copper ground rods + cold-water bonding bridge",
                "AFCI/GFCI breaker labeling & Type 1/2 Surge Arrester install",
                "Final city building inspection walk-through"
            ),
            customerPrepChecklist = listOf(
                "Expect power outage for 4–6 hours during cutover",
                "Clear a 36-inch radius in front of the existing panel",
                "Unplug sensitive electronics prior to technician arrival"
            ),
            isFeatured = true
        ),
        ElectricalService(
            id = "srv_ev_charger",
            title = "Level 2 EV Charger Installation",
            category = ServiceCategory.EV_SMART,
            shortSummary = "Dedicated 240V hardwired or NEMA 14-50 charging stations for Tesla, Rivian & J1772/NACS EVs.",
            fullDescription = "Fast overnight charging up to 48 Amps (44 miles of range per hour). We size conduit, copper THHN conductors, and industrial-grade receptacles or hardwired wall connectors, plus configure smart load-sharing if your panel is near capacity.",
            priceRange = "$690 – $1,450",
            startingPrice = 690,
            typicalDuration = "2–4 Hours",
            warranty = "5-Year Workmanship",
            codeStandard = "NEC Art. 625 EV Charging",
            permitsIncluded = true,
            includedSteps = listOf(
                "Panel capacity check & dedicated 60A two-pole breaker",
                "EMT steel or PVC conduit run with #6 AWG copper wiring",
                "Wall connector mounting, torque-verified lugs & commissioning",
                "Wi-Fi app pairing & off-peak utility rate schedule setup"
            ),
            customerPrepChecklist = listOf(
                "Have your wall charger unit on-site (or select one from our catalog)",
                "Ensure garage parking bay is clear for ladder placement",
                "Confirm Wi-Fi signal reaches your charger mounting wall"
            ),
            isFeatured = true
        ),
        ElectricalService(
            id = "srv_pv_solar_residential",
            title = "Residential PV Solar Array & Microinverters",
            category = ServiceCategory.PV_SOLAR,
            shortSummary = "Turnkey rooftop solar PV engineering, NEC 690 rapid shutdown, utility PTO & monitoring.",
            fullDescription = "High-efficiency monocrystalline PV solar installations engineered for maximum kWh yield and clean architectural aesthetics. Includes structural roof layout, Enphase IQ8 microinverters, rapid shutdown compliance, and full utility Net Billing interconnection.",
            priceRange = "$11,500 – $24,000",
            startingPrice = 11500,
            typicalDuration = "2–3 Days",
            warranty = "25-Yr Panel / 10-Yr Labor",
            codeStandard = "NEC Art. 690 & 705 Solar PV",
            permitsIncluded = true,
            includedSteps = listOf(
                "Shade study, structural roof load review & PE-stamped solar plans",
                "Flashed waterproof racking, Tier-1 PV modules & IQ8 microinverters",
                "AC combiner box, NEC 690.12 rapid shutdown & production CT meter",
                "City final inspection & utility Permission to Operate (PTO) filing"
            ),
            customerPrepChecklist = listOf(
                "Share 12 months of electric utility bills for accurate kW sizing",
                "Ensure clear driveway/attic access during installation days",
                "Confirm HOA architectural review if applicable (we supply plan sets)"
            ),
            isFeatured = true
        ),
        ElectricalService(
            id = "srv_pv_solar_commercial",
            title = "Commercial PV Solar & 3-Phase Inverter Systems",
            category = ServiceCategory.PV_SOLAR,
            shortSummary = "Flat-roof ballasted solar arrays, 208V/480V 3-phase inverters & demand-charge shaving.",
            fullDescription = "Reduce commercial operating costs and peak-demand tariffs for warehouses, offices, medical suites, and retail centers. Our C-10 engineering team delivers non-penetrating ballasted racking, 3-phase string inverters, and federal ITC / MACRS documentation support.",
            priceRange = "$28,000 – $95,000+",
            startingPrice = 28000,
            typicalDuration = "5–14 Days",
            warranty = "25-Yr Array / 10-Yr Workmanship",
            codeStandard = "NEC Art. 690 & Title 24 Solar",
            permitsIncluded = true,
            includedSteps = listOf(
                "15-minute interval utility data audit & ROI/payback modeling",
                "Non-penetrating ballasted or carport canopy PV mounting",
                "480V/208V 3-phase inverter bank, AC disconnect & SCADA telemetry",
                "Utility interconnection agreement & commissioning test report"
            ),
            customerPrepChecklist = listOf(
                "Provide recent roof membrane warranty & structural drawings if available",
                "Share facility electrical room single-line diagram or main switchgear rating"
            ),
            isFeatured = false
        ),
        ElectricalService(
            id = "srv_smart_panel",
            title = "Smart Energy Panel & Circuit Monitoring",
            category = ServiceCategory.EV_SMART,
            shortSummary = "Circuit-level real-time wattage tracking, automated shedding & mobile breaker control.",
            fullDescription = "Upgrade to a SPAN or Schneider Pulse smart electrical panel. Monitor every circuit from your phone, automatically prioritize critical loads during grid outages, and prevent main breaker trips when running EV charging alongside HVAC.",
            priceRange = "$4,200 – $6,400",
            startingPrice = 4200,
            typicalDuration = "1 Day",
            warranty = "10-Year Hardware / 5-Year Labor",
            codeStandard = "NEC Art. 230 & 750 Energy Mgmt",
            permitsIncluded = true,
            includedSteps = listOf(
                "Full circuit mapping & smart panel wall mounting",
                "CT current transformer calibration & solar/battery relay sync",
                "Homeowner mobile app onboarding & priority circuit setup",
                "Municipal inspection sign-off"
            ),
            customerPrepChecklist = listOf(
                "Know your home Wi-Fi credentials for panel commissioning",
                "List your top 6 critical backup circuits (fridge, router, medical, etc.)"
            ),
            isFeatured = true
        ),
        ElectricalService(
            id = "srv_emergency_247",
            title = "24/7 Emergency Troubleshooting & Repair",
            category = ServiceCategory.EMERGENCY,
            shortSummary = "Rapid response for burning odors, repeated breaker trips, partial outages & storm damage.",
            fullDescription = "Priority dispatch vans stocked with thermal imaging cameras, circuit tracers, breakers, and heavy-duty receptacles. We diagnose hidden arc faults, loose neutral splices, and moisture intrusion safely at any hour.",
            priceRange = "$165 Diagnostic + Flat Repair",
            startingPrice = 165,
            typicalDuration = "1–2 Hours",
            warranty = "2-Year Repair Warranty",
            codeStandard = "NFPA 70E Live Safety Protocol",
            permitsIncluded = false,
            includedSteps = listOf(
                "Infrared thermal scan of main panel & affected sub-circuits",
                "Megohmmeter insulation & ground-fault impedance testing",
                "Immediate isolation of hazard and transparent flat-rate repair quote",
                "Code-compliant replacement with UL-listed components"
            ),
            customerPrepChecklist = listOf(
                "If you smell burning or see sparks, switch off the main breaker immediately",
                "Keep pets & children clear of the utility area",
                "Text photos of tripped breakers to (850) 983-8169 if safe"
            ),
            isFeatured = false
        ),
        ElectricalService(
            id = "srv_recessed_lighting",
            title = "Architectural LED & Dimmer Design",
            category = ServiceCategory.RESIDENTIAL,
            shortSummary = "Glare-free wafer LEDs, smart Lutron Caseta dimmers, under-cabinet & landscape lighting.",
            fullDescription = "Transform living spaces with high-CRI (95+) warm-dim architectural lighting. Clean drywall cutouts with minimal patching, quiet smart dimming scenes, and wet-rated exterior soffit or pathway illumination.",
            priceRange = "$195 / Fixture (min 4)",
            startingPrice = 780,
            typicalDuration = "Half Day – 1 Day",
            warranty = "5-Year Workmanship",
            codeStandard = "Title 24 JA8 & NEC Art. 410",
            permitsIncluded = false,
            includedSteps = listOf(
                "Laser-aligned ceiling layout & color temperature selection (2700K–4000K)",
                "Dust-shroud precision hole cutting & IC-rated airtight housings",
                "Smart dimmer switch programming & scene grouping"
            ),
            customerPrepChecklist = listOf(
                "Move fragile furniture below ceiling work zones",
                "Choose preferred Kelvin warmth (we bring live demo samples)"
            )
        ),
        ElectricalService(
            id = "srv_solar_battery",
            title = "Home Battery Backup & Transfer Switch",
            category = ServiceCategory.PV_SOLAR,
            shortSummary = "Seamless outage protection with lithium storage batteries or manual/automatic generator interlocks.",
            fullDescription = "Keep essentials running silently during utility PSPS shutoffs or winter storms. We install whole-home battery gateways, critical load subpanels, and NEC-compliant generator inlet transfer kits.",
            priceRange = "$1,450 (Inlet) – $14,500+ (Battery)",
            startingPrice = 1450,
            typicalDuration = "1–2 Days",
            warranty = "10-Year Battery / 5-Year Labor",
            codeStandard = "NEC Art. 702 & 706 Storage",
            permitsIncluded = true,
            includedSteps = listOf(
                "Essential loads audit & backup runtime sizing",
                "Gateway / transfer switch mounting & interlock verification",
                "Utility interconnection paperwork & simulated outage test"
            ),
            customerPrepChecklist = listOf(
                "Share recent 12-month utility bill kWh usage if considering batteries",
                "Confirm exterior wall clearance near meter/panel"
            )
        ),
        ElectricalService(
            id = "srv_commercial_fitout",
            title = "Commercial 3-Phase & Tenant Fit-Out",
            category = ServiceCategory.COMMERCIAL,
            shortSummary = "Office power drops, 208V/480V machinery circuits, warehouse high-bay LEDs & exit compliance.",
            fullDescription = "Reliable commercial contracting for retail, clinics, restaurants, and light industrial suites. Full CAD-ready as-built schedules, energy-saving occupancy controls, and after-hours scheduling to avoid business downtime.",
            priceRange = "$1,800 – $18,000+",
            startingPrice = 1800,
            typicalDuration = "2–7 Days",
            warranty = "5-Year Commercial Warranty",
            codeStandard = "NEC Commercial & Title 24",
            permitsIncluded = true,
            includedSteps = listOf(
                "Site blueprint walkthrough & stamped load schedule",
                "EMT conduit, MC cabling & dedicated equipment disconnects",
                "Emergency egress lighting & UL exit sign certification"
            ),
            customerPrepChecklist = listOf(
                "Provide landlord rules or after-hours building access badge",
                "Share equipment nameplate specs (Voltage, Phase, FLA)"
            ),
            isFeatured = true
        ),
        ElectricalService(
            id = "srv_commercial_lighting_ev",
            title = "Commercial Fleet EV & High-Bay LED Retrofit",
            category = ServiceCategory.COMMERCIAL,
            shortSummary = "Workplace dual-port EV chargers, Title 24 occupancy sensors & warehouse LED rebates.",
            fullDescription = "Cut commercial electricity bills up to 60% with high-lumen LED high-bay fixtures and Title 24 dimming controls, or deploy networked Level 2 EV fleet pedestals with dynamic load management.",
            priceRange = "$3,400 – $22,000",
            startingPrice = 3400,
            typicalDuration = "2–5 Days",
            warranty = "5-Year Parts & Labor",
            codeStandard = "NEC Art. 625 & Title 24 Non-Res",
            permitsIncluded = true,
            includedSteps = listOf(
                "Photometric lux audit & utility incentive rebate calculation",
                "Scissor-lift high-bay installation & wireless daylight harvesting",
                "Commercial OCPP EV pedestal trenching, bollards & commissioning"
            ),
            customerPrepChecklist = listOf(
                "Identify reserved parking stalls or warehouse aisle schedule",
                "Share utility account details for commercial rebate filing"
            )
        ),
        ElectricalService(
            id = "srv_safety_rewire",
            title = "Safety Inspection, GFCI & Rewiring",
            category = ServiceCategory.RESIDENTIAL,
            shortSummary = "48-point home safety audit, knob-and-tube removal, copper pigtailing & kitchen/bath GFCI.",
            fullDescription = "Ideal for homebuyers, insurance underwriting requests, or pre-1975 homes. We verify grounding integrity, remediate unsafe aluminum branch wiring with COPALUM/AlumiConn connectors, and add dual-function AFCI/GFCI protection.",
            priceRange = "$249 Audit • Repairs Quoted",
            startingPrice = 249,
            typicalDuration = "90 Min Audit",
            warranty = "5-Year Repair Warranty",
            codeStandard = "NEC Art. 210.8 & 210.12",
            permitsIncluded = false,
            includedSteps = listOf(
                "Thermal camera scan & receptacle polarity/ground testing",
                "Panel busbar inspection & breaker torque verification",
                "Same-day digital PDF report with prioritized safety grades"
            ),
            customerPrepChecklist = listOf(
                "Ensure access to attic hatch, garage, and all bathroom/kitchen outlets"
            )
        )
    )

    val products: List<ElectricalProduct> = listOf(
        ElectricalProduct(
            id = "prod_enphase_iq8_pv",
            name = "REC Alpha Pure 430W + Enphase IQ8+ PV Kit",
            brand = "REC & Enphase",
            category = ProductCategory.SOLAR_STORAGE,
            specBadge = "430W N-Type • 22.6% Eff • Microinverter",
            installedPriceEstimate = "$3.10/W Installed Est.",
            hardwareWarranty = "25 Years",
            summary = "High-efficiency heterojunction PV solar panels paired with grid-agnostic IQ8+ microinverters for shade-resilient rooftop generation.",
            technicalSpecs = mapOf(
                "Panel Output" to "430W N-Type HJT",
                "Microinverter" to "Enphase IQ8+ (NEC 690.12 Rapid Shutdown)",
                "Degradation Rate" to "92% Guaranteed at Year 25",
                "Roof Wind Rating" to "Up to 160 mph Uplift"
            ),
            idealFor = "Homeowners maximizing kWh output on limited or partially shaded roof planes.",
            imageRes = R.drawable.img_hero_electric
        ),
        ElectricalProduct(
            id = "prod_sma_commercial_inverter",
            name = "SMA Sunny Tripower CORE1 3-Phase Inverter",
            brand = "SMA Solar",
            category = ProductCategory.SOLAR_STORAGE,
            specBadge = "50 kW • 480V 3-Phase • 6 MPPT",
            installedPriceEstimate = "$9,800+ Installed",
            hardwareWarranty = "10 Years (Ext. 20 Yrs)",
            summary = "Self-standing commercial PV inverter engineered for flat commercial roofs and carports with integrated DC/AC surge protection.",
            technicalSpecs = mapOf(
                "AC Nominal Power" to "50,000 W (480V/277V 3-Phase)",
                "MPPT Trackers" to "6 Independent Inputs",
                "Max Efficiency" to "98.1% CEC Weighted",
                "Enclosure" to "NEMA 4X Outdoor"
            ),
            idealFor = "Warehouses, retail roofs, and commercial PV solar installations."
        ),
        ElectricalProduct(
            id = "prod_span_panel",
            name = "SPAN Smart Panel Gen 2",
            brand = "SPAN",
            category = ProductCategory.PANELS,
            specBadge = "200A • 32 Circuits • Wi-Fi/LTE",
            installedPriceEstimate = "$4,650 Installed",
            hardwareWarranty = "10 Years",
            summary = "Replaces your conventional breaker box with per-circuit telemetry, remote breaker toggling, and dynamic EV/battery load orchestration.",
            technicalSpecs = mapOf(
                "Main Bus Rating" to "200A Continuous",
                "Breaker Spaces" to "32 Smart Relays",
                "Enclosure" to "NEMA 3R Indoor/Outdoor",
                "Connectivity" to "Ethernet, Wi-Fi, Cellular"
            ),
            idealFor = "Homeowners adding EVs, heat pumps, or batteries without a costly utility trench upgrade.",
            imageRes = R.drawable.img_smart_panel
        ),
        ElectricalProduct(
            id = "prod_eaton_commercial_panel",
            name = "Eaton Pow-R-Line 400A Commercial Switchboard",
            brand = "Eaton",
            category = ProductCategory.PANELS,
            specBadge = "400A • 208Y/120V or 480V • 42-Ckt",
            installedPriceEstimate = "$7,400+ Installed",
            hardwareWarranty = "10 Years",
            summary = "Heavy-duty copper-bus commercial distribution panelboard built for 3-phase tenant fit-outs, HVAC rooftops, and industrial machinery.",
            technicalSpecs = mapOf(
                "Busbar Rating" to "400A Tin-Plated Copper",
                "Voltage Systems" to "208Y/120V or 480Y/277V 3-Phase",
                "Interrupt Rating" to "Up to 65 kAIC",
                "Compliance" to "UL 67 & NEC Commercial"
            ),
            idealFor = "Commercial offices, restaurants, medical clinics, and light industrial suites."
        ),
        ElectricalProduct(
            id = "prod_tesla_universal",
            name = "Tesla Universal Wall Connector",
            brand = "Tesla",
            category = ProductCategory.EV_CHARGING,
            specBadge = "48A / 11.5 kW • NACS + J1772",
            installedPriceEstimate = "$1,190 Installed*",
            hardwareWarranty = "4 Years",
            summary = "Integrated Magic Dock adapter charges both NACS (Tesla, Rivian, Ford) and J1772 EVs seamlessly with built-in power sharing.",
            technicalSpecs = mapOf(
                "Max Output" to "48A (240V / 11.5 kW)",
                "Charging Speed" to "Up to 44 mi/hr",
                "Cable Length" to "24 ft Heavy-Duty",
                "Weather Rating" to "NEMA 3R Outdoor"
            ),
            idealFor = "Multi-EV households wanting future-proof NACS & J1772 compatibility.",
            imageRes = R.drawable.img_ev_solar
        ),
        ElectricalProduct(
            id = "prod_chargepoint_flex",
            name = "ChargePoint Home Flex",
            brand = "ChargePoint",
            category = ProductCategory.EV_CHARGING,
            specBadge = "50A Hardwired • ENERGY STAR",
            installedPriceEstimate = "$1,240 Installed*",
            hardwareWarranty = "3 Years",
            summary = "UL-listed smart EV charger featuring flexible amperage settings (16A–50A) and automatic utility rebate scheduling.",
            technicalSpecs = mapOf(
                "Max Output" to "50A (12 kW Hardwired)",
                "Cord Cold Flex" to "Rated down to -40°F",
                "Smart Features" to "Alexa, Apple Watch, Utility Sync",
                "Enclosure" to "NEMA 3R Outdoor"
            ),
            idealFor = "Customers eligible for local utility EV time-of-use rebates.",
            imageRes = R.drawable.img_ev_solar
        ),
        ElectricalProduct(
            id = "prod_eaton_surge",
            name = "Eaton CHSPT2ULTRA Whole-Home Surge",
            brand = "Eaton",
            category = ProductCategory.PANELS,
            specBadge = "108 kA Peak • Type 1/2 SPD",
            installedPriceEstimate = "$385 Installed",
            hardwareWarranty = "Lifetime ($75k Connected Equipment)",
            summary = "Industrial-grade surge protection mounted directly at your breaker panel to shield HVAC boards, induction appliances, and electronics.",
            technicalSpecs = mapOf(
                "Surge Current Capacity" to "108,000 Amps",
                "Voltage Protection" to "120/240V Split Phase",
                "Status Indicator" to "Dual LED Diagnostic",
                "Enclosure" to "NEMA 4X Waterproof"
            ),
            idealFor = "Every residential panel — essential defense against grid switching spikes & lightning."
        ),
        ElectricalProduct(
            id = "prod_enphase_iq5p",
            name = "Enphase IQ Battery 5P + System Controller",
            brand = "Enphase",
            category = ProductCategory.SOLAR_STORAGE,
            specBadge = "5.0 kWh Modular • LFP Safe",
            installedPriceEstimate = "$8,900+ Installed",
            hardwareWarranty = "15 Years",
            summary = "Cobalt-free Lithium Iron Phosphate (LFP) backup battery with 6 microinverters inside for ultra-reliable whole-home or essential backup.",
            technicalSpecs = mapOf(
                "Usable Capacity" to "5.0 kWh (Stackable to 40+ kWh)",
                "Peak Power" to "7.68 kVA (3 sec) / 3.84 kVA Cont.",
                "Chemistry" to "LFP (Thermal Runaway Resistant)",
                "Cooling" to "Passive Silent Convection"
            ),
            idealFor = "Solar homeowners seeking quiet, modular outage backup and peak-shaving savings."
        ),
        ElectricalProduct(
            id = "prod_lutron_caseta",
            name = "Lutron Caséta Smart Lighting Starter Kit",
            brand = "Lutron",
            category = ProductCategory.SMART_CONTROLS,
            specBadge = "Clear Connect RF • Zero-Lag",
            installedPriceEstimate = "$650 (4-Zone Installed)",
            hardwareWarranty = "5 Years",
            summary = "Rock-solid architectural dimming that operates locally even if internet goes down, compatible with HomeKit, Alexa, and Google Home.",
            technicalSpecs = mapOf(
                "Protocol" to "Clear Connect 434 MHz (No Wi-Fi bloat)",
                "Max Load per Dimmer" to "150W LED / 600W Incandescent",
                "Neutral Wire" to "Not Required on Standard Dimmers",
                "Included" to "Smart Bridge + 4 Dimmers + Pico"
            ),
            idealFor = "Living rooms, open kitchens, and whole-home automated dusk/dawn scenes."
        )
    )

    val calculatorAppliances: List<LoadApplianceOption> = listOf(
        LoadApplianceOption(
            id = "app_ev_48a",
            name = "Level 2 EV Charger (48A Continuous)",
            ampsAt240V = 60, // NEC 125% continuous sizing
            watts = 11520,
            estimatedInstallCostMin = 790,
            estimatedInstallCostMax = 1450,
            note = "Requires 60A breaker (125% continuous factor)"
        ),
        LoadApplianceOption(
            id = "app_hvac",
            name = "Central Heat Pump / AC Unit",
            ampsAt240V = 35,
            watts = 8400,
            estimatedInstallCostMin = 650,
            estimatedInstallCostMax = 1200,
            note = "Includes outdoor weatherproof disconnect whip"
        ),
        LoadApplianceOption(
            id = "app_induction",
            name = "Induction Range / Double Oven",
            ampsAt240V = 40,
            watts = 9600,
            estimatedInstallCostMin = 550,
            estimatedInstallCostMax = 980,
            note = "50A NEMA 14-50 or hardwired 4-wire feed"
        ),
        LoadApplianceOption(
            id = "app_water_heater",
            name = "Heat Pump Water Heater (240V)",
            ampsAt240V = 25,
            watts = 4500,
            estimatedInstallCostMin = 480,
            estimatedInstallCostMax = 890,
            note = "30A dedicated 240V circuit"
        ),
        LoadApplianceOption(
            id = "app_spa",
            name = "Hot Tub / Spa Pack + GFCI Sub",
            ampsAt240V = 50,
            watts = 12000,
            estimatedInstallCostMin = 1250,
            estimatedInstallCostMax = 2100,
            note = "Includes mandatory line-of-sight 50A GFCI disconnect"
        ),
        LoadApplianceOption(
            id = "app_dryer",
            name = "Electric Laundry Dryer Circuit",
            ampsAt240V = 24,
            watts = 5760,
            estimatedInstallCostMin = 420,
            estimatedInstallCostMax = 780,
            note = "30A 4-wire NEMA 14-30 receptacle"
        ),
        LoadApplianceOption(
            id = "app_surge",
            name = "Whole-Home Panel Surge Protector",
            ampsAt240V = 0,
            watts = 0,
            estimatedInstallCostMin = 350,
            estimatedInstallCostMax = 450,
            note = "Zero added panel load • protects all appliances"
        ),
        LoadApplianceOption(
            id = "app_lighting_zone",
            name = "Recessed LED Room Pack (6 Fixtures)",
            ampsAt240V = 2,
            watts = 120,
            estimatedInstallCostMin = 980,
            estimatedInstallCostMax = 1350,
            note = "High-efficiency 95+ CRI Title 24 LEDs + dimmer"
        )
    )

    val safetyProcedures: List<SafetyProcedure> = listOf(
        SafetyProcedure(
            id = "proc_tripped_breaker",
            title = "How to Safely Reset a Tripped Breaker",
            subtitle = "Step-by-step procedure for single-circuit or main breaker trips",
            category = SafetyGuideCategory.BREAKERS,
            badgeLabel = "5-STEP PROCEDURE",
            steps = listOf(
                "Unplug or switch off high-draw devices on the dead circuit (space heaters, hair dryers, microwaves, EV chargers).",
                "Open the panel door with dry hands and stand slightly to the side of the panel face rather than directly in front.",
                "Locate the tripped breaker: its handle sits halfway between ON and OFF, or displays an orange/red trip window.",
                "Push the handle firmly all the way to the OFF position until you feel/hear a crisp click.",
                "Flip the breaker back to ON in one smooth motion. If it trips again immediately, leave it OFF and call Arya Electric."
            ),
            criticalWarning = "Never hold a breaker handle forced ON, tape it, or replace a 15A/20A breaker with a higher-amp breaker—this creates an immediate in-wall fire hazard."
        ),
        SafetyProcedure(
            id = "proc_power_outage",
            title = "Power Outage Response & Surge Protection",
            subtitle = "What to do during partial or neighborhood-wide blackouts",
            category = SafetyGuideCategory.OUTAGES,
            badgeLabel = "OUTAGE PROTOCOL",
            steps = listOf(
                "Check streetlights and neighboring homes: if neighbors have power, check your main breaker and exterior GFCI outlets first.",
                "If half your home is out or lights surge abnormally bright/dim, shut OFF the main breaker immediately (possible utility neutral fault).",
                "Switch off HVAC, computers, TVs, and sensitive appliances to protect them from voltage spikes when power returns.",
                "Leave one interior lamp switched ON as a visual signal when utility power is restored.",
                "Keep refrigerator doors closed (food stays safe ~4 hours; full freezer ~48 hours). After restoration, wait 5 minutes before turning HVAC back on."
            ),
            criticalWarning = "Never run a portable generator inside a garage, basement, or within 20 ft of windows, and never backfeed power into a wall or dryer outlet without an approved transfer interlock."
        )
    )

    val safetyTips: List<SafetyTip> = listOf(
        SafetyTip(
            id = "safe_breaker_diagnosis",
            title = "Why Breakers Trip: Overload vs. Short vs. Ground/Arc Fault",
            category = SafetyGuideCategory.BREAKERS,
            urgencyLabel = "DIAGNOSTIC GUIDE",
            description = "Understanding how fast a breaker trips tells you whether you simply plugged in too much or have a wiring fault.",
            actionChecklist = listOf(
                "Delayed trip (minutes later): Circuit overload—move high-watt appliances like air fryers or heaters to separate circuits.",
                "Instant loud snap / flash: Dead short circuit—leave breaker OFF and have wiring inspected.",
                "AFCI / GFCI 'TEST' light blinking: Arc fault or moisture leak in wall, outdoor receptacle, or appliance cord."
            ),
            whenToCallPro = "Call if the same breaker trips twice with nothing plugged in, or if the breaker feels hot to the touch."
        ),
        SafetyTip(
            id = "safe_partial_outage",
            title = "Partial Outage (Half the House Dark or Dim Lights)",
            category = SafetyGuideCategory.OUTAGES,
            urgencyLabel = "URGENT CHECK",
            description = "Residential homes use two 120V hot legs plus a neutral. Losing one leg or a loose neutral makes some rooms dead while 240V appliances act erratically.",
            actionChecklist = listOf(
                "Do not run 240V equipment (AC, dryer, oven) during a partial outage—motors can overheat.",
                "Check if a tripped GFCI outlet in a garage or bathroom cut downstream outlets.",
                "Watch for flickering bright/dim lights when appliances turn on—sign of an open neutral."
            ),
            whenToCallPro = "Call Arya Electric 24/7 dispatch if main breaker reset doesn't restore both phases or lights fluctuate wildly."
        ),
        SafetyTip(
            id = "safe_downed_lines_storm",
            title = "Downed Wires, Flooded Basements & Storm Damage",
            category = SafetyGuideCategory.HAZARDS,
            urgencyLabel = "LIFE SAFETY",
            description = "Storms, fallen branches, and standing water can energize metal fences, puddles, and flooded utility rooms without visible sparks.",
            actionChecklist = listOf(
                "Stay at least 35 feet away from any downed wire or tree limb touching power lines—treat every line as live.",
                "Never step into a flooded basement or garage if water reaches electrical outlets or the panel base.",
                "Wait for utility clearance before approaching a pulled or bent rooftop weatherhead mast."
            ),
            whenToCallPro = "Call 911 / utility emergency first for downed street lines, then Arya Electric for mast and panel restoration."
        ),
        SafetyTip(
            id = "safe_burning",
            title = "Warm Outlets, Buzzing Switches or Ozone Odor",
            category = SafetyGuideCategory.HAZARDS,
            urgencyLabel = "URGENT HAZARD",
            description = "A warm wall plate, sizzling sound, or sharp plastic smell indicates a loose terminal or arcing fault behind the drywall.",
            actionChecklist = listOf(
                "Switch OFF the corresponding branch breaker immediately",
                "Unplug connected cords only if the plug head is cool to the touch",
                "Leave the circuit de-energized until thermal & torque testing is completed"
            ),
            whenToCallPro = "Call our 24/7 emergency line immediately before resetting the breaker."
        ),
        SafetyTip(
            id = "safe_gfci",
            title = "Monthly GFCI & AFCI Protection Test",
            category = SafetyGuideCategory.PREVENTION,
            urgencyLabel = "MONTHLY ROUTINE",
            description = "Ground-Fault (GFCI) outlets near sinks, garages, and patios cut power in 1/40th of a second to prevent shock, but internal electronics age.",
            actionChecklist = listOf(
                "Press the 'TEST' button on kitchen, bath, laundry & outdoor outlets",
                "Confirm the status light turns off and a plugged-in nightlight goes dark",
                "Press 'RESET' firmly until it clicks and stays latched"
            ),
            whenToCallPro = "Book a quick replacement if a GFCI button sticks, won't reset, or shows a blinking red fault LED."
        ),
        SafetyTip(
            id = "safe_legacy_panels",
            title = "Legacy Zinsco, Federal Pacific (FPE) & Fuse Boxes",
            category = SafetyGuideCategory.PREVENTION,
            urgencyLabel = "HIGH PRIORITY",
            description = "Panels installed between 1950–1985 frequently fail to trip during overloads, leading to overheating busbars and insurance cancellations.",
            actionChecklist = listOf(
                "Inspect the brand sticker inside your main breaker panel door",
                "Avoid adding heavy loads (EV chargers, AC) onto aging 60A–100A panels",
                "Schedule a 48-point panel thermal scan for safety and insurance compliance"
            ),
            whenToCallPro = "Schedule a non-emergency upgrade quote if your panel is Zinsco, FPE Stab-Lok, Sylvania, or fuse-based."
        ),
        SafetyTip(
            id = "safe_extension_cords",
            title = "Space Heaters, Generators & EVs on Cords",
            category = SafetyGuideCategory.PREVENTION,
            urgencyLabel = "FIRE PREVENTION",
            description = "Continuous 12A–15A loads melt standard power strips and indoor extension cords before a breaker ever reaches its thermal trip curve.",
            actionChecklist = listOf(
                "Plug space heaters directly into a wall receptacle—never daisy-chain power strips",
                "Use a dedicated 240V circuit for daily EV charging instead of 120V extension cords",
                "Only connect backup generators through an interlocked transfer switch or inlet box"
            ),
            whenToCallPro = "Contact us for dedicated 20A appliance circuits, EV outlets, or generator interlock kits."
        )
    )

    val troubleshootingGuides: List<TroubleshootingGuide> = listOf(
        TroubleshootingGuide(
            id = "ts_dead_outlets",
            symptom = "Outlets or Bathroom/Kitchen Lights Dead (Breaker Still ON)",
            severityLabel = "COMMON FIX",
            likelyCauses = listOf(
                "A tripped GFCI receptacle upstream (often in a garage, patio, or secondary bathroom)",
                "A breaker resting in the center trip position that looks ON at a glance",
                "A worn back-stabbed wire connection inside an outlet box"
            ),
            safeDiyChecks = listOf(
                "Press RESET firmly on all GFCI outlets in bathrooms, kitchen, garage, and exterior walls",
                "Check your panel for any handle sitting slightly off-center; flip fully OFF then back ON",
                "Test a known-working lamp in the dead outlet to confirm it isn't a faulty appliance"
            ),
            whenToCall = "Call (850) 983-8169 if the GFCI refuses to reset, feels warm, or multiple rooms remain dead."
        ),
        TroubleshootingGuide(
            id = "ts_flickering_lights",
            symptom = "Lights Flicker or Dim When AC, Fridge, or Microwave Starts",
            severityLabel = "INSPECT SOON",
            likelyCauses = listOf(
                "High-inrush motor start sharing a circuit or subpanel with LED lighting",
                "Loose neutral lug in the main panel or utility meter base",
                "Incompatible non-dimmable LED bulbs paired with an older wall dimmer"
            ),
            safeDiyChecks = listOf(
                "Note whether flickering affects only one room or the entire house simultaneously",
                "Verify LED bulbs are labeled 'Dimmable' and match an LED-rated dimmer switch"
            ),
            whenToCall = "Call promptly if lights brighten abnormally or flicker across the whole house—this can indicate a loose neutral hazard."
        ),
        TroubleshootingGuide(
            id = "ts_breaker_trips",
            symptom = "Breaker Trips Repeatedly in Kitchen, Laundry, or Home Office",
            severityLabel = "OVERLOAD / FAULT",
            likelyCauses = listOf(
                "Exceeding 15A (1,800W) or 20A (2,400W) by running two heat appliances on one circuit",
                "Nuisance AFCI trip from a worn vacuum motor, treadmill, or damaged power cord",
                "Moisture inside an exterior cover or failing heating element"
            ),
            safeDiyChecks = listOf(
                "Unplug space heaters, air fryers, or hair dryers and move one to a separate circuit",
                "Inspect plugged-in cords for pinched insulation or scorched prongs"
            ),
            whenToCall = "Leave the breaker OFF and call us if it trips with everything unplugged or smells hot."
        ),
        TroubleshootingGuide(
            id = "ts_ev_fault",
            symptom = "EV Charger Charging Slowly or Flashing Red/Amber Fault LED",
            severityLabel = "EV DIAGNOSTIC",
            likelyCauses = listOf(
                "Thermal derating from a loose NEMA 14-50 receptacle or undersized wire",
                "Ground-fault interruption caused by outdoor moisture or a tripped smart load manager",
                "Vehicle app amperage cap or utility off-peak schedule pause"
            ),
            safeDiyChecks = listOf(
                "Check your EV app and charger app to verify charging schedule & amperage limit",
                "Feel the plug/wall box gently—if warm, stop charging immediately and unplug only if safe"
            ),
            whenToCall = "Call Arya Electric for thermal inspection and torque-verified hardwired EV connection."
        ),
        TroubleshootingGuide(
            id = "ts_dimmer_buzz",
            symptom = "Warm Wall Switch, Buzzing Dimmer, or Humming Panel",
            severityLabel = "URGENT CHECK",
            likelyCauses = listOf(
                "Overloaded incandescent dimmer driving too many watts or incompatible LED drivers",
                "Loose terminal screw arcing inside the switch box or breaker busbar",
                "Aging breaker spring losing contact tension on the bus stab"
            ),
            safeDiyChecks = listOf(
                "Switch off the affected light or circuit breaker if the plate feels noticeably hot",
                "Check total bulb wattage against the dimmer's rated capacity"
            ),
            whenToCall = "Never ignore a buzzing panel or hot wall plate—call (850) 983-8169 for same-day diagnostics."
        )
    )

    val faqs: List<FaqItem> = listOf(
        FaqItem(
            id = "faq_1",
            category = "Pricing & Quotes",
            filter = SupportTopicFilter.PRICING,
            question = "Do you provide upfront pricing before starting work?",
            answer = "Yes. After a brief on-site or photo-assisted evaluation, we present an itemized flat-rate proposal covering labor, UL-listed materials, and permits. You approve the exact price before any work starts."
        ),
        FaqItem(
            id = "faq_2",
            category = "Permits & Code",
            filter = SupportTopicFilter.PERMITS,
            question = "Does Arya Electric handle city permits and utility coordination?",
            answer = "Completely. For main panel upgrades, EV chargers, commercial fit-outs, PV solar arrays, and battery backups, our team pulls the municipal permit, coordinates utility shutoff/interconnection, and meets the city inspector on-site."
        ),
        FaqItem(
            id = "faq_3",
            category = "EV & PV Solar",
            filter = SupportTopicFilter.EV_SOLAR,
            question = "Can I add a Level 2 EV charger if my 100A panel is already full?",
            answer = "Often yes! Depending on your existing appliances, we can install an NEC-approved smart load management module (like DCC or SPAN) that pauses EV charging only when your oven and AC run simultaneously—often avoiding a costly service upgrade."
        ),
        FaqItem(
            id = "faq_4",
            category = "EV & PV Solar",
            filter = SupportTopicFilter.EV_SOLAR,
            question = "Will my PV solar panels still power my home during a grid outage?",
            answer = "Standard grid-tied solar inverters shut down automatically during blackouts for utility worker safety. To keep power flowing off-grid, pair your PV system with an Enphase IQ Battery + System Controller (or Sunlight Backup) so your home seamlessly islands during outages."
        ),
        FaqItem(
            id = "faq_5",
            category = "Commercial",
            filter = SupportTopicFilter.PERMITS,
            question = "Do you handle commercial 3-phase power and after-hours installations?",
            answer = "Yes. Our licensed C-10 commercial crew handles 208V/480V 3-phase switchboards, tenant fit-outs, high-bay LED retrofits, and commercial EV fleets—and we schedule power cutovers nights or weekends to keep your business running."
        ),
        FaqItem(
            id = "faq_6",
            category = "Warranty & Service",
            filter = SupportTopicFilter.WARRANTY,
            question = "What does your 5-year workmanship warranty cover?",
            answer = "Every splice, breaker, conduit run, and fixture we install is backed for 5 full years against installation defects—plus manufacturer hardware warranties up to 10–25 years on panels, PV solar modules, and batteries."
        ),
        FaqItem(
            id = "faq_7",
            category = "Emergency",
            filter = SupportTopicFilter.WARRANTY,
            question = "How fast can an electrician arrive for an electrical emergency?",
            answer = "Our on-call master technicians target under 60 minutes for urgent hazards such as burning smells, partial outages, sparking panels, or storm-damaged masts. Call (850) 983-8169 anytime 24/7."
        ),
        FaqItem(
            id = "faq_8",
            category = "Pricing & Quotes",
            filter = SupportTopicFilter.PRICING,
            question = "How does your $165 emergency diagnostic fee work?",
            answer = "The diagnostic covers full thermal imaging, circuit tracing, and hazard isolation by a master electrician. You then receive a transparent flat-rate repair quote, and when approved on the spot, the diagnostic is credited toward standard repairs."
        ),
        FaqItem(
            id = "faq_9",
            category = "Permits & Code",
            filter = SupportTopicFilter.PERMITS,
            question = "Why do insurance companies flag Zinsco or Federal Pacific (FPE) panels?",
            answer = "Panels built between 1950–1985 by Zinsco or Federal Pacific Stab-Lok have documented mechanical trip failures that can cause busbar fires during overloads. We perform fast 1-day 200A replacements with full inspection sign-off for insurance renewal."
        ),
        FaqItem(
            id = "faq_10",
            category = "EV & PV Solar",
            filter = SupportTopicFilter.EV_SOLAR,
            question = "Are EV chargers, panel upgrades, and PV solar eligible for tax credits or rebates?",
            answer = "Yes—qualifying residential & commercial PV solar and battery storage systems are eligible for the 30% Federal Clean Energy Credit, and many utilities offer rebates for smart EV chargers and 200A heat-pump-ready panel upgrades. We provide itemized invoices and permits for your filings."
        )
    )
}
