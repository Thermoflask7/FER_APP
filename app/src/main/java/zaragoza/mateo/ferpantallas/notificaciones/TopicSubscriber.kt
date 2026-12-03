package zaragoza.mateo.ferpantallas.notificaciones

import android.content.Context
import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

interface TopicMessaging {
    suspend fun subscribe(topic: String): Boolean
    suspend fun unsubscribe(topic: String): Boolean
}

interface TopicStore {
    fun read(): Set<String>
    fun save(topics: Set<String>)
}

class TopicSubscriber(
    private val messaging: TopicMessaging,
    private val store: TopicStore,
    private val scope: CoroutineScope,
) {
    private val mutex = Mutex()

    @Volatile
    private var wanted: Set<String>? = null

    fun sync(topics: Set<String>) {
        wanted = topics
        scope.launch { apply() }
    }

    private suspend fun apply() = mutex.withLock {
        val wanted = wanted ?: return@withLock
        var current = store.read()

        for (topic in (current - wanted).sorted()) {
            if (messaging.unsubscribe(topic)) {
                current = current - topic
                store.save(current)
            }
        }
        for (topic in (wanted - current).sorted()) {
            if (messaging.subscribe(topic)) {
                current = current + topic
                store.save(current)
            }
        }
    }

    companion object {
        @Volatile
        private var instance: TopicSubscriber? = null

        fun get(context: Context): TopicSubscriber =
            instance ?: synchronized(this) {
                instance ?: TopicSubscriber(
                    messaging = FirebaseTopicMessaging,
                    store = PrefsTopicStore(context.applicationContext),
                    scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
                ).also { instance = it }
            }
    }
}

private object FirebaseTopicMessaging : TopicMessaging {
    override suspend fun subscribe(topic: String) =
        FirebaseMessaging.getInstance().subscribeToTopic(topic).succeeded("subscribe", topic)

    override suspend fun unsubscribe(topic: String) =
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).succeeded("unsubscribe", topic)

    private suspend fun Task<Void>.succeeded(action: String, topic: String): Boolean =
        suspendCoroutine { continuation ->
            addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("TopicSubscriber", "Could not $action $topic", task.exception)
                }
                continuation.resume(task.isSuccessful)
            }
        }
}

private class PrefsTopicStore(context: Context) : TopicStore {
    private val prefs = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)

    override fun read(): Set<String> = prefs.getStringSet(KEY, null).orEmpty().toSet()

    override fun save(topics: Set<String>) {
        prefs.edit().putStringSet(KEY, topics).apply()
    }

    private companion object {
        const val PREFS_FILE = "notificaciones"
        const val KEY = "push_topics"
    }
}
