package com.example.model

import androidx.compose.ui.graphics.Color

object CatalogData {

    val tops: List<TopItem> = listOf(
        TopItem(
            id = "top_sweater_charcoal",
            name = "Jersey Favorito",
            subtitle = "El jersey clásico de Tania",
            style = TopStyle.KNIT_SWEATER,
            primaryColor = Color(0xFF3A3A3D),
            accentColor = Color(0xFF28282B),
            price = 0,
            isStarter = true
        ),
        TopItem(
            id = "top_hoodie_pink",
            name = "Sudadera Pastel",
            subtitle = "Sudadera suave con corazón",
            style = TopStyle.HOODIE,
            primaryColor = Color(0xFFFFB7D5),
            accentColor = Color(0xFFFFE8F2),
            price = 0,
            isStarter = true
        ),
        TopItem(
            id = "top_tshirt_cream",
            name = "Camiseta Crema",
            subtitle = "Camiseta fresca con lazo",
            style = TopStyle.TSHIRT_HEART,
            primaryColor = Color(0xFFFFF6EB),
            accentColor = Color(0xFFFF8AB4),
            price = 0,
            isStarter = true
        ),
        TopItem(
            id = "top_crop_peach",
            name = "Top Melocotón",
            subtitle = "Top veraniego alegre",
            style = TopStyle.CROP_TOP,
            primaryColor = Color(0xFFFFB892),
            accentColor = Color(0xFFFFF1E6),
            price = 65
        ),
        TopItem(
            id = "top_sweater_lavender",
            name = "Jersey Lavanda",
            subtitle = "Punto suave acogedor",
            style = TopStyle.KNIT_SWEATER,
            primaryColor = Color(0xFFD6C1FF),
            accentColor = Color(0xFFF6EEFF),
            price = 90
        ),
        TopItem(
            id = "top_shirt_butter",
            name = "Camisa Mantequilla",
            subtitle = "Camisa romántica con lazo",
            style = TopStyle.BOW_SHIRT,
            primaryColor = Color(0xFFFFE99E),
            accentColor = Color(0xFF7D5A4F),
            price = 105
        ),
        TopItem(
            id = "top_sport_mint",
            name = "Top Deportivo Menta",
            subtitle = "Ideal para entrenar",
            style = TopStyle.SPORT_TOP,
            primaryColor = Color(0xFF9EE8CF),
            accentColor = Color(0xFFFFFFFF),
            price = 75
        ),
        TopItem(
            id = "top_cardigan_warm",
            name = "Cárdigan Miel",
            subtitle = "Suave con botones dorados",
            style = TopStyle.CARDIGAN,
            primaryColor = Color(0xFFF2D2B6),
            accentColor = Color(0xFFE8A86E),
            price = 115
        ),
        TopItem(
            id = "top_blouse_cherry",
            name = "Blusa Cereza",
            subtitle = "Encaje dulce y chic",
            style = TopStyle.CHERRY_BLOUSE,
            primaryColor = Color(0xFFFF8BA7),
            accentColor = Color(0xFFFFF0F5),
            price = 130
        )
    )

