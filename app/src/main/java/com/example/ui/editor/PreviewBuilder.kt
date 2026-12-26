package com.example.ui.editor

import com.example.data.CodeLanguage
import com.example.data.ProjectFile
import com.example.data.StudioTemplates

object PreviewBuilder {

    fun buildRunnableHtml(
        files: List<ProjectFile>,
        activeFileId: String?,
        activeBufferContent: String?,
    ): String {
        val resolvedFiles = files.map { file ->
            if (file.id == activeFileId && activeBufferContent != null) {
                file.copy(content = activeBufferContent)
            } else {
                file
            }
        }

        val htmlFile = resolvedFiles.firstOrNull {
            it.languageEnum == CodeLanguage.HTML
        }
        val cssContent = resolvedFiles
            .filter { it.languageEnum == CodeLanguage.CSS }
            .joinToString("\n\n") { it.content }
        val jsContent = resolvedFiles
            .filter { it.languageEnum == CodeLanguage.JAVASCRIPT }
            .joinToString("\n\n") { it.content }

        val consoleShim = """
<script>
(function() {
  const send = (level, args) => {
    try {
      const text = Array.from(args).map(a => typeof a === 'object' ? JSON.stringify(a) : String(a)).join(' ');
      if (window.AbConsole && window.AbConsole.log) {
        window.AbConsole.log(level, text);
      }
    } catch (_) {}
  };
  const origLog = console.log;
  const origWarn = console.warn;
  const origErr = console.error;
  console.log = function() { send('INFO', arguments); origLog.apply(console, arguments); };
  console.warn = function() { send('WARNING', arguments); origWarn.apply(console, arguments); };
  console.error = function() { send('ERROR', arguments); origErr.apply(console, arguments); };
  window.addEventListener('error', (e) => send('ERROR', [e.message || 'Runtime error']));
})();
</script>
""".trimIndent()

        if (htmlFile == null) {
            val active = resolvedFiles.firstOrNull { it.id == activeFileId } ?: resolvedFiles.firstOrNull()
            val escaped = escapeHtml(active?.content ?: "No previewable files yet.")
            val fileTitle = escapeHtml(active?.name ?: "Output Preview")
            val badge = escapeHtml(active?.languageEnum?.badge ?: "CODE")
            return """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<style>
  body { background:#0b0f17; color:#f1f5f9; font-family: ui-monospace, monospace; padding:18px; margin:0; }
  .bar { display:flex; align-items:center; justify-content:space-between; margin-bottom:14px; padding:10px 14px; background:#131924; border:1px solid #283549; border-radius:10px; font-family:system-ui,sans-serif; }
  .badge { color:#22d3ee; font-size:11px; font-weight:700; letter-spacing:0.1em; }
  .note { color:#94a3b8; font-size:12px; font-family:system-ui,sans-serif; margin-bottom:12px; }
  pre { background:#131924; border:1px solid #283549; border-radius:12px; padding:14px; overflow-x:auto; font-size:12px; line-height:1.6; white-space:pre-wrap; word-break:break-word; }
</style>
$consoleShim
</head>
<body>
  <div class="bar"><strong>$fileTitle</strong><span class="badge">$badge</span></div>
  <div class="note">Non-web source snapshot. Add an .html file for interactive live web preview.</div>
  <pre>$escaped</pre>
</body>
</html>
""".trimIndent()
        }

        val rawHtml = if (htmlFile.content.trim() == "!") {
            StudioTemplates.html5Boilerplate
        } else {
            htmlFile.content
        }

        val styleBlock = if (cssContent.isNotBlank()) "<style>\n$cssContent\n</style>" else ""
        val scriptBlock = if (jsContent.isNotBlank()) "<script>\n$jsContent\n</script>" else ""

        // Remove external local stylesheet/script tags so inline bundles run seamlessly without 404s
        val stripped = rawHtml
            .replace(Regex("<link[^>]*rel=[\"']stylesheet[\"'][^>]*>", RegexOption.IGNORE_CASE), "")
            .replace(Regex("<script[^>]*src=[\"'][^\"']+[\"'][^>]*>\\s*</script>", RegexOption.IGNORE_CASE), "")

        return when {
            stripped.contains("</head>", ignoreCase = true) && stripped.contains("</body>", ignoreCase = true) -> {
                stripped
                    .replaceFirst(Regex("</head>", RegexOption.IGNORE_CASE), "$consoleShim\n$styleBlock\n</head>")
                    .replaceFirst(Regex("</body>", RegexOption.IGNORE_CASE), "$scriptBlock\n</body>")
            }
            else -> {
                """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  $consoleShim
  $styleBlock
</head>
<body>
  $stripped
  $scriptBlock
</body>
</html>
""".trimIndent()
            }
        }
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}
