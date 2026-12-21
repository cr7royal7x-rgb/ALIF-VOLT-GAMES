package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmethystFrame
import com.example.ui.theme.BronzeFrame
import com.example.ui.theme.CrownGoldFrame
import com.example.ui.theme.JadeFrame
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RubyFrame
import com.example.ui.theme.SilverFrame

data class AvatarItem(
    val id: String,
    val nameBn: String,
    val glyph: String,
    val bgStart: Color,
    val bgEnd: Color,
    val priceCoins: Int,
    val isDefault: Boolean = false
)

data class FrameItem(
    val id: String,
    val nameBn: String,
    val primaryColor: Color,
    val accentColor: Color,
    val strokeWidthDp: Float,
    val priceCoins: Int,
    val isDefault: Boolean = false
)

data class BoardThemeItem(
    val id: String,
    val nameBn: String,
    val lightSquare: Color,
    val darkSquare: Color,
    val borderColor: Color,
    val highlightLastMove: Color,
    val priceCoins: Int,
    val isDefault: Boolean = false
)

data class PieceSetItem(
    val id: String,
    val nameBn: String,
    val whiteFill: Color,
    val whiteStroke: Color,
    val blackFill: Color,
    val blackStroke: Color,
    val accent: Color,
    val priceCoins: Int,
    val isDefault: Boolean = false
)

data class DailyRewardDay(
    val day: Int,
    val coins: Int,
    val bonusHint: Int = 0,
    val bonusUndo: Int = 0,
    val labelBn: String
)

data class MissionItem(
    val id: String,
    val titleBn: String,
    val descriptionBn: String,
    val target: Int,
    val coinReward: Int,
    val xpReward: Int,
    val metric: MissionMetric
)

enum class MissionMetric {
    TOTAL_GAMES,
    TOTAL_WINS,
    BOT_WINS,
    PUZZLES_SOLVED,
    SHOP_PURCHASES
}

object GameCatalog {

    val avatars: List<AvatarItem> = listOf(
        AvatarItem("av_king", "রাজা", "♚", Color(0xFF28344B), Color(0xFF141B29), 0, isDefault = true),
        AvatarItem("av_queen", "রানি", "♛", Color(0xFF3E2647), Color(0xFF1E1124), 0, isDefault = true),
        AvatarItem("av_knight", "ঘোড়সওয়ার", "♞", Color(0xFF1F3B36), Color(0xFF0E201D), 220),
        AvatarItem("av_rook", "দুর্গ রক্ষক", "♜", Color(0xFF42301C), Color(0xFF21170B), 300),
        AvatarItem("av_bishop", "রাজকীয় হাতি", "♝", Color(0xFF1E324D), Color(0xFF0E1828), 380),
        AvatarItem("av_crown", "স্বর্ণ মুকুট", "♕", Color(0xFF4B3712), Color(0xFF261A06), 600),
        AvatarItem("av_emerald", "পান্না যোদ্ধা", "♘", Color(0xFF154738), Color(0xFF0A241C), 750),
        AvatarItem("av_ruby", "মহারাজা", "♔", Color(0xFF4F1B24), Color(0xFF260C11), 950)
    )

    val frames: List<FrameItem> = listOf(
        FrameItem("fr_classic", "ক্লাসিক স্লেট", Color(0xFF6B778F), Color(0xFF3C4558), 2.5f, 0, isDefault = true),
        FrameItem("fr_bronze", "ব্রোঞ্জ বলয়", BronzeFrame, Color(0xFF8C521D), 3f, 200),
        FrameItem("fr_silver", "রৌপ্য প্রভা", SilverFrame, Color(0xFF6F7B90), 3f, 320),
        FrameItem("fr_jade", "পান্না রেখা", JadeFrame, Color(0xFF185E47), 3.5f, 450),
        FrameItem("fr_royal_gold", "রয়্যাল গোল্ড", RoyalGold, Color(0xFF8E671D), 3.5f, 650),
        FrameItem("fr_amethyst", "অ্যামেথিস্ট", AmethystFrame, Color(0xFF4C2B8A), 3.5f, 800),
        FrameItem("fr_ruby", "রুবি সম্রাট", RubyFrame, Color(0xFF7D1F2A), 4f, 950),
        FrameItem("fr_crown", "স্বর্ণশিখা", CrownGoldFrame, Color(0xFFD49724), 4.2f, 1200)
    )

    val boards: List<BoardThemeItem> = listOf(
        BoardThemeItem(
            id = "bd_walnut",
            nameBn = "ক্লাসিক উড",
            lightSquare = Color(0xFFEBDFC7),
            darkSquare = Color(0xFF8C6239),
            borderColor = Color(0xFF5A3D22),
            highlightLastMove = Color(0x66E8C252),
            priceCoins = 0,
            isDefault = true
        ),
        BoardThemeItem(
            id = "bd_emerald",
            nameBn = "এমারেল্ড রয়্যাল",
            lightSquare = Color(0xFFEAEEE5),
            darkSquare = Color(0xFF4E826B),
            borderColor = Color(0xFF284D3D),
            highlightLastMove = Color(0x66F5D25E),
            priceCoins = 350
        ),
        BoardThemeItem(
            id = "bd_obsidian",
            nameBn = "ওবসিডিয়ান গোল্ড",
            lightSquare = Color(0xFFCFC7B8),
            darkSquare = Color(0xFF394254),
            borderColor = Color(0xFF9C7222),
            highlightLastMove = Color(0x66D9AE57),
            priceCoins = 550
        ),
        BoardThemeItem(
            id = "bd_midnight",
            nameBn = "মিডনাইট মার্বেল",
            lightSquare = Color(0xFFDDE3EE),
            darkSquare = Color(0xFF4B607D),
            borderColor = Color(0xFF2A394D),
            highlightLastMove = Color(0x665EA8FF),
            priceCoins = 700
        )
    )

