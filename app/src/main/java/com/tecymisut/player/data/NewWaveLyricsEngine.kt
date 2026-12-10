package com.tecymisut.player.data

import com.tecymisut.player.model.LyricLine
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/**
 * Kho lời New Wave tuyển chọn (lấy từ bình luận & mô tả YouTube gốc) + bộ tự động trích xuất
 * và canh nhịp lời từ bình luận/mô tả YouTube khi LRCLIB chưa có bản synced.
 */
object NewWaveLyricsEngine {
    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    private val LYRIC_HEADER_RE = Regex(
        "^\\s*(?:[▶►•*\\-—~]+\\s*)?(?:lyrics?|lời(?:\\s+bài\\s+hát)?)\\s*[:：\\-]?\\s*$",
        RegexOption.IGNORE_CASE,
    )
    private val INLINE_TIMESTAMP_RE = Regex("^\\s*(?:\\[)?(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?(?:])?\\s*[-–|:]?\\s*(.+)$")
    private val SECTION_TAG_RE = Regex(
        "^\\s*[\\[(\\{]?\\s*(?:intro|outro|verse|chorus|pre-?chorus|hook|bridge|ver|điệp khúc|melody|rap|x\\d+)[^\\])\\}]*[\\])\\}]?\\s*:?\\s*$",
        RegexOption.IGNORE_CASE,
    )
    private val CREDIT_NOISE_RE = Regex(
        "(?i)(?:https?://|www\\.|@\\w+|©|\\(c\\)|copyright|do not reup|theo dõi|contact|booking|facebook|instagram|tiktok|spotify|soundcloud|stream\\s*:|prod\\.?\\s*by|produce\\s*by|producer\\s*:|mix(?:ing)?\\s*(?:&|and)?\\s*master|mastering\\s*by|director\\s*:|camera|editor|colorist|artwork|compose\\s*by|video\\s*by|writer\\s*:|vocal\\s*artist|===)"
    )
    private val MULTI_HASHTAG_RE = Regex("(?:^|\\s)#\\S+\\s+#\\S+")

    private data class CuratedSong(
        val videoIds: Set<String>,
        val titleKeys: List<String>,
        val artistKeys: List<String>,
        val defaultDurSec: Int,
        val introSec: Int,
        val outroSec: Int,
        val rawLyrics: String,
    )

