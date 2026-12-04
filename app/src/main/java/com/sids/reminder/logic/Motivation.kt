package com.sids.reminder.logic

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

data class Motivation(
    val title: String,
    val message: String,
    val challenge: String,
    val action: String
)

/**
 * 8 weeks x 7 days of original, offline motivation. Week 1 starts in the week of first use and
 * the cycle only repeats after all 8 weeks have been shown.
 */
object MotivationBank {

    const val WEEKS = 8

    private fun m(title: String, message: String, challenge: String, action: String) =
        Motivation(title, message, challenge, action)

    // Index 0 = Monday ... 6 = Sunday
    val weeks: List<List<Motivation>> = listOf(
        // Week 1 - Start strong
        listOf(
            m("Begin Before You Feel Ready", "Motivation follows action. Open your book and the energy will catch up.", "Study 25 minutes without touching your phone.", "Put your phone in another room before the first session."),
            m("One Page at a Time", "Big syllabuses are finished by small, repeated pages.", "Finish exactly 10 pages or 10 questions today.", "Write today's page target on a sticky note."),
            m("Make Your Desk Ready", "A clear desk is a quiet invitation to focus.", "Clear your desk fully before your first session.", "Keep only today's book, a pen and water on the desk."),
            m("Protect Your First Hour", "How you spend the first hour sets the tone for the whole day.", "Do your hardest subject first today.", "Choose tomorrow's hardest topic tonight and write it down."),
            m("Small Wins Count", "Every completed task is proof that you keep your word to yourself.", "Mark every task done on time today.", "Tap Complete right after each session ends."),
            m("Review Before You Rest", "A short review tonight saves hours of relearning later.", "Spend 10 minutes recalling what you studied this week.", "Close the book and write 5 things you remember."),
            m("Plan the Week", "A plan on paper beats a plan in your head.", "List your top 3 goals for the coming week.", "Check your routine times and adjust one if needed.")
        ),
        // Week 2 - Deep focus
        listOf(
            m("Single-Task Mind", "One subject, one session, full attention.", "Study one subject for a whole session without switching.", "Close every tab and app that is not your study material."),
            m("Beat the Distraction", "Distraction is a habit, and habits can be replaced.", "Notice each urge to check your phone, but do not act on it.", "Keep a tally on paper and aim for a lower number tomorrow."),
            m("Timer Power", "A short timer makes starting easy and stopping optional.", "Do two 25-minute focus rounds with a 5-minute rest between.", "Set a timer before you open your book."),
            m("Quiet Environment", "Silence is a study tool.", "Study in the quietest spot you can find today.", "Tell your family your focus hours so they can help."),
            m("Read With a Question", "Reading with a question in mind keeps your brain awake.", "Write a question before each chapter and answer it after.", "Turn each section heading into a question."),
            m("Eyes Up, Stretch Out", "Good focus needs a rested body.", "Stretch for 2 minutes after every session.", "Stand up, roll your shoulders and look far away for 20 seconds."),
            m("Reflect on Focus", "Notice when you focus best and protect that time.", "Find your most focused hour of this week.", "Write down what made it work and repeat it.")
        ),
        // Week 3 - Consistency
        listOf(
            m("Show Up Again", "Consistency beats intensity every single time.", "Start every session within 5 minutes of the reminder.", "When the reminder rings, stand up and go straight to your desk."),
            m("Never Zero", "On a bad day, do the minimum, but never nothing.", "Study at least 15 minutes even if you feel tired.", "Pick the easiest topic and just begin."),
            m("Habit Stacking", "Attach studying to something you already do every day.", "Open your book right after a meal or prayer.", "Place your book where you will see it after that habit."),
            m("Trust the Routine", "The routine decides, so your mood does not have to.", "Follow the plan exactly as scheduled today.", "Do not negotiate with yourself; just start the next task."),
            m("Honest Check-In", "Honesty with yourself is the first step to progress.", "Review which tasks you completed this week.", "Open Progress and note one pattern you see."),
            m("Fix the Weak Slot", "Every routine has a weak spot. Find it and fix it.", "Pick your hardest time slot and prepare for it.", "Adjust the reminder or the task so it feels realistic."),
            m("Rest Is Part of the Plan", "Rest keeps your routine alive for the long run.", "Take one proper, screen-free break today.", "Walk outside or talk with family for 15 minutes.")
        ),
        // Week 4 - Resilience
        listOf(
            m("Mistakes Are Data", "Every wrong answer shows you exactly what to fix.", "Redo three questions you got wrong earlier.", "Write the correct method next to each mistake."),
            m("Stay Calm Under Pressure", "Steady breathing steadies the mind.", "Take five slow breaths before a difficult topic.", "Breathe in for 4 seconds and out for 6 seconds, five times."),
            m("Comeback Day", "Missing a task is a pause, not a failure.", "Catch up on one task you missed this week.", "Choose the missed topic and give it a short session today."),
            m("Difficult Means Growing", "Hard topics are where your brain grows fastest.", "Spend 20 minutes on a topic you usually avoid.", "Break it into three small parts and start with part one."),
            m("Talk to Yourself Kindly", "Speak to yourself the way you would to a good friend.", "Replace one negative thought with a helpful one.", "Write 'I can learn this step by step' on your notebook."),
            m("Ask for Help", "Asking a question is a sign of strength.", "Write down your 3 biggest doubts and ask a teacher or friend.", "Message or ask one person before the day ends."),
            m("Look How Far You Came", "Progress is easier to see when you look back.", "Compare your first week's work with this week's.", "List three things you understand now that you did not before.")
        ),
        // Week 5 - Active learning
        listOf(
            m("Recall, Don't Reread", "Testing yourself works better than reading again.", "Close the book and write everything you remember.", "After each chapter, recall for 3 minutes before checking."),
            m("Teach It Out Loud", "If you can explain it simply, you understand it.", "Explain one topic out loud as if teaching a friend.", "Pick a topic and speak for 2 minutes without notes."),
            m("Make Your Own Questions", "Writing questions shows you what really matters.", "Write 5 exam-style questions from today's lesson.", "Answer them tomorrow morning without notes."),
            m("Spaced Review", "Meeting a topic again after a gap makes it stay.", "Revise a topic from three days ago for 10 minutes.", "Write the date next to each topic so you know when to review."),
            m("Draw the Idea", "Pictures and diagrams hold ideas in memory.", "Draw a simple diagram or chart for one topic.", "Use one page and only a few words."),
            m("Practice Under Time", "Timed practice builds exam calm.", "Solve a short set of questions within a fixed time.", "Set a timer and do not check answers until it ends."),
            m("Summarise the Week", "A one-page summary turns scattered facts into a map.", "Write a one-page summary of this week's study.", "Keep it on your desk for quick review.")
        ),
        // Week 6 - Energy and wellbeing
        listOf(
            m("Sleep Is Study", "Your brain stores what you learned while you sleep.", "Go to bed on time tonight.", "Put your phone away 30 minutes before sleep."),
            m("Water and Light", "A hydrated body thinks better.", "Drink water at every break today.", "Keep a bottle on your desk."),
            m("Move Your Body", "Movement wakes up the mind.", "Do 5 minutes of light exercise between sessions.", "Try walking, stretching or a few simple exercises."),
            m("Eat for Energy", "Steady meals give steady focus.", "Have a proper meal and avoid heavy snacks before study.", "Add fruit or nuts as a break snack."),
            m("Digital Calm", "Less noise outside makes more room for ideas inside.", "Spend one full break without your phone.", "Look out of the window or talk to someone."),
            m("Gratitude Minute", "Gratitude lifts your mood and your effort.", "Write down three things you are thankful for.", "Include one person who supports your studies."),
            m("Reset Day", "Rest on purpose so you can work with purpose.", "Tidy your space and prepare for the new week.", "Pack your bag and set out tomorrow's books.")
        ),
        // Week 7 - Confidence
        listOf(
            m("You Are Capable", "You have already learned hard things before.", "Solve one question that felt too hard last week.", "Start with what you know and write each step."),
            m("Aim Higher by One", "Stretch a little beyond today's comfort.", "Add one extra question or page beyond your plan.", "Do the extra work first, before you feel tired."),
            m("Be the Example", "Your discipline can inspire the people around you.", "Keep every promise to your schedule today.", "End the day by completing every task you can."),
            m("Quiet Confidence", "Preparation is the real source of confidence.", "Revise your weakest topic until it feels familiar.", "Revise it in two short rounds instead of one long one."),
            m("Picture the Goal", "See the result you want, then do the work to reach it.", "Spend one minute picturing your goal before you study.", "Then write one step that moves you toward it today."),
            m("Celebrate Progress", "Notice your effort, not only your results.", "Reward yourself after a completed day.", "Choose a small, healthy treat or a favourite activity."),
            m("Practice Test Day", "Practise the way you want to perform.", "Do a full timed practice set of questions.", "Mark it honestly and list two things to improve.")
        ),
        // Week 8 - Finish strong
        listOf(
            m("Final Push", "The last stretch is where strong students are made.", "Complete every session with full focus today.", "Start each session right at the reminder."),
            m("Fix the Last Gaps", "Closing small gaps raises your whole level.", "List your 5 weakest topics and cover two of them.", "Spend your next session on the weakest topic first."),
            m("Keep the Rhythm", "Do not change what is already working.", "Follow your routine and avoid new, risky methods.", "Stick to the same wake-up and sleep times."),
            m("Stay Curious", "There is always something more to learn.", "Learn one new thing beyond your syllabus.", "Spend 10 minutes reading about something that interests you."),
            m("Review Your Notes", "Your notes hold your whole journey.", "Go through your notes and mark the key points.", "Highlight only what you still forget."),
            m("Prepare Your Mind", "A calm mind performs better than a crowded one.", "Spend 5 minutes in quiet before sleep.", "Breathe slowly and let go of your worries."),
            m("Start Again, Stronger", "You finished a full cycle. Begin the next one with more skill.", "Write what you learned about yourself in these eight weeks.", "Choose one habit to carry into the next cycle.")
        )
    )

    /** Returns (week number 1..8, entry) for [today]. Week 1 is the week containing [firstUse]. */
    fun forDate(firstUse: LocalDate, today: LocalDate): Pair<Int, Motivation> {
        val anchor = firstUse.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val days = ChronoUnit.DAYS.between(anchor, today)
        val weekIndex = Math.floorMod(Math.floorDiv(days, 7L), WEEKS.toLong()).toInt()
        val dayIndex = today.dayOfWeek.value - 1
        return (weekIndex + 1) to weeks[weekIndex][dayIndex]
    }
}
