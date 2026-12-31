package com.example.core

import com.example.model.Product
import com.example.model.ServiceListing

/**
 * Curated read-only starter catalog so the global marketplace, B2B wholesale hub,
 * and services marketplace are immediately browsable on first launch.
 * Users can publish their own live listings directly to Firestore in Seller Dashboard.
 */
object SampleCatalog {
    const val OFFICIAL_SELLER_ID = "nexora_official_store"

    val starterProducts: List<Product> = listOf(
        Product(
            id = "demo_prod_anc",
            sellerId = OFFICIAL_SELLER_ID,
            sellerName = "Nexora Global Tech",
            title = "Aether Pro ANC Headphones",
            description = "Studio-grade hybrid active noise cancellation, 48-hour battery, multipoint Bluetooth 5.4, spatial acoustics tuned for creators and remote founders.",
            category = "Electronics",
            priceUsd = 149.0,
            wholesalePriceUsd = 89.0,
            moq = 20,
            discountPercent = 15,
            stock = 240,
            wholesaleEnabled = true,
            imageKey = "product_tech",
            rating = 4.9,
            reviewCount = 128,
            approvalStatus = "APPROVED",
            originCountry = "United Arab Emirates",
            demoCatalogFlag = true
        ),
        Product(
            id = "demo_prod_watch",
            sellerId = OFFICIAL_SELLER_ID,
            sellerName = "Lahore Precision Wear",
            title = "Titan Orbit Smartwatch",
            description = "Aerospace titanium bezel, sapphire OLED display, ECG & sleep telemetry, 10-day battery with NFC readiness and global warranty.",
            category = "Electronics",
            priceUsd = 199.0,
            wholesalePriceUsd = 122.0,
            moq = 15,
            discountPercent = 10,
            stock = 180,
            wholesaleEnabled = true,
            imageKey = "product_tech",
            rating = 4.8,
            reviewCount = 94,
            approvalStatus = "APPROVED",
            originCountry = "Pakistan",
            demoCatalogFlag = true
        ),
        Product(
            id = "demo_prod_leather",
            sellerId = OFFICIAL_SELLER_ID,
            sellerName = "Sialkot Craft Exports",
            title = "Full-Grain Leather Executive Sleeve",
            description = "Export-quality Sialkot full-grain pebbled leather sleeve for 14-16 inch laptops. Water-resistant suede lining and magnetic closure.",
            category = "Export Goods",
            priceUsd = 68.0,
            wholesalePriceUsd = 34.0,
            moq = 50,
            discountPercent = 20,
            stock = 650,
            wholesaleEnabled = true,
            imageKey = "product_tech",
            rating = 4.9,
            reviewCount = 211,
            approvalStatus = "APPROVED",
            originCountry = "Pakistan",
            demoCatalogFlag = true
        ),
        Product(
            id = "demo_prod_textile",
            sellerId = OFFICIAL_SELLER_ID,
            sellerName = "Faisalabad Loom Collective",
            title = "Organic Cotton Hospitality Bale",
            description = "600-thread-count combed cotton bedding sets tailored for hotels in Dubai, Riyadh, London, and New York. Custom logo embroidery on MOQ.",
            category = "Wholesale",
            priceUsd = 280.0,
            wholesalePriceUsd = 185.0,
            moq = 25,
            discountPercent = 12,
            stock = 400,
            wholesaleEnabled = true,
            imageKey = "wholesale_logistics",
            rating = 4.7,
            reviewCount = 67,
            approvalStatus = "APPROVED",
            originCountry = "Pakistan",
            demoCatalogFlag = true
        ),
        Product(
            id = "demo_prod_cargo_kit",
            sellerId = OFFICIAL_SELLER_ID,
            sellerName = "Indus Smart Supply",
            title = "Smart RFID Fulfillment Starter Kit",
            description = "Barcode & RFID inventory bundle for e-commerce warehouses scaling cross-border shipments across PK, GCC, UK, and US.",
            category = "Industrial",
            priceUsd = 320.0,
            wholesalePriceUsd = 240.0,
            moq = 10,
            discountPercent = 5,
            stock = 90,
            wholesaleEnabled = true,
            imageKey = "wholesale_logistics",
            rating = 4.8,
            reviewCount = 43,
            approvalStatus = "APPROVED",
            originCountry = "United Kingdom",
            demoCatalogFlag = true
        ),
        Product(
            id = "demo_prod_salt",
            sellerId = OFFICIAL_SELLER_ID,
            sellerName = "Khewra Pure Naturals",
            title = "Himalayan Pink Salt Artisan Lamps",
            description = "Hand-carved export-grade Khewra crystal lamps with dimmer switch and universal plug adapters for US/UK/EU/GCC markets.",
            category = "Home & Living",
            priceUsd = 39.0,
            wholesalePriceUsd = 16.5,
            moq = 100,
            discountPercent = 18,
            stock = 1200,
            wholesaleEnabled = true,
            imageKey = "wholesale_logistics",
            rating = 4.9,
            reviewCount = 319,
            approvalStatus = "APPROVED",
            originCountry = "Pakistan",
            demoCatalogFlag = true
        )
    )