    private val CURATED_SONGS: List<CuratedSong> = listOf(
        CuratedSong(
            videoIds = setOf("KR-N6YTciKc"),
            titleKeys = listOf("in another life", "kitty im sorry"),
            artistKeys = listOf("lil liem", "kiddi"),
            defaultDurSec = 207,
            introSec = 14,
            outroSec = 12,
            rawLyrics = """
Anh đã phải cố để quên đi tình cảm ngày hôm ấy
Cô đơn kia anh lại viết vào trang giấy
Anh bỏ quên bản thân anh bên trong đấy

Em nói em không muốn yêu nên là quên đi anh nhé
Anh chẳng hiểu sao em quay đi nhanh thế
Anh nghĩ em không muốn anh ở ngay kế

She said I love KIDDI
I just want to hear your voice my sweetie
Yeah my heart em lấy đi
Sâu trong đôi mắt anh baby em nghĩ gì?

Nhắm đôi mắt để thấy em đi
Cô ấy nói nhắm mắt để thấy em đi
Nhưng có ai đã đến và cướp em đi
Shawty anh cũng đâu muốn phải chia ly

Em nói sâu trong em anh thấy được gì?
Bae anh cũng chẳng nhìn thấy được gì
Cơ hội thật tuyệt để thấy em đi
Giọt mưa rơi xuống làm ướt đôi mi

Anh đã phải cố để quên đi tình cảm ngày hôm ấy
Cô đơn kia anh lại viết vào trang giấy
Anh bỏ quên bản thân anh bên trong đấy

Em nói em không muốn yêu nên là quên đi anh nhé
Anh chẳng hiểu sao em quay đi nhanh thế
Anh nghĩ em không muốn anh ở ngay kế

She said I love KIDDI
I just want to hear your voice my sweetie
Yeah my heart em lấy đi
Sâu trong đôi mắt anh baby em nghĩ gì?

Yeah
Nhìn vào sâu trong đôi mắt anh baby ơi em nghĩ gì?
Tại sao em lại bước đi khiến con tim anh lại nghĩ suy?
Vì anh không giỏi nói yêu nên em rất ghét người như mình
Em vẫn quay lưng đi về phía kia mặc cho anh mong cầu
Em, em, em ở lại đây (ở lại đây)
Sao em lại xa rồi (sao em lại xa rồi)
Em, em nói em xin lỗi (em nói em xin lỗi)
Em nói em xin lỗi

Kitty, I'm sorry
Anh đã bảo nỗi nhớ biến đi
Dù em ở phía đâu
Thì sẽ mãi có anh ở phía sau
Em có thể ra đi
Hoặc ở lại vì có nhau
Anh biết đó cũng chỉ là cảm xúc của em mà
Anh biết sau tất cả ta là người nhà

Nên anh không giận em đâu
Anh nguyện trò chuyện đêm thâu
Anh muốn gặp nàng nhiều hơn vì chỉ muốn được nhìn thấy nàng được thêm lâu
Hy vọng thời gian đừng trôi mau
Mình vẫn nói chuyện dù chỉ vài ba câu
Mong em đừng gây đớn đau
Anh cũng đã chịu đớn đau quá nhiều rồi

Đau, yeah
Đau, yeah
Đau, yeah
So I'm fucking đau, yeah
Đau, yeah
Đau, yeah
I'm so fucking đau, yeah
Đau, yeah
Đau, yeah
I'm so fucking đau, yeah
Đau, yeah
Đau, yeah
            """.trimIndent(),
        ),
        CuratedSong(
            videoIds = setOf("M1BSlH9Prvc"),
            titleKeys = listOf("i knew"),
            artistKeys = listOf("lil liem"),
            defaultDurSec = 147,
            introSec = 13,
            outroSec = 11,
            rawLyrics = """
burnin' in my mind
em đang yêu ai
sao buông câu chia tay
em chẳng yêu thương ai

em bảo là em muốn quay trở lại về tuổi thanh xuân
em không muốn bản thân bám víu vào những trạng thái mông lung
anh hỏi em suy nghĩ vạn lần là em yêu anh là đúng ?
em bảo anh ơi đừng suy nghĩ nhiều mà, đừng suy nghĩ lung tung

em hỏi anh đang ở chốn nào? anh có biết đâu
vô vàn câu hỏi, tại sao ta đánh mất nhau
nếu mà ngay từ không yêu tại sao lại đến với nhau
em ơi đừng đùa nghịch anh mà trái tim của anh cũng biết đau

quên đi tất cả, anh cho cuộc đời hối hả
anh đang sống cho tương lai, để bản thân không vất vả

quên đi ngày tháng anh và em tay nắm tay
bụi tháng 8 gió khẽ bay, tình yêu năm ấy đắm say

anh chỉ biết ngày hôm đó anh yêu rất nhiều và xém nữa đã để cho con tim của mình ở lại
trông thật khờ dại, như kẻ lãng du đi tìm tình
trông thật thảm hại

burnin' in my mind
em đang yêu ai
sao buông câu chia tay
em chẳng yêu thương ai

cô ấy gọi, cô ấy nói: cô ấy nhớ tao
cô ấy lộng lẫy, cô ấy đẹp như là ánh sao
cô ấy nói rằng em thật sự rất là nhớ anh
oh fuck that shit, tao tỉnh dậy từ trong giấc mơ
            """.trimIndent(),
        ),
        CuratedSong(
            videoIds = setOf("idrRk4Kzcjo", "PBXUtMTSbcI"),
            titleKeys = listOf("mong huyen"),
            artistKeys = listOf("eren"),
            defaultDurSec = 188,
            introSec = 18,
            outroSec = 16,
            rawLyrics = """
Những hạt mưa chôn giấu
Tiếng nói của em tưởng chừng đâu đây
Đưa vội tay nắm lấy
Nụ cười của em từng làm anh say
Anh đã mất em
Chợt nhận ra mọi thứ
Đã qua lâu rồi
Chìm vào bóng đêm
Lòng cảm thấy nhói nhen
Vì những lầm lỗi

Thế giới này quá rộng lớn
Biết đi đến đâu tìm em
Vì con tim này đã tổn thương
Chơi vơi giữa một cuộc đời
Anh biết mình đã từng sai
Mênh mông giữa cả vùng trời
Khi em đi rồi chẳng còn ai
Chôn vùi tại đây những mơ màng
Kỉ niệm hoá đống tro tàn
Anh nhận ra mình chẳng thể
Quên em trong mơ dù chỉ một lần
Một lần thôi
Dù chỉ một lần bên người nữa thôi
            """.trimIndent(),
        ),
        CuratedSong(
            videoIds = setOf("v_RyiN3nEC0"),
            titleKeys = listOf("anh se"),
            artistKeys = listOf("eren"),
            defaultDurSec = 164,
            introSec = 14,
            outroSec = 12,
            rawLyrics = """
Dù chỉ một đêm nữa thôi
Được ở bên người
Lặng nhìn giọt lệ ở trên khóe môi
Không nói nên lời
Cuộc tình mình đành phải như thế thôi
Nắng ấm xa rời
Dù chỉ còn lại một đêm cuối thôi
Anh vẫn yêu người
Chờ người trở về cùng tia nắng mai
Em đã bên ai
Vụn vỡ hết bao nhiêu ký ức xưa
Về anh với em
Tìm kiếm mãi chẳng thấy cơn mưa kia rơi khi mùa đông
Để khúc ca này cất lên con tim em có buồn không

Anh sẽ mãi
Chờ đợi ngày em đến mãi
Dù cuộc tình đầy chông gai
Liệu rằng người ở bên ai
Bầu trời nay mưa vẫn rơi
Khi nào thì em đến nơi
Cuộc gọi chẳng ai cất lời
Con tim này như chết rồi
Lần này thì
Anh sẽ mãi
Liệu rằng người có bên ai
Chờ đợi ngày em đến mãi
Anh nghĩ mình cũng đã sai
Khi nào thì em đến nơi
Bầu trời này mưa vẫn rơi
Cuộc gọi chẳng ai cất lời
Con tim này như chết rồi

Nói đi em
Cho lòng nhẹ vơi
Đi từng cơn sầu
Nói đi em
Khi nhìn mưa rơi
Cùng chờ đợi ngày người về như tháng năm xưa ta bên cạnh nhau
Đừng để giọt buồn ở trên khóe mi con tim anh rất đau
            """.trimIndent(),
        ),
        CuratedSong(
            videoIds = setOf("SjX9Qf3CC4w"),
            titleKeys = listOf("wave"),
            artistKeys = listOf("hoo", "thanhluan"),
            defaultDurSec = 133,
            introSec = 11,
            outroSec = 9,
            rawLyrics = """
Anh muốn ánh mắt hai ta chạm nhau
Anh muốn đôi tay anh trên đôi môi em
Khiêu vũ cùng nhau trong màn đêm
Khoảnh khắc này em chẳng thể quên
Nụ hôn dưới ánh đèn, thành phố này có em
Chạm lấy đôi tay mềm, chỉ có
Một điệu nhạc thâu đêm
Đôi môi của anh hòa quyện với em
Giữa tiếng sóng bên lấp lánh những ánh sao
Chỉ có em, anh chỉ có em babi
Họa lên ngàn bức tranh, đôi mắt của em là đại dương xanh
Sâu thẳm vào tâm trí, hàng ngàn nỗi buồn anh muốn xóa tan

Tình yêu anh là sóng biển vỗ về trái tim em
Dữ dội sao thật mãnh liệt diving in your heart
Nhẹ nhàng hương thật say nồng
Anh muốn bên em được không
Diving in your soul, sâu thật sâu vào tâm hồn
Anh như là sóng biển, sóng biển, sóng biển trôi em vào tim em
Em như là bờ cát trắng khiến anh muốn vỗ về mỗi đêm
Anh như là sóng biển, sóng biển, sóng biển trôi em vào tim em
Em như là một ngôi sao lấp lánh giữa những ánh đèn

So baby tell me, hương hoa hay là em khiến anh phải say mềm
Giữa ánh sáng và đêm đen, tia nắng của hoàng hôn khiến cho anh lại càng nhớ em
Mắt em anh muốn giữ lại những thước phim giữa những tiếng sóng biển
Nói anh nghe điều gì là đẹp nhất, chính em chính là em

Tình yêu anh là sóng biển vỗ về trái tim em
Dữ dội sao thật mãnh liệt diving in your heart
Nhẹ nhàng hương thật say nồng
Anh muốn bên em được không
Diving in your soul, sâu thật sâu vào tâm hồn
Anh như là sóng biển, sóng biển, sóng biển trôi em vào tim em
Em như là bờ cát trắng khiến anh muốn vỗ về mỗi đêm
Anh như là sóng biển, sóng biển, sóng biển trôi em vào tim em
Em như là một ngôi sao lấp lánh giữa những ánh đèn
            """.trimIndent(),
        ),
        CuratedSong(
            videoIds = setOf("eFn9WqEZC8E"),
            titleKeys = listOf("giac ngu la thien duong"),
            artistKeys = listOf("hoo", "kewwi"),
            defaultDurSec = 184,
            introSec = 14,
            outroSec = 12,
            rawLyrics = """
Mở tung cánh cửa em lại chợt bật khóc
Nụ cười thật giản đơn sao em lại thấy khó
Giữ ánh nắng vào tim, cứu lấy bản thân trong màn đêm
"Ngày bé trông thật vui", "em muốn quay trở về ngày còn thơ"
Giấc ngủ là thiên đường, em sẽ mơ điều em ước
Những nỗi đau này ai hiểu được, ánh bình minh ở phía trước
Cá bơi bơi giữa đại dương, liệu có thể yên bình giữa những tổn thương
Vết thương ngay ở trước gương
Thời gian có thể lành đi nhưng tại sao em vẫn còn suy nghĩ
Gói ghém những giấc mơ vào bầu trời bao la
Vậy phải mất thêm bao lâu tìm một nơi để gọi là nhà
Tự nhủ với bản thân rồi sẽ ổn hơn thôi
Giọt nước mắt cũng sẽ lăn theo dòng thời gian trôi

Giấc ngủ là thiên đường, em sẽ mơ điều em ước
Những nỗi đau này ai hiểu được, ánh bình minh ở phía trước
Giấc ngủ là thiên đường, yên bình ngay khi em nhắm mặt
Triệu hạt mưa này càng thắt chặt, tinh thần em liệu ổn hơn chắc?

Chẳng muốn thấy thêm những vết sẹo nổi trên da, em biết mà
Chỉ vì tá vết thương cứ dày vò đôi ta, ôi xót xa
Bỏ đi hết đống thuốc lá ấy cùng với cả dao tem
Anh nào muốn cô gái anh mến sẽ phải chịu đau thêm
Từng kí ức với những đứa khốn cứ tìm nàng bao đêm
Hãy yên giấc mà ngủ ngon nhé anh vẫn đằng sau em
Đừng khóc vì những điều xui
Mà khóc vì những niềm vui
Tạm ta bỏ qua phiền lo
Giờ phải ôm và yêu chiều tôi
Đừng đắm chìm trong làn khói
Mỗi khi mà em lẻ loi
Cần chi người cứ việc order
Tiền phí là môi kề môi
Baby chỉ cần mình cùng fly to the moon
Ta sẽ bay lên khi hoàng hôn xuống
Baby chỉ cần mình cùng fly to the moon
Anh sẽ dắt em qua khỏi nỗi buồn
            """.trimIndent(),
        ),
        CuratedSong(
            videoIds = setOf("1S6WOGt3A4c"),
            titleKeys = listOf("lunaria"),
            artistKeys = listOf("hoo", "kewwi"),
            defaultDurSec = 147,
            introSec = 11,
            outroSec = 9,
            rawLyrics = """
Chìm sâu trong bóng tối em ơi là vì sao
Mặt trăng hòa vào máu em ơi là tại sao?
Liệu những nỗi đau ấy sẽ khắc lên những ngôi sao
Em đau thế nào
Baby ơi tại sao, tại sao

Nơi con tim buốt sương phòng lạnh giá cô đơn quạnh vắng không em
Màu hoa này trắng tựa như là khi con tim anh mất em babi
Ở trong lâu đài lạnh giá cô đơn, chẳng có ai chẳng có ai
Anh là bá tước mang theo cả ngàn giọt máu
Nguyện để ánh nắng mặt trời này đốt cháy cả da
Cô đơn, ngàn lá thư
Ác mộng chỉ khi anh không cạnh em

Babi tell me I'm the reason
Khiến cả trăm lá thư rơi trên mắt em
So baby tell me I am something
Baby

Chìm sâu trong bóng tối đôi mắt này vì sao
Mặt trăng hoà vào máu em ơi là tại sao
Liệu những nỗi đau ấy sẽ khắc lên những ngôi sao
Anh đau thế nào
Baby ơi tại sao, tại sao

Ánh trăng phản chiếu xuống phía góc phòng
4-5 hôm đã khóc ròng
Nuối tiếc cứ trách lòng
Vì đã chẳng thể níu giữ lấy khát vọng
Tình ta sẽ ươm mầm
Nằm nghe tiếng dương cầm
Giờ xa khuất gương mặt
Một người anh đã thương thầm

Lết đôi chân đi anh chẳng cần che giấu hình hài kẻ xấu
Ghét anh đi anh chỉ là kẻ khát máu, người cũng hiểu thấu
Vậy mà cớ sao em lại nguyện ôm lấy anh khi gặp vào đêm ấy
Người khiến cho tâm hồn anh nở hoa mà giờ này tìm không thấy em

Chìm sâu trong bóng tối đôi mắt này vì sao
Đâu còn cạnh anh, bên anh
Em đã quay lưng ra đi với khuôn mặt lạnh tanh, đành hanh
Có lẽ đối với em xúc cảm chỉ mong manh, em quên nhanh
Tâm tư anh treo ngược, con dơi này gãy cánh

Mặt trăng hoà vào máu em ơi là tại sao
Baby tại sao
Em không yêu anh tin anh thêm được gì sao
Anh đau thế nào
Con tim thét gào
Baby tại sao
            """.trimIndent(),
        ),
    )

