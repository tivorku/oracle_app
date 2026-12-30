package com.example.domain

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Sailing
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot

object OracleCatalog {

    val allCharms: List<OracleCharm> = listOf(
        // ASTRAL
        OracleCharm(
            id = "crescent",
            nameRu = "Месяц",
            nameEn = "Crescent",
            category = CharmCategory.ASTRAL,
            icon = Icons.Rounded.Brightness3,
            omenRu = "Знак Луны",
            omenEn = "Lunar Sign",
            timeRu = "Когда луна коснётся крыш,",
            timeEn = "When moonlight brushes the rooftops,",
            eventRu = "тихое желание наконец обретёт форму",
            eventEn = "a quiet wish will finally take shape",
            signRu = "присмотритесь к снам, что придут под утро",
            signEn = "listen closely to the dreams before dawn",
            giftRu = "В серебряной паузе между делами вас ждёт верная мысль.",
            giftEn = "Inside a silver pause between tasks, the right thought waits.",
            outcomeRu = "Не торопите рассвет: ночь работает на вас.",
            outcomeEn = "Do not rush the sunrise; the night is working in your favor."
        ),
        OracleCharm(
            id = "star",
            nameRu = "Звезда",
            nameEn = "North Star",
            category = CharmCategory.ASTRAL,
            icon = Icons.Rounded.Stars,
            omenRu = "Луч Судьбы",
            omenEn = "Guiding Ray",
            timeRu = "В ближайший ясный вечер,",
            timeEn = "On the very next clear evening,",
            eventRu = "случайная искра осветит путь, о котором вы мечтали",
            eventEn = "a stray spark will light the path you kept imagining",
            signRu = "держите курс на то, что заставляет улыбнуться",
            signEn = "steer toward whatever makes you smile first",
            giftRu = "Даже далёкий свет сегодня ближе, чем кажется.",
            giftEn = "Even distant light is closer today than it appears.",
            outcomeRu = "Смело называйте свою мечту вслух.",
            outcomeEn = "Say your hope aloud with quiet courage."
        ),
        OracleCharm(
            id = "sun",
            nameRu = "Солнце",
            nameEn = "Sun",
            category = CharmCategory.ASTRAL,
            icon = Icons.Rounded.WbSunny,
            omenRu = "Золотой Час",
            omenEn = "Golden Hour",
            timeRu = "На первом тёплом рассвете недели,",
            timeEn = "At the first warm dawn of the week,",
            eventRu = "давнее сомнение растает без следа",
            eventEn = "an old hesitation will melt without a trace",
            signRu = "выйдите навстречу яркой идее без лишней брони",
            signEn = "meet a bold idea without extra armor",
            giftRu = "Вокруг вас уже собирается редкое чувство ясности.",
            giftEn = "A rare sense of clarity is already gathering around you.",
            outcomeRu = "Этот поворот принесёт больше света, чем вы ожидали.",
            outcomeEn = "This turn brings more warmth than you dared expect."
        ),
        OracleCharm(
            id = "comet",
            nameRu = "Комета",
            nameEn = "Comet",
            category = CharmCategory.ASTRAL,
            icon = Icons.Rounded.Flare,
            omenRu = "Быстрый Знак",
            omenEn = "Swift Omen",
            timeRu = "Прежде чем промелькнёт эта неделя,",
            timeEn = "Before this week rushes past,",
            eventRu = "неожиданная новость изменит привычный маршрут",
            eventEn = "unexpected news will tilt your usual route",
            signRu = "поймайте мгновение, пока оно ещё светится",
            signEn = "catch the moment while its tail still glows",
            giftRu = "Скорость перемен окажется вашим главным союзником.",
            giftEn = "The speed of change will prove to be your closest ally.",
            outcomeRu = "Отвечайте «да» чаще обычного.",
            outcomeEn = "Say yes a little sooner than usual."
        ),
        OracleCharm(
            id = "globe",
            nameRu = "Сфера",
            nameEn = "Celestial Orb",
            category = CharmCategory.ASTRAL,
            icon = Icons.Rounded.Public,
            omenRu = "Дальний Горизонт",
            omenEn = "Wide Horizon",
            timeRu = "Когда вы взглянете на знакомую улицу по-новому,",
            timeEn = "The moment you see a familiar street with fresh eyes,",
            eventRu = "мир откроет для вас новую красивую главу",
            eventEn = "the wider world will turn to a bright new chapter",
            signRu = "не ограничивайте себя старой картой",
            signEn = "stop measuring your future with an old map",
            giftRu = "Далеко за горизонтом уже зреет нужная встреча.",
            giftEn = "Beyond the horizon, the right meeting is already ripening.",
            outcomeRu = "Любое движение вперёд сейчас к удаче.",
            outcomeEn = "Every step forward now invites good fortune."
        ),

        // ARTIFACTS
        OracleCharm(
            id = "key",
            nameRu = "Ключ",
            nameEn = "Brass Key",
            category = CharmCategory.ARTIFACT,
            icon = Icons.Rounded.Key,
            omenRu = "Тайная Дверь",
            omenEn = "Hidden Door",
            timeRu = "В тот миг, когда вы перестанете искать,",
            timeEn = "The instant you stop searching so hard,",
            eventRu = "дверь, казавшаяся запертой, тихо приоткроется",
            eventEn = "a door that looked locked will quietly swing open",
            signRu = "попробуйте спросить прямо — ответ уже готов",
            signEn = "ask directly; the answer is already waiting",
            giftRu = "То, что казалось преградой, хранит внутри подарок.",
            giftEn = "What felt like a wall quietly hides a gift inside.",
            outcomeRu = "У вас уже есть всё, чтобы войти.",
            outcomeEn = "You already hold what you need to step through."
        ),
        OracleCharm(
            id = "hourglass",
            nameRu = "Часы",
            nameEn = "Hourglass",
            category = CharmCategory.ARTIFACT,
            icon = Icons.Rounded.HourglassBottom,
            omenRu = "Песок Времени",
            omenEn = "Sands of Time",
            timeRu = "Прежде чем осыплется последняя песчинка ожидания,",
            timeEn = "Before the last grain of waiting settles,",
            eventRu = "терпение наконец обернётся сладкой победой",
            eventEn = "your patience will turn into a sweet victory",
            signRu = "дайте событиям дозреть ещё на один вдох",
            signEn = "let the moment ripen for one more quiet breath",
            giftRu = "Каждый отложенный шаг работал на идеальный тайминг.",
            giftEn = "Every pause so far was shaping the perfect timing.",
            outcomeRu = "Время теперь играет исключительно за вас.",
            outcomeEn = "Time itself is now keeping pace with you."
        ),
        OracleCharm(
            id = "compass",
            nameRu = "Компас",
            nameEn = "Compass",
            category = CharmCategory.ARTIFACT,
            icon = Icons.Rounded.Explore,
            omenRu = "Верный Курс",
            omenEn = "True North",
            timeRu = "На перекрёстке двух заманчивых вариантов,",
            timeEn = "At a fork between two tempting choices,",
            eventRu = "внутренняя стрелка без колебаний укажет на верный путь",
            eventEn = "your inner needle will point straight toward home",
            signRu = "доверьтесь первому спокойному ощущению",
            signEn = "trust the first calm feeling in your chest",
            giftRu = "Даже небольшой поворот сегодня меняет целый год.",
            giftEn = "Even a small shift today reshapes the whole season.",
            outcomeRu = "Вы не собьётесь, пока слушаете себя.",
            outcomeEn = "You cannot lose your way while listening to yourself."
        ),
        OracleCharm(
            id = "crystal",
            nameRu = "Кристалл",
            nameEn = "Prism",
            category = CharmCategory.ARTIFACT,
            icon = Icons.Rounded.Diamond,
            omenRu = "Грань Ясности",
            omenEn = "Facet of Truth",
            timeRu = "Когда шум вокруг ненадолго стихнет,",
            timeEn = "When the surrounding noise drops away for a moment,",
            eventRu = "запутанная история сложится в красивый узор",
            eventEn = "a tangled story will snap into a graceful pattern",
            signRu = "посмотрите на ситуацию с непривычной стороны",
            signEn = "turn the question over and watch the light split",
            giftRu = "Редкая находка или меткая фраза поставит всё на места.",
            giftEn = "A small discovery or crisp sentence will click everything into place.",
            outcomeRu = "Прозрачность намерений принесёт лёгкость.",
            outcomeEn = "Clear intentions will bring effortless ease."
        ),
        OracleCharm(
            id = "book",
            nameRu = "Гримуар",
            nameEn = "Grimoire",
            category = CharmCategory.ARTIFACT,
            icon = Icons.Rounded.Book,
            omenRu = "Забытая Строка",
            omenEn = "Lost Verse",
            timeRu = "Случайно открыв нужную страницу дня,",
            timeEn = "Opening the right page of the day by chance,",
            eventRu = "неожиданный совет подскажет изящное решение",
            eventEn = "an unexpected tip will spark an elegant solution",
            signRu = "запишите мысль, которая мелькнёт перед сном",
            signEn = "write down the thought that visits before sleep",
            giftRu = "Ваш прошлый опыт внезапно окупится вдвойне.",
            giftEn = "A lesson you learned long ago is about to pay off twice.",
            outcomeRu = "Новая глава обещает быть куда интереснее прежней.",
            outcomeEn = "This chapter promises to be far brighter than the last."
        ),

        // NATURE
        OracleCharm(
            id = "lotus",
            nameRu = "Цветок",
            nameEn = "Lotus",
            category = CharmCategory.NATURE,
            icon = Icons.Rounded.LocalFlorist,
            omenRu = "Расцвет",
            omenEn = "Soft Bloom",
            timeRu = "Там, где долго царила усталость,",
            timeEn = "Where quiet fatigue stayed a little too long,",
            eventRu = "внезапно расцветёт свежее вдохновение",
            eventEn = "fresh inspiration will unexpectedly bloom",
            signRu = "позвольте себе чуть больше нежности к текущему темпу",
            signEn = "offer yourself a little more gentleness at this pace",
            giftRu = "Доброе слово, сказанное вовремя, вернётся тёплой волной.",
            giftEn = "A kind word offered in time will return as a warm tide.",
            outcomeRu = "Красота раскроется медленно, но верно.",
            outcomeEn = "What is growing for you will unfold gently and surely."
        ),
        OracleCharm(
            id = "drop",
            nameRu = "Роса",
            nameEn = "Dewdrop",
            category = CharmCategory.NATURE,
            icon = Icons.Rounded.WaterDrop,
            omenRu = "Чистый Родник",
            omenEn = "Clear Spring",
            timeRu = "После короткого эмоционального дождя,",
            timeEn = "Right after a brief passing shower,",
            eventRu = "дышать и решать станет удивительно легко",
            eventEn = "breathing and deciding will feel surprisingly light",
            signRu = "отпустите то, что больше не греет",
            signEn = "let go of whatever no longer keeps you warm",
            giftRu = "Мелкая деталь в разговоре освежит ваш взгляд.",
            giftEn = "One quiet detail in a conversation will refresh your view.",
            outcomeRu = "Чистый лист уже развёрнут перед вами.",
            outcomeEn = "A clean page is already smoothed out before you."
        ),
        OracleCharm(
            id = "forest",
            nameRu = "Кедр",
            nameEn = "Cedar",
            category = CharmCategory.NATURE,
            icon = Icons.Rounded.Forest,
            omenRu = "Глубокий Корень",
            omenEn = "Deep Root",
            timeRu = "Среди переменчивых ветров месяца,",
            timeEn = "Amid the shifting winds of this month,",
            eventRu = "прочная опора окажется совсем рядом",
            eventEn = "steady ground will appear right beneath your feet",
            signRu = "выбирайте то, что даёт покой, а не только шум",
            signEn = "choose what brings calm, not merely noise",
            giftRu = "Ваша выдержка уже впечатляет больше, чем вы думаете.",
            giftEn = "Your quiet steadiness inspires more people than you realize.",
            outcomeRu = "Крепкие корни не боятся смелой весны.",
            outcomeEn = "Strong roots welcome a bold spring."
        ),
        OracleCharm(
            id = "flame",
            nameRu = "Свеча",
            nameEn = "Candle",
            category = CharmCategory.NATURE,
            icon = Icons.Rounded.Whatshot,
            omenRu = "Тёплый Огонь",
            omenEn = "Hearth Flame",
            timeRu = "Пока вечер хранит мягкий полумрак,",
            timeEn = "While the evening holds its gentle amber glow,",
            eventRu = "идея, греющая душу, потребует смелого старта",
            eventEn = "an idea that warms your chest will ask to begin",
            signRu = "сделайте один маленький шаг уже сегодня",
            signEn = "take just one tiny step while the spark is warm",
            giftRu = "Рядом есть человек, готовый поддержать ваш огонь.",
            giftEn = "Someone nearby is ready to shield and cheer your spark.",
            outcomeRu = "Искра превратится в свет, заметный издалека.",
            outcomeEn = "That small ember will glow brightly for miles."
        ),
        OracleCharm(
            id = "lightning",
            nameRu = "Молния",
            nameEn = "Lightning",
            category = CharmCategory.NATURE,
            icon = Icons.Rounded.Bolt,
            omenRu = "Озарение",
            omenEn = "Sudden Flash",
            timeRu = "В самую обычную минуту буднего дня,",
            timeEn = "In the most ordinary minute of a weekday,",
            eventRu = "внезапное озарение сэкономит вам недели раздумий",
            eventEn = "a bright flash of insight will save weeks of doubt",
            signRu = "держите идею на виду — она редкая",
            signEn = "keep that sudden idea close; it is rare",
            giftRu = "Энергия момента разбудит давно спавший талант.",
            giftEn = "The charge in the air will wake a sleeping talent.",
            outcomeRu = "Действуйте, пока сердце поёт от азарта.",
            outcomeEn = "Move while your pulse hums with delight."
        ),

        // SIGNS
        OracleCharm(
            id = "cup",
            nameRu = "Чашка чая",
            nameEn = "Tea Cup",
            category = CharmCategory.SIGN,
            icon = Icons.Rounded.LocalCafe,
            omenRu = "Узор в Чашке",
            omenEn = "Tea Leaves",
            timeRu = "За неспешной утренней чашкой,",
            timeEn = "Over an unhurried morning cup,",
            eventRu = "тёплый разговор принесёт долгожданное совпадение",
            eventEn = "a warm conversation will uncover a welcome coincidence",
            signRu = "обратите внимание на неслучайную шутку",
            signEn = "pay attention to a joke that feels oddly accurate",
            giftRu = "В простом уюте сегодня прячется самая большая удача.",
            giftEn = "Simple comfort hides today's richest piece of luck.",
            outcomeRu = "Хорошие новости приходят туда, где пахнет теплом.",
            outcomeEn = "Good news prefers places that feel warm and unhurried."
        ),
        OracleCharm(
            id = "bell",
            nameRu = "Колокол",
            nameEn = "Silver Bell",
            category = CharmCategory.SIGN,
            icon = Icons.Rounded.NotificationsActive,
            omenRu = "Весть Издалека",
            omenEn = "Chiming Call",
            timeRu = "Очень скоро раздастся лёгкий звонок или сообщение —",
            timeEn = "Very soon, an unexpected ping or ring will arrive—",
            eventRu = "старое знакомство напомнит о себе с улыбкой",
            eventEn = "an old connection will return with a smile",
            signRu = "прислушайтесь к интонации, а не только к словам",
            signEn = "listen to the tone as much as the words",
            giftRu = "То, что давно молчало, готово заговорить по-новому.",
            giftEn = "Something long silent is ready to speak anew.",
            outcomeRu = "Хороший отклик уже в пути.",
            outcomeEn = "A welcome reply is already on its way."
        ),
        OracleCharm(
            id = "note",
            nameRu = "Мелодия",
            nameEn = "Melody",
            category = CharmCategory.SIGN,
            icon = Icons.Rounded.MusicNote,
            omenRu = "Тайный Ритм",
            omenEn = "Secret Rhythm",
            timeRu = "Когда заиграет песня, которую вы любите,",
            timeEn = "When a song you adore unexpectedly plays,",
            eventRu = "настроение сменится на лёгкую, уверенную волну",
            eventEn = "your mood will tune itself to effortless confidence",
            signRu = "двигайтесь в собственном ритме, не сравнивая темп",
            signEn = "keep your own rhythm instead of racing another clock",
            giftRu = "Именно ваша лёгкость откроет закрытую прежде дверь.",
            giftEn = "Your lightheartedness will open a door effort could not.",
            outcomeRu = "Эта неделя просит танцевать, а не хмуриться.",
            outcomeEn = "This week asks for rhythm, not worry."
        ),
        OracleCharm(
            id = "eye",
            nameRu = "Зеркало",
            nameEn = "Mirror",
            category = CharmCategory.SIGN,
            icon = Icons.Rounded.Visibility,
            omenRu = "Отражение",
            omenEn = "Reflection",
            timeRu = "Поймав собственный смелый взгляд в отражении,",
            timeEn = "Catching your own steady gaze in the mirror,",
            eventRu = "вы заметите, что уже выросли из старой задачи",
            eventEn = "you will realize you have outgrown an old limit",
            signRu = "не преуменьшайте собственные заслуги",
            signEn = "stop shrinking your own achievements",
            giftRu = "Другие уже видят в вас ту силу, что вы искали.",
            giftEn = "Others already see the strength you kept looking for.",
            outcomeRu = "Время примерить роль покрупнее.",
            outcomeEn = "It is time to step into a larger frame."
        ),
        OracleCharm(
            id = "cat",
            nameRu = "Кот",
            nameEn = "Black Cat",
            category = CharmCategory.SIGN,
            icon = Icons.Rounded.Pets,
            omenRu = "Хитрый Спутник",
            omenEn = "Clever Companion",
            timeRu = "Если день попробует свернуть не по плану,",
            timeEn = "If the day playfully swerves off your plan,",
            eventRu = "именно это маленькое отклонение приведёт к лучшему",
            eventEn = "that exact detour will lead to the nicer view",
            signRu = "сохраняйте любопытство и лёгкую иронию",
            signEn = "keep your curiosity sharp and your smile crooked",
            giftRu = "Удача часто маскируется под безобидную случайность.",
            giftEn = "Fortune loves disguising itself as a charming accident.",
            outcomeRu = "Вы всегда приземляетесь мягче, чем думаете.",
            outcomeEn = "You always land more gracefully than you fear."
        ),

        // DESTINY
        OracleCharm(
            id = "cards",
            nameRu = "Карта Таро",
            nameEn = "Arcana Card",
            category = CharmCategory.DESTINY,
            icon = Icons.Rounded.Style,
            omenRu = "Тайный Аркан",
            omenEn = "Major Arcana",
            timeRu = "В этой череде неслучайных совпадений,",
            timeEn = "Within this string of uncanny coincidences,",
            eventRu = "судьба тихо перемешивает колоду в вашу пользу",
            eventEn = "fate is quietly stacking the deck in your favor",
            signRu = "не раскрывайте все планы раньше времени",
            signEn = "keep one card gracefully up your sleeve",
            giftRu = "Скоро вы поймёте, почему предыдущий выбор не сложился.",
            giftEn = "Soon you will see why a past plan kindly fell through.",
            outcomeRu = "Ваш главный козырь ещё не вышел в игру.",
            outcomeEn = "Your finest card has not even hit the table yet."
        ),
        OracleCharm(
            id = "boat",
            nameRu = "Лодка",
            nameEn = "Paper Boat",
            category = CharmCategory.DESTINY,
            icon = Icons.Rounded.Sailing,
            omenRu = "Лёгкий Ветер",
            omenEn = "Fair Wind",
            timeRu = "Отпустив тревогу по спокойному течению,",
            timeEn = "Letting one old worry drift gently downstream,",
            eventRu = "долгое ожидание сменится приятным путешествием",
            eventEn = "long waiting will give way to a joyful journey",
            signRu = "возьмите в дорогу только то, что радует",
            signEn = "pack only the thoughts that travel lightly",
            giftRu = "Попутный ветер поймает даже бумажный парус.",
            giftEn = "A generous wind can carry even a paper sail.",
            outcomeRu = "Берег впереди обещает яркую встречу.",
            outcomeEn = "The shore ahead holds something worth arriving for."
        ),
        OracleCharm(
            id = "heart",
            nameRu = "Сердце",
            nameEn = "Heart Seal",
            category = CharmCategory.DESTINY,
            icon = Icons.Rounded.Favorite,
            omenRu = "Тёплый Союз",
            omenEn = "Kindred Spark",
            timeRu = "Когда вы позволите себе быть искренним,",
            timeEn = "When you allow yourself to be gently honest,",
            eventRu = "рядом окажется именно тот отклик, которого не хватало",
            eventEn = "the exact warmth you missed will meet you halfway",
            signRu = "сделайте первый знак симпатии — он не пропадёт зря",
            signEn = "offer the first warm gesture; it will not go unnoticed",
            giftRu = "Одна улыбка способна распутать целый клубок недомолвок.",
            giftEn = "One honest smile can untangle weeks of quiet distance.",
            outcomeRu = "Тепло, отданное сейчас, умножится стократ.",
            outcomeEn = "Kindness spent now returns multiplied."
        ),
        OracleCharm(
            id = "palette",
            nameRu = "Палитра",
            nameEn = "Palette",
            category = CharmCategory.DESTINY,
            icon = Icons.Rounded.Palette,
            omenRu = "Смелый Штрих",
            omenEn = "Bold Stroke",
            timeRu = "Добавив чуть больше цвета в привычную рутину,",
            timeEn = "Adding a splash of color to your usual routine,",
            eventRu = "вы внезапно найдёте любимое дело на этот сезон",
            eventEn = "you will stumble on your favorite venture this season",
            signRu = "творите ради удовольствия, а не ради идеала",
            signEn = "make things for delight rather than perfection",
            giftRu = "Небольшой эксперимент обернётся большим комплиментом.",
            giftEn = "A playful experiment will earn genuine admiration.",
            outcomeRu = "Ваше воображение сегодня точнее расчётов.",
            outcomeEn = "Your imagination sees further than any spreadsheet today."
        ),
        OracleCharm(
            id = "sparkle",
            nameRu = "Амулет",
            nameEn = "Talisman",
            category = CharmCategory.DESTINY,
            icon = Icons.Rounded.AutoAwesome,
            omenRu = "Дар Случая",
            omenEn = "Lucky Charm",
            timeRu = "Совсем скоро, почти незаметно для других,",
            timeEn = "Very soon, almost unnoticed by everyone else,",
            eventRu = "крошечное чудо подмигнёт именно вам",
            eventEn = "a tiny miracle will wink straight at you",
            signRu = "держите глаза открытыми к добрым сюрпризам",
            signEn = "keep your eyes bright for pleasant surprises",
            giftRu = "В этой комбинации скрыто редкое равновесие удачи.",
            giftEn = "This pairing holds a rare balance of quiet luck.",
            outcomeRu = "Всё складывается красивее, чем можно было придумать.",
            outcomeEn = "Things are falling into place more gracefully than planned."
        )
    ) + extraAstralArtifactCharms + extraNatureSignDestinyCharms

