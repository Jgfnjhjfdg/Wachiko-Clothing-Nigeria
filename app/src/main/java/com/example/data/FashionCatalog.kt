package com.example.model

data class CatalogItem(
    val id: String,
    val name: String,
    val traditionalName: String,
    val description: String,
    val basePriceNGN: Int,
    val gender: String, // "Male" or "Female"
    val highlights: List<String>,
    val fabricRecommendations: List<String>,
    val embroideryStyles: List<String>,
    val estimatedDays: Int
)

object FashionCatalog {
    val items = listOf(
        // === MALE STYLES ===
        CatalogItem(
            id = "malum_malum_royal",
            name = "Royal Malum Malum (Babban Riga)",
            traditionalName = "Kun Kuni / Malamai Style",
            description = "The ultimate symbol of grandeur and prestige in Northern Nigeria. A majestic, flowing three-piece attire featuring high-density gold and bronze standard embroidery detailing, wide flowing sleeves, and matching custom trousers (Wando). Handcrafted for weddings, Eid celebrations, and prestigious assemblies.",
            basePriceNGN = 185000,
            gender = "Male",
            highlights = listOf(
                "Authentic heavy traditional chest & back embroidery",
                "Crafted with 8 yards of premium Royal Brocade",
                "Includes inner Kaftan and custom Wando trousers"
            ),
            fabricRecommendations = listOf("Sallah Brocade", "Super Soft Cotton Giza", "Premium Atiku"),
            embroideryStyles = listOf("Sarki Diamond Heavy Stitch", "Classic Malamai Spiral", "Royal Arabesque Outline"),
            estimatedDays = 14
        ),
        CatalogItem(
            id = "kaftan_prestige",
            name = "Bespoke Prestige Kaftan",
            traditionalName = "Kaftan Da Hula",
            description = "A sophisticated, sharp, and tailored knee-length Kaftan. Designed with detailed embroidery along the collar, placket, and sleeve cuffs. Designed to represent modern craftsmanship combined with authentic Northern heritage.",
            basePriceNGN = 65000,
            gender = "Male",
            highlights = listOf(
                "Refined collar embroidery detailing",
                "Comfortable side slit pockets",
                "Includes matching custom-tailored slim trousers"
            ),
            fabricRecommendations = listOf("Cashmere Wool-Blend", "Premium Italian Linens", "Medium-weight Soft Atiku"),
            embroideryStyles = listOf("Minimalist Geometric Line", "Hausa Knot Collar Embroidery", "Elegant Tone-on-Tone Shadow Stitch"),
            estimatedDays = 7
        ),
        CatalogItem(
            id = "senator_classic",
            name = "The Sokoto Senator Suit",
            traditionalName = "Executive Senator Wear",
            description = "Modernity meets Northern heritage. A sleek, sharp, and highly functional apparel. Characterized by plain solid colors, sharp asymmetrical structural trims, and elegant chest pocket embroidery. Preferred for executive settings and semi-formal events.",
            basePriceNGN = 45000,
            gender = "Male",
            highlights = listOf(
                "Modern high-neck clean Mandarin collar",
                "Premium tailoring fit emphasizing crisp shoulders",
                "Subtle cuff button accents"
            ),
            fabricRecommendations = listOf("Premium TR Woolen Shadda", "Egyptian Giza Cotton", "Polished Wool-Blend"),
            embroideryStyles = listOf("Sleek Modern Border", "Emperor Single Panel Stitch", "Subtle Pocket Accent Thread"),
            estimatedDays = 5
        ),
        CatalogItem(
            id = "classic_jalabiya",
            name = "Sultan Ceremonial Jalabiya",
            traditionalName = "Sarkin Jalabiya",
            description = "The pinnacle of daily luxury and comfort. An ankle-length relaxed flowing gown, embellished with classical golden embroidery on the neck and wrist lines. Perfect for Friday Jumu'ah prayers, lounging, or home hospitality.",
            basePriceNGN = 55000,
            gender = "Male",
            highlights = listOf(
                "Relaxed loose-fitting elegant silhouette",
                "Breathable lightweight luxury feel",
                "Vibrant traditional neckline embroidery"
            ),
            fabricRecommendations = listOf("Egyptian Cotton Shadda", "Super-soft Pure Linen", "Italian Silk-Brocade"),
            embroideryStyles = listOf("Classic Sheikh Golden Border", "Minimal Medina Outline", "Floral Northern Threadwork"),
            estimatedDays = 6
        ),

        // === FEMALE STYLES ===
        CatalogItem(
            id = "ankara_bubu_queen",
            name = "Ankara Regal Bubu Gown",
            traditionalName = "Bubu Style",
            description = "An elegant, free-flowing, and comfortable premium Ankara outfit designed to radiate effortless majesty. Adorned with delicate lace trimmings, rich stonework, or custom glitter patches along the neckline. It drapes beautifully for both festive occasions and high-profile social gatherings.",
            basePriceNGN = 48000,
            gender = "Female",
            highlights = listOf(
                "Flowing elegant Kaftan-style silhouette",
                "Custom gemstone and handmade stonework adornment",
                "Includes inner comfort lining and matching Headwrap (Gele)"
            ),
            fabricRecommendations = listOf("Premium Wax Ankara Blocks", "Super-wax Vlisco Ankara", "Silk-Blend Ankara Prints"),
            embroideryStyles = listOf("Shine stone border work", "Neckline Lace Appliqué", "Luxury Gold Threading"),
            estimatedDays = 4
        ),
        CatalogItem(
            id = "ankara_a_line_classic",
            name = "Flared Ankara A-Line Gown",
            traditionalName = "A-Line Dress / flared",
            description = "A universally flattering silhouette that fits snugly around the chest and flows elegantly outwards from the waist. Ideal for accentuating the beauty of dynamic Ankara geometric patterns. Fully customizable sleeve options from dramatic puff sleeves to bell cuffs.",
            basePriceNGN = 52000,
            gender = "Female",
            highlights = listOf(
                "Couture waist contouring and full-flare skirt",
                "Stretchy breathable lining option",
                "Statement sleeves with rich structural volume"
            ),
            fabricRecommendations = listOf("High-Target Ankara", "Ankara Wax Print", "Dutch Wax Block Premium"),
            embroideryStyles = listOf("Sleeve Rim Embroidery", "Subtle Metallic Waist Binding", "None (Let Print Shine)"),
            estimatedDays = 5
        ),
        CatalogItem(
            id = "ankara_breast_cut_couture",
            name = "Ankara Breast-Cut Silhouette Gown",
            traditionalName = "Princess Bustier Gown",
            description = "A magnificent masterpiece of modern Nigerian couture. Features a structured princess seam/breast-cut bodice tailored to contour and highlight the female silhouette perfectly. Often paired with contrasting velvet or premium tulle sleeve panels for weddings, red carpets, and high-fashion galas.",
            basePriceNGN = 75000,
            gender = "Female",
            highlights = listOf(
                "Perfect contour princess-cut padded bustier support",
                "Elegant floor-length mermaid or straight skirt cut",
                "Contrast velvet or tulle shoulder inserts"
            ),
            fabricRecommendations = listOf("Premium Vlisco Wax", "Lace and Wax Mix", "Heavy-gauge Cotton Ankara"),
            embroideryStyles = listOf("Luxury Glass-beading", "Metallic Cord Lace Overlay", "Royal Stone Embellishments"),
            estimatedDays = 8
        ),
        CatalogItem(
            id = "ankara_peplum_chic",
            name = "Royal Ankara Peplum Blouse & Skirt",
            traditionalName = "Kaba and Slit",
            description = "A classical dual-piece outfit featuring a structured Peplum blouse with dynamic layered circular ruffles that rest gracefully over a fitted matching pencil skirt. Perfect for formal celebrations, offering traditional dignity with contemporary style.",
            basePriceNGN = 58000,
            gender = "Female",
            highlights = listOf(
                "Structured double-flare peplum ruffles",
                "High-waisted pencil skirt with elegant walking slit",
                "Comes with a complimentary matching custom Gele headtie"
            ),
            fabricRecommendations = listOf("Vlisco Wax Block", "Hitarget Cotton Wax", "Ankara Brocade Blend"),
            embroideryStyles = listOf("Sweetheart Neckline Piping", "Ruffle-edge Gold Seaming", "None — Patterns focalized"),
            estimatedDays = 6
        )
    )
}