    fun lookupCurated(track: Track): LyricsData? {
        val idHit = CURATED_SONGS.firstOrNull { track.id in it.videoIds }
        val match = idHit ?: run {
            val foldedTitle = LyricsClient.foldAscii(track.title)
            val foldedArtist = LyricsClient.foldAscii(track.artist)
            CURATED_SONGS.firstOrNull { song ->
                val titleOk = song.titleKeys.any { k -> foldedTitle == k || foldedTitle.contains(k) }
                val artistOk = song.artistKeys.any { a -> foldedArtist.contains(a) || foldedTitle.contains(a) }
                titleOk && artistOk
            }
        } ?: return null

        val durSec = if (track.durationSec >= 45) track.durationSec else match.defaultDurSec
        return buildTimedLyricsFromRawText(
            rawText = match.rawLyrics,
            durationSec = durSec,
            introHintSec = match.introSec,
            outroHintSec = match.outroSec,
        )
    }

    /** Chuẩn hoá ký tự giả chữ cái hay gặp trong bình luận YouTube (vd: Ɲ, Ϲ, Ɓ, Ɗ, у). */
    internal fun normalizeLookalikes(text: String): String = text
        .replace('Ɲ', 'N').replace('ɲ', 'n')
        .replace('Ϲ', 'C').replace('ϲ', 'c')
        .replace('Ɓ', 'B').replace('ɓ', 'b')
        .replace('Ɗ', 'D').replace('ɗ', 'd')
        .replace('у', 'y').replace('У', 'Y')
        .replace('а', 'a').replace('е', 'e').replace('о', 'o')
        .replace('\u00A0', ' ')

