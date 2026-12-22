package com.example.medireach

import androidx.annotation.DrawableRes

data class Medicine(
    val id: String,
    val name: String,
    val category: String,
    val pack: String,
    val price: Int,
    @field:DrawableRes val image: Int,
    val description: String,
    val prescription: Boolean = false,
    val available: Boolean = true
)

private data class Range(
    val id: String, val name: String, val category: String, val unit: String, val size: Int,
    val price: Int, val photo: Int, val description: String, val rx: Boolean = false
)

private val ranges = listOf(
    Range("paracetamol", "Paracetamol", "Tablets", "tablets", 10, 24, R.drawable.pack0,
        "A mint carton with sealed blister strips.", true),
    Range("ibuprofen", "Ibuprofen", "Tablets", "tablets", 10, 48, R.drawable.pack1,
        "A compact white bottle with a peach screw cap.", true),
    Range("cetirizine", "Cetirizine", "Allergy", "tablets", 10, 39, R.drawable.pack2,
        "A lavender carton of individually sealed tablets.", true),
    Range("metformin", "Metformin", "Diabetes", "tablets", 15, 62, R.drawable.pack3,
        "A blue carton with labelled blister strips.", true),
    Range("vitamin_c", "Vitamin C", "Vitamins", "tablets", 30, 199, R.drawable.pack4,
        "An amber bottle with a citrus label and a twist cap."),
    Range("zinc", "Zinc", "Minerals", "tablets", 15, 109, R.drawable.pack5,
        "A white bottle with a blue cap and a tamper seal."),
    Range("omega_3", "Omega 3", "Supplements", "softgels", 30, 379, R.drawable.pack6,
        "Golden softgels packed in an amber jar."),
    Range("calcium", "Calcium", "Minerals", "tablets", 20, 135, R.drawable.pack7,
        "A mint bottle with a resealable cap."),
    Range("saline", "Saline", "Nasal care", "ml", 10, 75, R.drawable.pack8,
        "A nasal spray bottle with a capped pump."),
    Range("ors", "ORS", "Hydration", "sachets", 2, 42, R.drawable.pack9,
        "Oral rehydration salts in individually sealed sachets."),
    Range("cough_syrup", "Cough Syrup", "Cold & cough", "ml", 60, 96, R.drawable.pack10,
        "An amber syrup bottle with a sealed screw cap.", true),
    Range("antacid", "Antacid", "Digestion", "ml", 100, 110, R.drawable.pack11,
        "A pale green bottle of liquid antacid."),
    Range("aloe_gel", "Aloe Gel", "Skin care", "g", 50, 139, R.drawable.pack12,
        "A translucent squeeze tube with a flip cap."),
    Range("calamine", "Calamine", "Skin care", "ml", 60, 129, R.drawable.pack13,
        "A pink lotion bottle with a snap lid."),
    Range("antiseptic", "Antiseptic", "First aid", "ml", 50, 69, R.drawable.pack14,
        "A sealed bottle of antiseptic liquid."),
    Range("pain_gel", "Pain Gel", "Pain relief", "g", 20, 88, R.drawable.pack15,
        "An orange and white tube with a screw cap.", true),
    Range("amoxicillin", "Amoxicillin", "Antibiotics", "capsules", 6, 93, R.drawable.pack16,
        "Carton of individually sealed strips. This demo pack requires prescription review.", true),
    Range("azithromycin", "Azithromycin", "Antibiotics", "tablets", 3, 79, R.drawable.pack17,
        "Carton of individually sealed strips. This demo pack requires prescription review.", true),
    Range("doxycycline", "Doxycycline", "Antibiotics", "capsules", 10, 69, R.drawable.pack18,
        "Carton of individually sealed strips. This demo pack requires prescription review.", true),
    Range("cefixime", "Cefixime", "Antibiotics", "tablets", 10, 116, R.drawable.pack19,
        "Carton of individually sealed strips. This demo pack requires prescription review.", true),
    Range("amlodipine", "Amlodipine", "Heart care", "tablets", 15, 52, R.drawable.pack20,
        "Carton of individually sealed strips. This demo pack requires prescription review.", true),
    Range("losartan", "Losartan", "Heart care", "tablets", 10, 85, R.drawable.pack21,
        "Sealed bottle with a twist cap. This demo pack requires prescription review.", true),
    Range("atorvastatin", "Atorvastatin", "Heart care", "tablets", 10, 139, R.drawable.pack22,
        "Carton of individually sealed strips. This demo pack requires prescription review.", true),
    Range("aspirin", "Aspirin", "Heart care", "tablets", 14, 35, R.drawable.pack23,
        "Sealed bottle with a twist cap. This demo pack requires prescription review.", true),
    Range("pantoprazole", "Pantoprazole", "Digestion", "tablets", 15, 96, R.drawable.pack24,
        "Carton of individually sealed strips. This demo pack requires prescription review.", true),
    Range("omeprazole", "Omeprazole", "Digestion", "capsules", 10, 66, R.drawable.pack25,
        "Sealed bottle with a twist cap. This demo pack requires prescription review.", true),
    Range("loratadine", "Loratadine", "Allergy", "tablets", 10, 89, R.drawable.pack26,
        "Carton of individually sealed strips. This demo pack requires prescription review.", true),
    Range("levothyroxine", "Levothyroxine", "Thyroid", "tablets", 30, 154, R.drawable.pack27,
        "Sealed bottle with a twist cap. This demo pack requires prescription review.", true)
)

