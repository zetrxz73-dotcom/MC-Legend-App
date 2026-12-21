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
            description = describeCommand(name, command) + " قد يتطلب تفعيل الغش أو صلاحيات المشغّل.",
            keywords = (name.split(" ") + command.removePrefix("/").split(" "))
                .filter { it.isNotBlank() }
                .distinct()
        )
    }


    private fun describeCommand(name: String, command: String): String {
        return when {
            command.startsWith("/tp ") -> "ينقل لاعبًا أو مجموعة لاعبين إلى موقع أو لاعب آخر."
            command.startsWith("/spawnpoint") -> "يحدد نقطة ظهور اللاعب بعد الموت."
            command.startsWith("/setworldspawn") -> "يحدد نقطة الظهور الأساسية للعالم."
            command.startsWith("/spreadplayers") -> "يوزع اللاعبين على مواقع متباعدة ضمن نطاق محدد."
            command.startsWith("/time ") -> "يغير وقت العالم إلى الوقت المحدد في الأمر."
            command.startsWith("/weather ") -> "يغير حالة الطقس في العالم."
            command.startsWith("/difficulty ") -> "يضبط مستوى صعوبة العالم."
            command.startsWith("/gamemode ") -> "يغير نمط لعب اللاعب إلى النمط المحدد."
            command.startsWith("/gamerule ") -> "يشغل أو يوقف قاعدة من قواعد العالم."
            command.startsWith("/give ") -> "يضيف العنصر والكمية المحددين إلى مخزون اللاعب."
            command.startsWith("/summon ") -> "يستدعي الكائن المحدد في موقع اللاعب أو الموقع الافتراضي."
            command.startsWith("/effect ") -> "يمنح تأثيرًا للاعب أو يزيل التأثيرات عنه."
            command.startsWith("/enchant ") -> "يضيف التعويذة المحددة إلى العنصر المناسب الذي يحمله اللاعب."
            command.startsWith("/setblock ") -> "يضع كتلة محددة في إحداثيات معينة بالنسبة إلى موقعك."
            command.startsWith("/fill ") -> "يملأ منطقة محددة بالكتلة المختارة أو يستبدل محتواها."
            command.startsWith("/clone ") -> "ينسخ منطقة من الكتل إلى موقع آخر."
            command.startsWith("/scoreboard ") -> "ينشئ لوحة نقاط أو يعرضها أو يعدل أهدافها وقيمها."
            command.startsWith("/tag ") -> "يضيف وسمًا إلى لاعب أو يزيله أو يعرض وسومه."
            command.startsWith("/execute ") -> "ينفذ أمرًا آخر وفق اللاعب أو الموقع المحدد."
            command.startsWith("/clear ") -> "يحذف عناصر محددة أو جميع العناصر من مخزون اللاعب."
            command.startsWith("/kill ") -> "يزيل الكيان أو الكيانات التي يحددها الأمر."
            command.startsWith("/xp ") -> "يضيف نقاط خبرة أو مستويات خبرة إلى اللاعب."
            command.startsWith("/say ") -> "يرسل رسالة عامة تظهر للاعبين في العالم."
            command.startsWith("/msg ") -> "يرسل رسالة خاصة إلى اللاعب المحدد."
            command.startsWith("/title ") -> "يعرض عنوانًا أو عنوانًا فرعيًا أو رسالة في شريط الحالة."
            command.startsWith("/playsound ") -> "يشغل المؤثر الصوتي المحدد للاعب."
            command.startsWith("/stopsound ") -> "يوقف الأصوات التي تعمل لدى اللاعب المحدد."
            command.startsWith("/recipe ") -> "يضيف وصفات التصنيع المحددة إلى سجل اللاعب."
            command.startsWith("/help") -> "يعرض المساعدة المتعلقة بالأوامر المتاحة."
            else -> "ينفذ الإجراء الموضح في اسم الأمر: $name."
        }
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
        listOf("طيران", "الطيران", "اطير", "أطير", "يطير", "التحليق", "تحليق", "طير", "ابداع", "الإبداع", "creative", "flying", "افعل", "فعل", "تفعيل", "شغل", "تشغيل"),
        listOf("ليل", "الليل", "ليلا", "ليلًا", "مساء", "night"),
        listOf("نهار", "النهار", "نهارا", "الصباح", "صباح", "day"),
        listOf("وقت", "الوقت", "زمن", "الزمن", "توقيت", "time"),
        listOf("طقس", "الطقس", "جو", "الجو", "weather"),
        listOf("مطر", "المطر", "ممطر", "rain"),
        listOf("عاصفه", "رعد", "رعديه", "thunder"),
        listOf("قروي", "قرويا", "قرويين", "قريه", "villager", "villagers"),
        listOf("استدعاء", "استدعي", "استحضر", "احضر", "summon"),
        listOf("تغيير", "تغير", "اغير", "غير", "بدل", "تبديل", "اضبط", "change", "set"),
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
                command.keywords.joinToString(" "),
                CommandTranslations.searchText(command)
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
