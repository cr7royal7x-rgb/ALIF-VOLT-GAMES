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
        AvatarItem("av_king", "King", "♚", Color(0xFF28344B), Color(0xFF141B29), 0, isDefault = true),
        AvatarItem("av_queen", "Queen", "♛", Color(0xFF3E2647), Color(0xFF1E1124), 0, isDefault = true),
        AvatarItem("av_knight", "Cavalier", "♞", Color(0xFF1F3B36), Color(0xFF0E201D), 220),
        AvatarItem("av_rook", "Sentinel", "♜", Color(0xFF42301C), Color(0xFF21170B), 300),
        AvatarItem("av_bishop", "Royal Bishop", "♝", Color(0xFF1E324D), Color(0xFF0E1828), 380),
        AvatarItem("av_crown", "Golden Crown", "♕", Color(0xFF4B3712), Color(0xFF261A06), 600),
        AvatarItem("av_emerald", "Emerald Knight", "♘", Color(0xFF154738), Color(0xFF0A241C), 750),
        AvatarItem("av_ruby", "Grand Monarch", "♔", Color(0xFF4F1B24), Color(0xFF260C11), 950)
    )

    val frames: List<FrameItem> = listOf(
        FrameItem("fr_classic", "Classic Slate", Color(0xFF6B778F), Color(0xFF3C4558), 2.5f, 0, isDefault = true),
        FrameItem("fr_bronze", "Bronze Ring", BronzeFrame, Color(0xFF8C521D), 3f, 200),
        FrameItem("fr_silver", "Silver Gleam", SilverFrame, Color(0xFF6F7B90), 3f, 320),
        FrameItem("fr_jade", "Jade Crest", JadeFrame, Color(0xFF185E47), 3.5f, 450),
        FrameItem("fr_royal_gold", "Royal Gold", RoyalGold, Color(0xFF8E671D), 3.5f, 650),
        FrameItem("fr_amethyst", "Amethyst", AmethystFrame, Color(0xFF4C2B8A), 3.5f, 800),
        FrameItem("fr_ruby", "Ruby Sovereign", RubyFrame, Color(0xFF7D1F2A), 4f, 950),
        FrameItem("fr_crown", "Solar Crown", CrownGoldFrame, Color(0xFFD49724), 4.2f, 1200)
    )

    val boards: List<BoardThemeItem> = listOf(
        BoardThemeItem(
            id = "bd_walnut",
            nameBn = "Grandmaster Walnut",
            lightSquare = Color(0xFFEDE2CC),
            darkSquare = Color(0xFF6B4C35),
            borderColor = Color(0xFF3A281C),
            highlightLastMove = Color(0x6CE4BC56),
            priceCoins = 0,
            isDefault = true
        ),
        BoardThemeItem(
            id = "bd_emerald",
            nameBn = "Tournament Green",
            lightSquare = Color(0xFFEBECD0),
            darkSquare = Color(0xFF6E8E52),
            borderColor = Color(0xFF2E3826),
            highlightLastMove = Color(0x70E5C45A),
            priceCoins = 0
        ),
        BoardThemeItem(
            id = "bd_obsidian",
            nameBn = "Obsidian Gold",
            lightSquare = Color(0xFFCFC7B8),
            darkSquare = Color(0xFF31394A),
            borderColor = Color(0xFF8E6E1E),
            highlightLastMove = Color(0x66D4AF37),
            priceCoins = 450
        ),
        BoardThemeItem(
            id = "bd_midnight",
            nameBn = "Midnight Marble",
            lightSquare = Color(0xFFDDE3EE),
            darkSquare = Color(0xFF425672),
            borderColor = Color(0xFF253244),
            highlightLastMove = Color(0x666698D6),
            priceCoins = 600
        )
    )

    val pieceSets: List<PieceSetItem> = listOf(
        PieceSetItem(
            id = "ps_classic",
            nameBn = "Staunton Classic",
            whiteFill = Color(0xFFFFFFFF),
            whiteStroke = Color(0xFF1F1E1C),
            blackFill = Color(0xFF2B2A28),
            blackStroke = Color(0xFF11100E),
            accent = Color(0xFFD4AF37),
            priceCoins = 0,
            isDefault = true
        ),
        PieceSetItem(
            id = "ps_ivory_gold",
            nameBn = "Ivory Gold",
            whiteFill = Color(0xFFFFF8E1),
            whiteStroke = Color(0xFF8E671D),
            blackFill = Color(0xFF3B2B15),
            blackStroke = Color(0xFFF3D78E),
            accent = Color(0xFFF3D78E),
            priceCoins = 420
        ),
        PieceSetItem(
            id = "ps_crimson",
            nameBn = "Crimson Silver",
            whiteFill = Color(0xFFF4F6FA),
            whiteStroke = Color(0xFF3E4658),
            blackFill = Color(0xFF6B1E29),
            blackStroke = Color(0xFFE7ECF5),
            accent = Color(0xFFE05260),
            priceCoins = 600
        ),
        PieceSetItem(
            id = "ps_jade",
            nameBn = "Jade Emerald",
            whiteFill = Color(0xFFEDF7F2),
            whiteStroke = Color(0xFF19513E),
            blackFill = Color(0xFF123B2F),
            blackStroke = Color(0xFF8FE0BF),
            accent = Color(0xFF47C49A),
            priceCoins = 680
        )
    )

    val dailyRewards: List<DailyRewardDay> = listOf(
        DailyRewardDay(1, 50, labelBn = "Day 1"),
        DailyRewardDay(2, 80, labelBn = "Day 2"),
        DailyRewardDay(3, 100, bonusHint = 1, labelBn = "Day 3"),
        DailyRewardDay(4, 130, labelBn = "Day 4"),
        DailyRewardDay(5, 160, bonusUndo = 1, labelBn = "Day 5"),
        DailyRewardDay(6, 200, labelBn = "Day 6"),
        DailyRewardDay(7, 350, bonusHint = 2, bonusUndo = 2, labelBn = "Day 7")
    )

    val missions: List<MissionItem> = listOf(
        MissionItem("ms_play_1", "First Journey", "Finish any 1 match", 1, 70, 40, MissionMetric.TOTAL_GAMES),
        MissionItem("ms_puzzle_1", "Tactical Mind", "Solve 1 puzzle", 1, 90, 55, MissionMetric.PUZZLES_SOLVED),
        MissionItem("ms_bot_1", "Bot Slayer", "Win 1 match against Computer", 1, 120, 80, MissionMetric.BOT_WINS),
        MissionItem("ms_win_3", "Royal Streak", "Win 3 matches in total", 3, 200, 120, MissionMetric.TOTAL_WINS),
        MissionItem("ms_puzzle_3", "Puzzle Master", "Solve 3 puzzles", 3, 220, 140, MissionMetric.PUZZLES_SOLVED),
        MissionItem("ms_shop_1", "Collector", "Buy 1 item from the Shop", 1, 100, 60, MissionMetric.SHOP_PURCHASES)
    )

    const val HINT_PACK_PRICE = 90
    const val HINT_PACK_QTY = 3
    const val UNDO_PACK_PRICE = 90
    const val UNDO_PACK_QTY = 3
    const val NAME_CHANGE_COST = 50

    val chatEmojis: List<String> = listOf("👏", "🔥", "😄", "🤔", "😎", "😮", "👑", "🤝")

    fun avatarById(id: String): AvatarItem = avatars.firstOrNull { it.id == id } ?: avatars.first()
    fun frameById(id: String): FrameItem = frames.firstOrNull { it.id == id } ?: frames.first()
    fun boardById(id: String): BoardThemeItem = boards.firstOrNull { it.id == id } ?: boards.first()
    fun pieceSetById(id: String): PieceSetItem = pieceSets.firstOrNull { it.id == id } ?: pieceSets.first()

    fun xpNeededForLevel(level: Int): Int = 100 + (level - 1) * 65
}
