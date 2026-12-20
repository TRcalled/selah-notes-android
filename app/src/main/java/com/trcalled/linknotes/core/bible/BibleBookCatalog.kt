package com.trcalled.linknotes.core.bible

data class BibleBook(
    val canonicalEnglish: String,
    val tagalogName: String,
    val blbCode: String,
    val englishAliases: List<String>,
    val tagalogAliases: List<String>
)

/**
 * Complete 66-book bilingual (English + Tagalog) catalog with accurate 3-letter
 * Blue Letter Bible (BLB) URL codes.
 */
object BibleBookCatalog {

    val books: List<BibleBook> = listOf(
        // Old Testament
        BibleBook("Genesis", "Genesis", "gen", listOf("genesis", "gen", "ge", "gn"), listOf("henesis", "hen")),
        BibleBook("Exodus", "Exodo", "exo", listOf("exodus", "exod", "exo", "ex"), listOf("exodo")),
        BibleBook("Leviticus", "Levitico", "lev", listOf("leviticus", "lev", "le", "lv"), listOf("levitico")),
        BibleBook("Numbers", "Mga Bilang", "num", listOf("numbers", "num", "nu", "nm", "nb"), listOf("mga bilang", "bilang", "bil")),
        BibleBook("Deuteronomy", "Deuteronomio", "deu", listOf("deuteronomy", "deut", "deu", "dt"), listOf("deuteronomio")),
        BibleBook("Joshua", "Josue", "jos", listOf("joshua", "josh", "jos", "jsh"), listOf("josue")),
        BibleBook("Judges", "Mga Hukom", "jdg", listOf("judges", "judg", "jdg", "jg", "jdgs"), listOf("mga hukom", "hukom", "huk")),
        BibleBook("Ruth", "Ruth", "rth", listOf("ruth", "rth", "ru"), listOf("rut")),
        BibleBook("1 Samuel", "1 Samuel", "1sa", listOf("1 samuel", "1 sam", "1 sa", "1sa", "1sam", "i samuel", "i sam"), listOf("1 sam")),
        BibleBook("2 Samuel", "2 Samuel", "2sa", listOf("2 samuel", "2 sam", "2 sa", "2sa", "2sam", "ii samuel", "ii sam"), listOf("2 sam")),
        BibleBook("1 Kings", "1 Mga Hari", "1ki", listOf("1 kings", "1 kgs", "1 ki", "1ki", "1kgs", "i kings"), listOf("1 mga hari", "1 hari")),
        BibleBook("2 Kings", "2 Mga Hari", "2ki", listOf("2 kings", "2 kgs", "2 ki", "2ki", "2kgs", "ii kings"), listOf("2 mga hari", "2 hari")),
        BibleBook("1 Chronicles", "1 Mga Cronica", "1ch", listOf("1 chronicles", "1 chron", "1 chr", "1 ch", "1ch", "1chr"), listOf("1 mga cronica", "1 cronica", "1 cro")),
        BibleBook("2 Chronicles", "2 Mga Cronica", "2ch", listOf("2 chronicles", "2 chron", "2 chr", "2 ch", "2ch", "2chr"), listOf("2 mga cronica", "2 cronica", "2 cro")),
        BibleBook("Ezra", "Ezra", "ezr", listOf("ezra", "ezr", "ez"), listOf("esdras")),
        BibleBook("Nehemiah", "Nehemias", "neh", listOf("nehemiah", "neh", "ne"), listOf("nehemias")),
        BibleBook("Esther", "Esther", "est", listOf("esther", "est", "esth", "es"), listOf("ester")),
        BibleBook("Job", "Job", "job", listOf("job", "jb"), listOf("job")),
        BibleBook("Psalms", "Awit", "psa", listOf("psalms", "psalm", "psa", "psm", "pss", "ps"), listOf("mga awit", "awit", "aw")),
        BibleBook("Proverbs", "Kawikaan", "pro", listOf("proverbs", "proverb", "prov", "pro", "prv", "pr"), listOf("mga kawikaan", "kawikaan", "kaw")),
        BibleBook("Ecclesiastes", "Mangangaral", "ecc", listOf("ecclesiastes", "eccles", "eccl", "ecc", "ec"), listOf("mangangaral", "ecclesiastes", "eclesiastes", "man")),
        BibleBook("Song of Solomon", "Awit ng mga Awit", "sng", listOf("song of solomon", "song of songs", "songs", "song", "sos", "sng", "so"), listOf("awit ng mga awit", "awit ni solomon")),
        BibleBook("Isaiah", "Isaias", "isa", listOf("isaiah", "isa", "is"), listOf("isaias")),
        BibleBook("Jeremiah", "Jeremias", "jer", listOf("jeremiah", "jer", "je", "jr"), listOf("jeremias")),
        BibleBook("Lamentations", "Mga Panaghoy", "lam", listOf("lamentations", "lam", "la"), listOf("mga panaghoy", "panaghoy", "pan")),
        BibleBook("Ezekiel", "Ezekiel", "eze", listOf("ezekiel", "ezek", "eze", "ezk"), listOf("ezekiel")),
        BibleBook("Daniel", "Daniel", "dan", listOf("daniel", "dan", "da", "dn"), listOf("daniel")),
        BibleBook("Hosea", "Oseas", "hos", listOf("hosea", "hos", "ho"), listOf("oseas")),
        BibleBook("Joel", "Joel", "joe", listOf("joel", "joe", "jl"), listOf("joel")),
        BibleBook("Amos", "Amos", "amo", listOf("amos", "amo", "am"), listOf("amos")),
        BibleBook("Obadiah", "Obadias", "oba", listOf("obadiah", "obad", "oba", "ob"), listOf("obadias")),
        BibleBook("Jonah", "Jonas", "jon", listOf("jonah", "jon", "jnh"), listOf("jonas")),
        BibleBook("Micah", "Mikas", "mic", listOf("micah", "mic", "mc"), listOf("mikas")),
        BibleBook("Nahum", "Nahum", "nah", listOf("nahum", "nah", "na"), listOf("nahum")),
        BibleBook("Habakkuk", "Habacuc", "hab", listOf("habakkuk", "hab", "hb"), listOf("habacuc")),
        BibleBook("Zephaniah", "Zefanias", "zep", listOf("zephaniah", "zeph", "zep", "zp"), listOf("zefanias", "sefanias")),
        BibleBook("Haggai", "Hagai", "hag", listOf("haggai", "hag", "hg"), listOf("hagai")),
        BibleBook("Zechariah", "Zacarias", "zec", listOf("zechariah", "zech", "zec", "zc"), listOf("zacarias")),
        BibleBook("Malachi", "Malakias", "mal", listOf("malachi", "mal", "ml"), listOf("malakias")),
        // New Testament
        BibleBook("Matthew", "Mateo", "mat", listOf("matthew", "matt", "mat", "mt"), listOf("mateo", "mat")),
        BibleBook("Mark", "Marcos", "mar", listOf("mark", "mar", "mrk", "mk", "mr"), listOf("marcos", "mc")),
        BibleBook("Luke", "Lucas", "luk", listOf("luke", "luk", "lk"), listOf("lucas", "lc")),
        BibleBook("John", "Juan", "jhn", listOf("john", "jhn", "jn"), listOf("juan", "jn")),
        BibleBook("Acts", "Gawa", "act", listOf("acts", "act", "ac"), listOf("mga gawa", "gawa", "gw")),
        BibleBook("Romans", "Roma", "rom", listOf("romans", "rom", "ro", "rm"), listOf("mga taga-roma", "taga-roma", "roma", "rom")),
        BibleBook("1 Corinthians", "1 Corinto", "1co", listOf("1 corinthians", "1 cor", "1 co", "1co", "1cor", "i corinthians", "i cor"), listOf("1 mga taga-corinto", "1 corinto", "1 cor")),
        BibleBook("2 Corinthians", "2 Corinto", "2co", listOf("2 corinthians", "2 cor", "2 co", "2co", "2cor", "ii corinthians", "ii cor"), listOf("2 mga taga-corinto", "2 corinto", "2 cor")),
        BibleBook("Galatians", "Galacia", "gal", listOf("galatians", "gal", "ga"), listOf("mga taga-galacia", "galacia", "gal")),
        BibleBook("Ephesians", "Efeso", "eph", listOf("ephesians", "eph", "ephes"), listOf("mga taga-efeso", "efeso", "ef")),
        BibleBook("Philippians", "Filipos", "phi", listOf("philippians", "phil", "php", "phi", "pp"), listOf("mga taga-filipos", "filipos", "fil")),
        BibleBook("Colossians", "Colosas", "col", listOf("colossians", "col", "co"), listOf("mga taga-colosas", "colosas", "col")),
        BibleBook("1 Thessalonians", "1 Tesalonica", "1th", listOf("1 thessalonians", "1 thess", "1 thes", "1 th", "1th", "1thess"), listOf("1 mga taga-tesalonica", "1 tesalonica", "1 tes")),
        BibleBook("2 Thessalonians", "2 Tesalonica", "2th", listOf("2 thessalonians", "2 thess", "2 thes", "2 th", "2th", "2thess"), listOf("2 mga taga-tesalonica", "2 tesalonica", "2 tes")),
        BibleBook("1 Timothy", "1 Timoteo", "1ti", listOf("1 timothy", "1 tim", "1 ti", "1ti", "1tim"), listOf("1 timoteo", "1 tim")),
        BibleBook("2 Timothy", "2 Timoteo", "2ti", listOf("2 timothy", "2 tim", "2 ti", "2ti", "2tim"), listOf("2 timoteo", "2 tim")),
        BibleBook("Titus", "Tito", "tit", listOf("titus", "tit", "ti"), listOf("tito")),
        BibleBook("Philemon", "Filemon", "phm", listOf("philemon", "philem", "phm", "pm"), listOf("filemon", "flm")),
        BibleBook("Hebrews", "Hebreo", "heb", listOf("hebrews", "heb", "he"), listOf("mga hebreo", "hebreo", "heb")),
        BibleBook("James", "Santiago", "jas", listOf("james", "jas", "jm"), listOf("santiago", "san", "stg")),
        BibleBook("1 Peter", "1 Pedro", "1pe", listOf("1 peter", "1 pet", "1 pe", "1pe", "1pet", "1pt"), listOf("1 pedro", "1 ped")),
        BibleBook("2 Peter", "2 Pedro", "2pe", listOf("2 peter", "2 pet", "2 pe", "2pe", "2pet", "2pt"), listOf("2 pedro", "2 ped")),
        BibleBook("1 John", "1 Juan", "1jo", listOf("1 john", "1 jhn", "1 jn", "1jn", "1jo"), listOf("1 juan")),
        BibleBook("2 John", "2 Juan", "2jo", listOf("2 john", "2 jhn", "2 jn", "2jn", "2jo"), listOf("2 juan")),
        BibleBook("3 John", "3 Juan", "3jo", listOf("3 john", "3 jhn", "3 jn", "3jn", "3jo"), listOf("3 juan")),
        BibleBook("Jude", "Judas", "jde", listOf("jude", "jde", "jud", "jd"), listOf("judas")),
        BibleBook("Revelation", "Pahayag", "rev", listOf("revelation", "revelations", "rev", "re", "rv"), listOf("pahayag", "pah", "apocalipsis"))
    )