    val bottoms: List<BottomItem> = listOf(
        BottomItem(
            id = "bot_jeans_gray",
            name = "Vaqueros Grises",
            subtitle = "Los vaqueros clásicos de Tania",
            style = BottomStyle.JEANS,
            primaryColor = Color(0xFF8E9298),
            accentColor = Color(0xFF6B6F75),
            price = 0,
            isStarter = true
        ),
        BottomItem(
            id = "bot_skirt_pink",
            name = "Falda Plisada Rosa",
            subtitle = "Falda escolar kawaii",
            style = BottomStyle.PLEATED_SKIRT,
            primaryColor = Color(0xFFFF98C0),
            accentColor = Color(0xFFFFE3EE),
            price = 0,
            isStarter = true
        ),
        BottomItem(
            id = "bot_jeans_classic",
            name = "Vaqueros Clásicos",
            subtitle = "Tejanos cómodos azul cielo",
            style = BottomStyle.JEANS,
            primaryColor = Color(0xFF88B4E7),
            accentColor = Color(0xFFBBD7F6),
            price = 0,
            isStarter = true
        ),
        BottomItem(
            id = "bot_shorts_denim",
            name = "Shorts Vaqueros",
            subtitle = "Perfectos para el sol",
            style = BottomStyle.DENIM_SHORTS,
            primaryColor = Color(0xFF7FAEE0),
            accentColor = Color(0xFFFFE29A),
            price = 55
        ),
        BottomItem(
            id = "bot_wide_cream",
            name = "Pantalones Anchos",
            subtitle = "Estilo relajado en crema",
            style = BottomStyle.WIDE_PANTS,
            primaryColor = Color(0xFFF6E7D7),
            accentColor = Color(0xFFD2B49A),
            price = 85
        ),
        BottomItem(
            id = "bot_leggings_lavender",
            name = "Ropa Deportiva",
            subtitle = "Leggings suaves de gym",
            style = BottomStyle.SPORT_LEGGINGS,
            primaryColor = Color(0xFFB99CF7),
            accentColor = Color(0xFFEBDFFF),
            price = 75
        ),
        BottomItem(
            id = "bot_tulle_star",
            name = "Falda Tul Estrella",
            subtitle = "Falda soñadora con brillos",
            style = BottomStyle.TULLE_SKIRT,
            primaryColor = Color(0xFFFFD88A),
            accentColor = Color(0xFFFFF5D6),
            price = 120
        ),
        BottomItem(
            id = "bot_shorts_beach",
            name = "Shorts Playa Coral",
            subtitle = "Ligeros y tropicales",
            style = BottomStyle.BEACH_SHORTS,
            primaryColor = Color(0xFFFFA98D),
            accentColor = Color(0xFFFFF0E8),
            price = 60
        ),
        BottomItem(
            id = "bot_shorts_sport",
            name = "Short Deportivo Menta",
            subtitle = "Cómodo para correr",
            style = BottomStyle.SPORT_SHORTS,
            primaryColor = Color(0xFF8BE0C5),
            accentColor = Color(0xFFFFFFFF),
            price = 65
        )
    )