    val pieceSets: List<PieceSetItem> = listOf(
        PieceSetItem(
            id = "ps_classic",
            nameBn = "ক্লাসিক রয়্যাল",
            whiteFill = Color(0xFFFBF6EA),
            whiteStroke = Color(0xFF2D251C),
            blackFill = Color(0xFF242730),
            blackStroke = Color(0xFFD9C398),
            accent = Color(0xFFD9AE57),
            priceCoins = 0,
            isDefault = true
        ),
        PieceSetItem(
            id = "ps_ivory_gold",
            nameBn = "আইভরি গোল্ড",
            whiteFill = Color(0xFFFFF8E1),
            whiteStroke = Color(0xFF8E671D),
            blackFill = Color(0xFF3B2B15),
            blackStroke = Color(0xFFF3D78E),
            accent = Color(0xFFF3D78E),
            priceCoins = 420
        ),
        PieceSetItem(
            id = "ps_crimson",
            nameBn = "ক্রিমসন সিলভার",
            whiteFill = Color(0xFFF4F6FA),
            whiteStroke = Color(0xFF3E4658),
            blackFill = Color(0xFF6B1E29),
            blackStroke = Color(0xFFE7ECF5),
            accent = Color(0xFFE05260),
            priceCoins = 600
        ),
        PieceSetItem(
            id = "ps_jade",
            nameBn = "জেড এমারেল্ড",
            whiteFill = Color(0xFFEDF7F2),
            whiteStroke = Color(0xFF19513E),
            blackFill = Color(0xFF123B2F),
            blackStroke = Color(0xFF8FE0BF),
            accent = Color(0xFF47C49A),
            priceCoins = 680
        )
    )

    val dailyRewards: List<DailyRewardDay> = listOf(
        DailyRewardDay(1, 50, labelBn = "দিন ১"),
        DailyRewardDay(2, 80, labelBn = "দিন ২"),
        DailyRewardDay(3, 100, bonusHint = 1, labelBn = "দিন ৩"),
        DailyRewardDay(4, 130, labelBn = "দিন ৪"),
        DailyRewardDay(5, 160, bonusUndo = 1, labelBn = "দিন ৫"),
        DailyRewardDay(6, 200, labelBn = "দিন ৬"),
        DailyRewardDay(7, 350, bonusHint = 2, bonusUndo = 2, labelBn = "দিন ৭")
    )

    val missions: List<MissionItem> = listOf(
        MissionItem("ms_play_1", "প্রথম যাত্রা", "যেকোনো ১টি ম্যাচ শেষ করুন", 1, 70, 40, MissionMetric.TOTAL_GAMES),
        MissionItem("ms_puzzle_1", "কৌশলী মন", "১টি পাজল সমাধান করুন", 1, 90, 55, MissionMetric.PUZZLES_SOLVED),
        MissionItem("ms_bot_1", "বট বিজয়ী", "কম্পিউটারের বিপক্ষে ১টি ম্যাচ জিতুন", 1, 120, 80, MissionMetric.BOT_WINS),
        MissionItem("ms_win_3", "রাজকীয় জয়ধারা", "মোট ৩টি ম্যাচ জিতুন", 3, 200, 120, MissionMetric.TOTAL_WINS),
        MissionItem("ms_puzzle_3", "পাজল মাস্টার", "৩টি পাজল সমাধান করুন", 3, 220, 140, MissionMetric.PUZZLES_SOLVED),
        MissionItem("ms_shop_1", "সংগ্রহশালা", "শপ থেকে ১টি আইটেম কিনুন", 1, 100, 60, MissionMetric.SHOP_PURCHASES)
    )

    const val HINT_PACK_PRICE = 90
    const val HINT_PACK_QTY = 3
    const val UNDO_PACK_PRICE = 90
    const val UNDO_PACK_QTY = 3

    val chatEmojis: List<String> = listOf("👏", "🔥", "😄", "🤔", "😎", "😮", "👑", "🤝")

    fun avatarById(id: String): AvatarItem = avatars.firstOrNull { it.id == id } ?: avatars.first()
    fun frameById(id: String): FrameItem = frames.firstOrNull { it.id == id } ?: frames.first()
    fun boardById(id: String): BoardThemeItem = boards.firstOrNull { it.id == id } ?: boards.first()
    fun pieceSetById(id: String): PieceSetItem = pieceSets.firstOrNull { it.id == id } ?: pieceSets.first()

    fun xpNeededForLevel(level: Int): Int = 100 + (level - 1) * 65
}
