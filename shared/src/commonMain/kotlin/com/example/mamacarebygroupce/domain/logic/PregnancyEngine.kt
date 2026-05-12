package com.example.mamacarebygroupce.domain.logic

import kotlinx.datetime.*

object PregnancyEngine {

    /**
     * Calculates the pregnancy week based on the Last Menstrual Period (LMP).
     */
    fun calculateCurrentWeek(lmpDate: String): Int {
        if (lmpDate.length < 10) return 1
        return try {
            val lmp = LocalDate.parse(lmpDate)
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            val daysBetween = today.toEpochDays() - lmp.toEpochDays()
            (daysBetween / 7).coerceIn(1, 42)
        } catch (e: Exception) {
            1
        }
    }

    /**
     * Calculates the Estimated Due Date (EDD) using Naegele's Rule (LMP + 280 days).
     */
    fun calculateDueDate(lmpDate: String): String {
        if (lmpDate.length < 10) return "Calculating..."
        return try {
            val lmp = LocalDate.parse(lmpDate)
            val dueDate = lmp.plus(280, DateTimeUnit.DAY)
            dueDate.toString()
        } catch (e: Exception) {
            "Please enter a valid date (YYYY-MM-DD)"
        }
    }

    data class ANCVisit(
        val week: Int,
        val date: String,
        val purpose: String,
        val expectation: String
    )