    internal fun extractLyricsFromDescription(desc: String): String? {
        if (desc.isBlank()) return null
        val rawLines = normalizeLookalikes(desc).replace("\r\n", "\n").split("\n")
        val startIdx = rawLines.indexOfFirst { LYRIC_HEADER_RE.matches(it) }
        if (startIdx < 0) return null

        val collected = mutableListOf<String>()
        var nonEmptyCount = 0
        for (i in (startIdx + 1) until rawLines.size) {
            val line = rawLines[i].trim()
            if (line.isEmpty()) {
                if (collected.isNotEmpty() && collected.last().isNotEmpty()) collected += ""
                continue
            }
            if (nonEmptyCount >= 5 && (CREDIT_NOISE_RE.containsMatchIn(line) || MULTI_HASHTAG_RE.containsMatchIn(line))) {
                break
            }
            if (CREDIT_NOISE_RE.containsMatchIn(line) || MULTI_HASHTAG_RE.containsMatchIn(line)) continue
            collected += line
            nonEmptyCount++
        }
        return if (nonEmptyCount >= 6) collected.joinToString("\n").trim() else null
    }

    internal fun extractLyricsFromComments(comments: List<Pair<Boolean, String>>): String? {
        var bestText: String? = null
        var bestScore = 0
        for ((isCreatorOrPinned, rawComment) in comments) {
            if (rawComment.length < 120 || rawComment.length > 9_000) continue
            if (rawComment.contains("http://", ignoreCase = true) || rawComment.contains("https://", ignoreCase = true)) continue
            val lines = normalizeLookalikes(rawComment).replace("\r\n", "\n").split("\n").map { it.trim() }
            val hasExplicitHeader = lines.take(2).any { LYRIC_HEADER_RE.matches(it) }
            val cleaned = mutableListOf<String>()
            var nonEmpty = 0
            var blankCount = 0
            var totalChars = 0
            for ((idx, ln) in lines.withIndex()) {
                if (idx <= 1 && LYRIC_HEADER_RE.matches(ln)) continue
                if (ln.isEmpty()) {
                    if (cleaned.isNotEmpty() && cleaned.last().isNotEmpty()) {
                        cleaned += ""
                        blankCount++
                    }
                    continue
                }
                if (CREDIT_NOISE_RE.containsMatchIn(ln) || MULTI_HASHTAG_RE.containsMatchIn(ln)) continue
                cleaned += ln
                nonEmpty++
                totalChars += ln.length
            }
            if (nonEmpty < 6) continue
            val avgLen = totalChars.toFloat() / nonEmpty
            if (avgLen > 92f || avgLen < 6f) continue

            var score = nonEmpty.coerceAtMost(64) * 3
            if (hasExplicitHeader) score += 28
            if (isCreatorOrPinned) score += 12
            if (avgLen in 14f..58f) score += 16
            if (blankCount in 1..16) score += 10
            if (score > bestScore) {
                bestScore = score
                bestText = cleaned.joinToString("\n").trim()
            }
        }
        return if (bestScore >= 32) bestText else null
    }

