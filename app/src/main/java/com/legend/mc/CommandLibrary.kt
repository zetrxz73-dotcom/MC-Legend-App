package com.legend.mc

internal data class MCCommand(
    val name: String,
    val command: String,
    val category: String,
    val description: String,
    val keywords: List<String> = emptyList()
)

internal object CommandLibrary {

    val categories = listOf(
        "التنقل والانتقال",
        "الوقت والطقس والصعوبة",
        "قواعد العالم",
        "الحصول على العناصر",
        "استدعاء الكائنات",
        "التأثيرات",
        "السحر والتعويذات",
        "البناء وتعديل الكتل",
        "النقاط والوسوم والتنفيذ",
        "أوامر متنوعة"
    )

    val all: List<MCCommand> = FloatingCommands.all.mapIndexed { index, item ->
        val (name, command) = item

        MCCommand(
            name = name,
            command = command,
            category = categories[index / 20],
            description = "أمر لماين كرافت Bedrock. قد يتطلب تفعيل الغش أو صلاحيات المشغّل.",
            keywords = (name.split(" ") + command.removePrefix("/").split(" "))
                .filter { it.isNotBlank() }
                .distinct()
        )
    }

    private fun normalizeArabic(text: String): String {
        return text.lowercase()
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
            .replace("ـ", "")
            .replace(Regex("[أإآٱ]"), "ا")
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
    }

    private val synonymGroups = listOf(
        listOf("الماس", "ألماس", "diamond"),
        listOf("زمرد", "emerald"),
        listOf("ذهب", "ذهبي", "gold"),
        listOf("حديد", "iron"),
        listOf("نذرايت", "نيذرايت", "netherite"),
        listOf("طيران", "الطيران", "اطير", "أطير", "يطير", "التحليق", "تحليق", "طير", "اطير", "ابداع", "الإبداع", "creative", "flying"),
        listOf("ليل", "الليل", "ليلا", "ليلًا", "مساء", "night"),
        listOf("نهار", "النهار", "نهارا", "الصباح", "صباح", "day"),
        listOf("وقت", "الوقت", "زمن", "الزمن", "توقيت", "time"),
        listOf("طقس", "الطقس", "جو", "الجو", "weather"),
        listOf("مطر", "المطر", "ممطر", "rain"),
        listOf("عاصفه", "رعد", "رعديه", "thunder"),
        listOf("قروي", "قرويين", "قريه", "villager", "villagers"),
        listOf("استدعاء", "استحضر", "احضر", "summon"),
        listOf("احصل", "الحصول", "اعطني", "اعطيني", "اعطاء", "give"),
        listOf("موارد", "اغراض", "عناصر", "اشياء", "items"),
        listOf("انتقل", "انتقال", "انقل", "نقل", "تنقل", "teleport", "tp"),
        listOf("سحر", "اسحر", "تعويذه", "تعويذات", "enchant"),
        listOf("تاثير", "تاثيرات", "مفعول", "effect"),
        listOf("صحه", "الصحه", "علاج", "اشفاء", "شفاء", "health"),
        listOf("بناء", "ابني", "ابن", "انشاء", "build"),
        listOf("كتله", "بلوك", "بلوكات", "blocks"),
        listOf("وحوش", "وحش", "مخلوقات", "mob", "mobs"),
        listOf("سرعه", "سريع", "speed"),
        listOf("قفز", "اقفز", "وثب", "jump"),
        listOf("خبره", "اكس بي", "xp", "experience"),
        listOf("نقاط", "نقطه", "score", "scoreboard"),
        listOf("مطرود", "قتل", "اقتل", "تخلص", "kill")
    )

    private val synonymsByToken: Map<String, Set<String>> = buildMap {
        synonymGroups.forEach { group ->
            val normalizedGroup = group.map(::normalizeArabic).toSet()
            normalizedGroup.forEach { token ->
                put(token, normalizedGroup)
            }
        }
    }

    private val ignoredWords = setOf(
        "كيف", "ماذا", "ما", "هل", "اريد", "ابي", "ابغى",
        "من", "في", "على", "الى", "عن", "لي", "انا",
        "يمكن", "طريقه", "طريقة", "امر", "اوامر"
    ).map(::normalizeArabic).toSet()

    private fun tokenize(text: String): List<String> {
        return normalizeArabic(text)
            .split(Regex("\\s+"))
            .filter { it.length > 1 && it !in ignoredWords }
    }

    fun search(query: String, limit: Int = 3): List<MCCommand> {
        val queryTokens = tokenize(query).distinct()
        if (queryTokens.isEmpty() || limit <= 0) return emptyList()

        return all.mapNotNull { command ->
            val searchableText = listOf(
                command.name,
                command.command,
                command.category,
                command.keywords.joinToString(" ")
            ).joinToString(" ")

            val commandTokens = tokenize(searchableText).toSet()
            var score = 0
            var matchedTokens = 0

            queryTokens.forEach { token ->
                if (token in commandTokens) {
                    score += 10
                    matchedTokens++
                } else {
                    val relatedWords = synonymsByToken[token] ?: emptySet()
                    if (relatedWords.any { it in commandTokens }) {
                        score += 10
                        matchedTokens++
                    }
                }
            }

            val requiredMatches = if (queryTokens.size == 1) 1 else 2
            if (matchedTokens >= requiredMatches) {
                command to score
            } else {
                null
            }
        }
            .sortedWith(
                compareByDescending<Pair<MCCommand, Int>> { it.second }
                    .thenBy { it.first.name }
            )
            .take(limit)
            .map { it.first }
    }
}
