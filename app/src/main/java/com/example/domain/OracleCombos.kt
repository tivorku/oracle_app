package com.example.domain

data class OracleCombo(
    val id: String,
    val titleRu: String,
    val titleEn: String,
    val bonusTextRu: String,
    val bonusTextEn: String,
    val requiredCharmIds: Set<String> = emptySet(),
    val requiredCategory: CharmCategory? = null,
    val requiredCategoryCount: Int = 0
) {
    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.RU) titleRu else titleEn

    fun localizedBonus(language: AppLanguage): String =
        if (language == AppLanguage.RU) bonusTextRu else bonusTextEn

    fun hintText(language: AppLanguage): String {
        val cat = requiredCategory
        return if (cat != null) {
            if (language == AppLanguage.RU) {
                "5 знаков категории «${cat.titleRu}»"
            } else {
                "5 charms from ${cat.titleEn}"
            }
        } else {
            val count = requiredCharmIds.size
            if (language == AppLanguage.RU) {
                "Соедините $count особых знака"
            } else {
                "Combine $count special charms"
            }
        }
    }

    fun matches(selectedCharms: List<OracleCharm>): Boolean {
        val cat = requiredCategory
        if (cat != null) {
            return selectedCharms.size >= requiredCategoryCount &&
                selectedCharms.count { it.category == cat } >= requiredCategoryCount
        }
        if (requiredCharmIds.isEmpty()) return false
        val selectedIds = selectedCharms.map { it.id }.toSet()
        return requiredCharmIds.all { it in selectedIds }
    }
}

/**
 * 25 secret fortune recipes:
 * - 5 pure-category combos (all 5 charms from one category)
 * - 20 named combos referencing verified IDs from OracleCatalog
 */
object OracleCombos {