    internal fun buildTimedLyricsFromRawText(
        rawText: String,
        durationSec: Int,
        introHintSec: Int = -1,
        outroHintSec: Int = -1,
    ): LyricsData? {
        val rawLines = normalizeLookalikes(rawText).replace("\r\n", "\n").split("\n")

        // 1. Nếu bình luận/mô tả đã có sẵn mốc thời gian (0:15, [00:45]...) -> dùng trực tiếp!
        val stamped = mutableListOf<LyricLine>()
        for (ln in rawLines) {
            val m = INLINE_TIMESTAMP_RE.find(ln.trim()) ?: continue
            val min = m.groupValues[1].toLongOrNull() ?: continue
            val sec = m.groupValues[2].toLongOrNull() ?: continue
            val frac = m.groupValues[3]
            val ms = when (frac.length) {
                1 -> (frac.toLongOrNull() ?: 0L) * 100L
                2 -> (frac.toLongOrNull() ?: 0L) * 10L
                3 -> frac.toLongOrNull() ?: 0L
                else -> 0L
            }
            val body = m.groupValues[4].trim()
            if (body.isNotEmpty() && !SECTION_TAG_RE.matches(body)) {
                stamped += LyricLine(timeMs = (min * 60L + sec) * 1000L + ms, text = body)
            }
        }
        if (stamped.size >= 4) {
            return LyricsData(synced = true, lines = stamped.sortedBy { it.timeMs })
        }

        // 2. Không có mốc sẵn -> canh nhịp thông minh theo độ dài câu + khoảng nghỉ giữa các đoạn (stanza)
        data class Entry(val text: String, var breakAfter: Boolean = false)
        val entries = mutableListOf<Entry>()
        for (raw in rawLines) {
            val t = raw.trim()
            if (t.isEmpty() || SECTION_TAG_RE.matches(t)) {
                if (entries.isNotEmpty()) entries.last().breakAfter = true
                continue
            }
            if (LYRIC_HEADER_RE.matches(t)) continue
            entries += Entry(t)
        }
        if (entries.size < 4) return null

        val estDurSec = if (durationSec >= 45) durationSec else (entries.size * 3.4).toInt().coerceAtLeast(60)
        val totalMs = estDurSec * 1000L
        val introMs = if (introHintSec >= 0) {
            (introHintSec * 1000L).coerceIn(3_000L, (totalMs * 0.24).toLong())
        } else {
            (totalMs * 0.095).toLong().coerceIn(8_000L, 22_000L).coerceAtMost((totalMs * 0.20).toLong())
        }
        val outroMs = if (outroHintSec >= 0) {
            (outroHintSec * 1000L).coerceIn(3_000L, (totalMs * 0.20).toLong())
        } else {
            (totalMs * 0.085).toLong().coerceIn(6_000L, 18_000L).coerceAtMost((totalMs * 0.18).toLong())
        }
        val vocalSpanMs = (totalMs - introMs - outroMs).coerceAtLeast(entries.size * 1_400L)

        val weights = entries.map { e ->
            val words = e.text.split(Regex("\\s+")).size.coerceIn(1, 20)
            0.60 + words * 0.26 + if (e.breakAfter) 1.35 else 0.0
        }
        val totalWeight = weights.sum().coerceAtLeast(1.0)
        var cursorMs = introMs.toDouble()
        val out = ArrayList<LyricLine>(entries.size)
        entries.forEachIndexed { idx, entry ->
            out += LyricLine(timeMs = cursorMs.toLong(), text = entry.text)
            cursorMs += vocalSpanMs * (weights[idx] / totalWeight)
        }
        return LyricsData(synced = true, lines = out)
    }