    val shoes: List<ShoeItem> = listOf(
        ShoeItem(
            id = "shoe_sneakers_white",
            name = "Zapatillas Blancas",
            subtitle = "Básicas con detalle rosa",
            style = ShoeStyle.WHITE_SNEAKERS,
            primaryColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFFFF9EC4),
            price = 0,
            isStarter = true
        ),
        ShoeItem(
            id = "shoe_mary_jane",
            name = "Zapatos Mary Jane",
            subtitle = "Casuales con hebilla",
            style = ShoeStyle.MARY_JANES,
            primaryColor = Color(0xFFFFB4CE),
            accentColor = Color(0xFFFFEBF2),
            price = 0,
            isStarter = true
        ),
        ShoeItem(
            id = "shoe_boots_warm",
            name = "Botas Marrón Cálido",
            subtitle = "Botitas suaves otoñales",
            style = ShoeStyle.WARM_BOOTS,
            primaryColor = Color(0xFFA07058),
            accentColor = Color(0xFFF3DEC9),
            price = 80
        ),
        ShoeItem(
            id = "shoe_sandals_summer",
            name = "Sandalias Verano",
            subtitle = "Frescas para la playa",
            style = ShoeStyle.SUMMER_SANDALS,
            primaryColor = Color(0xFFFFCF86),
            accentColor = Color(0xFFFF9AA2),
            price = 55
        ),
        ShoeItem(
            id = "shoe_runners_pink",
            name = "Deportivas Rosa",
            subtitle = "Para entrenar con estilo",
            style = ShoeStyle.PINK_RUNNERS,
            primaryColor = Color(0xFFFF88B5),
            accentColor = Color(0xFFFFFFFF),
            price = 90
        ),
        ShoeItem(
            id = "shoe_boots_cream",
            name = "Botines Crema",
            subtitle = "Elegantes y cómodos",
            style = ShoeStyle.CREAM_ANKLE_BOOTS,
            primaryColor = Color(0xFFF8EAD8),
            accentColor = Color(0xFFC49A7B),
            price = 95
        )
    )

    val accessories: List<AccessoryItem> = listOf(
        // Boutique Accessories
        AccessoryItem(
            id = "acc_glasses_heart",
            name = "Gafas Corazón",
            subtitle = "Gafas de sol rosa pastel",
            slot = AccessorySlot.EYEWEAR_AUDIO,
            visualType = AccessoryVisualType.HEART_SUNGLASSES,
            primaryColor = Color(0xFFFF80B5),
            accentColor = Color(0xFFFFD6E8),
            price = 65,
            shopOrigin = ShopOrigin.CLOTHING_SHOP
        ),
        AccessoryItem(
            id = "acc_glasses_round",
            name = "Gafas Doradas",
            subtitle = "Montura redonda chic",
            slot = AccessorySlot.EYEWEAR_AUDIO,
            visualType = AccessoryVisualType.ROUND_GLASSES,
            primaryColor = Color(0xFFE6B655),
            accentColor = Color(0xFFEAF7FF),
            price = 70,
            shopOrigin = ShopOrigin.CLOTHING_SHOP
        ),
        AccessoryItem(
            id = "acc_headphones_pastel",
            name = "Auriculares Kawaii",
            subtitle = "Con orejitas suaves",
            slot = AccessorySlot.EYEWEAR_AUDIO,
            visualType = AccessoryVisualType.PASTEL_HEADPHONES,
            primaryColor = Color(0xFFFFB2D0),
            accentColor = Color(0xFFFFF0F6),
            price = 95,
            shopOrigin = ShopOrigin.CLOTHING_SHOP
        ),
        AccessoryItem(
            id = "acc_bag_quilted",
            name = "Bolso Acolchado",
            subtitle = "Bolso crema con cadenita",
            slot = AccessorySlot.BAG,
            visualType = AccessoryVisualType.QUILTED_BAG,
            primaryColor = Color(0xFFFFF3E4),
            accentColor = Color(0xFFE9BA5D),
            price = 90,
            shopOrigin = ShopOrigin.CLOTHING_SHOP
        ),
        AccessoryItem(
            id = "acc_bag_backpack",
            name = "Mochila Lavanda",
            subtitle = "Mochila mini adorable",
            slot = AccessorySlot.BAG,
            visualType = AccessoryVisualType.MINI_BACKPACK,
            primaryColor = Color(0xFFD5BEFF),
            accentColor = Color(0xFFFFE0EC),
            price = 100,
            shopOrigin = ShopOrigin.CLOTHING_SHOP
        ),
        AccessoryItem(
            id = "acc_bag_tote",
            name = "Bolso de Playa",
            subtitle = "Tote veraniego de mimbre",
            slot = AccessorySlot.BAG,
            visualType = AccessoryVisualType.BEACH_TOTE,
            primaryColor = Color(0xFFF3CC8D),
            accentColor = Color(0xFFFF9EC4),
            price = 75,
            shopOrigin = ShopOrigin.CLOTHING_SHOP
        ),
        AccessoryItem(
            id = "acc_jewelry_pearl",
            name = "Collar de Perlas",
            subtitle = "Perlas con dije corazón",
            slot = AccessorySlot.JEWELRY_WATCH,
            visualType = AccessoryVisualType.PEARL_NECKLACE,
            primaryColor = Color(0xFFFFFBF7),
            accentColor = Color(0xFFFF88B5),
            price = 80,
            shopOrigin = ShopOrigin.CLOTHING_SHOP
        ),
        AccessoryItem(
            id = "acc_jewelry_stars",
            name = "Pendientes Estrella",
            subtitle = "Brillos dorados",
            slot = AccessorySlot.JEWELRY_WATCH,
            visualType = AccessoryVisualType.STAR_EARRINGS,
            primaryColor = Color(0xFFFFD868),
            accentColor = Color(0xFFFFF7D6),
            price = 60,
            shopOrigin = ShopOrigin.CLOTHING_SHOP
        ),
        // Apple Store Products
        AccessoryItem(
            id = "apple_iphone",
            name = "iPhone Rosa",
            subtitle = "Smartphone edición pastel",
            slot = AccessorySlot.TECH_HAND,
            visualType = AccessoryVisualType.IPHONE,
            primaryColor = Color(0xFFFFC5DC),
            accentColor = Color(0xFFFFEFF6),
            price = 180,
            shopOrigin = ShopOrigin.APPLE_STORE
        ),
        AccessoryItem(
            id = "apple_airpods",
            name = "AirPods Pro",
            subtitle = "Audio inalámbrico blanco perla",
            slot = AccessorySlot.EYEWEAR_AUDIO,
            visualType = AccessoryVisualType.AIRPODS,
            primaryColor = Color(0xFFFDFDFF),
            accentColor = Color(0xFFD7E2EC),
            price = 120,
            shopOrigin = ShopOrigin.APPLE_STORE
        ),
        AccessoryItem(
            id = "apple_watch",
            name = "Apple Watch Rosa",
            subtitle = "Reloj inteligente deportivo",
            slot = AccessorySlot.JEWELRY_WATCH,
            visualType = AccessoryVisualType.APPLE_WATCH,
            primaryColor = Color(0xFFFFB2CE),
            accentColor = Color(0xFF333945),
            price = 150,
            shopOrigin = ShopOrigin.APPLE_STORE
        ),
        AccessoryItem(
            id = "apple_ipad",
            name = "iPad Pastel",
            subtitle = "Para dibujar y jugar",
            slot = AccessorySlot.TECH_HAND,
            visualType = AccessoryVisualType.IPAD,
            primaryColor = Color(0xFFD7C8FF),
            accentColor = Color(0xFFFAF8FF),
            price = 210,
            shopOrigin = ShopOrigin.APPLE_STORE
        ),
        AccessoryItem(
            id = "apple_macbook",
            name = "MacBook Air",
            subtitle = "Portátil ligero blanco estrella",
            slot = AccessorySlot.TECH_HAND,
            visualType = AccessoryVisualType.MACBOOK,
            primaryColor = Color(0xFFF5EFE6),
            accentColor = Color(0xFFC9D4E2),
            price = 260,
            shopOrigin = ShopOrigin.APPLE_STORE
        )
    )

    val makeupItems: List<MakeupItem> = listOf(
        // Eyeshadows
        MakeupItem("eye_natural", "Natural Crema", MakeupCategory.EYESHADOW, Color(0xFFF4D5B8), Color(0xFFFFEEDD), intensity = 0.45f, price = 0, isStarter = true),
        MakeupItem("eye_pink", "Rosa Brillo", MakeupCategory.EYESHADOW, Color(0xFFFF98C5), Color(0xFFFFDCEB), intensity = 0.72f, price = 45),
        MakeupItem("eye_peach", "Melocotón Sol", MakeupCategory.EYESHADOW, Color(0xFFFFAB7B), Color(0xFFFFE0C2), intensity = 0.72f, price = 50),
        MakeupItem("eye_lavender", "Lavanda Sueño", MakeupCategory.EYESHADOW, Color(0xFFC19EFF), Color(0xFFE7DAFF), intensity = 0.75f, price = 55),
        MakeupItem("eye_gold", "Dorado Estrella", MakeupCategory.EYESHADOW, Color(0xFFF5C656), Color(0xFFFFF1B8), intensity = 0.75f, price = 65),

        // Blushes
        MakeupItem("blush_natural", "Suave Natural", MakeupCategory.BLUSH, Color(0xFFFFB2AF), intensity = 0.42f, price = 0, isStarter = true),
        MakeupItem("blush_kawaii", "Rosa Kawaii", MakeupCategory.BLUSH, Color(0xFFFF83AC), intensity = 0.68f, price = 40),
        MakeupItem("blush_peach", "Melocotón Cálido", MakeupCategory.BLUSH, Color(0xFFFFA07A), intensity = 0.65f, price = 45),
        MakeupItem("blush_coral", "Coral Dulce", MakeupCategory.BLUSH, Color(0xFFFF7979), intensity = 0.68f, price = 55),
        MakeupItem("blush_berry", "Brillo Perlado", MakeupCategory.BLUSH, Color(0xFFEA84B6), intensity = 0.72f, price = 60),

        // Eyelashes
        MakeupItem("lash_natural", "Naturales", MakeupCategory.EYELASHES, Color(0xFF4A312C), lashStyle = LashStyle.NATURAL, intensity = 0.7f, price = 0, isStarter = true),
        MakeupItem("lash_long", "Largas Elegantes", MakeupCategory.EYELASHES, Color(0xFF3E2622), lashStyle = LashStyle.LONG, intensity = 0.85f, price = 50),
        MakeupItem("lash_voluminous", "Voluminosas Muñeca", MakeupCategory.EYELASHES, Color(0xFF2E1B18), lashStyle = LashStyle.VOLUMINOUS, intensity = 0.95f, price = 65),
        MakeupItem("lash_starry", "Pestañas Estrella", MakeupCategory.EYELASHES, Color(0xFF432638), lashStyle = LashStyle.STARRY, intensity = 0.95f, price = 75),

        // Lipsticks
        MakeupItem("lip_nude", "Nude Miel", MakeupCategory.LIPSTICK, Color(0xFFE7998F), Color(0xFFFFCFC8), intensity = 0.65f, price = 0, isStarter = true),
        MakeupItem("lip_pink", "Rosa Chicle", MakeupCategory.LIPSTICK, Color(0xFFFF7EB0), Color(0xFFFFC1DA), intensity = 0.82f, price = 45),
        MakeupItem("lip_red", "Rojo Clásico", MakeupCategory.LIPSTICK, Color(0xFFE53955), Color(0xFFFF8A9B), intensity = 0.9f, price = 60),
        MakeupItem("lip_cherry", "Cereza Intenso", MakeupCategory.LIPSTICK, Color(0xFFC22253), Color(0xFFFF6D95), intensity = 0.92f, price = 70),
        MakeupItem("lip_gloss", "Gloss Cristal", MakeupCategory.LIPSTICK, Color(0xFFFF9CC3), Color(0xFFFFFFFF), intensity = 0.75f, price = 55)
    )

    val starterItemIds: Set<String> = buildSet {
        HairStyle.entries.filter { it.isStarter }.forEach { add("hair_${it.name}") }
        tops.filter { it.isStarter }.forEach { add(it.id) }
        bottoms.filter { it.isStarter }.forEach { add(it.id) }
        shoes.filter { it.isStarter }.forEach { add(it.id) }
        accessories.filter { it.isStarter }.forEach { add(it.id) }
        makeupItems.filter { it.isStarter }.forEach { add(it.id) }
    }

    fun findTop(id: String): TopItem = tops.find { it.id == id } ?: tops.first()
    fun findBottom(id: String): BottomItem = bottoms.find { it.id == id } ?: bottoms.first()
    fun findShoe(id: String): ShoeItem = shoes.find { it.id == id } ?: shoes.first()
    fun findAccessory(id: String?): AccessoryItem? = if (id == null) null else accessories.find { it.id == id }
    fun findMakeup(id: String): MakeupItem = makeupItems.find { it.id == id } ?: makeupItems.first()
}
