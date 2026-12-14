package com.example.data

import com.example.data.model.ArtistProfile
import com.example.data.model.ArtworkTheme
import com.example.data.model.PlaylistUiModel
import com.example.data.model.Song
import com.example.data.model.SongCategory
import com.example.data.model.TrendingMix

object SurMusicCatalog {

  const val TIKTOK_CREATOR_URL =
    "https://www.tiktok.com/@shamim_1514?_r=1&_t=ZS-9CDIz6VwHH6"

  private val featuredSongs: List<Song> = listOf(
    Song(
      id = "te_avijog",
      title = "Avijog",
      artist = "Tanvir Evan",
      album = "Bangla Soul Essentials",
      category = SongCategory.TANVIR_EVAN,
      durationSeconds = 222,
      bpm = 84,
      scaleFrequencies = listOf(220.0, 261.63, 293.66, 329.63, 392.0, 440.0),
      artworkTheme = ArtworkTheme.NEON_RAIN,
      isTrending = true,
      isTikTokViral = true,
      tagLabel = "TikTok Viral • Bangla",
    ),
    Song(
      id = "te_oviman",
      title = "Oviman",
      artist = "Tanvir Evan",
      album = "Midnight Acoustics",
      category = SongCategory.TANVIR_EVAN,
      durationSeconds = 234,
      bpm = 78,
      scaleFrequencies = listOf(196.0, 233.08, 261.63, 293.66, 349.23, 392.0),
      artworkTheme = ArtworkTheme.MIDNIGHT_MOON,
      isTrending = true,
      isTikTokViral = true,
      tagLabel = "YouTube Viral • Bangla",
    ),
    Song(
      id = "te_maine_royaan",
      title = "Maine Royaan (Lofi)",
      artist = "Tanvir Evan",
      album = "Neon Lo-Fi",
      category = SongCategory.TANVIR_EVAN,
      durationSeconds = 208,
      bpm = 90,
      scaleFrequencies = listOf(246.94, 293.66, 329.63, 369.99, 440.0, 493.88),
      artworkTheme = ArtworkTheme.ELECTRIC_ROSE,
      isTrending = true,
      isTikTokViral = true,
      tagLabel = "Reels Hit • Hindi/Bangla",
    ),
    Song(
      id = "te_harano_din",
      title = "Harano Din",
      artist = "Tanvir Evan",
      album = "Acoustic Nights",
      category = SongCategory.TANVIR_EVAN,
      durationSeconds = 215,
      bpm = 76,
      scaleFrequencies = listOf(174.61, 207.65, 233.08, 261.63, 311.13, 349.23),
      artworkTheme = ArtworkTheme.INDIGO_DRIFT,
      isTrending = false,
      isTikTokViral = true,
      tagLabel = "Tanvir Evan • Chill",
    ),
    Song(
      id = "te_mon_pakhi",
      title = "Mon Pakhi",
      artist = "Tanvir Evan",
      album = "Bangla Indie Waves",
      category = SongCategory.TANVIR_EVAN,
      durationSeconds = 198,
      bpm = 96,
      scaleFrequencies = listOf(261.63, 293.66, 329.63, 392.0, 440.0, 523.25),
      artworkTheme = ArtworkTheme.CYAN_AURORA,
      isTrending = false,
      isTikTokViral = false,
      tagLabel = "Bangla Melodic",
    ),
    Song(
      id = "as_kesariya",
      title = "Kesariya",
      artist = "Arijit Singh",
      album = "Hindi Top Hits 2026",
      category = SongCategory.ARIJIT_SINGH,
      durationSeconds = 268,
      bpm = 98,
      scaleFrequencies = listOf(261.63, 329.63, 392.0, 440.0, 493.88, 523.25),
      artworkTheme = ArtworkTheme.SUNSET_HEADPHONES,
      isTrending = true,
      isTikTokViral = true,
      tagLabel = "YouTube Mega Hit • Hindi",
    ),
    Song(
      id = "as_apna_bana_le",
      title = "Apna Bana Le",
      artist = "Arijit Singh",
      album = "Midnight Romance",
      category = SongCategory.ARIJIT_SINGH,
      durationSeconds = 236,
      bpm = 88,
      scaleFrequencies = listOf(220.0, 246.94, 277.18, 329.63, 369.99, 440.0),
      artworkTheme = ArtworkTheme.COSMIC_PULSE,
      isTrending = true,
      isTikTokViral = true,
      tagLabel = "TikTok Viral • Hindi",
    ),
    Song(
      id = "as_channa_mereya",
      title = "Channa Mereya",
      artist = "Arijit Singh",
      album = "Evergreen Soul",
      category = SongCategory.ARIJIT_SINGH,
      durationSeconds = 249,
      bpm = 82,
      scaleFrequencies = listOf(196.0, 246.94, 293.66, 329.63, 392.0, 440.0),
      artworkTheme = ArtworkTheme.CRIMSON_SKY,
      isTrending = true,
      isTikTokViral = false,
      tagLabel = "Arijit Singh Classic",
    ),
    Song(
      id = "as_o_maahi",
      title = "O Maahi",
      artist = "Arijit Singh",
      album = "Trending 2026",
      category = SongCategory.ARIJIT_SINGH,
      durationSeconds = 233,
      bpm = 92,
      scaleFrequencies = listOf(233.08, 293.66, 349.23, 392.0, 466.16, 523.25),
      artworkTheme = ArtworkTheme.CROWN_GOLD,
      isTrending = true,
      isTikTokViral = true,
      tagLabel = "Reels Trending • Hindi",
    ),
    Song(
      id = "as_sajni_re",
      title = "Sajni Re",
      artist = "Arijit Singh",
      album = "Viral Acoustics",
      category = SongCategory.ARIJIT_SINGH,
      durationSeconds = 212,
      bpm = 86,
      scaleFrequencies = listOf(246.94, 277.18, 329.63, 369.99, 440.0, 493.88),
      artworkTheme = ArtworkTheme.TROPICAL_PALM,
      isTrending = true,
      isTikTokViral = true,
      tagLabel = "TikTok & YT Viral",
    ),
    Song(
      id = "bv_tumi_robe_nirobe",
      title = "Tumi Robe Nirobe (Neon)",
      artist = "Minar & Synthwave",
      album = "Bangla Viral 2026",
      category = SongCategory.BANGLA_VIRAL,
      durationSeconds = 204,
      bpm = 80,
      scaleFrequencies = listOf(220.0, 261.63, 329.63, 349.23, 440.0, 523.25),
      artworkTheme = ArtworkTheme.CYAN_AURORA,
      isTrending = true,
      isTikTokViral = true,
      tagLabel = "TikTok Bangla Remix",
    ),
    Song(
      id = "bv_bhalobashi_tomay",
      title = "Bhalobashi Tomay",
      artist = "Tahsan Khan",
      album = "Dhaka Midnight",
      category = SongCategory.BANGLA_VIRAL,
      durationSeconds = 226,
      bpm = 85,
      scaleFrequencies = listOf(196.0, 220.0, 261.63, 293.66, 329.63, 392.0),
      artworkTheme = ArtworkTheme.MIDNIGHT_MOON,
      isTrending = false,
      isTikTokViral = true,
      tagLabel = "Bangla Viral Ballad",
    ),
    Song(
      id = "hv_raataan_lambiyan",
      title = "Raataan Lambiyan",
      artist = "Jubin Nautiyal",
      album = "Hindi Reels Hits",
      category = SongCategory.HINDI_VIRAL,
      durationSeconds = 230,
      bpm = 94,
      scaleFrequencies = listOf(261.63, 293.66, 349.23, 392.0, 440.0, 523.25),
      artworkTheme = ArtworkTheme.SUNSET_HEADPHONES,
      isTrending = true,
      isTikTokViral = true,
      tagLabel = "YouTube 1B+ Viral",
    ),
    Song(
      id = "hv_pasoori_synth",
      title = "Pasoori (Neon Flip)",
      artist = "Ali Sethi & Shae Gill",
      album = "TikTok Global South",
      category = SongCategory.HINDI_VIRAL,
      durationSeconds = 224,
      bpm = 104,
      scaleFrequencies = listOf(220.0, 246.94, 293.66, 329.63, 392.0, 440.0),
      artworkTheme = ArtworkTheme.ELECTRIC_ROSE,
      isTrending = true,
      isTikTokViral = true,
      tagLabel = "TikTok Beat Flip",
    ),
    Song(
      id = "bv_nijhum_raate",
      title = "Nijhum Raate",
      artist = "Tanvir Evan",
      album = "Late Night Vibes",
      category = SongCategory.BANGLA_VIRAL,
      durationSeconds = 195,
      bpm = 74,
      scaleFrequencies = listOf(174.61, 220.0, 261.63, 293.66, 349.23, 440.0),
      artworkTheme = ArtworkTheme.INDIGO_DRIFT,
      isTrending = false,
      isTikTokViral = true,
      tagLabel = "Bangla Chill Lo-Fi",
    ),
  )