    /** Tự gọi YouTube InnerTube `/next` lấy mô tả + top 20 bình luận để tìm lời cho bài chưa có trên LRCLIB. */
    fun fetchFromYouTube(track: Track): LyricsData? {
        if (track.source != TrackSource.YOUTUBE || track.id.length != 11) return null
        return try {
            val j1 = postYtNext(JSONObject().put("videoId", track.id)) ?: return null
            val desc = findDescription(j1)
            val fromDesc = desc?.let { extractLyricsFromDescription(it) }
            if (fromDesc != null) {
                buildTimedLyricsFromRawText(fromDesc, track.durationSec)?.let { return it }
            }

            val commentTok = findCommentSectionToken(j1) ?: return null
            val j2 = postYtNext(JSONObject().put("continuation", commentTok)) ?: return null
            val comments = mutableListOf<Pair<Boolean, String>>()
            collectComments(j2, comments)
            val fromComments = extractLyricsFromComments(comments) ?: return null
            buildTimedLyricsFromRawText(fromComments, track.durationSec)
        } catch (_: Exception) {
            null
        }
    }

    private fun postYtNext(extra: JSONObject): JSONObject? {
        val payload = JSONObject()
            .put(
                "context",
                JSONObject().put(
                    "client",
                    JSONObject()
                        .put("clientName", "WEB")
                        .put("clientVersion", "2.20250101.00.00")
                        .put("hl", "vi")
                        .put("gl", "VN"),
                ),
            )
        val keys = extra.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            payload.put(k, extra.get(k))
        }
        val req = Request.Builder()
            .url("https://www.youtube.com/youtubei/v1/next?prettyPrint=false")
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()
        return InnerTubeClient.httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            JSONObject(resp.body?.string().orEmpty())
        }
    }

    private fun findDescription(node: Any?): String? {
        when (node) {
            is JSONObject -> {
                node.optJSONObject("attributedDescription")?.optString("content")?.takeIf { it.isNotBlank() }?.let { return it }
                node.optJSONObject("description")?.optJSONArray("runs")?.let { runs ->
                    val s = joinRuns(runs)
                    if (s.isNotBlank()) return s
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    findDescription(node.opt(keys.next()))?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findDescription(node.opt(i))?.let { return it }
                }
            }
        }
        return null
    }

    private fun findCommentSectionToken(node: Any?): String? {
        when (node) {
            is JSONObject -> {
                val sec = node.optJSONObject("itemSectionRenderer")
                if (sec != null && sec.optString("sectionIdentifier") == "comment-item-section") {
                    findFirstContinuationToken(sec)?.let { return it }
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    findCommentSectionToken(node.opt(keys.next()))?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findCommentSectionToken(node.opt(i))?.let { return it }
                }
            }
        }
        return null
    }

    private fun findFirstContinuationToken(node: Any?): String? {
        when (node) {
            is JSONObject -> {
                node.optJSONObject("continuationCommand")?.optString("token")?.takeIf { it.isNotBlank() }?.let { return it }
                val keys = node.keys()
                while (keys.hasNext()) {
                    findFirstContinuationToken(node.opt(keys.next()))?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findFirstContinuationToken(node.opt(i))?.let { return it }
                }
            }
        }
        return null
    }

    private fun collectComments(node: Any?, out: MutableList<Pair<Boolean, String>>) {
        if (out.size >= 24) return
        when (node) {
            is JSONObject -> {
                val payload = node.optJSONObject("commentEntityPayload")
                if (payload != null) {
                    val content = payload.optJSONObject("properties")?.optJSONObject("content")?.optString("content").orEmpty()
                    val isCreator = payload.optJSONObject("author")?.optBoolean("isCreator", false) == true
                    if (content.isNotBlank()) out += (isCreator to content)
                }
                val renderer = node.optJSONObject("commentRenderer")
                if (renderer != null) {
                    val runs = renderer.optJSONObject("contentText")?.optJSONArray("runs")
                    val content = if (runs != null) joinRuns(runs) else ""
                    val isPinned = renderer.has("pinnedCommentBadge")
                    if (content.isNotBlank()) out += (isPinned to content)
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    collectComments(node.opt(keys.next()), out)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    collectComments(node.opt(i), out)
                }
            }
        }
    }

    private fun joinRuns(runs: JSONArray): String = buildString {
        for (i in 0 until runs.length()) {
            append(runs.optJSONObject(i)?.optString("text").orEmpty())
        }
    }
}
