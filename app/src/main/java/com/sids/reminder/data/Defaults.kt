package com.sids.reminder.data

/** The default daily routine. Ids 1..11 are fixed so "restore defaults" keeps history intact. */
object Defaults {

    private const val STUDY_EN = "It is time for your study session. Start now."
    private const val STUDY_BN = "এখন তোমার পড়ার সময়। মনোযোগ দিয়ে পড়া শুরু করো।"

    private fun t(h: Int, m: Int) = h * 60 + m

    fun routine(): List<RoutineItem> = listOf(
        RoutineItem(
            id = 1, title = "Wake Up",
            message = "Good morning! It is time to wake up and start your day.",
            messageBn = "সুপ্রভাত! ঘুম থেকে ওঠার সময় হয়েছে। নতুন দিন শুরু করো।",
            startMin = t(5, 30), endMin = -1
        ),
        RoutineItem(
            id = 2, title = "Get Ready",
            message = "Time to get ready. Freshen up and prepare for your studies.",
            messageBn = "এখন তৈরি হওয়ার সময়। মুখ-হাত ধুয়ে প্রস্তুত হয়ে নাও।",
            startMin = t(6, 0), endMin = -1
        ),
        RoutineItem(
            id = 3, title = "Morning Reading",
            message = "It is time for your morning reading. Start now.",
            messageBn = STUDY_BN,
            startMin = t(6, 0), endMin = t(9, 30)
        ),
        RoutineItem(
            id = 4, title = "Break",
            message = "Break time. Rest, drink some water and relax your mind.",
            messageBn = "এখন বিরতির সময়। একটু বিশ্রাম নাও আর পানি পান করো।",
            startMin = t(9, 30), endMin = t(10, 30)
        ),
        RoutineItem(
            id = 5, title = "Study Session 01",
            message = STUDY_EN, messageBn = STUDY_BN,
            startMin = t(10, 30), endMin = t(13, 0)
        ),
        RoutineItem(
            id = 6, title = "Break",
            message = "Break time. Eat, rest and recharge for the next session.",
            messageBn = "এখন বিরতির সময়। খাওয়া-দাওয়া করো আর একটু বিশ্রাম নাও।",
            startMin = t(13, 0), endMin = t(15, 0)
        ),
        RoutineItem(
            id = 7, title = "Study Session 02",
            message = STUDY_EN, messageBn = STUDY_BN,
            startMin = t(15, 30), endMin = t(18, 0)
        ),
        RoutineItem(
            id = 8, title = "Tuition",
            message = "It is time for your tuition. Get ready and be on time.",
            messageBn = "এখন তোমার টিউশনের সময়। প্রস্তুত হয়ে যাও।",
            startMin = t(18, 0), endMin = t(19, 30)
        ),
        RoutineItem(
            id = 9, title = "Study Session 03",
            message = STUDY_EN, messageBn = STUDY_BN,
            startMin = t(19, 30), endMin = t(21, 30)
        ),
        RoutineItem(
            id = 10, title = "Break",
            message = "Short break. Stretch your body and drink some water.",
            messageBn = "এখন ছোট বিরতির সময়। একটু হাত-পা নাড়াও আর পানি পান করো।",
            startMin = t(21, 30), endMin = t(22, 0)
        ),
        RoutineItem(
            // Ends at 12:30 AM on the NEXT day (endMin 30 <= startMin 1320).
            id = 11, title = "Study Session 04",
            message = STUDY_EN, messageBn = STUDY_BN,
            startMin = t(22, 0), endMin = t(0, 30)
        )
    )
}