    private val charmMap: Map<String, OracleCharm> = allCharms.associateBy { it.id }

    fun charmById(id: String): OracleCharm? = charmMap[id]

    fun charmsByIds(ids: List<String>): List<OracleCharm> = ids.mapNotNull { charmMap[it] }

    /**
     * Picks a fresh table spread showing unlocked charms plus a few locked mystery silhouettes
     * so players can immediately weave a reading while discovering locked rarities.
     */
    fun dealTable(
        count: Int = 12,
        seedOffset: Int = 0,
        unlockedIds: Set<String> = OracleRarityMap.starterCommonIds
    ): List<OracleCharm> {
        val rng = kotlin.random.Random(System.nanoTime() + seedOffset)
        val unlockedPool = allCharms.filter { it.id in unlockedIds }.shuffled(rng)
        val lockedPool = allCharms.filter { it.id !in unlockedIds }.shuffled(rng)

        val lockedTarget = if (lockedPool.isEmpty()) 0 else minOf(3, lockedPool.size)
        val unlockedTarget = (count - lockedTarget).coerceAtMost(unlockedPool.size)

        val picked = mutableListOf<OracleCharm>()
        // Balance unlocked categories first
        CharmCategory.entries.forEach { cat ->
            unlockedPool.firstOrNull { it.category == cat }?.let { picked += it }
        }
        val extraUnlocked = unlockedPool.filter { it !in picked }.take((unlockedTarget - picked.size).coerceAtLeast(0))
        picked += extraUnlocked

        // Add a few locked mystery charms to tease collection growth
        val lockedPicks = lockedPool.take((count - picked.size).coerceAtLeast(0).coerceAtMost(lockedTarget))
        val remaining = unlockedPool.filter { it !in picked } + lockedPool.filter { it !in lockedPicks }
        val result = (picked + lockedPicks + remaining).distinctBy { it.id }.take(count)

        return result.sortedWith(compareByDescending<OracleCharm> { it.id in unlockedIds }
            .thenBy { it.rarity.sortOrder })
    }

