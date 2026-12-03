package zaragoza.mateo.ferpantallas.notificaciones

import zaragoza.mateo.ferpantallas.modelos.NoticeCategory

object NotificationTopics {
    fun topics(notices: Set<NoticeCategory>, audience: String, level: String): Set<String> =
        notices.map { notice ->
            when (notice) {
                NoticeCategory.EVENTOS_SOCIALES -> "events-$audience-$level"
                NoticeCategory.CONVOCATORIAS -> "posts-convocatorias-$audience-$level"
                NoticeCategory.RENOVACION -> "posts-renovacion-$audience-$level"
                NoticeCategory.ANUNCIOS -> "posts-anuncios-$audience-$level"
            }
        }.toSet()
}
