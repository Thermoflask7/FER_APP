package zaragoza.mateo.ferpantallas.viewmodels

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import zaragoza.mateo.ferpantallas.modelos.EducationLevel
import zaragoza.mateo.ferpantallas.modelos.NoticeCategory
import zaragoza.mateo.ferpantallas.modelos.ScholarshipProfile
import zaragoza.mateo.ferpantallas.notificaciones.NotificationTopics
import zaragoza.mateo.ferpantallas.notificaciones.TopicSubscriber

class AboutYouViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = application.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
    private val topicSubscriber = TopicSubscriber.get(application)

    var welcomeCompleted by mutableStateOf(preferences.contains(PROFILE_KEY))
        private set

    var level by mutableStateOf(readLevel())
        private set

    var profile by mutableStateOf(readProfile())
        private set

    var notices by mutableStateOf(readNotices())
        private set

    init {
        syncTopics()
    }

    fun saveWelcome(profile: ScholarshipProfile, level: EducationLevel) {
        this.profile = profile
        this.level = level
        preferences.edit()
            .putString(PROFILE_KEY, profile.name)
            .putString(LEVEL_KEY, level.name)
            .apply()
        welcomeCompleted = true
        syncTopics()
    }

    fun reset() {
        level = EducationLevel.UNIVERSIDAD
        profile = ScholarshipProfile.ASPIRANTE
        notices = DEFAULT_NOTICES
        welcomeCompleted = false
        preferences.edit().remove(PROFILE_KEY).remove(LEVEL_KEY).remove(NOTICES_KEY).apply()
        syncTopics()
    }

    fun onLevelSelected(level: EducationLevel) {
        this.level = level
        if (welcomeCompleted) {
            preferences.edit().putString(LEVEL_KEY, level.name).apply()
        }
        syncTopics()
    }

    fun onProfileSelected(profile: ScholarshipProfile) {
        this.profile = profile
        if (welcomeCompleted) {
            preferences.edit().putString(PROFILE_KEY, profile.name).apply()
        }
        syncTopics()
    }

    fun onNoticeToggled(notice: NoticeCategory) {
        notices = if (notice in notices) notices - notice else notices + notice
        preferences.edit().putStringSet(NOTICES_KEY, notices.map { it.name }.toSet()).apply()
        syncTopics()
    }

    private fun syncTopics() {
        val wanted = if (welcomeCompleted) {
            NotificationTopics.topics(notices, profile.slug, level.slug)
        } else {
            emptySet()
        }
        topicSubscriber.sync(wanted)
    }

    private fun readLevel(): EducationLevel {
        val stored = preferences.getString(LEVEL_KEY, null)
        return EducationLevel.entries.firstOrNull { it.name == stored }
            ?: EducationLevel.UNIVERSIDAD
    }

    private fun readProfile(): ScholarshipProfile {
        val stored = preferences.getString(PROFILE_KEY, null)
        return ScholarshipProfile.entries.firstOrNull { it.name == stored }
            ?: ScholarshipProfile.BECADO
    }

    private fun readNotices(): Set<NoticeCategory> {
        val stored = preferences.getStringSet(NOTICES_KEY, null) ?: return DEFAULT_NOTICES
        return NoticeCategory.entries.filter { it.name in stored }.toSet()
    }

    private companion object {
        const val PREFS_FILE = "ajustes"
        const val PROFILE_KEY = "perfil"
        const val LEVEL_KEY = "nivel"
        const val NOTICES_KEY = "avisos"

        val DEFAULT_NOTICES = setOf(
            NoticeCategory.CONVOCATORIAS,
            NoticeCategory.RENOVACION,
            NoticeCategory.EVENTOS_SOCIALES,
            NoticeCategory.ANUNCIOS,
        )
    }
}
