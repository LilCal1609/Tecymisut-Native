package com.tecymisut.player.data

import com.tecymisut.player.model.LyricLine
import java.text.Normalizer

enum class CodeTokenKind {
    KEYWORD,
    FUNCTION,
    VARIABLE,
    STRING,
    COMMENT,
    PUNCT,
    BRACKET,
}

data class CodeToken(
    val text: String,
    val kind: CodeTokenKind,
)

data class CodingLyricRow(
    val lineNumber: Int,
    val indentLevel: Int,
    val tokens: List<CodeToken>,
    val plainLength: Int,
    val hasWarnSquiggle: Boolean = false,
    val inlineHint: String? = null,
)

data class CodingLyricsDoc(
    val fileName: String,
    val secondaryTab: String,
    val folderName: String,
    val fnName: String,
    val headerTokens: List<CodeToken>,
    val rows: List<CodingLyricRow>,
    val closingLineNumber: Int,
)

/**
 * Biến lời bài hát thành file TypeScript phong cách VS Code (gõ theo nhịp lời).
 * Giữ nguyên toàn bộ từ & dấu tiếng Việt để vừa có vibe lập trình vừa đọc/hát theo dễ dàng.
 */
object CodingLyricsFormatter {
    private val ADLIB_PREFIXES = setOf(
        "oh", "ooh", "oooh", "ah", "aah", "uh", "uhh", "woah", "whoa", "yeah", "yea",
        "hey", "la", "na", "da", "hmm", "mm", "mmm", "o", "a", "ơ", "à", "ừ", "ồ", "ô",
    )

    private fun isLatinChar(ch: Char): Boolean {
        val c = ch.code
        return c <= 0x024F || c in 0x1E00..0x1EFF
    }

    private fun hasNonLatinLetters(raw: String): Boolean = raw.any { it.isLetter() && !isLatinChar(it) }

