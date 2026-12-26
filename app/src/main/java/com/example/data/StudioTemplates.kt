package com.example.data

data class TemplateFileSpec(
    val name: String,
    val path: String,
    val language: CodeLanguage,
    val content: String,
)

object StudioTemplates {

    val html5Boilerplate: String = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>AB TEAM TOOL Document</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <main class="container">
    <h1>Hello AB TEAM TOOL</h1>
    <p>Edit this HTML or run Preview to see live changes.</p>
  </main>
  <script src="app.js"></script>
</body>
</html>
""".trimIndent()

    fun starterFilesFor(template: ProjectTemplateType, projectName: String): List<TemplateFileSpec> {
        val safeName = projectName.ifBlank { "MyProject" }
        val classPrefix = safeName.filter { it.isLetterOrDigit() }.ifBlank { "App" }
        return when (template) {
            ProjectTemplateType.HTML_WEB -> listOf(
                TemplateFileSpec(
                    name = "index.html",
                    path = "index.html",
                    language = CodeLanguage.HTML,
                    content = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>$safeName</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <header class="topbar">
    <div class="brand">AB<span>TOOL</span></div>
    <button id="themeBtn" class="btn-ghost">Pulse Accent</button>
  </header>

  <main class="hero">
    <p class="eyebrow">PROJECT LAB // HTML5</p>
    <h1>$safeName</h1>
    <p class="lead">Built inside AB TEAM TOOL with live WebView preview, Emmet shortcuts, and cloud sync.</p>
    <div class="actions">
      <button id="counterBtn" class="btn-primary">Clicked: 0</button>
      <button id="logBtn" class="btn-secondary">Log Output</button>
    </div>
  </main>

  <script src="app.js"></script>
</body>
</html>
""".trimIndent()
                ),
                TemplateFileSpec(
                    name = "styles.css",
                    path = "styles.css",
                    language = CodeLanguage.CSS,
                    content = """
:root {
  --bg: #0b0f17;
  --panel: #131924;
  --border: #283549;
  --accent: #22d3ee;
  --blue: #3b82f6;
  --text: #f1f5f9;
  --muted: #94a3b8;
}

* { box-sizing: border-box; margin: 0; padding: 0; }

body {
  min-height: 100vh;
  background: radial-gradient(circle at top right, #102a43 0%, var(--bg) 55%);
  color: var(--text);
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
  padding: 20px;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border: 1px solid var(--border);
  background: rgba(19, 25, 36, 0.85);
  border-radius: 14px;
}

.brand { font-weight: 800; letter-spacing: 0.08em; }
.brand span { color: var(--accent); }

.hero {
  margin-top: 28px;
  padding: 28px;
  border-radius: 20px;
  background: var(--panel);
  border: 1px solid var(--border);
}

.eyebrow {
  color: var(--accent);
  font-size: 11px;
  letter-spacing: 0.14em;
  font-weight: 700;
}

h1 { font-size: 30px; margin: 10px 0 12px; }
.lead { color: var(--muted); line-height: 1.55; margin-bottom: 22px; }

.actions { display: flex; gap: 10px; flex-wrap: wrap; }

button {
  border: none;
  border-radius: 10px;
  padding: 12px 18px;
  font-weight: 700;
  cursor: pointer;
}

.btn-primary { background: linear-gradient(135deg, var(--accent), var(--blue)); color: #041320; }
.btn-secondary { background: #1f2a3c; color: var(--text); border: 1px solid var(--border); }
.btn-ghost { background: transparent; color: var(--accent); border: 1px solid var(--accent); padding: 8px 12px; }
""".trimIndent()
                ),
                TemplateFileSpec(
                    name = "app.js",
                    path = "app.js",
                    language = CodeLanguage.JAVASCRIPT,
                    content = """
let clicks = 0;
const counterBtn = document.getElementById("counterBtn");
const logBtn = document.getElementById("logBtn");
const themeBtn = document.getElementById("themeBtn");

const accents = ["#22d3ee", "#8b5cf6", "#34d399", "#fbbf24"];
let accentIdx = 0;

counterBtn?.addEventListener("click", () => {
  clicks += 1;
  counterBtn.textContent = "Clicked: " + clicks;
  console.log("Button click count -> " + clicks);
});

logBtn?.addEventListener("click", () => {
  console.log("Hello from $safeName inside Coding Lab!");
});

themeBtn?.addEventListener("click", () => {
  accentIdx = (accentIdx + 1) % accents.length;
  document.documentElement.style.setProperty("--accent", accents[accentIdx]);
  console.log("Accent switched to " + accents[accentIdx]);
});

console.log("$safeName initialized successfully.");
""".trimIndent()
                ),
            )

            ProjectTemplateType.CSS_PORTFOLIO -> listOf(
                TemplateFileSpec(
                    name = "index.html",
                    path = "index.html",
                    language = CodeLanguage.HTML,
                    content = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>$safeName - Design Studio</title>
  <link rel="stylesheet" href="design.css" />
</head>
<body>
  <section class="studio">
    <span class="pill">UI DESIGN SYSTEM</span>
    <h1>$safeName</h1>
    <div class="grid">
      <article class="card">
        <h3>Typography</h3>
        <p>Geometric display paired with crisp monospace code blocks.</p>
      </article>
      <article class="card accent">
        <h3>Surface Depth</h3>
        <p>Layered dark slate panels with sharp cyan hairlines.</p>
      </article>
      <article class="card">
        <h3>Responsive Grid</h3>
        <p>CSS Grid auto-fit adapts smoothly to mobile and tablet.</p>
      </article>
    </div>
  </section>
</body>
</html>
""".trimIndent()
                ),
                TemplateFileSpec(
                    name = "design.css",
                    path = "design.css",
                    language = CodeLanguage.CSS,
                    content = """
* { box-sizing: border-box; margin: 0; padding: 0; }
body {
  background: #0b0f17;
  color: #f1f5f9;
  font-family: system-ui, sans-serif;
  padding: 20px;
}
.studio { max-width: 720px; margin: auto; }
.pill {
  display: inline-block;
  font-size: 10px;
  letter-spacing: 0.16em;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(34, 211, 238, 0.12);
  color: #22d3ee;
  font-weight: 700;
}
h1 { font-size: 32px; margin: 14px 0 22px; }
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 14px;
}
.card {
  background: #131924;
  border: 1px solid #283549;
  border-radius: 16px;
  padding: 18px;
}
.card.accent {
  background: linear-gradient(145deg, #103344, #172c4d);
  border-color: #22d3ee;
}
.card h3 { margin-bottom: 8px; color: #38bdf8; }
.card p { color: #94a3b8; line-height: 1.5; font-size: 14px; }
""".trimIndent()
                ),
            )

            ProjectTemplateType.JS_APP -> listOf(
                TemplateFileSpec(
                    name = "index.html",
                    path = "index.html",
                    language = CodeLanguage.HTML,
                    content = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>$safeName</title>
  <link rel="stylesheet" href="style.css" />
</head>
<body>
  <main class="box">
    <h1>$safeName</h1>
    <div class="row">
      <input id="taskInput" placeholder="Add a quick task..." />
      <button id="addBtn">Add</button>
    </div>
    <ul id="list"></ul>
  </main>
  <script src="main.js"></script>
</body>
</html>
""".trimIndent()
                ),
                TemplateFileSpec(
                    name = "style.css",
                    path = "style.css",
                    language = CodeLanguage.CSS,
                    content = """
body { background: #0d1117; color: #f1f5f9; font-family: system-ui, sans-serif; padding: 20px; }
.box { background: #131924; border: 1px solid #283549; border-radius: 16px; padding: 20px; }
.row { display: flex; gap: 8px; margin: 16px 0; }
input { flex: 1; padding: 12px; border-radius: 10px; border: 1px solid #283549; background: #0b0f17; color: #fff; }
button { padding: 12px 18px; border: none; border-radius: 10px; background: #22d3ee; color: #05131f; font-weight: 700; }
ul { list-style: none; padding: 0; }
li { padding: 10px 12px; background: #1f2a3c; border-radius: 10px; margin-bottom: 8px; }
""".trimIndent()
                ),
                TemplateFileSpec(
                    name = "main.js",
                    path = "main.js",
                    language = CodeLanguage.JAVASCRIPT,
                    content = """
const input = document.getElementById("taskInput");
const addBtn = document.getElementById("addBtn");
const list = document.getElementById("list");

const items = ["Explore Coding Lab", "Try typing ! in HTML"];
function render() {
  list.innerHTML = items.map(item => `<li>${'$'}{item}</li>`).join("");
}

addBtn.addEventListener("click", () => {
  const val = input.value.trim();
  if (!val) return;
  items.unshift(val);
  input.value = "";
  render();
  console.log("Added item:", val);
});

render();
console.log("JS App ready with " + items.length + " starter items.");
""".trimIndent()
                ),
            )

            ProjectTemplateType.CSHARP_DOTNET -> listOf(
                TemplateFileSpec(
                    name = "Program.cs",
                    path = "src/Program.cs",
                    language = CodeLanguage.CSHARP,
                    content = """
using System;
using System.Collections.Generic;

namespace $classPrefix
{
    internal class Program
    {
        static void Main(string[] args)
        {
            Console.WriteLine("==================================");
            Console.WriteLine("  $safeName (.NET 8 Solution)");
            Console.WriteLine("==================================");

            var modules = new List<string> { "ProjectLab", "CodingLab", "EmmetEngine" };
            foreach (var module in modules)
            {
                Console.WriteLine(${'$'}"[OK] Loaded module: {module}");
            }
        }
    }
}
""".trimIndent()
                ),
                TemplateFileSpec(
                    name = "$classPrefix.csproj",
                    path = "$classPrefix.csproj",
                    language = CodeLanguage.JSON,
                    content = """
{
  "sdk": "Microsoft.NET.Sdk",
  "project": "$safeName",
  "targetFramework": "net8.0",
  "nullable": "enable",
  "implicitUsings": "enable"
}
""".trimIndent()
                ),
                TemplateFileSpec(
                    name = "README.md",
                    path = "README.md",
                    language = CodeLanguage.MARKDOWN,
                    content = """
# $safeName

Created with **AB TEAM TOOL** (VS 2022 .NET 8 Solution template).

## Structure
- `src/Program.cs` - Application entry point
- `$classPrefix.csproj` - Project metadata
""".trimIndent()
                ),
            )

            ProjectTemplateType.KOTLIN_CONSOLE -> listOf(
                TemplateFileSpec(
                    name = "Main.kt",
                    path = "src/Main.kt",
                    language = CodeLanguage.KOTLIN,
                    content = """
package com.abteam.$classPrefix

data class WorkspaceItem(val name: String, val ready: Boolean = true)

fun main() {
    val project = "$safeName"
    println("Launching ${'$'}project with Kotlin...")

    val items = listOf(
        WorkspaceItem("Syntax Highlighting"),
        WorkspaceItem("Command Palette"),
        WorkspaceItem("Cloud Project Sync"),
    )

    items.forEach { item ->
        println("[${'$'}{if (item.ready) "OK" else ".."}] ${'$'}{item.name}")
    }
}
""".trimIndent()
                ),
                TemplateFileSpec(
                    name = "config.json",
                    path = "config.json",
                    language = CodeLanguage.JSON,
                    content = """
{
  "name": "$safeName",
  "runtime": "Kotlin JVM",
  "entry": "src/Main.kt",
  "studio": "AB TEAM TOOL"
}
""".trimIndent()
                ),
            )

            ProjectTemplateType.PYTHON_SCRIPT -> listOf(
                TemplateFileSpec(
                    name = "main.py",
                    path = "main.py",
                    language = CodeLanguage.PYTHON,
                    content = """
from dataclasses import dataclass

@dataclass
class Task:
    title: str
    done: bool = False

def main() -> None:
    print("== $safeName (Python 3.12) ==")
    tasks = [
        Task("Initialize workspace", True),
        Task("Edit code in Coding Lab", False),
    ]
    for task in tasks:
        status = "DONE" if task.done else "TODO"
        print(f"[{status}] {task.title}")

if __name__ == "__main__":
    main()
""".trimIndent()
                ),
                TemplateFileSpec(
                    name = "requirements.txt",
                    path = "requirements.txt",
                    language = CodeLanguage.TEXT,
                    content = "# Add Python packages here\n"
                ),
            )

            ProjectTemplateType.BLANK -> listOf(
                TemplateFileSpec(
                    name = "index.html",
                    path = "index.html",
                    language = CodeLanguage.HTML,
                    content = "!\n"
                ),
            )
        }
    }

    val builtInCommands: List<BuiltInCommand> = listOf(
        BuiltInCommand(
            id = "emmet_bang",
            prefix = "!",
            title = "HTML5 Boilerplate (!)",
            description = "Expands '!' into a full HTML5 document just like VS Code",
            category = "HTML / Emmet",
            language = CodeLanguage.HTML,
            body = html5Boilerplate,
        ),
        BuiltInCommand(
            id = "html5",
            prefix = "html:5",
            title = "HTML5 Document (html:5)",
            description = "Complete semantic HTML5 page with CSS & JS links",
            category = "HTML / Emmet",
            language = CodeLanguage.HTML,
            body = html5Boilerplate,
        ),
        BuiltInCommand(
            id = "html_nav",
            prefix = "nav",
            title = "Responsive Navbar",
            description = "Top navigation bar with brand and action links",
            category = "HTML / Emmet",
            language = CodeLanguage.HTML,
            body = """
<header class="navbar">
  <div class="logo">AB TEAM</div>
  <nav>
    <a href="#home">Home</a>
    <a href="#projects">Projects</a>
    <a href="#contact">Contact</a>
  </nav>
</header>
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "html_hero",
            prefix = "hero",
            title = "Hero Section",
            description = "Bold heading, subtitle, and dual CTA buttons",
            category = "HTML / Emmet",
            language = CodeLanguage.HTML,
            body = """
<section class="hero">
  <h1>Build Faster on Mobile</h1>
  <p>Design interfaces and write clean code inside AB TEAM TOOL.</p>
  <button class="btn-primary">Get Started</button>
</section>
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "html_card",
            prefix = "card",
            title = "UI Card Component",
            description = "Modern card container with badge, title, and action",
            category = "HTML / Emmet",
            language = CodeLanguage.HTML,
            body = """
<article class="card">
  <span class="badge">FEATURED</span>
  <h3>Card Title</h3>
  <p>Concise description of your component or project item.</p>
  <button>Open</button>
</article>
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "html_form",
            prefix = "form",
            title = "Contact Form",
            description = "Styled email, message, and submit button form",
            category = "HTML / Emmet",
            language = CodeLanguage.HTML,
            body = """
<form class="form" onsubmit="event.preventDefault(); console.log('Form submitted');">
  <label for="email">Email</label>
  <input id="email" type="email" placeholder="you@example.com" required />
  <label for="msg">Message</label>
  <textarea id="msg" rows="3" placeholder="Write message..."></textarea>
  <button type="submit">Send Message</button>
</form>
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "css_reset",
            prefix = "reset",
            title = "CSS Modern Reset",
            description = "Clean box-sizing, margin, padding, and dark theme root vars",
            category = "CSS Design",
            language = CodeLanguage.CSS,
            body = """
*, *::before, *::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  background: #0b0f17;
  color: #f1f5f9;
  font-family: system-ui, -apple-system, sans-serif;
}
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "css_flex",
            prefix = "flex",
            title = "Flex Center Utility",
            description = "Centered Flexbox container with gap",
            category = "CSS Design",
            language = CodeLanguage.CSS,
            body = """
.flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "css_grid",
            prefix = "grid",
            title = "Responsive CSS Grid",
            description = "Auto-fit grid for cards and dashboards",
            category = "CSS Design",
            language = CodeLanguage.CSS,
            body = """
.grid-responsive {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "js_log",
            prefix = "clg",
            title = "Console Log (clg)",
            description = "Quick console.log debug statement",
            category = "JavaScript",
            language = CodeLanguage.JAVASCRIPT,
            body = """console.log("AB TEAM TOOL:", value);""",
        ),
        BuiltInCommand(
            id = "js_dom",
            prefix = "dom",
            title = "DOMContentLoaded Hook",
            description = "Run code safely after HTML loads",
            category = "JavaScript",
            language = CodeLanguage.JAVASCRIPT,
            body = """
document.addEventListener("DOMContentLoaded", () => {
  console.log("DOM ready");
});
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "js_fetch",
            prefix = "fetch",
            title = "Async Fetch API",
            description = "Try/catch JSON fetch boilerplate",
            category = "JavaScript",
            language = CodeLanguage.JAVASCRIPT,
            body = """
async function loadData(url) {
  try {
    const res = await fetch(url);
    const data = await res.json();
    console.log("Fetched:", data);
    return data;
  } catch (err) {
    console.error("Fetch error:", err);
  }
}
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "cs_main",
            prefix = "csmain",
            title = "C# Program Main",
            description = "Visual Studio 2022 C# console entry point",
            category = "C# / Kotlin / Python",
            language = CodeLanguage.CSHARP,
            body = """
using System;

namespace MyApp
{
    internal class Program
    {
        static void Main(string[] args)
        {
            Console.WriteLine("Hello from AB TEAM TOOL!");
        }
    }
}
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "kt_main",
            prefix = "ktmain",
            title = "Kotlin Main Function",
            description = "Starter Kotlin main() function with println",
            category = "C# / Kotlin / Python",
            language = CodeLanguage.KOTLIN,
            body = """
fun main() {
    println("Hello from AB TEAM TOOL Kotlin!")
}
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "py_main",
            prefix = "pymain",
            title = "Python Main Guard",
            description = "Standard Python 3 entry point guard",
            category = "C# / Kotlin / Python",
            language = CodeLanguage.PYTHON,
            body = """
def main() -> None:
    print("Hello from AB TEAM TOOL Python!")

if __name__ == "__main__":
    main()
""".trimIndent(),
        ),
        BuiltInCommand(
            id = "json_pkg",
            prefix = "pkg",
            title = "package.json Starter",
            description = "Minimal web project configuration JSON",
            category = "Config",
            language = CodeLanguage.JSON,
            body = """
{
  "name": "ab-team-project",
  "version": "1.0.0",
  "private": true,
  "scripts": {
    "start": "echo 'Open in Coding Lab Preview'"
  }
}
""".trimIndent(),
        ),
    )

    fun findMatchingCommand(
        text: String,
        cursorIndex: Int,
        customSnippets: List<CodeSnippet>,
    ): BuiltInCommand? {
        val safeCursor = cursorIndex.coerceIn(0, text.length)
        val lineStart = text.lastIndexOf('\n', startIndex = (safeCursor - 1).coerceAtLeast(0))
            .let { if (it == -1) 0 else it + 1 }
        val token = text.substring(lineStart, safeCursor)
            .substringAfterLast(' ')
            .substringAfterLast('\t')
            .trim()
        if (token.isEmpty()) return null

        val customMatch = customSnippets.firstOrNull {
            it.prefix.equals(token, ignoreCase = true)
        }
        if (customMatch != null) {
            return BuiltInCommand(
                id = "custom_${customMatch.id}",
                prefix = customMatch.prefix,
                title = "${customMatch.title} (${customMatch.prefix})",
                description = "Custom cloud snippet",
                category = "My Snippets",
                language = customMatch.languageEnum,
                body = customMatch.body,
                isBuiltIn = false,
            )
        }

        return builtInCommands.firstOrNull {
            it.prefix.equals(token, ignoreCase = true)
        }
    }

    fun expandAtCursor(
        text: String,
        cursorIndex: Int,
        command: BuiltInCommand,
    ): Pair<String, Int> {
        val safeCursor = cursorIndex.coerceIn(0, text.length)
        val lineStart = text.lastIndexOf('\n', startIndex = (safeCursor - 1).coerceAtLeast(0))
            .let { if (it == -1) 0 else it + 1 }
        val beforeCursorLine = text.substring(lineStart, safeCursor)
        val tokenStart = if (beforeCursorLine.endsWith(command.prefix, ignoreCase = true)) {
            safeCursor - command.prefix.length
        } else {
            safeCursor
        }
        val prefixText = text.substring(0, tokenStart)
        val suffixText = text.substring(safeCursor)
        val newText = prefixText + command.body + suffixText
        return newText to (tokenStart + command.body.length)
    }

    fun formatCodeSimple(content: String, language: CodeLanguage): String {
        val lines = content.replace("\r\n", "\n").split('\n')
        var indentLevel = 0
        val result = mutableListOf<String>()
        for (rawLine in lines) {
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                result.add("")
                continue
            }
            val decreaseBefore = when (language) {
                CodeLanguage.HTML -> trimmed.startsWith("</") && !trimmed.startsWith("<!")
                else -> trimmed.startsWith("}") || trimmed.startsWith("]") || trimmed.startsWith(")")
            }
            if (decreaseBefore && indentLevel > 0) indentLevel -= 1
            result.add("  ".repeat(indentLevel) + trimmed)
            val increaseAfter = when (language) {
                CodeLanguage.HTML -> {
                    val isTagOpen = trimmed.startsWith("<") &&
                        !trimmed.startsWith("</") &&
                        !trimmed.startsWith("<!") &&
                        !trimmed.endsWith("/>") &&
                        !trimmed.contains("</")
                    val voidTags = listOf("<meta", "<link", "<img", "<input", "<br", "<hr")
                    isTagOpen && voidTags.none { trimmed.lowercase().startsWith(it) }
                }
                CodeLanguage.PYTHON -> trimmed.endsWith(":")
                else -> trimmed.endsWith("{") || trimmed.endsWith("[")
            }
            if (increaseAfter) indentLevel += 1
        }
        return result.joinToString("\n")
    }
}
