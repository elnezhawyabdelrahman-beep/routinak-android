package com.routinak.app.assistant

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalCommandParserTest {
    @Test fun parsesEgyptianAddPhrases() {
        assertEquals(LocalCommand.Add("مذاكرة رياضيات"), LocalCommandParser.parse("ضيف مهمة مذاكرة رياضيات"))
        assertEquals(LocalCommand.Add("قراءة"), LocalCommandParser.parse("حط قراءة"))
    }

    @Test fun parsesDeleteAndCompletePhrases() {
        assertEquals(LocalCommand.Delete("مراجعة"), LocalCommandParser.parse("احذف مهمة مراجعة"))
        assertEquals(LocalCommand.Complete("الواجب"), LocalCommandParser.parse("خلصت الواجب"))
    }

    @Test fun parsesPostponeUntilTomorrow() {
        assertEquals(LocalCommand.PostponeToTomorrow("الجيم"), LocalCommandParser.parse("أجل مهمة الجيم لبكرة"))
    }

    @Test fun unknownCommandsAreNotExecuted() {
        assertEquals(LocalCommand.Unknown, LocalCommandParser.parse("رتب لي حياتي كلها"))
    }
}