val catalogue = listOf(
    Medicine("cardova", "Cardova", "Tablets", "30 tablets", 249, R.drawable.cardova,
        "Cardova comes in a sealed bottle of 30 tablets. A pharmacist would need to review your prescription before delivery.", prescription = true),
    Medicine("d3", "Vitamin D3", "Vitamins", "60 softgels", 349, R.drawable.d3,
        "A pack of 60 golden softgels in an amber bottle with a screw cap. Each order includes one sealed bottle per pack."),
    Medicine("dewdrop", "Dewdrop", "Drops", "Eye drops · 10 ml", 159, R.drawable.dewdrop,
        "The 10 ml bottle has a tapered dropper tip and a protective cap. Each bottle is individually sealed."),
    Medicine("allerin", "Allerin", "Tablets", "10 tablets", 119, R.drawable.allerin,
        "A compact bottle of 10 tablets from the MediReach allergy range. This pack is currently unavailable.", available = false)
) + listOf(1, 2, 3).flatMap { factor ->
    ranges.map { range ->
        val pack = "${range.size * factor} ${range.unit}"
        Medicine("${range.id}_$factor", range.name, range.category, pack,
            range.price * factor, range.photo, "${range.description} Pack size · $pack.",
            prescription = range.rx)
    }
}

val categories = listOf("All", "Tablets", "Drops", "Vitamins", "Prescription") +
    catalogue.map { it.category }.distinct().filterNot { it in listOf("Tablets", "Drops", "Vitamins") }

enum class Sort(val label: String) {
    Featured("Featured"), PriceUp("Lowest price first"), PriceDown("Highest price first")
}

data class Filters(val inStock: Boolean = false, val noRx: Boolean = false, val sort: Sort = Sort.Featured)
data class Search(val term: String = "", val category: String = "All", val filters: Filters = Filters()) {
    fun results(): List<Medicine> {
        val matches = catalogue.filter {
            (category == "All" || it.category == category || (category == "Prescription" && it.prescription) ||
                (category == "Tablets" && it.pack.endsWith("tablets"))) &&
                (!filters.inStock || it.available) && (!filters.noRx || !it.prescription) &&
                term.trim().split(' ').all { token ->
                    "${it.name} ${it.category} ${it.pack} ${it.summary} ${it.description}".contains(token, true)
                }
        }
        return when (filters.sort) {
            Sort.Featured -> matches
            Sort.PriceUp -> matches.sortedBy { it.price }
            Sort.PriceDown -> matches.sortedByDescending { it.price }
        }
    }
}

// Product-level fixtures for the local demo. All sizes of a product share a rating.
private val sampleRatings = mapOf(
    "cardova" to "4.7", "d3" to "4.8", "dewdrop" to "4.5", "allerin" to "4.4",
    "paracetamol" to "4.7", "ibuprofen" to "4.5", "cetirizine" to "4.6", "metformin" to "4.4",
    "vitamin_c" to "4.8", "zinc" to "4.3", "omega_3" to "4.6", "calcium" to "4.5",
    "saline" to "4.4", "ors" to "4.8", "cough_syrup" to "4.2", "antacid" to "4.6",
    "aloe_gel" to "4.7", "calamine" to "4.5", "antiseptic" to "4.6", "pain_gel" to "4.3",
    "amoxicillin" to "4.5", "azithromycin" to "4.4", "doxycycline" to "4.2", "cefixime" to "4.5",
    "amlodipine" to "4.6", "losartan" to "4.4", "atorvastatin" to "4.5", "aspirin" to "4.7",
    "pantoprazole" to "4.6", "omeprazole" to "4.3", "loratadine" to "4.5", "levothyroxine" to "4.6"
)

val Medicine.sampleRating get() = sampleRatings[id.substringBeforeLast('_')]
val Medicine.summary get() = when (category) {
    "Tablets" -> when (id.substringBeforeLast('_')) {
        "allerin" -> "Allergy tablets"
        "paracetamol" -> "Pain & fever"
        "ibuprofen" -> "Pain & swelling"
        else -> "Bottled tablets"
    }
    "Drops" -> "Eye drops"
    "Vitamins" -> "Vitamin supplement"
    "Minerals" -> "Mineral supplement"
    "Nasal care" -> "Nasal spray"
    "Hydration" -> "Rehydration salts"
    "Skin care" -> if (name == "Calamine") "Skin lotion" else "Skin gel"
    "First aid" -> "Antiseptic liquid"
    else -> category
}

const val FEATURED_LIMIT = 4
