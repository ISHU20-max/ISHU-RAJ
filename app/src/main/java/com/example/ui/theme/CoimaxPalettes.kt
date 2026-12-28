package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class CoimaxPalette(
  val key: String,
  val name: String,
  val isExtra: Boolean,
  val s1: Color, // Deepest shade
  val s2: Color, // Dark accent
  val s3: Color, // Primary rich
  val s4: Color, // Vibrant mid
  val s5: Color, // Soft highlight
  val s6: Color, // Lightest tint
  val lightButtonText: Boolean = true, // false = dark text for yellow / white / cyber lime
)

object CoimaxPalettes {
  // 10 Core Colors (available for both App Theme & Buy Buttons)
  val coreColors: List<CoimaxPalette> = listOf(
    CoimaxPalette(
      key = "blue", name = "Blue", isExtra = false,
      s1 = Color(0xFF020024), s2 = Color(0xFF060638), s3 = Color(0xFF0369A1),
      s4 = Color(0xFF0099CC), s5 = Color(0xFF00D4FF), s6 = Color(0xFFE0F8FF),
    ),
    CoimaxPalette(
      key = "green", name = "Green", isExtra = false,
      s1 = Color(0xFF052E16), s2 = Color(0xFF065F46), s3 = Color(0xFF059669),
      s4 = Color(0xFF10B981), s5 = Color(0xFF6EE7B7), s6 = Color(0xFFECFDF5),
    ),
    CoimaxPalette(
      key = "orange", name = "Orange", isExtra = false,
      s1 = Color(0xFF431407), s2 = Color(0xFF9A3412), s3 = Color(0xFFEA580C),
      s4 = Color(0xFFF97316), s5 = Color(0xFFFDBA74), s6 = Color(0xFFFFF7ED),
    ),
    CoimaxPalette(
      key = "yellow", name = "Yellow", isExtra = false,
      s1 = Color(0xFF422006), s2 = Color(0xFFA16207), s3 = Color(0xFFEAB308),
      s4 = Color(0xFFFACC15), s5 = Color(0xFFFDE047), s6 = Color(0xFFFEFCE8),
      lightButtonText = false,
    ),
    CoimaxPalette(
      key = "red", name = "Red", isExtra = false,
      s1 = Color(0xFF450A0A), s2 = Color(0xFF991B1B), s3 = Color(0xFFDC2626),
      s4 = Color(0xFFEF4444), s5 = Color(0xFFFCA5A5), s6 = Color(0xFFFEF2F2),
    ),
    CoimaxPalette(
      key = "black", name = "Black", isExtra = false,
      s1 = Color(0xFF05070B), s2 = Color(0xFF111827), s3 = Color(0xFF1F2937),
      s4 = Color(0xFF374151), s5 = Color(0xFF9CA3AF), s6 = Color(0xFFF3F4F6),
    ),
    CoimaxPalette(
      key = "water_blue", name = "Water Blue", isExtra = false,
      s1 = Color(0xFF083344), s2 = Color(0xFF0E7490), s3 = Color(0xFF06B6D4),
      s4 = Color(0xFF22D3EE), s5 = Color(0xFF67E8F9), s6 = Color(0xFFECFEFF),
    ),
    CoimaxPalette(
      key = "white", name = "White", isExtra = false,
      s1 = Color(0xFF475569), s2 = Color(0xFF94A3B8), s3 = Color(0xFFE2E8F0),
      s4 = Color(0xFFF8FAFC), s5 = Color(0xFFFFFFFF), s6 = Color(0xFFFFFFFF),
      lightButtonText = false,
    ),
    CoimaxPalette(
      key = "purple", name = "Purple", isExtra = false,
      s1 = Color(0xFF2E1065), s2 = Color(0xFF5B21B6), s3 = Color(0xFF7C3AED),
      s4 = Color(0xFFA855F7), s5 = Color(0xFFD8B4FE), s6 = Color(0xFFFAF5FF),
    ),
    CoimaxPalette(
      key = "pink", name = "Pink", isExtra = false,
      s1 = Color(0xFF500724), s2 = Color(0xFF9D174D), s3 = Color(0xFFDB2777),
      s4 = Color(0xFFEC4899), s5 = Color(0xFFF9A8D4), s6 = Color(0xFFFDF2F8),
    ),
  )