    /**
     * Generates WHO-aligned ANC visit dates based on the LMP.
     */
    fun calculateANCVisits(lmpDate: String, isKinyarwanda: Boolean = false): List<ANCVisit> {
        return try {
            val lmp = LocalDate.parse(lmpDate)
            val schedule = if (isKinyarwanda) {
                listOf(
                    8 to ("Gusura bwa mbere" to "Kwemera ko utwite, gupimwa amaraso n'ubuzima muri rusange."),
                    12 to ("Isuzumwa rya kabiri" to "Kureba uko umwana ameze n'ubuzima bwawe."),
                    20 to ("Isuzumwa ryo hagati" to "Reba imikurire y'umwana no gusuzuma ubuzima bw'umubyeyi."),
                    26 to ("Ibizamini by'isukari" to "Gusuzuma diyabeti yo mu gihe cyo gutwita no kubura amaraso."),
                    30 to ("Gukurikirana imikurire" to "Kureba aho umwana aherereye n'uko agenda akura."),
                    34 to ("Kwitegura kubyara" to "Kuganira ku mupfumbaturo wo kubyara no kumenya ibimenyetso by'ibise."),
                    36 to ("Ibizamini by'indwara" to "Ibizamini bya nyuma by'indwara zandura no kureba uko umwana aryamye."),
                    38 to ("Kwitegura kuvuka" to "Kugenzura uko umwana anyagambura no kwitegura neza kuvuka."),
                    40 to ("Isuzumwa rya nyuma" to "Gusoza gahunda yo kubyara no kuganira ku bindi bikenewe.")
                )
            } else {
                listOf(
                    8 to ("First contact" to "Confirm pregnancy, screening, and baseline health checks."),
                    12 to ("Second contact" to "Routine checkup and ultrasound."),
                    20 to ("Mid-pregnancy check" to "Fetal anomaly scan and maternal wellness review."),
                    26 to ("Glucose & Blood check" to "Screening for gestational diabetes and anemia."),
                    30 to ("Growth monitoring" to "Checking baby's position and growth progress."),
                    34 to ("Birth preparation" to "Discussing your birth plan and recognizing labor signs."),
                    36 to ("GBS Screening" to "Final infection screenings and presentation check."),
                    38 to ("Ready for labor" to "Monitoring fetal movements and readiness for delivery."),
                    40 to ("Final term review" to "Finalizing delivery plans and post-term discussion.")
                )
            }
            
            schedule.map { (week, info) ->
                val visitDate = lmp.plus(week * 7, DateTimeUnit.DAY)
                ANCVisit(week, visitDate.toString(), info.first, info.second)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    data class WeeklyInfo(
        val week: Int,
        val fruit: String,
        val fruitEmoji: String,
        val advice: String
    )

    fun getWeeklyInfo(week: Int, isKinyarwanda: Boolean = false): WeeklyInfo {
        val fruit = if (isKinyarwanda) {
            when (week) {
                in 1..3 -> "Isogi"
                in 4..5 -> "Isogi"
                in 6..7 -> "Inkeri"
                8 -> "Inkeri"
                9 -> "Akabuto"
                10 -> "Umubirizi"
                11 -> "Indimu"
                12 -> "Indimu"
                13 -> "Indimu"
                14 -> "Pome"
                15 -> "Pome"
                16 -> "Avoka"
                17 -> "Avoka"
                18 -> "Ikirayi"
                19 -> "Umwembe"
                20 -> "Umuneke"
                21 -> "Ikaroti"
                22 -> "Ipapayi"
                23 -> "Inkeri"
                24 -> "Ikigori"
                25 -> "Ishu"
                26 -> "Igitunguru"
                27 -> "Shufureri"
                28 -> "Intoryi"
                29 -> "Ibihaza"
                30 -> "Ishu"
                31 -> "Inazi"
                32 -> "Ikinyanya"
                33 -> "Inanasi"
                34 -> "Ipapayi"
                35 -> "Ipapayi"
                36 -> "Isalati"
                37 -> "Isalati"
                38 -> "Igihaza"
                in 39..42 -> "Idegede"
                else -> "Umwana wavutse!"
            }
        } else {
            when (week) {
                in 1..3 -> "Vanilla Bean"
                in 4..5 -> "Poppy Seed"
                in 6..7 -> "Blueberry"
                8 -> "Raspberry"
                9 -> "Olive"
                10 -> "Prune"
                11 -> "Lime"
                12 -> "Plum"
                13 -> "Lemon"
                14 -> "Nectarine"
                15 -> "Apple"
                16 -> "Avocado"
                17 -> "Pear"
                18 -> "Sweet Potato"
                19 -> "Mango"
                20 -> "Banana"
                21 -> "Carrot"
                22 -> "Papaya"
                23 -> "Grapefruit"
                24 -> "Ear of Corn"
                25 -> "Rutabaga"
                26 -> "Scallion"
                27 -> "Cauliflower"
                28 -> "Eggplant"
                29 -> "Butternut Squash"
                30 -> "Cabbage"
                31 -> "Coconut"
                32 -> "Squash"
                33 -> "Pineapple"
                34 -> "Cantaloupe"
                35 -> "Honeydew"
                36 -> "Romaine Lettuce"
                37 -> "Swiss Chard"
                38 -> "Pumpkin"
                in 39..42 -> "Watermelon"
                else -> "Newborn Baby!"
            }
        }

        val emoji = when (week) {
            in 1..13 -> "🌱"
            in 14..27 -> "👶"
            else -> "🧸"
        }

        val advice = if (isKinyarwanda) {
            when (week) {
                in 1..13 -> "Urugendo ruratangiye! Ibuka gufata Vitamine no kunywa amazi kenshi."
                in 14..27 -> "Igihe cyiza kigeze! Ushobora kumva umwana akunyanyagamburiramo. Tangira kuganiriza umwana wawe."
                else -> "Wenda kugera ku musozo! Ruhuka bihagije mbere y'uko umunsi mukuru ugera."
            }
        } else {
            when (week) {
                in 1..13 -> "The journey begins! Focus on prenatal vitamins and hydration."
                in 14..27 -> "Second trimester! You might feel the first kicks. Start talking to your baby."
                else -> "Almost there! Rest as much as possible before the big day."
            }
        }

        return WeeklyInfo(week, fruit, emoji, advice)
    }

    fun getBabyDevFact(week: Int, isKinyarwanda: Boolean): String = if (isKinyarwanda) {
        when(week) {
            in 1..13 -> "Umwana wawe ubu aracyari mu ntangiriro. Ingingo z'ingenzi nk'umutima n'ubwonko biri gutangira gukura. Mu mpera z'iki gihe, umwana azaba afite amaguru, amaboko n'intoki!"
            in 14..27 -> "Umwana wawe ubu ashobora kumva gutera k'umutima wawe n'ijwi ryawe. Amaso ye ashobora gufunguka no gufunga, kandi ari gutangira kwimenyereza guhumeka."
            else -> "Umwana wawe ari kwiyongera ibiro vuba cyane kugira ngo yitegure kuvuka. Ubwonko bwe bwakuriye rwose, kandi ari kwihindukiza ategura umutwe hasi."
        }
    } else {
        when(week) {
            in 1..13 -> "Your baby is currently an embryo. Major organs like the heart and brain are starting to form. By the end of this trimester, the baby will have all its limbs and fingers!"
            in 14..27 -> "Your baby can now hear your heartbeat and voice. Their eyes can open and close, and they are starting to practice breathing by inhaling amniotic fluid."
            else -> "Your baby is gaining weight rapidly now to prepare for life outside the womb. Their brain is fully developed, and they are moving into the head-down position."
        }
    }

    fun getFullDevFact(week: Int, isKinyarwanda: Boolean): String = if (isKinyarwanda) {
        when(week) {
            in 1..13 -> "Muri iki gihe cya mbere, umwana wawe ava ku kanyangingo kamwe akaba umwana ukurura neza. Uruti rw'umugongo n'ubwonko birakura, kandi umutima muto utangira gutera. Nubwo utarabyumva, ubu ari kwinyagambura!"
            in 14..27 -> "Iki nicyo gihe cyiza cyane. Umwana wawe ari gukura kandi afite uturemangingo tw'intoki twihariye. Ashobora no gukora ibimenyetso mu maso. Kumva kwe biratyaye cyane ku buryo ashobora gusimbuka iyo yumvise urusaku hanze."
            else -> "Umwana wawe ahugiye mu gushyiraho ibinure kugira ngo azagume ashyushye nyuma yo kuvuka. Ibihaha bye biri gukora neza cyane. Ashobora kuba ari kurota ubu mu gihe ari gusinzira!"
        }
    } else {
        when(week) {
            in 1..13 -> "During this first trimester, your baby goes from a single cell to a fully formed fetus. The neural tube (which becomes the brain and spinal cord) develops, and the tiny heart starts beating. Even though you can't feel it yet, they are moving their tiny limbs!"
            in 14..27 -> "This is the 'golden period'. Your baby is developing their unique fingerprints and can make facial expressions like squinting and frowning. Their hearing is sharp enough that they might jump at loud noises outside the womb."
            else -> "Your baby is busy packing on fat to stay warm after birth. Their lungs are producing surfactant, a substance that helps the air sacs in the lungs stay open. They are likely dreaming now during their sleep cycles!"
        }
    }

    fun getBodyChanges(week: Int, isKinyarwanda: Boolean): String = if (isKinyarwanda) {
        when(week) {
            in 1..13 -> "Ushobora kumererwa nabi, kugira isesemi, no kujya mu bwiherero kenshi kubera imihindukire y'imisemburo mu mubiri. Amabere yawe ashobora kumva aremereye kuko ari kwitegura gukora amashereka."
            in 14..27 -> "Isesemi ya mu gitondo ikunze kugabanuka, ugasimburwa n'ingufu nyinshi. Uzatangira kugaragara ko utwite uko nyababyeyi igenda ikura. Ushobora kumva umwana anyagambura bwa mbere."
            else -> "Ushobora kumva unanirwa guhumeka neza kuko nyababyeyi iba yegereye agatuza. Kubabara umugongo no kubyimba ibirenge birasanzwe. Ushobora kumva uturimo tw'ibise bwa mbere nk'imyitozo yo kubyara."
        }
    } else {
        when(week) {
            in 1..13 -> "You may experience fatigue, morning sickness, and frequent urination as your body ramps up hormone production (hCG and progesterone). Your breasts might feel tender as they prepare for milk production."
            in 14..27 -> "Morning sickness usually fades, replaced by increased energy. You'll start to show a 'baby bump' as your uterus grows. You might feel the first 'quickening'—tiny kicks that feel like butterflies."
            else -> "You might feel short of breath as your uterus pushes against your diaphragm. Backaches and swelling (edema) in the ankles are common. You may experience Braxton Hicks contractions as your body 'practices' for labor."
        }
    }

    fun getNutritionTip(week: Int, isKinyarwanda: Boolean): String = if (isKinyarwanda) {
        when(week) {
            in 1..13 -> "Ibuka gufata 'Acide folique' na Vitamine B6 kugira ngo bifashe mu gukura kw'umwana no kugabanya isesemi. Nywa amazi menshi kuko amaraso ari kwiyongera mu mubiri."
            in 14..27 -> "Ongerera ibiryo birimo ubutare (Iron) na Vitamine C. Amaraso yawe ari kwiyongera cyane ubu, kandi ubutare bufasha kwirinda kubura amaraso. Imyunyu ngugu nka Manyeziyumu yagufasha mu kuribwa n'imitsi."
            else -> "Ibiryo birimo 'Omega-3' ni ingenzi cyane ubu ku bwoko bw'umwana wawe. Komeza gufata ibirimo 'calcium' kugira ngo amagufwa yawe akomere kuko umwana ari kuyivana mu mubiri wawe."
        }
    } else {
        when(week) {
            in 1..13 -> "Focus on Folic Acid and Vitamin B6 to help with early development and morning sickness. Stay hydrated to help with the increased blood volume."
            in 14..27 -> "Increase Iron and Vitamin C intake. Your blood volume is expanding significantly now, and iron helps prevent anemia. Magnesium can help with leg cramps."
            else -> "Omega-3 fatty acids (DHA) are vital now for your baby's final stage of brain development. Continue with calcium to keep your bones strong as the baby takes what it needs."
        }
    }
}