    val allCombos: List<OracleCombo> = listOf(
        // 5 Category Elemental Combos
        OracleCombo(
            id = "combo_cat_astral",
            titleRu = "Чистая стихия Астрала",
            titleEn = "Pure Astral Current",
            bonusTextRu = "Небесные знаки сошлись в редкую линию: интуиция сегодня обострена вдвойне.",
            bonusTextEn = "Sky signs align in a rare chord: your intuition shines twice as bright.",
            requiredCategory = CharmCategory.ASTRAL,
            requiredCategoryCount = 5
        ),
        OracleCombo(
            id = "combo_cat_artifact",
            titleRu = "Тайный кабинет артефактов",
            titleEn = "Vault of Relics",
            bonusTextRu = "Пять древних инструментов собраны вместе — ни одна дверь не останется запертой.",
            bonusTextEn = "Five old tools stand together; no door remains shut for long.",
            requiredCategory = CharmCategory.ARTIFACT,
            requiredCategoryCount = 5
        ),
        OracleCombo(
            id = "combo_cat_nature",
            titleRu = "Шёпот древнего леса",
            titleEn = "Ancient Grove Whisper",
            bonusTextRu = "Природа благословляет ваш темп: всё начатое сейчас даст крепкие корни.",
            bonusTextEn = "Nature blesses your pace; every fresh seed takes deep root.",
            requiredCategory = CharmCategory.NATURE,
            requiredCategoryCount = 5
        ),
        OracleCombo(
            id = "combo_cat_sign",
            titleRu = "Язык скрытых знаков",
            titleEn = "Tongue of Hidden Signs",
            bonusTextRu = "Совпадения недели не случайны — читайте подсказки дня между строк.",
            bonusTextEn = "This week's echoes are intentional; read the quiet lines between.",
            requiredCategory = CharmCategory.SIGN,
            requiredCategoryCount = 5
        ),
        OracleCombo(
            id = "combo_cat_destiny",
            titleRu = "Большая нить судьбы",
            titleEn = "Grand Thread of Fate",
            bonusTextRu = "Все пять символов судьбы выстроились разом: редкий поворот удачи уже близко.",
            bonusTextEn = "Five threads of fate intertwine at once; rare fortune draws near.",
            requiredCategory = CharmCategory.DESTINY,
            requiredCategoryCount = 5
        ),

        // 20 Named Charm Combos
        OracleCombo(
            id = "combo_secret_passage",
            titleRu = "Тайный проход",
            titleEn = "Secret Passage",
            bonusTextRu = "Ключ, замок и порог открывают скрытую короткую дорогу.",
            bonusTextEn = "Key, lock, and threshold reveal a hidden shortcut.",
            requiredCharmIds = setOf("key", "art_lock", "sig_door")
        ),
        OracleCombo(
            id = "combo_spontaneous_road",
            titleRu = "Спонтанная дорога",
            titleEn = "Spontaneous Road",
            bonusTextRu = "Лёгкий разговор и внезапный знак зовут навстречу яркому выезду.",
            bonusTextEn = "Warm coffee and a sudden spark beckon an unplanned journey.",
            requiredCharmIds = setOf("cup", "comet", "des_ticket")
        ),
        OracleCombo(
            id = "combo_first_beacon",
            titleRu = "Путеводный огонь",
            titleEn = "Guiding Beacon",
            bonusTextRu = "Звезда и маяк вместе освещают самый ясный ориентир недели.",
            bonusTextEn = "North star and beacon light the clearest course ahead.",
            requiredCharmIds = setOf("star", "ast_beacon")
        ),
        OracleCombo(
            id = "combo_warm_tea_omen",
            titleRu = "Чайное откровение",
            titleEn = "Tea Leaf Omen",
            bonusTextRu = "За уютной паузой скрыта фраза, которая попадёт точно в цель.",
            bonusTextEn = "Inside a cozy pause hides a sentence that hits home.",
            requiredCharmIds = setOf("cup", "des_cookie")
        ),
        OracleCombo(
            id = "combo_hearth_song",
            titleRu = "Песня у огня",
            titleEn = "Fireside Melody",
            bonusTextRu = "Свеча, мелодия и улыбка обещают по-настоящему тёплый вечер.",
            bonusTextEn = "Candle, melody, and smile promise a remarkably warm evening.",
            requiredCharmIds = setOf("flame", "note", "des_smile")
        ),
        OracleCombo(
            id = "combo_lunar_dream",
            titleRu = "Лунный сон",
            titleEn = "Lunar Dream",
            bonusTextRu = "Сон под мягким светом месяца принесёт разгадку давней мысли.",
            bonusTextEn = "Dreams beneath soft moonlight untangle an old question.",
            requiredCharmIds = setOf("crescent", "ast_sleep", "ast_night")
        ),
        OracleCombo(
            id = "combo_north_voyage",
            titleRu = "Северный маршрут",
            titleEn = "Northern Voyage",
            bonusTextRu = "Компас, тропа и парус обещают лёгкую и удачную перемену места.",
            bonusTextEn = "Compass, map, and boat promise fair wind across fresh water.",
            requiredCharmIds = setOf("compass", "sig_map", "boat")
        ),
        OracleCombo(
            id = "combo_golden_hour",
            titleRu = "Золотой час",
            titleEn = "Golden Hour",
            bonusTextRu = "Солнце и точный момент создают идеальное окно для смелого шага.",
            bonusTextEn = "Sun and pocket watch mark an ideal window to leap.",
            requiredCharmIds = setOf("sun", "art_watch", "ast_dawnray")
        ),
        OracleCombo(
            id = "combo_alchemist",
            titleRu = "Тайный алхимик",
            titleEn = "Secret Alchemist",
            bonusTextRu = "Редкая точность в мелочах превращает обычную идею в чистое золото.",
            bonusTextEn = "Tiny precision turns a modest spark into pure gold.",
            requiredCharmIds = setOf("crystal", "art_pipette", "flame")
        ),
        OracleCombo(
            id = "combo_sealed_letter",
            titleRu = "Письмо с печатью",
            titleEn = "Sealed Letter",
            bonusTextRu = "Написанное от души слово скоро дойдёт именно до нужного адресата.",
            bonusTextEn = "Sincere words soon reach the exact eyes meant for them.",
            requiredCharmIds = setOf("art_quill", "sig_letter", "art_gavel")
        ),
        OracleCombo(
            id = "combo_black_cat_luck",
            titleRu = "Хитрый талисман",
            titleEn = "Clever Talisman",
            bonusTextRu = "Небольшая шалость случая принесёт больше везения, чем строгий план.",
            bonusTextEn = "A playful twist of luck beats any rigid blueprint.",
            requiredCharmIds = setOf("cat", "art_dice", "sparkle")
        ),
        OracleCombo(
            id = "combo_mirror_pond",
            titleRu = "Зеркальный покой",
            titleEn = "Mirror Stillness",
            bonusTextRu = "Когда волнение уляжется, верный ответ отразится без единого шума.",
            bonusTextEn = "Once ripples settle, clarity mirrors right back.",
            requiredCharmIds = setOf("lotus", "nat_spa", "des_lotus_pose")
        ),
        OracleCombo(
            id = "combo_storm_insight",
            titleRu = "Вспышка озарения",
            titleEn = "Storm Insight",
            bonusTextRu = "Внезапная искра посреди суеты сэкономит недели раздумий.",
            bonusTextEn = "A sudden flash inside the swirl saves weeks of doubt.",
            requiredCharmIds = setOf("lightning", "ast_cyclone", "sig_mind")
        ),
        OracleCombo(
            id = "combo_sweet_toast",
            titleRu = "Сладкий тост",
            titleEn = "Sweet Celebration",
            bonusTextRu = "Небольшое торжество на подходе — не забудьте загадать желание.",
            bonusTextEn = "A bright little celebration draws close; make a wish.",
            requiredCharmIds = setOf("des_cake", "des_wine", "des_party")
        ),
        OracleCombo(
            id = "combo_mountain_echo",
            titleRu = "Эхо вершины",
            titleEn = "Summit Echo",
            bonusTextRu = "Ваш давний зов услышан — добрый отклик уже звучит навстречу.",
            bonusTextEn = "An old hope echoes warmly back from higher ground.",
            requiredCharmIds = setOf("nat_mountain", "nat_wind", "sig_call")
        ),
        OracleCombo(
            id = "combo_silver_wave",
            titleRu = "Серебряная волна",
            titleEn = "Silver Frequency",
            bonusTextRu = "Совпадение ритмов сведёт вас с человеком удивительно близкой волны.",
            bonusTextEn = "Matching rhythms draw a kindred soul close.",
            requiredCharmIds = setOf("note", "sig_wave_sound", "sig_radio")
        ),
        OracleCombo(
            id = "combo_forest_secret",
            titleRu = "Цвет папоротника",
            titleEn = "Fern Secret",
            bonusTextRu = "Тайное желание, сохранённое в тишине, готово мягко раскрыться.",
            bonusTextEn = "A wish kept quietly in shade prepares to unfurl.",
            requiredCharmIds = setOf("forest", "nat_fern", "nat_butterfly")
        ),
        OracleCombo(
            id = "combo_mirror_truth",
            titleRu = "Правда в отражении",
            titleEn = "Truth in Glass",
            bonusTextRu = "Честность перед собой открывает самый красивый поворот пути.",
            bonusTextEn = "Honest sight unveils the cleanest turn ahead.",
            requiredCharmIds = setOf("eye", "art_scale", "sig_print")
        ),
        OracleCombo(
            id = "combo_midnight_arcana",
            titleRu = "Полночный аркан",
            titleEn = "Midnight Arcana",
            bonusTextRu = "Редкое сочетание старших знаков: доверяйте своей первой догадке.",
            bonusTextEn = "Rare elder signs gather: trust your very first hunch.",
            requiredCharmIds = setOf("cards", "book", "ast_fullmoon")
        ),
        OracleCombo(
            id = "combo_painted_dawn",
            titleRu = "Рассвет на холсте",
            titleEn = "Painted Dawn",
            bonusTextRu = "Смелый штрих творчества окрасит всю грядущую неделю в тёплые тона.",
            bonusTextEn = "One bold creative stroke brightens the entire week.",
            requiredCharmIds = setOf("palette", "art_brush", "des_lenscolor")
        )
    )

    private val comboMap: Map<String, OracleCombo> = allCombos.associateBy { it.id }

    fun comboById(id: String?): OracleCombo? = if (id == null) null else comboMap[id]

    /**
     * Finds the first matching secret combo (preferring named charm recipes over pure category).
     */
    fun findMatchingCombo(selectedCharms: List<OracleCharm>): OracleCombo? {
        val namedFirst = allCombos.sortedBy { if (it.requiredCategory != null) 1 else 0 }
        return namedFirst.firstOrNull { it.matches(selectedCharms) }
    }
}
