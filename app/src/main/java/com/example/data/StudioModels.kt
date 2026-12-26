package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ProjectTemplateType(
    val label: String,
    val frameworkLabel: String,
    val languageTag: String,
    val defaultDescription: String,
) {
    HTML_WEB(
        label = "HTML5 Web App",
        frameworkLabel = "HTML5 + CSS3 + JS",
        languageTag = "WEB",
        defaultDescription = "Responsive web page with live preview and starter UI",
    ),
    CSS_PORTFOLIO(
        label = "UI Design Studio",
        frameworkLabel = "Design Grid + CSS3",
        languageTag = "WEB",
        defaultDescription = "Modern dark portfolio layout with cards and animations",
    ),
    JS_APP(
        label = "JS Interactive App",
        frameworkLabel = "Vanilla ES6 + DOM",
        languageTag = "WEB",
        defaultDescription = "Interactive counter & task app with console logging",
    ),
    CSHARP_DOTNET(
        label = "VS 2022 .NET 8",
        frameworkLabel = "C# 12 Console",
        languageTag = "CSHARP",
        defaultDescription = "Visual Studio 2022 solution with Program.cs and csproj",
    ),
    KOTLIN_CONSOLE(
        label = "Kotlin Project",
        frameworkLabel = "Kotlin JVM 2.x",
        languageTag = "KOTLIN",
        defaultDescription = "Clean Kotlin starter with main entry point and models",
    ),
    PYTHON_SCRIPT(
        label = "Python Script",
        frameworkLabel = "Python 3.12",
        languageTag = "PYTHON",
        defaultDescription = "Automation and CLI script starter workspace",
    ),
    BLANK(
        label = "Blank Workspace",
        frameworkLabel = "Empty Solution",
        languageTag = "WEB",
        defaultDescription = "Start from scratch with index.html",
    );

    companion object {
        fun fromRaw(raw: String?): ProjectTemplateType =
            entries.firstOrNull { it.name == raw } ?: BLANK
    }
}

enum class ProjectStatus {
    ACTIVE,
    ARCHIVED;

    companion object {
        fun fromRaw(raw: String?): ProjectStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class CodeLanguage(val extension: String, val badge: String) {
    HTML("html", "HTML"),
    CSS("css", "CSS"),
    JAVASCRIPT("js", "JS"),
    JSON("json", "JSON"),
    KOTLIN("kt", "KT"),
    CSHARP("cs", "C#"),
    PYTHON("py", "PY"),
    MARKDOWN("md", "MD"),
    TEXT("txt", "TXT");

    companion object {
        fun fromRaw(raw: String?): CodeLanguage =
            entries.firstOrNull { it.name == raw } ?: TEXT

        fun detectFromFileName(fileName: String): CodeLanguage {
            val ext = fileName.substringAfterLast('.', "").lowercase()
            return when (ext) {
                "html", "htm" -> HTML
                "css", "scss" -> CSS
                "js", "mjs", "jsx" -> JAVASCRIPT
                "json", "csproj" -> JSON
                "kt", "kts" -> KOTLIN
                "cs" -> CSHARP
                "py" -> PYTHON
                "md" -> MARKDOWN
                else -> TEXT
            }
        }
    }
}

@Keep
@IgnoreExtraProperties
data class StudioProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val templateType: String = ProjectTemplateType.HTML_WEB.name,
    val frameworkLabel: String = ProjectTemplateType.HTML_WEB.frameworkLabel,
    val languageTag: String = ProjectTemplateType.HTML_WEB.languageTag,
    val fileCount: Long = 0L,
    val pinned: Boolean = false,
    val status: String = ProjectStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val templateEnum: ProjectTemplateType
        get() = ProjectTemplateType.fromRaw(templateType)

    val statusEnum: ProjectStatus
        get() = ProjectStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ProjectFile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val projectId: String = "",
    val name: String = "",
    val path: String = "",
    val language: String = CodeLanguage.HTML.name,
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val languageEnum: CodeLanguage
        get() = CodeLanguage.fromRaw(language)
}

@Keep
@IgnoreExtraProperties
data class CodeSnippet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val prefix: String = "",
    val title: String = "",
    val language: String = CodeLanguage.HTML.name,
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val languageEnum: CodeLanguage
        get() = CodeLanguage.fromRaw(language)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ConsoleLevel { INFO, SUCCESS, WARNING, ERROR }

data class ConsoleEntry(
    val id: Long,
    val timestamp: String,
    val level: ConsoleLevel,
    val message: String,
)

data class BuiltInCommand(
    val id: String,
    val prefix: String,
    val title: String,
    val description: String,
    val category: String,
    val language: CodeLanguage,
    val body: String,
    val isBuiltIn: Boolean = true,
)
