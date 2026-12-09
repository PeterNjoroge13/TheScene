package com.thescene.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Sample events relative to today, so the feed always looks alive in a demo.
 * Used by [DemoEventStore], and by the feed's "Load demo events" menu item to
 * upload them to Firebase.
 */
object SeedData {

    private fun at(daysFromToday: Long, hour: Int, minute: Int = 0): Long =
        LocalDate.now().plusDays(daysFromToday)
            .atTime(LocalTime.of(hour, minute))
            .atZone(ZoneId.systemDefault())
            .toInstant().toEpochMilli()

    fun events(): List<Event> {
        val now = System.currentTimeMillis()
        return listOf(
            Event("seed-1", "Free Pizza + Game Night", "Computer Science Club",
                "Smash, Mario Kart and way too much pizza. Bring a friend!",
                "Iribe Center 0318", Category.SOCIAL.name, at(0, 19), 120, true, 42, now),
            Event("seed-2", "Terps vs. Michigan (Men's Basketball)", "Terrapin Athletics",
                "Wear red. Student section opens 1 hour before tip-off.",
                "Xfinity Center", Category.SPORTS.name, at(1, 20), 150, false, 310, now),
            Event("seed-3", "Open Mic Night", "Art Attack",
                "Sign-ups at the door. Music, poetry, comedy, anything goes.",
                "Stamp Student Union - Hoff Theater", Category.MUSIC.name, at(2, 20, 30), 120, false, 57, now),
            Event("seed-4", "Resume Review Drop-in", "University Career Center",
                "Walk in with a printed resume and get feedback in 15 minutes.",
                "Hornbake Library 0126", Category.CAREER.name, at(3, 13), 180, false, 18, now),
            Event("seed-5", "African Students Association Mixer", "African Students Association",
                "Music, food and meet the new members. Everyone welcome.",
                "Stamp - Atrium", Category.CULTURE.name, at(4, 18), 120, true, 76, now),
            Event("seed-6", "Study Jam: Finals Edition", "Society of Women Engineers",
                "Quiet floor, snacks, and upperclassmen tutors for 100/200 level classes.",
                "McKeldin Library 2nd Floor", Category.ACADEMIC.name, at(5, 17), 240, true, 23, now),
            Event("seed-7", "Winter Concert", "UMD Gospel Choir",
                "Annual winter concert. Free for students with ID.",
                "The Clarice - Dekelboum Hall", Category.MUSIC.name, at(9, 19, 30), 120, false, 120, now),
            Event("seed-8", "Board Game Social", "Tabletop Club",
                "Catan, Codenames, Wingspan. No experience needed.",
                "Stamp - Room 2116", Category.SOCIAL.name, at(12, 18), 180, false, 15, now),
        )
    }
}