    val starterServices: List<ServiceListing> = listOf(
        ServiceListing(
            id = "demo_svc_storefront",
            sellerId = OFFICIAL_SELLER_ID,
            sellerName = "Nexora Studio PK",
            title = "Global E-Commerce Store Launch",
            description = "Complete mobile-first online storefront setup with multi-currency pricing (PKR/USD/GBP/AED/SAR), SEO product copy, and conversion analytics.",
            category = "Development",
            priceUsd = 299.0,
            deliveryDays = 7,
            imageKey = "ai_services",
            rating = 5.0,
            reviewCount = 86,
            approvalStatus = "APPROVED",
            demoCatalogFlag = true
        ),
        ServiceListing(
            id = "demo_svc_marketing",
            sellerId = OFFICIAL_SELLER_ID,
            sellerName = "Crescent Growth Lab",
            title = "AI Performance Ad Campaign",
            description = "Data-backed Meta, TikTok, and Google Ads creatives targeting Pakistan, UAE, Saudi Arabia, UK, and US buyers with ROI dashboard.",
            category = "Marketing",
            priceUsd = 189.0,
            deliveryDays = 5,
            imageKey = "ai_services",
            rating = 4.9,
            reviewCount = 112,
            approvalStatus = "APPROVED",
            demoCatalogFlag = true
        ),
        ServiceListing(
            id = "demo_svc_export",
            sellerId = OFFICIAL_SELLER_ID,
            sellerName = "GulfTrade Advisory",
            title = "Cross-Border Export & Customs Setup",
            description = "End-to-end supplier compliance, HS code classification, freight comparison, and GCC/UK/US marketplace onboarding.",
            category = "Consulting",
            priceUsd = 249.0,
            deliveryDays = 4,
            imageKey = "wholesale_logistics",
            rating = 4.8,
            reviewCount = 54,
            approvalStatus = "APPROVED",
            demoCatalogFlag = true
        ),
        ServiceListing(
            id = "demo_svc_brand",
            sellerId = OFFICIAL_SELLER_ID,
            sellerName = "Aura Design Collective",
            title = "Luxury Brand Identity & Packaging",
            description = "Bespoke logo system, color tokens, export packaging dielines, and 3D product renders built for high-trust global brands.",
            category = "Design",
            priceUsd = 149.0,
            deliveryDays = 6,
            imageKey = "hero_ecosystem",
            rating = 4.9,
            reviewCount = 147,
            approvalStatus = "APPROVED",
            demoCatalogFlag = true
        )
    )

    val productCategories = listOf(
        "All", "Electronics", "Export Goods", "Wholesale", "Industrial", "Home & Living", "Fashion"
    )

    val serviceCategories = listOf(
        "All", "Development", "Marketing", "Consulting", "Design", "AI Automation"
    )
}
