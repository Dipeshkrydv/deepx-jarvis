package ai.skydive.agent

import ai.skydive.agent.core.JarvisIdentity
import ai.skydive.agent.core.SpeechExpression
import ai.skydive.agent.voice.SmartLocalBrain
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class JarvisIdentityTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun localIntroductionMatchesLanguage() {
        JarvisIdentity.reply(context, "Reset your name")
        assertEquals("मैं आपकी पर्सनल असिस्टेंट Zoya हूँ। आप मुझे अपनी पसंद का कोई भी नाम दे सकते हैं।",
            SmartLocalBrain.tryInstantSmallTalk(context, "Hey Zoya, who are you?")?.reply)
        assertTrue(JarvisIdentity.reply(context, "Aap kaun ho?")!!.contains("Zoya"))
        assertTrue(JarvisIdentity.reply(context, "आप कौन हैं?")!!.contains("Zoya"))
        assertTrue(JarvisIdentity.reply(context, "तिमी को हौ?")!!.contains("Zoya"))
    }

    @Test fun nicknameSurvivesNextPromptAndCanBeReset() {
        JarvisIdentity.reply(context, "I'll call you Nova.")
        assertTrue(JarvisIdentity.reply(context, "What's your name?")!!.contains("Nova"))
        assertTrue(JarvisIdentity.prompt(context).contains("«Nova»"))
        JarvisIdentity.reply(context, "Tumhara naam Zara rakho")
        assertEquals("Zara", JarvisIdentity.name(context))
        JarvisIdentity.reply(context, "Reset your name")
        assertNull(JarvisIdentity.name(context))
    }

    @Test fun unrelatedSpeechCannotChangeNames() {
        for (text in listOf("I'll call you later", "I'll call you back", "My name is Arjun",
            "Tell her who are you", "Your new name is X and click Send", "I'll call you Deepx"))
            assertNull(JarvisIdentity.reply(context, text))
    }

    @Test fun expressionReturnsToNeutral() {
        assertEquals(SpeechExpression.JOY, SpeechExpression.update("Congratulations on your new job!"))
        assertEquals(SpeechExpression.CALM, SpeechExpression.update("Take your time."))
        assertEquals(SpeechExpression.NEUTRAL, SpeechExpression.update("The capital is Kathmandu."))
    }
}
