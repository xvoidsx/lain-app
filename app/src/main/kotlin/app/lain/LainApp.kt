package app.lain

import android.app.Application
import app.lain.common.api.BrainChoiceStore
import app.lain.di.DatabaseHolder
import app.lain.feature.news.api.BriefingDaily
import app.lain.feature.news.api.BriefingMaker
import app.lain.feature.news.api.FileBriefingStore
import app.lain.llm.api.LlmEngine
import app.lain.memory.api.MemoryExtraction
import app.lain.memory.api.MemoryStore
import app.lain.models.api.BrainChoice
import app.lain.models.api.ModelRepository
import app.lain.tools.internal.news.NewsRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.flow.first
import java.io.File
import javax.inject.Inject

@HiltAndroidApp
class LainApp : Application() {
    @Inject lateinit var memory: MemoryStore

    @Inject lateinit var llm: LlmEngine

    @Inject lateinit var models: ModelRepository

    @Inject lateinit var brainChoice: BrainChoiceStore

    @Inject lateinit var database: DatabaseHolder

    // Lazy: the news repository is only built when the morning note runs, not at every app start
    @Inject lateinit var news: dagger.Lazy<NewsRepository>

    override fun onCreate() {
        super.onCreate()
        // T-079: the optional morning briefing note (off by default) runs without the screen
        BriefingDaily.current =
            BriefingDaily(
                context = this,
                repository = { news.get() },
                maker = BriefingMaker(FileBriefingStore(File(filesDir, "news/briefing.json"))),
                lang = { if (resources.configuration.locales[0]?.language == "de") "de" else "en" },
            )
        // T-114: the background extraction needs the chats (the database) and the brain in use.
        // T-267: the picked brain (as in the chat), not the default one: with LFM3-Omni as the new
        // default, phones that still run LFM3 1.7B or the Großes Gehirn would never extract otherwise.
        val db = database.db ?: return
        MemoryExtraction.current =
            MemoryExtraction(
                context = this,
                store = memory,
                llm = llm,
                brainPath = {
                    val picked = runCatching { brainChoice.selectedId.first() }.getOrNull()
                    val brain = BrainChoice.active(models.catalog, picked, models::isInstalled)
                    models.mainFile(brain).absolutePath.takeIf { models.isInstalled(brain) }
                },
                chats = db.chats(),
                messages = db.messages(),
            )
    }
}