  private data class SeedTrack(
    val title: String,
    val artist: String,
    val category: SongCategory,
    val album: String,
    val baseBpm: Int,
  )

  private val seedTracks: List<SeedTrack> = listOf(
    // Tanvir Evan collection
    SeedTrack("Ochena Shohor", "Tanvir Evan", SongCategory.TANVIR_EVAN, "Bangla Soul Essentials", 82),
    SeedTrack("Ekla Akash", "Tanvir Evan", SongCategory.TANVIR_EVAN, "Midnight Acoustics", 78),
    SeedTrack("Tomake Chai", "Tanvir Evan", SongCategory.TANVIR_EVAN, "Dhaka Indie Waves", 86),
    SeedTrack("Meghla Din", "Tanvir Evan", SongCategory.TANVIR_EVAN, "Monsoon Melodies", 80),
    SeedTrack("Maya Bhora Raat", "Tanvir Evan", SongCategory.TANVIR_EVAN, "Late Night Vibes", 76),
    SeedTrack("Keno Harale", "Tanvir Evan", SongCategory.TANVIR_EVAN, "Bangla Heartbreak", 84),
    SeedTrack("Jochona Bikel", "Tanvir Evan", SongCategory.TANVIR_EVAN, "Neon Lo-Fi", 88),

    // Arijit Singh collection
    SeedTrack("Tum Hi Ho", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Aashiqui Forever", 78),
    SeedTrack("Agar Tum Saath Ho", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Tamasha Gold", 80),
    SeedTrack("Khairiyat", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Chhichhore Soul", 86),
    SeedTrack("Ve Kamleya", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Hindi Top Hits 2026", 88),
    SeedTrack("Satranga", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Deep Melodic", 84),
    SeedTrack("Chaleya", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Trending 2026", 98),
    SeedTrack("Heeriye", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Reels Love Hits", 96),
    SeedTrack("Shayad", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Midnight Romance", 82),
    SeedTrack("Tujhe Kitna Chahne Lage", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Evergreen Soul", 76),
    SeedTrack("Hawayein", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Acoustic Monsoon", 85),
    SeedTrack("Phir Aur Kya Chahiye", "Arijit Singh", SongCategory.ARIJIT_SINGH, "Romantic Hits", 90),
    SeedTrack("Pehle Bhi Main", "Vishal Mishra & Arijit", SongCategory.ARIJIT_SINGH, "Viral Duets", 84),

    // Bangla Viral & Indie stars
    SeedTrack("Alo Alo", "Tahsan Khan", SongCategory.BANGLA_VIRAL, "Dhaka Midnight", 86),
    SeedTrack("Dure Tumi Dariye", "Tahsan Khan", SongCategory.BANGLA_VIRAL, "Bangla Classics", 82),
    SeedTrack("Chuye Dile Mon", "Tahsan Khan", SongCategory.BANGLA_VIRAL, "Romantic Bangla", 84),
    SeedTrack("Prem Tumi", "Tahsan Khan", SongCategory.BANGLA_VIRAL, "Acoustic Session", 78),
    SeedTrack("Jhoom", "Minar Rahman", SongCategory.BANGLA_VIRAL, "Bangla Viral 2026", 94),
    SeedTrack("Ahare", "Minar Rahman", SongCategory.BANGLA_VIRAL, "Indie Chill", 86),
    SeedTrack("Karone Okarone", "Minar Rahman", SongCategory.BANGLA_VIRAL, "Dhaka Waves", 88),
    SeedTrack("Deora", "Pritom Hasan", SongCategory.BANGLA_VIRAL, "TikTok Bangla Remix", 104),
    SeedTrack("Khoka", "Pritom Hasan", SongCategory.BANGLA_VIRAL, "TikTok Beat Flip", 102),
    SeedTrack("Laage Ura Dhura", "Pritom Hasan", SongCategory.BANGLA_VIRAL, "Party Bangla 2026", 112),
    SeedTrack("Rajkumar", "Pritom Hasan", SongCategory.BANGLA_VIRAL, "Bangla Pop Hits", 100),
    SeedTrack("Cholo Brishti Te Bhiji", "Habib Wahid", SongCategory.BANGLA_VIRAL, "Monsoon Bangla", 90),
    SeedTrack("Din Gelo", "Habib Wahid", SongCategory.BANGLA_VIRAL, "Electro Bangla", 96),
    SeedTrack("Mon Ghumay Re", "Habib Wahid", SongCategory.BANGLA_VIRAL, "Folk Fusion", 92),
    SeedTrack("Lukochuri", "Balam", SongCategory.BANGLA_VIRAL, "Retro Bangla", 94),
    SeedTrack("Ek Mutho Roddur", "Balam", SongCategory.BANGLA_VIRAL, "Bangla Evergreen", 88),
    SeedTrack("Prithibir Joto Shukh", "Habib & Nancy", SongCategory.BANGLA_VIRAL, "Bangla Duets", 84),
    SeedTrack("Chai Na Meye", "Hridoy Khan", SongCategory.BANGLA_VIRAL, "Youth Bangla", 92),
    SeedTrack("Bolna", "Hridoy Khan", SongCategory.BANGLA_VIRAL, "Late Night Dhaka", 86),
    SeedTrack("Shada Shada Kala Kala", "Chanchal Chowdhury", SongCategory.BANGLA_VIRAL, "Folk Viral", 98),
    SeedTrack("Boshonto Batashe", "Shah Abdul Karim Vibe", SongCategory.BANGLA_VIRAL, "Bangla Folk Neon", 96),
    SeedTrack("Pagla Hawa", "James & Synth", SongCategory.BANGLA_VIRAL, "Rock Ballads", 90),
    SeedTrack("Kobita", "James", SongCategory.BANGLA_VIRAL, "Dhaka Legends", 82),
    SeedTrack("Tumi Amar Ghum", "Arman Alif", SongCategory.BANGLA_VIRAL, "TikTok Sad Bangla", 84),
    SeedTrack("Oporadhi", "Arman Alif", SongCategory.BANGLA_VIRAL, "YouTube 300M+", 88),
    SeedTrack("Kichu Kotha", "Miftah Zaman", SongCategory.BANGLA_VIRAL, "Acoustic Rain", 78),
    SeedTrack("Nodi", "Topu", SongCategory.BANGLA_VIRAL, "Bangla Band Classics", 86),
    SeedTrack("Bondhu Bhaba", "Artcell & Lo-Fi", SongCategory.BANGLA_VIRAL, "Midnight Rock", 84),

    // Hindi Viral, Bollywood & TikTok/Reels
    SeedTrack("Lut Gaye", "Jubin Nautiyal", SongCategory.HINDI_VIRAL, "YouTube Mega Hits", 90),
    SeedTrack("Tum Hi Aana", "Jubin Nautiyal", SongCategory.HINDI_VIRAL, "Heartbreak Gold", 80),
    SeedTrack("Zindagi Kuch Toh Bata", "Jubin Nautiyal", SongCategory.HINDI_VIRAL, "Soulful Hindi", 84),
    SeedTrack("Meri Aashiqui", "Jubin Nautiyal", SongCategory.HINDI_VIRAL, "Reels Love", 86),
    SeedTrack("Tera Ban Jaunga", "Akhil Sachdeva", SongCategory.HINDI_VIRAL, "Kabir Vibes", 82),
    SeedTrack("Tere Vaaste", "Varun Jain & Shadab", SongCategory.HINDI_VIRAL, "TikTok Trending", 96),
    SeedTrack("Maan Meri Jaan", "King", SongCategory.HINDI_VIRAL, "Indian Pop Viral", 94),
    SeedTrack("Tu Aake Dekhle", "King", SongCategory.HINDI_VIRAL, "Midnight Pop", 92),
    SeedTrack("Husn", "Anuv Jain", SongCategory.HINDI_VIRAL, "Indie Acoustic", 80),
    SeedTrack("Baarishein", "Anuv Jain", SongCategory.HINDI_VIRAL, "Monsoon Indie", 78),
    SeedTrack("Jo Tum Mere Ho", "Anuv Jain", SongCategory.HINDI_VIRAL, "Reels Acoustic", 82),
    SeedTrack("Excuses", "AP Dhillon", SongCategory.HINDI_VIRAL, "TikTok Bass", 100),
    SeedTrack("Brown Munde", "AP Dhillon", SongCategory.HINDI_VIRAL, "Workout & Drive", 104),
    SeedTrack("With You", "AP Dhillon", SongCategory.HINDI_VIRAL, "Reels Chill", 98),
    SeedTrack("Tera Hua", "Atif Aslam", SongCategory.HINDI_VIRAL, "Atif Gold", 86),
    SeedTrack("Jeene Laga Hoon", "Atif Aslam", SongCategory.HINDI_VIRAL, "Evergreen Love", 88),
    SeedTrack("Dil Diyan Gallan", "Atif Aslam", SongCategory.HINDI_VIRAL, "Acoustic Romance", 84),
    SeedTrack("Pehli Nazar Mein", "Atif Aslam", SongCategory.HINDI_VIRAL, "Classic Hindi", 82),
    SeedTrack("Sun Raha Hai", "Shreya Ghoshal", SongCategory.HINDI_VIRAL, "Melodic Nights", 80),
    SeedTrack("Teri Meri", "Shreya Ghoshal", SongCategory.HINDI_VIRAL, "Sufi & Soul", 84),
    SeedTrack("Deewani Mastani", "Shreya Ghoshal", SongCategory.HINDI_VIRAL, "Royal Classics", 88),
    SeedTrack("Bol Do Na Zara", "Armaan Malik", SongCategory.HINDI_VIRAL, "Soft Acoustic", 82),
    SeedTrack("Main Rahoon Ya Na Rahoon", "Armaan Malik", SongCategory.HINDI_VIRAL, "Midnight Tears", 78),
    SeedTrack("Teri Mitti", "B Praak", SongCategory.HINDI_VIRAL, "Sufi Soul", 76),
    SeedTrack("Mann Bharryaa", "B Praak", SongCategory.HINDI_VIRAL, "Emotional Hits", 74),
    SeedTrack("Tera Zikr", "Darshan Raval", SongCategory.HINDI_VIRAL, "Indie Romance", 86),
    SeedTrack("Asal Mein", "Darshan Raval", SongCategory.HINDI_VIRAL, "Youth Pop", 90),
    SeedTrack("Kala Chashma", "Neha Kakkar & Badshah", SongCategory.HINDI_VIRAL, "Party Viral", 114),
    SeedTrack("Garmi Neon Mix", "Badshah & Neha", SongCategory.HINDI_VIRAL, "Club Energy", 112),
    SeedTrack("Lover", "Diljit Dosanjh", SongCategory.HINDI_VIRAL, "TikTok Pop", 102),
    SeedTrack("Born To Shine", "Diljit Dosanjh", SongCategory.HINDI_VIRAL, "Bass Boost", 106),
    SeedTrack("Dream Big", "Alan Walker Vibe", SongCategory.HINDI_VIRAL, "Neon Electronic", 108),
    SeedTrack("Midnight Drive", "The Weeknd Synth", SongCategory.HINDI_VIRAL, "Synthwave 2026", 104),
  )

  private val editions: List<Pair<String, Int>> = listOf(
    "Original Mix" to 0,
    "Acoustic Unplugged" to -6,
    "Lo-Fi Chill" to -8,
    "Slowed + Reverb" to -10,
    "TikTok Remix" to 8,
    "Midnight Neon" to -4,
    "Reels Edit" to 4,
    "Rainy Night Mix" to -7,
    "Live Session" to 2,
    "Synthwave Flip" to 6,
    "Deep Bass Edit" to 10,
    "Piano Ballad" to -9,
    "Late Night Drive" to 3,
    "Studio Master" to 0,
    "Club Neon Mix" to 12,
  )

  private val musicalScales: List<List<Double>> = listOf(
    listOf(220.0, 261.63, 293.66, 329.63, 392.0, 440.0),
    listOf(196.0, 233.08, 261.63, 293.66, 349.23, 392.0),
    listOf(246.94, 293.66, 329.63, 369.99, 440.0, 493.88),
    listOf(174.61, 207.65, 233.08, 261.63, 311.13, 349.23),
    listOf(261.63, 329.63, 392.0, 440.0, 493.88, 523.25),
    listOf(233.08, 293.66, 349.23, 392.0, 466.16, 523.25),
    listOf(220.0, 246.94, 277.18, 329.63, 369.99, 440.0),
  )

  private val expandedSongs: List<Song> by lazy {
    val themes = ArtworkTheme.entries
    val result = ArrayList<Song>(seedTracks.size * editions.size)
    var index = 0
    for (editionIdx in editions.indices) {
      val (editionLabel, bpmDelta) = editions[editionIdx]
      for (seedIdx in seedTracks.indices) {
        val seed = seedTracks[seedIdx]
        val title = if (editionIdx == 0) seed.title else "${seed.title} ($editionLabel)"
        val duration = 192 + ((seedIdx * 11 + editionIdx * 17) % 68) // 192s (3:12) to 259s (4:19)
        val bpm = (seed.baseBpm + bpmDelta).coerceIn(66, 128)
        val theme = themes[(seedIdx + editionIdx * 3) % themes.size]
        val scale = musicalScales[(seedIdx + editionIdx) % musicalScales.size]
        val isTikTok = editionIdx == 4 || editionIdx == 6 || editionIdx == 2 || (seedIdx % 2 == 0)
        val isTrending = editionIdx == 0 || editionIdx == 4 || (seedIdx % 4 == 0)
        val tagPrefix = when (seed.category) {
          SongCategory.TANVIR_EVAN -> "Tanvir Evan • Bangla"
          SongCategory.ARIJIT_SINGH -> "Arijit Singh • Hindi"
          SongCategory.BANGLA_VIRAL -> "Bangla Viral"
          SongCategory.HINDI_VIRAL -> "Hindi Viral"
          SongCategory.LOCAL_IMPORT -> "Local"
        }
        result.add(
          Song(
            id = "cat_${index}_${seedIdx}_${editionIdx}",
            title = title,
            artist = seed.artist,
            album = seed.album,
            category = seed.category,
            durationSeconds = duration,
            bpm = bpm,
            scaleFrequencies = scale,
            artworkTheme = theme,
            isTrending = isTrending,
            isTikTokViral = isTikTok,
            tagLabel = "$tagPrefix • $editionLabel",
          ),
        )
        index++
      }
    }
    result
  }

  val songs: List<Song> by lazy {
    featuredSongs + expandedSongs
  }

  private val songById: Map<String, Song> by lazy {
    songs.associateBy { it.id }
  }

  fun findSongById(id: String): Song? = songById[id]

  val artists: List<ArtistProfile> = listOf(
    ArtistProfile(
      id = "tanvir_evan",
      name = "Tanvir Evan",
      subtitle = "Bangla & Lofi Viral",
      artworkTheme = ArtworkTheme.COSMIC_PULSE,
      badge = "Trending #1",
    ),
    ArtistProfile(
      id = "arijit_singh",
      name = "Arijit Singh",
      subtitle = "Hindi Soul King",
      artworkTheme = ArtworkTheme.SUNSET_HEADPHONES,
      badge = "Top Artist",
    ),
    ArtistProfile(
      id = "pritom_hasan",
      name = "Pritom Hasan",
      subtitle = "TikTok Bangla Beats",
      artworkTheme = ArtworkTheme.ELECTRIC_ROSE,
      badge = "Viral",
    ),
    ArtistProfile(
      id = "tahsan_khan",
      name = "Tahsan Khan",
      subtitle = "Bangla Melodies",
      artworkTheme = ArtworkTheme.MIDNIGHT_MOON,
      badge = "Classic",
    ),
    ArtistProfile(
      id = "jubin_nautiyal",
      name = "Jubin Nautiyal",
      subtitle = "YouTube Viral Hits",
      artworkTheme = ArtworkTheme.CROWN_GOLD,
      badge = "Reels Hit",
    ),
    ArtistProfile(
      id = "minar_rahman",
      name = "Minar Rahman",
      subtitle = "Bangla Indie",
      artworkTheme = ArtworkTheme.CYAN_AURORA,
      badge = "Indie",
    ),
    ArtistProfile(
      id = "atif_aslam",
      name = "Atif Aslam",
      subtitle = "Hindi Classics",
      artworkTheme = ArtworkTheme.CRIMSON_SKY,
      badge = "Evergreen",
    ),
    ArtistProfile(
      id = "anuv_jain",
      name = "Anuv Jain",
      subtitle = "Acoustic Chill",
      artworkTheme = ArtworkTheme.TROPICAL_PALM,
      badge = "Trending",
    ),
    ArtistProfile(
      id = "shreya_ghoshal",
      name = "Shreya Ghoshal",
      subtitle = "Melodic Queen",
      artworkTheme = ArtworkTheme.INDIGO_DRIFT,
      badge = "Top",
    ),
    ArtistProfile(
      id = "ap_dhillon",
      name = "AP Dhillon",
      subtitle = "TikTok Global",
      artworkTheme = ArtworkTheme.NEON_RAIN,
      badge = "Viral",
    ),
  )

  val trendingMixes: List<TrendingMix> by lazy {
    listOf(
      TrendingMix(
        id = "top_hits_2026",
        title = "Top Hits 2026",
        subtitle = "Bangla & Hindi Chart",
        artworkTheme = ArtworkTheme.CROWN_GOLD,
        songIds = listOf("te_avijog", "as_kesariya", "as_o_maahi", "hv_pasoori_synth") +
          songs.filter { it.isTrending }.take(20).map { it.id },
      ),
      TrendingMix(
        id = "chill_vibes",
        title = "Chill Vibes",
        subtitle = "Midnight Acoustics",
        artworkTheme = ArtworkTheme.TROPICAL_PALM,
        songIds = listOf("te_oviman", "as_apna_bana_le", "bv_bhalobashi_tomay", "bv_nijhum_raate") +
          songs.filter { it.title.contains("Acoustic") || it.title.contains("Lo-Fi") }.take(20).map { it.id },
      ),
      TrendingMix(
        id = "mood_booster",
        title = "Mood Booster",
        subtitle = "TikTok & YT Viral",
        artworkTheme = ArtworkTheme.COSMIC_PULSE,
        songIds = listOf("te_maine_royaan", "as_sajni_re", "bv_tumi_robe_nirobe", "hv_raataan_lambiyan") +
          songs.filter { it.bpm >= 95 }.take(20).map { it.id },
      ),
      TrendingMix(
        id = "tiktok_bangla_hindi",
        title = "TikTok Viral",
        subtitle = "Reels & Shorts Mix",
        artworkTheme = ArtworkTheme.ELECTRIC_ROSE,
        songIds = songs.filter { it.isTikTokViral }.take(30).map { it.id },
      ),
    )
  }

  val builtInPlaylists: List<PlaylistUiModel> by lazy {
    listOf(
      PlaylistUiModel(
        id = -1L,
        name = "Tanvir Evan Vibes",
        songIds = songs.filter { it.artist.contains("Tanvir Evan") }.map { it.id },
        artworkTheme = ArtworkTheme.NEON_RAIN,
        isBuiltIn = true,
      ),
      PlaylistUiModel(
        id = -2L,
        name = "Arijit Singh Hits",
        songIds = songs.filter { it.artist.contains("Arijit Singh") }.map { it.id },
        artworkTheme = ArtworkTheme.SUNSET_HEADPHONES,
        isBuiltIn = true,
      ),
      PlaylistUiModel(
        id = -3L,
        name = "TikTok Bangla & Hindi",
        songIds = songs.filter { it.isTikTokViral }.take(120).map { it.id },
        artworkTheme = ArtworkTheme.ELECTRIC_ROSE,
        isBuiltIn = true,
      ),
      PlaylistUiModel(
        id = -4L,
        name = "Bangla Viral 2026",
        songIds = songs.filter { it.category == SongCategory.BANGLA_VIRAL }.take(120).map { it.id },
        artworkTheme = ArtworkTheme.CYAN_AURORA,
        isBuiltIn = true,
      ),
      PlaylistUiModel(
        id = -5L,
        name = "Hindi Romantic Gold",
        songIds = songs.filter { it.category == SongCategory.HINDI_VIRAL || it.category == SongCategory.ARIJIT_SINGH }.take(120).map { it.id },
        artworkTheme = ArtworkTheme.CRIMSON_SKY,
        isBuiltIn = true,
      ),
      PlaylistUiModel(
        id = -6L,
        name = "Midnight Chill",
        songIds = songs.filter { it.bpm <= 84 }.take(100).map { it.id },
        artworkTheme = ArtworkTheme.MIDNIGHT_MOON,
        isBuiltIn = true,
      ),
    )
  }
}
