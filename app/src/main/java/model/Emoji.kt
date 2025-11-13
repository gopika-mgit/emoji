package edu.farmingdale.emoji.model

/** One emoji and a short description (shown in a Toast). */
data class Emoji(val char: String, val description: String)

val EmojiCatalog = listOf(
    Emoji("😀", "Very Happy Face"),
    Emoji("😃", "Happy Face"),
    Emoji("😁", "Beaming Smile"),
    Emoji("😆", "Laughing Hard"),
    Emoji("😅", "Relieved Laugh"),
    Emoji("🤣", "Rolling on the Floor Laughing"),
    Emoji("🙂", "Slight Smile"),
    Emoji("😉", "Wink"),
    Emoji("😍", "Heart Eyes"),
    Emoji("😘", "Kiss"),
    Emoji("🥰", "Smiling with Hearts"),
    Emoji("🤔", "Thinking"),
    Emoji("😎", "Cool"),
    Emoji("👏", "Applause"),
    Emoji("🔥", "Fire / Awesome"),
    Emoji("💡", "Idea"),
    Emoji("🚀", "Rocket / Launch"),
    Emoji("❤️", "Heart")
)