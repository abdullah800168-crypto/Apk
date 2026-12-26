package com.example.ui.editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.data.CodeLanguage
import com.example.ui.theme.SyntaxAttribute
import com.example.ui.theme.SyntaxComment
import com.example.ui.theme.SyntaxFunction
import com.example.ui.theme.SyntaxKeyword
import com.example.ui.theme.SyntaxNumber
import com.example.ui.theme.SyntaxPunctuation
import com.example.ui.theme.SyntaxString
import com.example.ui.theme.SyntaxTag
import com.example.ui.theme.SyntaxType
import com.example.ui.theme.TextPrimary

class CodeSyntaxVisualTransformation(
    private val language: CodeLanguage,
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val source = text.text
        val highlighted = if (source.length > 18_000) {
            AnnotatedString(source)
        } else {
            highlightCode(source, language)
        }
        return TransformedText(highlighted, OffsetMapping.Identity)
    }

    companion object {
        private val HTML_COMMENT = Regex("<!--[\\s\\S]*?-->")
        private val HTML_TAG = Regex("</?[a-zA-Z0-9!-]+|/?\\s*>")
        private val HTML_ATTR = Regex("\\b[a-zA-Z-]+(?=\\s*=)")
        private val STRING_LITERAL = Regex("\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|`(?:\\\\.|[^`\\\\])*`")
        private val SLASH_COMMENT = Regex("//[^\\n]*|/\\*[\\s\\S]*?\\*/")
        private val HASH_COMMENT = Regex("#[^\\n]*")
        private val NUMBER_LITERAL = Regex("\\b\\d+(?:\\.\\d+)?\\b")
        private val CALL_NAME = Regex("\\b([a-zA-Z_][a-zA-Z0-9_]*)(?=\\s*\\()")
        private val CSS_PROP = Regex("([a-zA-Z-]+)(?=\\s*:)")
        private val CSS_COLOR = Regex("#[0-9a-fA-F]{3,8}\\b")
        private val MD_HEADING = Regex("^#{1,6}\\s.*$", RegexOption.MULTILINE)
        private val TYPE_NAME = Regex("\\b[A-Z][a-zA-Z0-9_]*\\b")

        private val JS_KEYWORDS = Regex("\\b(const|let|var|function|return|if|else|for|while|async|await|try|catch|new|class|import|export|from|true|false|null|undefined|document|window|console)\\b")
        private val KT_KEYWORDS = Regex("\\b(package|import|fun|val|var|class|data|object|interface|sealed|enum|return|if|else|when|for|while|true|false|null|this|override|private|internal|suspend)\\b")
        private val CS_KEYWORDS = Regex("\\b(using|namespace|class|internal|public|private|static|void|string|int|bool|var|new|foreach|in|for|if|else|return|async|await|true|false|null|Console)\\b")
        private val PY_KEYWORDS = Regex("\\b(def|class|import|from|return|if|elif|else|for|in|while|with|as|try|except|None|True|False|and|or|not|print|pass)\\b")

        private fun highlightCode(code: String, language: CodeLanguage): AnnotatedString =
            buildAnnotatedString {
                append(code)
                when (language) {
                    CodeLanguage.HTML -> {
                        applyRegex(code, HTML_TAG, SpanStyle(color = SyntaxTag, fontWeight = FontWeight.Medium))
                        applyRegex(code, HTML_ATTR, SpanStyle(color = SyntaxAttribute))
                        applyRegex(code, STRING_LITERAL, SpanStyle(color = SyntaxString))
                        applyRegex(code, HTML_COMMENT, SpanStyle(color = SyntaxComment, fontStyle = FontStyle.Italic))
                    }
                    CodeLanguage.CSS -> {
                        applyRegex(code, CSS_PROP, SpanStyle(color = SyntaxTag))
                        applyRegex(code, CSS_COLOR, SpanStyle(color = SyntaxAttribute))
                        applyRegex(code, NUMBER_LITERAL, SpanStyle(color = SyntaxNumber))
                        applyRegex(code, STRING_LITERAL, SpanStyle(color = SyntaxString))
                        applyRegex(code, SLASH_COMMENT, SpanStyle(color = SyntaxComment, fontStyle = FontStyle.Italic))
                    }
                    CodeLanguage.JAVASCRIPT -> {
                        applyRegex(code, JS_KEYWORDS, SpanStyle(color = SyntaxKeyword, fontWeight = FontWeight.Medium))
                        applyRegex(code, CALL_NAME, SpanStyle(color = SyntaxFunction))
                        applyRegex(code, NUMBER_LITERAL, SpanStyle(color = SyntaxNumber))
                        applyRegex(code, STRING_LITERAL, SpanStyle(color = SyntaxString))
                        applyRegex(code, SLASH_COMMENT, SpanStyle(color = SyntaxComment, fontStyle = FontStyle.Italic))
                    }
                    CodeLanguage.KOTLIN -> {
                        applyRegex(code, TYPE_NAME, SpanStyle(color = SyntaxType))
                        applyRegex(code, KT_KEYWORDS, SpanStyle(color = SyntaxKeyword, fontWeight = FontWeight.Medium))
                        applyRegex(code, CALL_NAME, SpanStyle(color = SyntaxFunction))
                        applyRegex(code, NUMBER_LITERAL, SpanStyle(color = SyntaxNumber))
                        applyRegex(code, STRING_LITERAL, SpanStyle(color = SyntaxString))
                        applyRegex(code, SLASH_COMMENT, SpanStyle(color = SyntaxComment, fontStyle = FontStyle.Italic))
                    }
                    CodeLanguage.CSHARP -> {
                        applyRegex(code, TYPE_NAME, SpanStyle(color = SyntaxType))
                        applyRegex(code, CS_KEYWORDS, SpanStyle(color = SyntaxKeyword, fontWeight = FontWeight.Medium))
                        applyRegex(code, CALL_NAME, SpanStyle(color = SyntaxFunction))
                        applyRegex(code, NUMBER_LITERAL, SpanStyle(color = SyntaxNumber))
                        applyRegex(code, STRING_LITERAL, SpanStyle(color = SyntaxString))
                        applyRegex(code, SLASH_COMMENT, SpanStyle(color = SyntaxComment, fontStyle = FontStyle.Italic))
                    }
                    CodeLanguage.PYTHON -> {
                        applyRegex(code, PY_KEYWORDS, SpanStyle(color = SyntaxKeyword, fontWeight = FontWeight.Medium))
                        applyRegex(code, CALL_NAME, SpanStyle(color = SyntaxFunction))
                        applyRegex(code, NUMBER_LITERAL, SpanStyle(color = SyntaxNumber))
                        applyRegex(code, STRING_LITERAL, SpanStyle(color = SyntaxString))
                        applyRegex(code, HASH_COMMENT, SpanStyle(color = SyntaxComment, fontStyle = FontStyle.Italic))
                    }
                    CodeLanguage.JSON -> {
                        applyRegex(code, Regex("\"[^\"]+\"(?=\\s*:)"), SpanStyle(color = SyntaxTag))
                        applyRegex(code, Regex(":\\s*\"(?:\\\\.|[^\"\\\\])*\""), SpanStyle(color = SyntaxString))
                        applyRegex(code, Regex("\\b(true|false|null)\\b"), SpanStyle(color = SyntaxKeyword))
                        applyRegex(code, NUMBER_LITERAL, SpanStyle(color = SyntaxNumber))
                    }
                    CodeLanguage.MARKDOWN -> {
                        applyRegex(code, MD_HEADING, SpanStyle(color = SyntaxTag, fontWeight = FontWeight.Bold))
                        applyRegex(code, Regex("`[^`]+`"), SpanStyle(color = SyntaxString))
                        applyRegex(code, Regex("\\*\\*[^*]+\\*\\*"), SpanStyle(color = SyntaxAttribute, fontWeight = FontWeight.Bold))
                    }
                    CodeLanguage.TEXT -> {
                        addStyle(SpanStyle(color = TextPrimary), 0, code.length)
                    }
                }
            }

        private fun AnnotatedString.Builder.applyRegex(
            code: String,
            regex: Regex,
            style: SpanStyle,
        ) {
            regex.findAll(code).forEach { match ->
                if (match.range.first >= 0 && match.range.last < code.length) {
                    addStyle(style, match.range.first, match.range.last + 1)
                }
            }
        }
    }
}

fun syntaxDotColor(language: CodeLanguage): Color = when (language) {
    CodeLanguage.HTML -> Color(0xFFF97316)
    CodeLanguage.CSS -> Color(0xFF38BDF8)
    CodeLanguage.JAVASCRIPT -> Color(0xFFFACC15)
    CodeLanguage.JSON -> Color(0xFFA3E635)
    CodeLanguage.KOTLIN -> Color(0xFFA855F7)
    CodeLanguage.CSHARP -> Color(0xFF22D3EE)
    CodeLanguage.PYTHON -> Color(0xFF34D399)
    CodeLanguage.MARKDOWN -> SyntaxPunctuation
    CodeLanguage.TEXT -> TextPrimary
}
