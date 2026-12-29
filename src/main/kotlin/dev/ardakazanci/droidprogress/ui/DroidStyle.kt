package dev.ardakazanci.droidprogress.ui

/** A looping animation. Canvas sizes are in drawing units and leave room for the widest pose. */
internal enum class DroidMove(val canvasWidth: Double, val canvasHeight: Double, val restPhase: Double) {
    WALK(canvasWidth = 400.0, canvasHeight = 336.0, restPhase = 0.12),
    WAVE(canvasWidth = 424.0, canvasHeight = 346.0, restPhase = 0.30),
    DANCE(canvasWidth = 490.0, canvasHeight = 352.0, restPhase = 0.12),
    HOP(canvasWidth = 262.0, canvasHeight = 186.0, restPhase = 0.0),
}

/** The character a user can pick. Constant names are persisted, so renaming one resets saved choices. */
internal enum class DroidStyle(
    val title: String,
    val description: String,
    val determinateMove: DroidMove,
    val indeterminateMove: DroidMove,
) {
    SMART(
        title = "Smart Droid",
        description = "Walks along with the progress and waves when the end is not known yet.",
        determinateMove = DroidMove.WALK,
        indeterminateMove = DroidMove.WAVE,
    ),
    WALKER("Walker", "Always on the move, one waddle at a time.", DroidMove.WALK),
    GREETER("Greeter", "Waves, winks, and hops to keep you company.", DroidMove.WAVE),
    DANCER("Dancer", "Every build is a party.", DroidMove.DANCE),
    BOUNCER("Bouncer", "Just the head, with a lot of bounce.", DroidMove.HOP),
    ;

    constructor(title: String, description: String, move: DroidMove) : this(title, description, move, move)

    companion object {
        val DEFAULT = SMART
    }
}
