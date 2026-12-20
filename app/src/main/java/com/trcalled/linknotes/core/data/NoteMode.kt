package com.trcalled.linknotes.core.data

import kotlinx.serialization.Serializable

@Serializable
enum class NoteMode(
    val displayName: String,
    val shortLabel: String,
    val description: String,
    val defaultPassageHint: String,
    val suggestedSections: List<String>
) {
    DEVOTION(
        displayName = "Personal Devotion",
        shortLabel = "Devotion",
        description = "Quiet time with Scripture, reflection, and prayer",
        defaultPassageHint = "e.g., Psalm 23 or Awit 23:1-6",
        suggestedSections = listOf("Scripture", "Observation", "Application", "Prayer")
    ),
    SERMON(
        displayName = "Church Sermon",
        shortLabel = "Sermon",
        description = "Capture Sunday messages and key takeaways",
        defaultPassageHint = "e.g., John 3:16 or Juan 3:16",
        suggestedSections = listOf("Main Points", "Key Takeaways", "Next Step")
    ),
    CONFERENCE(
        displayName = "Conference",
        shortLabel = "Conference",
        description = "Fast notes for sessions, speakers, and action items",
        defaultPassageHint = "e.g., Romans 12:1-2",
        suggestedSections = listOf("Highlights", "Action Items")
    ),
    BIBLE_STUDY(
        displayName = "Bible Study",
        shortLabel = "Study",
        description = "Dig into context, questions, and group insights",
        defaultPassageHint = "e.g., Ephesians 2:1-10",
        suggestedSections = listOf("Context", "Questions", "Group Insights")
    ),
    OUTLINE(
        displayName = "Pastor / Outline",
        shortLabel = "Outline",
        description = "Structured points, sub-points, and illustrations",
        defaultPassageHint = "e.g., Matthew 5:1-12 or Mateo 5",
        suggestedSections = listOf("Opening", "Points & Sub-points", "Illustrations", "Closing")
    )
}
