package com.routinak.app.assistant

sealed interface LocalCommand {
    data class Add(val title: String) : LocalCommand
    data class Delete(val title: String) : LocalCommand
    data class Complete(val title: String) : LocalCommand
    data class PostponeToTomorrow(val title: String) : LocalCommand
    data object Unknown : LocalCommand
}

object LocalCommandParser {
    fun parse(raw: String): LocalCommand {
        val text = raw.trim()
            .replace("،", " ")
            .replace("؟", "")
            .replace(Regex("\\s+"), " ")
        if (text.isBlank()) return LocalCommand.Unknown

        val add = Regex("^(?:ضيف(?:لي)?|أضف|اضف|حط(?:لي)?|سجل|اعمل)\\s+(?:(?:مهمة|مهمه)\\s+)?(.+)$").find(text)
        if (add != null) return add.groupValues[1].trim().takeIf { it.isNotBlank() }?.let(LocalCommand::Add) ?: LocalCommand.Unknown

        val delete = Regex("^(?:احذف|إحذف|امسح|شيل|الغِ|إلغي)\\s+(?:(?:مهمة|مهمه)\\s+)?(.+)$").find(text)
        if (delete != null) return delete.groupValues[1].trim().takeIf { it.isNotBlank() }?.let(LocalCommand::Delete) ?: LocalCommand.Unknown

        val complete = Regex("^(?:خلصت|أنجزت|انجزت|تم|علّمت)\\s+(?:(?:مهمة|مهمه)\\s+)?(.+)$").find(text)
        if (complete != null) return complete.groupValues[1].trim().takeIf { it.isNotBlank() }?.let(LocalCommand::Complete) ?: LocalCommand.Unknown

        val postpone = Regex("^(?:أجل|اجل|أخّر|اخر|رحّل|رحل|انقل)\\s+(?:(?:مهمة|مهمه)\\s+)?(.+?)\\s+(?:لبكرة|لبكره|غدًا|غدا|بكرة|بكره)$").find(text)
        if (postpone != null) return postpone.groupValues[1].trim().takeIf { it.isNotBlank() }?.let(LocalCommand::PostponeToTomorrow) ?: LocalCommand.Unknown

        return LocalCommand.Unknown
    }
}
