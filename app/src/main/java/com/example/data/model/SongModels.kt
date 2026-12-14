package com.example.data.model

enum class SongCategory(val label: String) {
  TANVIR_EVAN("Tanvir Evan"),
  ARIJIT_SINGH("Arijit Singh"),
  BANGLA_VIRAL("Bangla Viral"),
  HINDI_VIRAL("Hindi Viral"),
  LOCAL_IMPORT("Local Audio"),
}

enum class ArtworkTheme(
  val primaryHex: Long,
  val secondaryHex: Long,
  val accentHex: Long,
  val motif: ArtworkMotif,
) {
  SUNSET_HEADPHONES(0xFF4C1D95, 0xFFDB2777, 0xFF00E5FF, ArtworkMotif.HEADPHONES_SUNSET),
  NEON_RAIN(0xFF1E1B4B, 0xFF7C3AED, 0xFF22D3EE, ArtworkMotif.NEON_RAIN),
  CROWN_GOLD(0xFF3B0764, 0xFF9333EA, 0xFFFACC15, ArtworkMotif.CROWN_STAGE),
  TROPICAL_PALM(0xFF0F172A, 0xFF2563EB, 0xFF00E5FF, ArtworkMotif.PALM_TWILIGHT),
  COSMIC_PULSE(0xFF2E1065, 0xFFA855F7, 0xFF06B6D4, ArtworkMotif.COSMIC_HEADPHONES),
  MIDNIGHT_MOON(0xFF090D24, 0xFF4338CA, 0xFF38BDF8, ArtworkMotif.MOON_WAVES),
  ELECTRIC_ROSE(0xFF3B0764, 0xFFEC4899, 0xFF22D3EE, ArtworkMotif.TIKTOK_NEON),
  CYAN_AURORA(0xFF082F49, 0xFF0EA5E9, 0xFFA855F7, ArtworkMotif.AURORA_RIBBON),
  INDIGO_DRIFT(0xFF1E1B4B, 0xFF6D28D9, 0xFFF472B6, ArtworkMotif.ACOUSTIC_STRINGS),
  CRIMSON_SKY(0xFF450A0A, 0xFFBE185D, 0xFF818CF8, ArtworkMotif.HORIZON_GLOW),
}

enum class ArtworkMotif {
  HEADPHONES_SUNSET,
  NEON_RAIN,
  CROWN_STAGE,
  PALM_TWILIGHT,
  COSMIC_HEADPHONES,
  MOON_WAVES,
  TIKTOK_NEON,
  AURORA_RIBBON,
  ACOUSTIC_STRINGS,
  HORIZON_GLOW,
}

data class Song(
  val id: String,
  val title: String,
  val artist: String,
  val album: String,
  val category: SongCategory,
  val durationSeconds: Int,
  val bpm: Int,
  val scaleFrequencies: List<Double>,
  val artworkTheme: ArtworkTheme,
  val isTrending: Boolean = false,
  val isTikTokViral: Boolean = false,
  val tagLabel: String = "",
  val localUriString: String? = null,
)

data class ArtistProfile(
  val id: String,
  val name: String,
  val subtitle: String,
  val artworkTheme: ArtworkTheme,
  val badge: String,
)

data class TrendingMix(
  val id: String,
  val title: String,
  val subtitle: String,
  val artworkTheme: ArtworkTheme,
  val songIds: List<String>,
)

data class PlaylistUiModel(
  val id: Long,
  val name: String,
  val songIds: List<String>,
  val artworkTheme: ArtworkTheme,
  val isBuiltIn: Boolean = false,
)

data class DownloadedTrackInfo(
  val song: Song,
  val filePath: String,
  val fileSizeBytes: Long,
  val downloadedAt: Long,
)