    fun format(trackTitle: String, trackArtist: String, lines: List<LyricLine>): CodingLyricsDoc {
        val cleanTitle = trackTitle.substringBefore("|").substringBefore("｜").trim().ifBlank { "lyrics" }
        val cleanArtist = trackArtist
            .replace(" - Topic", "", ignoreCase = true)
            .split(",", "&", "·", "•")
            .firstOrNull()
            ?.trim()
            .orEmpty()
            .ifBlank { "tecymisut" }

        val fnName = toAsciiCamel(cleanTitle, fallback = "playTrack", maxLen = 20)
        val fileName = "${fnName}.ts"
        val artistIdent = toAsciiCamel(cleanArtist, fallback = "you", maxLen = 14)
        val secondaryTab = "${artistIdent}.ts"

        val headerTokens = listOf(
            CodeToken("async function ", CodeTokenKind.KEYWORD),
            CodeToken(fnName, CodeTokenKind.FUNCTION),
            CodeToken("(", CodeTokenKind.BRACKET),
            CodeToken(artistIdent, CodeTokenKind.VARIABLE),
            CodeToken(") ", CodeTokenKind.BRACKET),
            CodeToken("{", CodeTokenKind.BRACKET),
        )

        var inBlock = false
        var blockLines = 0
        val rows = ArrayList<CodingLyricRow>(lines.size)

        lines.forEachIndexed { idx, line ->
            val raw = line.text.replace(Regex("\\s+"), " ").trim()
            val words = raw.split(" ").filter { it.isNotBlank() }
            val lineNum = idx + 2
            val isComment = isAdlibOrComment(raw, words)
            val isNonLatin = hasNonLatinLetters(raw)

            val tokens: List<CodeToken>
            val indent: Int
            var warn = false
            var hint: String? = null

            if (isComment) {
                indent = if (inBlock) 2 else 1
                tokens = listOf(CodeToken("// $raw", CodeTokenKind.COMMENT))
            } else if (isNonLatin || words.size < 3) {
                val pattern = idx % 4
                if (pattern == 0 && !inBlock) {
                    indent = 1
                    tokens = listOf(
                        CodeToken("if ", CodeTokenKind.KEYWORD),
                        CodeToken("(", CodeTokenKind.BRACKET),
                        CodeToken("feel", CodeTokenKind.FUNCTION),
                        CodeToken("(", CodeTokenKind.BRACKET),
                        CodeToken("\"${escapeStr(raw)}\"", CodeTokenKind.STRING),
                        CodeToken(")) ", CodeTokenKind.BRACKET),
                        CodeToken("{", CodeTokenKind.BRACKET),
                    )
                    inBlock = true
                    blockLines = 0
                } else if (inBlock && (blockLines >= 2 || pattern == 3)) {
                    indent = 2
                    tokens = listOf(
                        CodeToken("return ", CodeTokenKind.KEYWORD),
                        CodeToken("play", CodeTokenKind.FUNCTION),
                        CodeToken("(", CodeTokenKind.BRACKET),
                        CodeToken("\"${escapeStr(raw)}\"", CodeTokenKind.STRING),
                        CodeToken(");", CodeTokenKind.BRACKET),
                    )
                    inBlock = false
                    blockLines = 0
                } else {
                    indent = if (inBlock) 2 else 1
                    val kw = if (pattern == 1) "await " else ""
                    val verb = if (pattern == 1) "sing" else "echo"
                    tokens = buildList {
                        if (kw.isNotEmpty()) add(CodeToken(kw, CodeTokenKind.KEYWORD))
                        add(CodeToken(verb, CodeTokenKind.FUNCTION))
                        add(CodeToken("(", CodeTokenKind.BRACKET))
                        add(CodeToken("\"${escapeStr(raw)}\"", CodeTokenKind.STRING))
                        add(CodeToken(");", CodeTokenKind.BRACKET))
                    }
                    if (inBlock) blockLines++
                }
            } else {
                // Latin (English & Vietnamese): giữ nguyên dấu tiếng Việt trong identifier + string
                val pattern = idx % 6
                val splitAt = when {
                    words.size <= 3 -> 1
                    words.size <= 5 -> 2
                    else -> 3
                }
                val headWords = words.take(splitAt)
                val tailText = words.drop(splitAt).joinToString(" ")

                if (!inBlock && (pattern == 2 || raw.lowercase().startsWith("if ") || raw.lowercase().startsWith("nếu "))) {
                    val fnIdent = toReadableCamel(headWords)
                    indent = 1
                    tokens = listOf(
                        CodeToken("if ", CodeTokenKind.KEYWORD),
                        CodeToken("(", CodeTokenKind.BRACKET),
                        CodeToken(fnIdent, CodeTokenKind.FUNCTION),
                        CodeToken("(", CodeTokenKind.BRACKET),
                        CodeToken("\"${escapeStr(tailText)}\"", CodeTokenKind.STRING),
                        CodeToken(")) ", CodeTokenKind.BRACKET),
                        CodeToken("{", CodeTokenKind.BRACKET),
                    )
                    inBlock = true
                    blockLines = 0
                } else if (inBlock && (blockLines >= 2 || pattern == 5)) {
                    val fnIdent = toReadableCamel(headWords)
                    indent = 2
                    tokens = listOf(
                        CodeToken("return ", CodeTokenKind.KEYWORD),
                        CodeToken(fnIdent, CodeTokenKind.VARIABLE),
                        CodeToken("(", CodeTokenKind.BRACKET),
                        CodeToken("\"${escapeStr(tailText)}\"", CodeTokenKind.STRING),
                        CodeToken(");", CodeTokenKind.BRACKET),
                    )
                    inBlock = false
                    blockLines = 0
                } else if (headWords.size >= 2 && pattern % 2 == 0) {
                    val objIdent = toReadableCamel(headWords.take(1))
                    val methodIdent = toReadableCamel(headWords.drop(1))
                    indent = if (inBlock) 2 else 1
                    warn = (idx % 7 == 3)
                    hint = if (warn) "! feels" else null
                    tokens = listOf(
                        CodeToken(objIdent, CodeTokenKind.VARIABLE),
                        CodeToken(".", CodeTokenKind.PUNCT),
                        CodeToken(methodIdent, CodeTokenKind.FUNCTION),
                        CodeToken("(", CodeTokenKind.BRACKET),
                        CodeToken("\"${escapeStr(tailText)}\"", CodeTokenKind.STRING),
                        CodeToken(");", CodeTokenKind.BRACKET),
                    )
                    if (inBlock) blockLines++
                } else if (headWords.size >= 2 && pattern == 3) {
                    val outerFn = toReadableCamel(headWords.take(1))
                    val innerVar = toReadableCamel(headWords.drop(1))
                    indent = if (inBlock) 2 else 1
                    tokens = listOf(
                        CodeToken(outerFn, CodeTokenKind.FUNCTION),
                        CodeToken("(", CodeTokenKind.BRACKET),
                        CodeToken(innerVar, CodeTokenKind.VARIABLE),
                        CodeToken("(", CodeTokenKind.BRACKET),
                        CodeToken("\"${escapeStr(tailText)}\"", CodeTokenKind.STRING),
                        CodeToken("));", CodeTokenKind.BRACKET),
                    )
                    if (inBlock) blockLines++
                } else {
                    val varIdent = toReadableCamel(headWords)
                    indent = if (inBlock) 2 else 1
                    tokens = if (pattern == 1) {
                        listOf(
                            CodeToken("await ", CodeTokenKind.KEYWORD),
                            CodeToken(varIdent, CodeTokenKind.FUNCTION),
                            CodeToken("(", CodeTokenKind.BRACKET),
                            CodeToken("\"${escapeStr(tailText)}\"", CodeTokenKind.STRING),
                            CodeToken(");", CodeTokenKind.BRACKET),
                        )
                    } else {
                        listOf(
                            CodeToken("const ", CodeTokenKind.KEYWORD),
                            CodeToken(varIdent, CodeTokenKind.VARIABLE),
                            CodeToken(" = ", CodeTokenKind.PUNCT),
                            CodeToken("\"${escapeStr(tailText)}\"", CodeTokenKind.STRING),
                            CodeToken(";", CodeTokenKind.PUNCT),
                        )
                    }
                    if (inBlock) blockLines++
                }
            }

            val totalLen = tokens.sumOf { it.text.length }
            rows += CodingLyricRow(
                lineNumber = lineNum,
                indentLevel = indent,
                tokens = tokens,
                plainLength = totalLen,
                hasWarnSquiggle = warn,
                inlineHint = hint,
            )
        }

        return CodingLyricsDoc(
            fileName = fileName,
            secondaryTab = secondaryTab,
            folderName = "src",
            fnName = fnName,
            headerTokens = headerTokens,
            rows = rows,
            closingLineNumber = lines.size + 2,
        )
    }

