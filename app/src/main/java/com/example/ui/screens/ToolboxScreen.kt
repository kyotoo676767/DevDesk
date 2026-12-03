package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.components.CodeViewerBlock
import com.example.ui.components.DevCard
import com.example.ui.components.FilterChipBar
import com.example.ui.theme.LocalDevDeskColors
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.util.ClipboardUtils
import com.example.util.ToolboxEngine
import kotlin.math.roundToInt

private enum class ToolboxUtility(val label: String) {
    JSON("JSON Formatter"),
    CHAR_COUNTER("Character Counter"),
    WORD_COUNTER("Word Counter"),
    TEXT_CASE("Text Case"),
    BASE64("Base64"),
    TIMESTAMP("Timestamp"),
    COLOR_PICKER("Color Picker"),
    REGEX("Regex Tester")
}

@Composable
fun ToolboxScreen(
    onCopyNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTool by remember { mutableStateOf(ToolboxUtility.JSON) }

    val copyWithFeedback: (String, String) -> Unit = { label, value ->
        ClipboardUtils.copyText(context, label, value)
        onCopyNotify("$label copied.")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .testTag("toolbox_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "All utilities run strictly offline on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FilterChipBar(
                options = ToolboxUtility.entries.map { it.label },
                selected = selectedTool.label,
                onSelect = { chosen ->
                    selectedTool = ToolboxUtility.entries.first { it.label == chosen }
                }
            )

            when (selectedTool) {
                ToolboxUtility.JSON -> JsonFormatterTool(onCopy = copyWithFeedback)
                ToolboxUtility.CHAR_COUNTER -> CharacterCounterTool()
                ToolboxUtility.WORD_COUNTER -> WordCounterTool()
                ToolboxUtility.TEXT_CASE -> TextCaseConverterTool(onCopy = copyWithFeedback)
                ToolboxUtility.BASE64 -> Base64Tool(onCopy = copyWithFeedback)
                ToolboxUtility.TIMESTAMP -> TimestampConverterTool(onCopy = copyWithFeedback)
                ToolboxUtility.COLOR_PICKER -> ColorPickerTool(onCopy = copyWithFeedback)
                ToolboxUtility.REGEX -> RegexTesterTool()
            }

            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
private fun JsonFormatterTool(onCopy: (String, String) -> Unit) {
    var input by remember {
        mutableStateOf("{\"app\":\"DevDesk\",\"offline\":true,\"modules\":[\"projects\",\"tasks\",\"notes\"]}")
    }
    var output by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    DevCard {
        Text("JSON Formatter", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it
                errorMsg = null
            },
            label = { Text("Input JSON") },
            textStyle = MonoCodeStyle,
            minLines = 5,
            maxLines = 10,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toolbox_json_input")
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    ToolboxEngine.formatJson(input, 2).fold(
                        onSuccess = {
                            output = it
                            errorMsg = null
                        },
                        onFailure = { errorMsg = it.message }
                    )
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("toolbox_json_format_button")
            ) {
                Text("Format (2sp)")
            }
            OutlinedButton(
                onClick = {
                    ToolboxEngine.minifyJson(input).fold(
                        onSuccess = {
                            output = it
                            errorMsg = null
                        },
                        onFailure = { errorMsg = it.message }
                    )
                },
                shape = MaterialTheme.shapes.small
            ) {
                Text("Minify")
            }
            OutlinedButton(
                onClick = {
                    input = ""
                    output = ""
                    errorMsg = null
                },
                shape = MaterialTheme.shapes.small
            ) {
                Text("Clear")
            }
        }
        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMsg!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (output.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            CodeViewerBlock(
                code = output,
                headerLabel = "Formatted JSON",
                onCopy = { onCopy("Formatted JSON", output) },
                maxLinesPreview = 24
            )
        }
    }
}

@Composable
private fun CharacterCounterTool() {
    var text by remember { mutableStateOf("") }
    val metrics = remember(text) { ToolboxEngine.analyzeText(text) }

    DevCard {
        Text("Character Counter", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Paste or type text") },
            minLines = 5,
            maxLines = 10,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toolbox_char_input")
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile("Characters", metrics.characters.toString(), Modifier.weight(1f))
            MetricTile("No Spaces", metrics.charactersNoSpaces.toString(), Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile("Lines", metrics.lines.toString(), Modifier.weight(1f))
            MetricTile("UTF-8 Bytes", metrics.bytesUtf8.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun WordCounterTool() {
    var text by remember { mutableStateOf("") }
    val metrics = remember(text) { ToolboxEngine.analyzeText(text) }

    DevCard {
        Text("Word Counter", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Paste or type text") },
            minLines = 5,
            maxLines = 10,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toolbox_word_input")
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile("Total Words", metrics.words.toString(), Modifier.weight(1f))
            MetricTile("Unique Words", metrics.uniqueWords.toString(), Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile("Paragraphs", metrics.paragraphs.toString(), Modifier.weight(1f))
            MetricTile("Read Time", "${metrics.readingMinutes} min", Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun TextCaseConverterTool(onCopy: (String, String) -> Unit) {
    var input by remember { mutableStateOf("devDesk workspace_tool-demo") }

    val conversions = remember(input) {
        listOf(
            "camelCase" to ToolboxEngine.toCamelCase(input),
            "PascalCase" to ToolboxEngine.toPascalCase(input),
            "snake_case" to ToolboxEngine.toSnakeCase(input),
            "kebab-case" to ToolboxEngine.toKebabCase(input),
            "UPPER_SNAKE" to ToolboxEngine.toUpperSnakeCase(input),
            "Title Case" to ToolboxEngine.toTitleCase(input),
            "lowercase" to input.lowercase(),
            "UPPERCASE" to input.uppercase()
        )
    }

    DevCard {
        Text("Text Case Converter", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Source text") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toolbox_case_input")
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            conversions.forEach { (label, result) ->
                CopyValueRow(
                    label = label,
                    value = result,
                    onCopy = { onCopy(label, result) }
                )
            }
        }
    }
}

@Composable
private fun Base64Tool(onCopy: (String, String) -> Unit) {
    var mode by remember { mutableStateOf("Encode") }
    var input by remember { mutableStateOf("DevDesk offline workspace") }
    var output by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    DevCard {
        Text("Base64 Encode / Decode", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(10.dp))
        FilterChipBar(
            options = listOf("Encode", "Decode"),
            selected = mode,
            onSelect = {
                mode = it
                errorMsg = null
            }
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it
                errorMsg = null
            },
            label = { Text(if (mode == "Encode") "Plain text" else "Base64 input") },
            textStyle = MonoCodeStyle,
            minLines = 3,
            maxLines = 6,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toolbox_base64_input")
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                if (mode == "Encode") {
                    output = ToolboxEngine.encodeBase64(input)
                    errorMsg = null
                } else {
                    ToolboxEngine.decodeBase64(input).fold(
                        onSuccess = {
                            output = it
                            errorMsg = null
                        },
                        onFailure = { errorMsg = it.message }
                    )
                }
            },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.testTag("toolbox_base64_run_button")
        ) {
            Text(mode)
        }
        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        if (output.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            CodeViewerBlock(
                code = output,
                headerLabel = if (mode == "Encode") "Encoded Base64" else "Decoded UTF-8",
                onCopy = { onCopy("Base64 output", output) },
                showLineNumbers = false
            )
        }
    }
}

@Composable
private fun TimestampConverterTool(onCopy: (String, String) -> Unit) {
    var epochInput by remember { mutableStateOf((System.currentTimeMillis() / 1000L).toString()) }
    var dateInput by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ToolboxEngine.TimestampConversion?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    DevCard {
        Text("Timestamp Converter", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val nowSec = (System.currentTimeMillis() / 1000L).toString()
                    epochInput = nowSec
                    ToolboxEngine.fromEpochInput(nowSec).onSuccess {
                        result = it
                        errorMsg = null
                    }
                },
                shape = MaterialTheme.shapes.small
            ) {
                Text("Use Current Time")
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = epochInput,
            onValueChange = {
                epochInput = it
                errorMsg = null
            },
            label = { Text("Unix timestamp (seconds or ms)") },
            textStyle = MonoCodeStyle,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toolbox_epoch_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                ToolboxEngine.fromEpochInput(epochInput).fold(
                    onSuccess = {
                        result = it
                        errorMsg = null
                    },
                    onFailure = { errorMsg = it.message }
                )
            },
            shape = MaterialTheme.shapes.small
        ) {
            Text("Convert Unix to Date")
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = dateInput,
            onValueChange = {
                dateInput = it
                errorMsg = null
            },
            label = { Text("Date string (YYYY-MM-DD or YYYY-MM-DD HH:mm:ss)") },
            textStyle = MonoCodeStyle,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                ToolboxEngine.fromIsoDateInput(dateInput).fold(
                    onSuccess = {
                        result = it
                        epochInput = it.epochSeconds.toString()
                        errorMsg = null
                    },
                    onFailure = { errorMsg = it.message }
                )
            },
            shape = MaterialTheme.shapes.small
        ) {
            Text("Convert Date to Unix")
        }

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        result?.let { conv ->
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CopyValueRow("Unix (seconds)", conv.epochSeconds.toString()) {
                    onCopy("Unix seconds", conv.epochSeconds.toString())
                }
                CopyValueRow("Unix (ms)", conv.epochMillis.toString()) {
                    onCopy("Unix ms", conv.epochMillis.toString())
                }
                CopyValueRow("UTC ISO-8601", conv.utcIso) {
                    onCopy("UTC ISO", conv.utcIso)
                }
                CopyValueRow("Local Time", conv.localReadable) {
                    onCopy("Local time", conv.localReadable)
                }
            }
        }
    }
}

@Composable
private fun ColorPickerTool(onCopy: (String, String) -> Unit) {
    var red by remember { mutableIntStateOf(30) }
    var green by remember { mutableIntStateOf(58) }
    var blue by remember { mutableIntStateOf(95) }

    val color = Color(red, green, blue)
    val hex = ToolboxEngine.rgbToHex(red, green, blue)
    val rgb = "rgb($red, $green, $blue)"
    val (h, s, l) = ToolboxEngine.rgbToHsl(red, green, blue)
    val hsl = "hsl($h, $s%, $l%)"

    val quickSwatches = remember {
        listOf(
            Triple(30, 58, 95),
            Triple(20, 24, 32),
            Triple(74, 93, 115),
            Triple(46, 94, 78),
            Triple(138, 99, 43),
            Triple(163, 57, 57)
        )
    }

    DevCard {
        Text("Color Picker", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quickSwatches.forEach { (sr, sg, sb) ->
                Surface(
                    onClick = {
                        red = sr
                        green = sg
                        blue = sb
                    },
                    shape = RoundedCornerShape(6.dp),
                    color = Color(sr, sg, sb),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(34.dp)
                ) {}
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        ColorChannelSlider("R", red) { red = it }
        ColorChannelSlider("G", green) { green = it }
        ColorChannelSlider("B", blue) { blue = it }
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CopyValueRow("HEX", hex) { onCopy("HEX", hex) }
            CopyValueRow("RGB", rgb) { onCopy("RGB", rgb) }
            CopyValueRow("HSL", hsl) { onCopy("HSL", hsl) }
        }
    }
}

@Composable
private fun ColorChannelSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "$label ${value.toString().padStart(3, ' ')}",
            style = MonoSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(46.dp)
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt()) },
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RegexTesterTool() {
    var pattern by remember { mutableStateOf("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b") }
    var testText by remember { mutableStateOf("Contact dev@example.org or team.lead@campus.edu for details.") }
    var ignoreCase by remember { mutableStateOf(true) }
    var multiline by remember { mutableStateOf(false) }
    var dotAll by remember { mutableStateOf(false) }

    val evaluation = remember(pattern, testText, ignoreCase, multiline, dotAll) {
        ToolboxEngine.evaluateRegex(pattern, testText, ignoreCase, multiline, dotAll)
    }

    DevCard {
        Text("Regex Tester", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = pattern,
            onValueChange = { pattern = it },
            label = { Text("Pattern") },
            textStyle = MonoCodeStyle,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toolbox_regex_pattern")
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = ignoreCase,
                onClick = { ignoreCase = !ignoreCase },
                label = { Text("Ignore case (i)") }
            )
            FilterChip(
                selected = multiline,
                onClick = { multiline = !multiline },
                label = { Text("Multiline (m)") }
            )
            FilterChip(
                selected = dotAll,
                onClick = { dotAll = !dotAll },
                label = { Text("DotAll (s)") }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = testText,
            onValueChange = { testText = it },
            label = { Text("Test string") },
            textStyle = MonoCodeStyle,
            minLines = 4,
            maxLines = 8,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toolbox_regex_text")
        )
        Spacer(modifier = Modifier.height(12.dp))

        evaluation.fold(
            onFailure = { err ->
                Text(
                    text = err.message ?: "Invalid pattern",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            },
            onSuccess = { matches ->
                Text(
                    text = "${matches.size} match${if (matches.size == 1) "" else "es"} found",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                val highlightBg = MaterialTheme.colorScheme.primaryContainer
                val highlightFg = MaterialTheme.colorScheme.onPrimaryContainer
                val annotated = remember(testText, matches, highlightBg, highlightFg) {
                    buildAnnotatedString {
                        var cursor = 0
                        matches.forEach { m ->
                            if (m.start >= cursor && m.endExclusive <= testText.length) {
                                append(testText.substring(cursor, m.start))
                                withStyle(SpanStyle(background = highlightBg, color = highlightFg)) {
                                    append(testText.substring(m.start, m.endExclusive))
                                }
                                cursor = m.endExclusive
                            }
                        }
                        if (cursor < testText.length) {
                            append(testText.substring(cursor))
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = annotated,
                        style = MonoCodeStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                if (matches.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    matches.take(15).forEachIndexed { idx, m ->
                        Text(
                            text = "#${idx + 1} [${m.start}..${m.endExclusive}]: ${m.value}",
                            style = MonoSmallStyle,
                            color = LocalDevDeskColors.current.textMuted
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun CopyValueRow(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalDevDeskColors.current.textMuted
                )
                Text(
                    text = value.ifEmpty { "-" },
                    style = MonoCodeStyle,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
