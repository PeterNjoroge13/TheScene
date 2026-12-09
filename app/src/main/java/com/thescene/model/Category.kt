package com.thescene.model

/** Event categories. `label` is what the UI shows. */
enum class Category(val label: String) {
    SOCIAL("Social"),
    SPORTS("Sports"),
    MUSIC("Music & Arts"),
    ACADEMIC("Academic"),
    CAREER("Career"),
    CULTURE("Culture"),
    FOOD("Free Food"),
    OTHER("Other");

    companion object {
        fun fromName(name: String): Category =
            entries.firstOrNull { it.name == name } ?: OTHER
    }
}