    private fun isAdlibOrComment(raw: String, words: List<String>): Boolean {
        if (raw.isBlank()) return true
        if ((raw.startsWith("(") && raw.endsWith(")")) || (raw.startsWith("[") && raw.endsWith("]"))) return true
        if (raw.contains("♪") || raw.contains("♫")) return true
        val firstClean = words.firstOrNull()?.lowercase()?.filter { it.isLetter() }.orEmpty()
        if (words.size <= 2 && (firstClean in ADLIB_PREFIXES || raw.endsWith("..."))) return true
        return false
    }

    private fun escapeStr(s: String): String = s.replace("\\", "").replace("\"", "'")

    private fun toReadableCamel(words: List<String>): String {
        val cleaned = words.mapNotNull { w ->
            val c = w.filter { it.isLetterOrDigit() }
            c.takeIf { it.isNotEmpty() }
        }
        if (cleaned.isEmpty()) return "line"
        return buildString {
            cleaned.forEachIndexed { idx, part ->
                val lower = part.lowercase()
                if (idx == 0) {
                    append(lower)
                } else {
                    append(lower.replaceFirstChar { it.titlecase() })
                }
            }
        }
    }

    private fun toAsciiCamel(input: String, fallback: String, maxLen: Int): String {
        val folded = Normalizer.normalize(input, Normalizer.Form.NFD)
            .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
            .replace('đ', 'd').replace('Đ', 'D')
            .map { if (it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9') it else ' ' }
            .joinToString("")
            .trim()
        val parts = folded.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (parts.isEmpty()) return fallback
        val joined = buildString {
            parts.forEachIndexed { idx, p ->
                val low = p.lowercase()
                if (idx == 0) append(low)
                else append(low.replaceFirstChar { it.uppercaseChar() })
            }
        }.let { s -> if (s.first().isDigit()) "t$s" else s }
        return joined.take(maxLen).ifBlank { fallback }
    }
}