    /**
     * Weaves a grammatically cohesive, poetic prediction in BOTH Russian and English
     * from 2 to 5 chosen charms. Changing [variantShift] lets the user remix wording
     * using the exact same selected objects.
     */
    fun weaveFortune(
        selectedCharms: List<OracleCharm>,
        cardTheme: CardTheme = CardTheme.CELESTIAL,
        variantShift: Int = 0
    ): FortuneCardModel {
        require(selectedCharms.isNotEmpty()) { "At least one charm is required" }

        val rotated = if (variantShift == 0 || selectedCharms.size <= 1) {
            selectedCharms
        } else {
            val shift = ((variantShift % selectedCharms.size) + selectedCharms.size) % selectedCharms.size
            selectedCharms.drop(shift) + selectedCharms.take(shift)
        }

        val c0 = rotated[0]
        val c1 = rotated.getOrElse(1) { c0 }
        val c2 = rotated.getOrNull(2)
        val c3 = rotated.getOrNull(3)
        val c4 = rotated.getOrNull(4)

        val ruParts = buildList {
            if (rotated.size == 1) {
                add("${c0.timeRu} ${c0.eventRu}.")
            } else {
                add("${c0.timeRu} ${c1.eventRu}")
                if (c2 != null) {
                    add(" — ${c2.signRu}.")
                } else {
                    add(".")
                }
                if (c3 != null) {
                    add(" ${c3.giftRu}")
                }
                if (c4 != null) {
                    add(" ${c4.outcomeRu}")
                }
            }
        }

        val enParts = buildList {
            if (rotated.size == 1) {
                add("${c0.timeEn} ${c0.eventEn}.")
            } else {
                add("${c0.timeEn} ${c1.eventEn}")
                if (c2 != null) {
                    add(" — ${c2.signEn}.")
                } else {
                    add(".")
                }
                if (c3 != null) {
                    add(" ${c3.giftEn}")
                }
                if (c4 != null) {
                    add(" ${c4.outcomeEn}")
                }
            }
        }

        val cleanRu = ruParts.joinToString("").replace(" .", ".").trim()
        val cleanEn = enParts.joinToString("").replace(" .", ".").trim()

        val titleCharm = rotated[(variantShift.coerceAtLeast(0)) % rotated.size]
        val secondaryCharm = rotated.last()

        val omenTitleRu = if (titleCharm.id == secondaryCharm.id) {
            titleCharm.omenRu
        } else {
            "${titleCharm.omenRu} · ${secondaryCharm.nameRu}"
        }
        val omenTitleEn = if (titleCharm.id == secondaryCharm.id) {
            titleCharm.omenEn
        } else {
            "${titleCharm.omenEn} · ${secondaryCharm.nameEn}"
        }

        val matchedCombo = OracleCombos.findMatchingCombo(selectedCharms)
        val maxRarity = selectedCharms.maxByOrNull { it.rarity.sortOrder }?.rarity ?: CharmRarity.COMMON

        return FortuneCardModel(
            omenTitleRu = omenTitleRu,
            omenTitleEn = omenTitleEn,
            prophecyRu = cleanRu,
            prophecyEn = cleanEn,
            charmIds = selectedCharms.map { it.id },
            cardTheme = cardTheme,
            comboId = matchedCombo?.id,
            maxRarity = maxRarity
        )
    }

    /**
     * Generates a partial live preview sentence while assembling charms on the table.
     */
    fun buildLivePreview(
        selectedCharms: List<OracleCharm>,
        language: AppLanguage
    ): String {
        if (selectedCharms.isEmpty()) return ""
        if (selectedCharms.size == 1) {
            val c = selectedCharms.first()
            return if (language == AppLanguage.RU) {
                "${c.timeRu} ..."
            } else {
                "${c.timeEn} ..."
            }
        }
        return weaveFortune(selectedCharms).localizedProphecy(language)
    }
}
