//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    println("=== Choose an option ===")
    println("1. Hebrew Numerology Calculator")
    println("2. Numerology Forum Demo")
    println()
    print("Enter choice (1 or 2): ")

    val choice = readlnOrNull()?.toIntOrNull() ?: 1

    when (choice) {
        1 -> runNumerologyCalculator()
        2 -> runForumDemo()
        else -> {
            println("Invalid choice. Running calculator...")
            runNumerologyCalculator()
        }
    }
}

fun runNumerologyCalculator() {
    val hebrewWords = listOf(
        "אלהים",  // Elohim (God) = 86
        "יהוה",   // YHWH (LORD) = 26
        "תורה",   // Torah (Law) = 611
        "שלום",   // Shalom (Peace) = 376
        "אהבה",   // Ahava (Love) = 13
        "חכמה",   // Chochmah (Wisdom) = 73
        "ברכה",   // Beracha (Blessing) = 227
        "ישראל"   // Israel = 541
    )

    println("\n=== Hebrew Biblical Numerology (Gematria) ===\n")

    for (word in hebrewWords) {
        val value = calculateGematria(word)
        println("$word = $value")
    }

    println("\n--- Example calculation ---")
    val customWord = "משיח"
    println("$customWord = ${calculateGematria(customWord)}")
}

fun calculateGematria(hebrewWord: String): Int {
    val letterValues = mapOf(
        'א' to 1, 'ב' to 2, 'ג' to 3, 'ד' to 4, 'ה' to 5,
        'ו' to 6, 'ז' to 7, 'ח' to 8, 'ט' to 9, 'י' to 10,
        'כ' to 20, 'ך' to 20, 'ל' to 30, 'מ' to 40, 'ם' to 40,
        'נ' to 50, 'ן' to 50, 'ס' to 60, 'ע' to 70, 'פ' to 80,
        'ף' to 80, 'צ' to 90, 'ץ' to 90, 'ק' to 100, 'ר' to 200,
        'ש' to 300, 'ת' to 400
    )

    return hebrewWord.sumOf { char -> letterValues[char] ?: 0 }
}

data class User(
    val id: Int, 
    val username: String, 
    val email: String,
    val favoriteNumber: Int? = null
) {
    init {
        require(email.matches(Regex("^[a-zA-Z0-9._%+-]+@gmail\\.com$"))) {
            "Must use a Gmail address (e.g., username@gmail.com)"
        }
    }
}

data class Comment(
    val id: Int,
    val author: User,
    val content: String,
    val numerologyValue: Int?,
    val timestamp: Long = System.currentTimeMillis()
)

data class StatusUpdate(
    val id: Int,
    val author: User,
    val message: String,
    val numerologyNumber: Int,
    val hebrewWord: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val comments: MutableList<Comment> = mutableListOf(),
    val likes: MutableList<User> = mutableListOf()
) {
    init {
        require(message.length <= 140) { "Status update must be 140 characters or less (current: ${message.length})" }
    }
}

class NumerologyForum {
    private val updates = mutableListOf<StatusUpdate>()
    private val users = mutableListOf<User>()
    private var nextUpdateId = 1
    private var nextCommentId = 1
    private var nextUserId = 1

    fun registerUser(username: String, favoriteNumber: Int? = null): User {
        val user = User(nextUserId++, username, "default@gmail.com", favoriteNumber)
        users.add(user)
        return user
    }

    fun signIn(username: String, email: String, favoriteNumber: Int? = null): User? {
        return try {
            val user = User(nextUserId++, username, email, favoriteNumber)
            users.add(user)
            println("✓ Successfully signed in as @$username ($email)")
            user
        } catch (e: IllegalArgumentException) {
            println("✗ Sign-in failed: ${e.message}")
            null
        }
    }

    fun postUpdate(author: User, message: String, numerologyNumber: Int, hebrewWord: String? = null): StatusUpdate {
        val update = StatusUpdate(nextUpdateId++, author, message, numerologyNumber, hebrewWord)
        updates.add(update)
        return update
    }

    fun addComment(updateId: Int, author: User, content: String, hebrewWord: String? = null): Comment? {
        val update = updates.find { it.id == updateId } ?: return null
        val numerologyValue = hebrewWord?.let { calculateGematria(it) }
        val comment = Comment(nextCommentId++, author, content, numerologyValue)
        update.comments.add(comment)
        return comment
    }

    fun likeUpdate(updateId: Int, user: User): Boolean {
        val update = updates.find { it.id == updateId } ?: return false
        if (!update.likes.contains(user)) {
            update.likes.add(user)
            return true
        }
        return false
    }

    fun getAllUpdates(): List<StatusUpdate> = updates.sortedByDescending { it.timestamp }

    fun displayUpdate(update: StatusUpdate) {
        println("\n" + "=".repeat(60))
        println("Update #${update.id} by @${update.author.username}")
        println("-".repeat(60))
        println(update.message)
        if (update.hebrewWord != null) println("\nHebrew Word: ${update.hebrewWord}")
        println("Numerology Value: ${update.numerologyNumber}")
        println("Likes: ${update.likes.size}")

        if (update.comments.isNotEmpty()) {
            println("\nComments (${update.comments.size}):")
            update.comments.forEachIndexed { index, comment ->
                println("  ${index + 1}. @${comment.author.username}: ${comment.content}")
                if (comment.numerologyValue != null) {
                    println("     Gematria value: ${comment.numerologyValue}")
                }
            }
        }
        println("=".repeat(60))
    }

    fun displayAllUpdates() {
        println("\n=== NUMEROLOGY FORUM - ALL UPDATES ===\n")
        getAllUpdates().forEach { displayUpdate(it) }
    }
}

fun runForumDemo() {
    val forum = NumerologyForum()

    val sarah = forum.registerUser("Sarah_777", 777)
    val david = forum.registerUser("DavidTheSeeker", 26)
    val rachel = forum.registerUser("RachelLight", 13)
    val moses = forum.registerUser("Moses_613", 613)

    println("\nWelcome to the Numerology Forum!")

    val update1 = forum.postUpdate(david, "The Tetragrammaton יהוה equals 26!", 26, "יהוה")
    val update2 = forum.postUpdate(rachel, "Love אהבה equals 13 in Gematria!", 13, "אהבה")
    val update3 = forum.postUpdate(sarah, "777 is the number of perfection!", 777)
    val update4 = forum.postUpdate(moses, "613 mitzvot in the Torah!", 613, "תורה")

    forum.addComment(update1.id, rachel, "26 is 2x13, connecting to love!")
    forum.addComment(update1.id, sarah, "Divine unity!", "אחד")
    forum.addComment(update2.id, david, "Love and unity are connected!", "אחד")
    forum.addComment(update3.id, david, "Triple sevens - spiritual perfection!")
    forum.addComment(update4.id, sarah, "Torah shows its completeness!")

    forum.likeUpdate(update1.id, rachel)
    forum.likeUpdate(update1.id, sarah)
    forum.likeUpdate(update2.id, david)
    forum.likeUpdate(update3.id, moses)
    forum.likeUpdate(update4.id, rachel)

    forum.displayAllUpdates()
}
