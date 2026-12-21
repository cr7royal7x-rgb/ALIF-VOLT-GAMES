package com.example.chess

object PuzzleBank {
    val all: List<PuzzleDefinition> = listOf(
        PuzzleDefinition(
            id = "pz_scholars",
            titleBn = "রয়্যাল ফিনিশ",
            objectiveBn = "১ চালে চেকমেট করুন (সাদা চাল)",
            hintBn = "মন্ত্রীকে f7 ঘরে নিয়ে যান — হাতি তাকে সুরক্ষা দিচ্ছে।",
            fen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            solutionMoves = listOf("h5f7"),
            coinReward = 80,
            xpReward = 50,
            difficultyBn = "সহজ"
        ),
        PuzzleDefinition(
            id = "pz_back_rank",
            titleBn = "ব্যাক র‍্যাংক মেট",
            objectiveBn = "১ চালে চেকমেট করুন (সাদা চাল)",
            hintBn = "নৌকাকে একদম শেষ সারিতে e8 ঘরে নিয়ে যান।",
            fen = "6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1",
            solutionMoves = listOf("e1e8"),
            coinReward = 85,
            xpReward = 55,
            difficultyBn = "সহজ"
        ),
        PuzzleDefinition(
            id = "pz_arabian",
            titleBn = "অ্যারাবিয়ান মেট",
            objectiveBn = "১ চালে চেকমেট করুন (সাদা চাল)",
            hintBn = "ঘোড়ার সহায়তায় নৌকাকে h7 ঘরে নিন।",
            fen = "7k/R7/5N2/8/8/8/8/6K1 w - - 0 1",
            solutionMoves = listOf("a7h7"),
            coinReward = 100,
            xpReward = 65,
            difficultyBn = "মাঝারি"
        ),
        PuzzleDefinition(
            id = "pz_smothered",
            titleBn = "নাইট ট্র্যাপ",
            objectiveBn = "১ চালে চেকমেট করুন (সাদা চাল)",
            hintBn = "ঘোড়াকে f7 ঘরে লাফ দিতে দিন!",
            fen = "6rk/6pp/8/4N3/8/8/8/6K1 w - - 0 1",
            solutionMoves = listOf("e5f7"),
            coinReward = 110,
            xpReward = 70,
            difficultyBn = "মাঝারি"
        ),
        PuzzleDefinition(
            id = "pz_queen_box",
            titleBn = "কুইন ক্রাউন",
            objectiveBn = "১ চালে চেকমেট করুন (সাদা চাল)",
            hintBn = "সাদা রাজার পাশে g7 ঘরে মন্ত্রীকে বসান।",
            fen = "7k/5K2/8/8/8/8/8/Q7 w - - 0 1",
            solutionMoves = listOf("a1g7"),
            coinReward = 90,
            xpReward = 60,
            difficultyBn = "সহজ"
        ),
        PuzzleDefinition(
            id = "pz_ladder",
            titleBn = "ডাবল রুক ল্যাডার",
            objectiveBn = "১ চালে চেকমেট করুন (সাদা চাল)",
            hintBn = "b1-এর নৌকাকে b8 ঘরে তুলে সিঁড়ি পূর্ণ করুন।",
            fen = "4k3/R7/8/8/8/8/8/1R4K1 w - - 0 1",
            solutionMoves = listOf("b1b8"),
            coinReward = 80,
            xpReward = 50,
            difficultyBn = "সহজ"
        ),
        PuzzleDefinition(
            id = "pz_bishop_queen",
            titleBn = "বিশপ-কুইন আক্রমণ",
            objectiveBn = "১ চালে চেকমেট করুন (সাদা চাল)",
            hintBn = "c3 হাতির কোণাকুণি সমর্থনে মন্ত্রীকে g7-এ নিন।",
            fen = "6k1/5p1p/6pQ/8/8/2B5/8/6K1 w - - 0 1",
            solutionMoves = listOf("h6g7"),
            coinReward = 120,
            xpReward = 80,
            difficultyBn = "মাঝারি"
        ),
        PuzzleDefinition(
            id = "pz_corridor_2",
            titleBn = "দুই চালে রাজত্ব",
            objectiveBn = "২ চালে চেকমেট করুন (সাদা চাল)",
            hintBn = "প্রথমে e8 ঘরে নৌকা দিয়ে বলিদান দিন, তারপর মন্ত্রী দিয়ে মেট করুন।",
            fen = "r5k1/3Q1ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1",
            solutionMoves = listOf("e1e8", "a8e8", "d7e8"),
            coinReward = 160,
            xpReward = 110,
            difficultyBn = "কঠিন"
        )
    )
}