    data class AliasEntry(
        val alias: String,
        val book: BibleBook,
        val isTagalog: Boolean
    )

    /**
     * Flattened lookup sorted longest-first so multi-word and numbered books
     * (e.g., "1 Corinthians", "Awit ng mga Awit", "1 Juan") match before shorter prefixes.
     */
    val sortedAliases: List<AliasEntry> = buildList {
        books.forEach { book ->
            // Prefer exact Tagalog canonical/unique aliases first so "juan" or "awit" keeps Tagalog display name.
            book.tagalogAliases.forEach { alias ->
                val isUniqueTagalog = book.englishAliases.none { it.equals(alias, ignoreCase = true) }
                add(AliasEntry(alias.lowercase(), book, isTagalog = isUniqueTagalog))
            }
            book.englishAliases.forEach { alias ->
                add(AliasEntry(alias.lowercase(), book, isTagalog = false))
            }
        }
    }
        .groupBy { it.alias }
        .map { (_, entries) ->
            entries.firstOrNull { !it.isTagalog } ?: entries.first()
        }
        .let { unique ->
            // Re-resolve overlaps where Tagalog-unique name should still flag isTagalog = true.
            val tagalogSet = books.flatMap { book ->
                book.tagalogAliases
                    .filter { tl -> book.englishAliases.none { en -> en.equals(tl, ignoreCase = true) } }
                    .map { it.lowercase() }
            }.toSet()
            unique.map { entry ->
                if (entry.alias in tagalogSet) entry.copy(isTagalog = true) else entry
            }
        }
        .sortedByDescending { it.alias.length }

    private val aliasMap: Map<String, AliasEntry> = sortedAliases.associateBy { it.alias }

    fun findAlias(rawAlias: String): AliasEntry? {
        val cleaned = rawAlias
            .trim()
            .lowercase()
            .replace(".", "")
            .replace(Regex("\\s+"), " ")
        return aliasMap[cleaned]
    }

    fun findByCanonicalName(name: String): BibleBook? {
        return books.firstOrNull {
            it.canonicalEnglish.equals(name, ignoreCase = true) ||
                it.tagalogName.equals(name, ignoreCase = true)
        }
    }
}
