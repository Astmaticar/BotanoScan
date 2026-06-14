package com.example.myapplication.data

import com.example.myapplication.data.local.PlantEntity

data class Plant(
    val id: Int = 0,
    val userId: String = "",
    val name: String,
    val description: String,
    val imageUrl: String,
    val scientificName: String = "",
    val nickname: String = "",
    val water: String = "Water when soil is dry",
    val fertilize: String = "Fertilize during growing season",
    val light: String = "Bright indirect light",
    val pruning: String = "Remove dead leaves as needed",
    val healthHistory: String = "",
    val dateAdded: Long = System.currentTimeMillis()
)

fun Plant.toEntity() = PlantEntity(
    id = id,
    userId = userId,
    name = name,
    scientificName = scientificName,
    nickname = nickname,
    description = description,
    imageUrl = imageUrl,
    water = water,
    fertilize = fertilize,
    light = light,
    pruning = pruning,
    healthHistory = healthHistory,
    dateAdded = dateAdded
)

fun PlantEntity.toPlant() = Plant(
    id = id,
    userId = userId,
    name = name,
    scientificName = scientificName,
    nickname = nickname,
    description = description,
    imageUrl = imageUrl,
    water = water,
    fertilize = fertilize,
    light = light,
    pruning = pruning,
    healthHistory = healthHistory,
    dateAdded = dateAdded
)

// Predefined set of plants the AI "recognizes" globally
val globalPlantDatabase = listOf(
    Plant(
        name = "Monstera",
        description = "Iconic hole-filled leaves. Needs bright indirect light and humidity.",
        imageUrl = "https://images.unsplash.com/photo-1614594975525-e45190c55d0b?w=800",
        scientificName = "Monstera deliciosa",
        water = "Every 1-2 weeks",
        light = "Bright indirect",
        fertilize = "Every 2 weeks (spring/summer)",
        pruning = "Remove yellow leaves"
    ),
    Plant(
        name = "Rubber Plant",
        description = "Thick, glossy dark green leaves. Can grow very large.",
        imageUrl = "https://images.unsplash.com/photo-1598592232491-d8207ef23f85?w=800",
        scientificName = "Ficus elastica",
        water = "When top soil is dry",
        light = "Indirect bright light",
        fertilize = "Monthly in summer",
        pruning = "Prune to control height"
    ),
    Plant(
        name = "Lavender",
        description = "Fragrant purple flowers. Loves the sun and well-draining soil.",
        imageUrl = "https://images.unsplash.com/photo-1591857177580-dc82b9ac4e1e?w=800",
        scientificName = "Lavandula",
        water = "Twice a week in heat",
        light = "Full sun",
        fertilize = "Minimal",
        pruning = "After flowering"
    ),
    Plant(
        name = "Orchid",
        description = "Delicate, exotic flowers. Needs specific orchid mix and filtered light.",
        imageUrl = "https://images.unsplash.com/photo-1534710903337-d73740e27026?w=800",
        scientificName = "Orchidaceae",
        water = "Once a week (soaking)",
        light = "Filtered light",
        fertilize = "Special orchid fertilizer",
        pruning = "Cut spent stems"
    ),
    Plant(
        name = "Cactus",
        description = "Desert plant that stores water. Very easy care for beginners.",
        imageUrl = "https://images.unsplash.com/photo-1459411552884-841db9b3cc2a?w=800",
        scientificName = "Cactaceae",
        water = "Once every 3-4 weeks",
        light = "Strong direct sun",
        fertilize = "Annually",
        pruning = "None"
    ),
    Plant(
        name = "Fern",
        description = "Lush green fronds. Loves high humidity and constant moisture.",
        imageUrl = "https://images.unsplash.com/photo-1545239351-ef35f43d514b?w=800",
        scientificName = "Polypodiopsida",
        water = "Keep soil moist",
        light = "Shade to part shade",
        fertilize = "Monthly (weak dilution)",
        pruning = "Remove brown fronds"
    )
)

val defaultPlants = listOf(
    globalPlantDatabase[0],
    globalPlantDatabase[1],
    Plant(
        name = "Sansevieria",
        description = "Small succulent plant with thin, cylindrical leaves. Extremely hardy.",
        imageUrl = "https://images.unsplash.com/photo-1596547609652-9cf5d8d76921?w=800",
        scientificName = "Sansevieria gracilis",
        water = "Every 3 weeks",
        light = "Low to bright indirect",
        fertilize = "Twice a year",
        pruning = "None"
    ),
    Plant(
        name = "Pothos",
        description = "Devil's Ivy. Fast-growing vine with heart-shaped green leaves.",
        imageUrl = "https://images.unsplash.com/photo-1596547610032-d75820bb228c?w=800",
        scientificName = "Epipremnum aureum",
        water = "Weekly",
        light = "Indirect light",
        fertilize = "Monthly",
        pruning = "Trim vines for bushier growth"
    ),
    Plant(
        name = "Aloe Vera",
        description = "Succulent with medicinal properties. Thick, gel-filled leaves.",
        imageUrl = "https://images.unsplash.com/photo-1567331711402-509c20a4009e?w=800",
        scientificName = "Aloe vera",
        water = "Every 2 weeks",
        light = "Bright sunny window",
        fertilize = "Rarely",
        pruning = "Harvest outer leaves"
    ),
    Plant(
        name = "Spider Plant",
        description = "Popular house plant with long, thin striped leaves. Easy to propagate.",
        imageUrl = "https://images.unsplash.com/photo-1591857177580-dc82b9ac4e1e?w=800",
        scientificName = "Chlorophytum comosum",
        water = "Twice a week",
        light = "Bright indirect",
        fertilize = "Monthly (spring/summer)",
        pruning = "Remove brown tips"
    ),
    Plant(
        name = "Peace Lily",
        description = "Striking white flowers. Great at air purification.",
        imageUrl = "https://images.unsplash.com/photo-1593691509543-c55fb32e7355?w=800",
        scientificName = "Spathiphyllum",
        water = "When leaves droop",
        light = "Low to medium indirect",
        fertilize = "Every 6 weeks",
        pruning = "Cut dead flowers at base"
    ),
    Plant(
        name = "Jade Plant",
        description = "Tree-like succulent. Considered a symbol of good luck.",
        imageUrl = "https://images.unsplash.com/photo-1610444583737-9f137bc7ecee?w=800",
        scientificName = "Crassula ovata",
        water = "When soil is dry",
        light = "Direct sun/Very bright",
        fertilize = "Every 3 months",
        pruning = "Pinch tips for branching"
    ),
    Plant(
        name = "Calathea",
        description = "Beautiful leaves with pink stripes. Moves its leaves daily.",
        imageUrl = "https://images.unsplash.com/photo-1599598425947-5202ed56bc10?w=800",
        scientificName = "Calathea ornata",
        water = "Filtered water only, keep moist",
        light = "Low indirect light",
        fertilize = "Monthly (diluted)",
        pruning = "Remove dry edges"
    ),
    Plant(
        name = "Snake Plant",
        description = "Upright, sword-like leaves. Excellent for bedrooms.",
        imageUrl = "https://images.unsplash.com/photo-1552560361-22ca52192131?w=800",
        scientificName = "Dracaena trifasciata",
        water = "Monthly",
        light = "Any light conditions",
        fertilize = "Minimal",
        pruning = "None"
    )
)