  // 16 Extra Designer Palettes (exact hexes from user's attached palette cards)
  val extraPalettes: List<CoimaxPalette> = listOf(
    CoimaxPalette(
      key = "cherry_cola", name = "Cherry Cola", isExtra = true,
      s1 = Color(0xFF2B010B), s2 = Color(0xFF540012), s3 = Color(0xFF8F001A),
      s4 = Color(0xFFD4193C), s5 = Color(0xFFFF6B7A), s6 = Color(0xFFFFE7EA),
    ),
    CoimaxPalette(
      key = "glacier_blue", name = "Glacier Blue", isExtra = true,
      s1 = Color(0xFF0A1F44), s2 = Color(0xFF0D3E7C), s3 = Color(0xFF1579E6),
      s4 = Color(0xFF5BAFF9), s5 = Color(0xFFB9DEFF), s6 = Color(0xFFEAF6FF),
    ),
    CoimaxPalette(
      key = "pistachio", name = "Pistachio", isExtra = true,
      s1 = Color(0xFF1B3B1A), s2 = Color(0xFF2E5D2C), s3 = Color(0xFF5B8F43),
      s4 = Color(0xFF8FCF6A), s5 = Color(0xFFC7E9A5), s6 = Color(0xFFF3FBE6),
    ),
    CoimaxPalette(
      key = "lavender", name = "Lavender", isExtra = true,
      s1 = Color(0xFF4B2E83), s2 = Color(0xFF6C44D9), s3 = Color(0xFF9671F6),
      s4 = Color(0xFFBCA6FF), s5 = Color(0xFFDDD0FF), s6 = Color(0xFFF5F2FF),
    ),
    CoimaxPalette(
      key = "tropical_aqua", name = "Tropical Aqua", isExtra = true,
      s1 = Color(0xFF004D4D), s2 = Color(0xFF007E7A), s3 = Color(0xFF00B3A6),
      s4 = Color(0xFF34DCC7), s5 = Color(0xFFA6F4EA), s6 = Color(0xFFE8FFFB),
    ),
    CoimaxPalette(
      key = "ruby_red", name = "Ruby Red", isExtra = true,
      s1 = Color(0xFF5B0A14), s2 = Color(0xFF8F0417), s3 = Color(0xFFE11D3A),
      s4 = Color(0xFFFF4757), s5 = Color(0xFFFFA3AE), s6 = Color(0xFFFFE8EB),
    ),
    CoimaxPalette(
      key = "desert_sand", name = "Desert Sand", isExtra = true,
      s1 = Color(0xFF3E2A1F), s2 = Color(0xFF6B4426), s3 = Color(0xFFA0673A),
      s4 = Color(0xFFD9A870), s5 = Color(0xFFF4D9B6), s6 = Color(0xFFFFF6E8),
    ),
    CoimaxPalette(
      key = "electric_cyan", name = "Electric Cyan", isExtra = true,
      s1 = Color(0xFF001F2E), s2 = Color(0xFF003E5C), s3 = Color(0xFF007EA7),
      s4 = Color(0xFF00C2FF), s5 = Color(0xFF7BEFFF), s6 = Color(0xFFE6FCFF),
    ),
    CoimaxPalette(
      key = "olive_luxe", name = "Olive Luxe", isExtra = true,
      s1 = Color(0xFF2B3A0A), s2 = Color(0xFF4D6B17), s3 = Color(0xFF7A9F2A),
      s4 = Color(0xFFB4D658), s5 = Color(0xFFD9EC9A), s6 = Color(0xFFF5FAE6),
    ),
    CoimaxPalette(
      key = "peach_sorbet", name = "Peach Sorbet", isExtra = true,
      s1 = Color(0xFF7A2E1E), s2 = Color(0xFFC24D33), s3 = Color(0xFFFF7A59),
      s4 = Color(0xFFFFA98A), s5 = Color(0xFFFFD6C2), s6 = Color(0xFFFFF4EF),
    ),
    CoimaxPalette(
      key = "midnight_emerald", name = "Midnight Emerald", isExtra = true,
      s1 = Color(0xFF071D16), s2 = Color(0xFF0E3B2E), s3 = Color(0xFF174D38),
      s4 = Color(0xFF2E7D5B), s5 = Color(0xFF5EBE97), s6 = Color(0xFFD6F7E8),
    ),
    CoimaxPalette(
      key = "cyber_lime", name = "Cyber Lime", isExtra = true,
      s1 = Color(0xFF132607), s2 = Color(0xFF274D0E), s3 = Color(0xFF4C9A17),
      s4 = Color(0xFF8AE62E), s5 = Color(0xFFC6F77B), s6 = Color(0xFFF2FFE0),
      lightButtonText = false,
    ),
    CoimaxPalette(
      key = "amethyst", name = "Amethyst", isExtra = true,
      s1 = Color(0xFF24103D), s2 = Color(0xFF4B1E7A), s3 = Color(0xFF7038A5),
      s4 = Color(0xFFA56DE2), s5 = Color(0xFFD6B6F5), s6 = Color(0xFFF3E8FF),
    ),
    CoimaxPalette(
      key = "teal_ocean", name = "Teal Ocean", isExtra = true,
      s1 = Color(0xFF062C30), s2 = Color(0xFF0B6B6E), s3 = Color(0xFF0FA3A8),
      s4 = Color(0xFF2ED4C7), s5 = Color(0xFF82ECE4), s6 = Color(0xFFD9FAF6),
    ),
    CoimaxPalette(
      key = "champagne_gold", name = "Champagne Gold", isExtra = true,
      s1 = Color(0xFF2E1A05), s2 = Color(0xFF5C3311), s3 = Color(0xFFA66B2E),
      s4 = Color(0xFFD1A450), s5 = Color(0xFFF2D7A4), s6 = Color(0xFFFFF5E1),
    ),
    CoimaxPalette(
      key = "royal_sapphire", name = "Royal Sapphire", isExtra = true,
      s1 = Color(0xFF091747), s2 = Color(0xFF0D2C8E), s3 = Color(0xFF1746A2),
      s4 = Color(0xFF3B82F6), s5 = Color(0xFF7DB2FF), s6 = Color(0xFFE6F0FF),
    ),
  )

  val all: List<CoimaxPalette> = coreColors + extraPalettes

  fun byKey(key: String?): CoimaxPalette =
    all.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: coreColors.first()

  fun buyButtonByKey(key: String?): CoimaxPalette =
    all.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: coreColors[1] // Default Green
}
