package net.ptrack.app.core.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/** design.md §5 duration scale; `0` under reduced motion (§5, §11 H5). */
object PtrackMotion {
    /** No animation. */
    val Instant = 0

    /** Press/ripple. */
    val Micro = 90

    /** EmphasizedDecelerate exit fade, filter/search applied. */
    val Short = 140

    /** Screen push, cross-fades, legend count roll. */
    val Medium = 260

    /** The plenary board's single orchestrated moment. */
    val Long = 380

    /** §5 Material3 emphasized decelerate (enter): control points of the M3 standard curve. */
    val EaseEmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

    /** §5 emphasized accelerate (exit). */
    val EaseEmphasizedAccelerate: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    /** Board segment stagger. */
    val BoardStagger = 60

    /** Sheet up. */
    val SheetUp = 320

    /** Sheet down. */
    val SheetDown = 240

    /** Skeleton alpha breath period. */
    val BreathPeriodMs = 1200

    /** Skeleton breath alpha band (100 → 62 → 100%). */
    val BreathLow = 0.62f

    /** Zero-count slot and disabled chip alpha. */
    val Dimmed = 0.4f

    /** Selector pill outline: white at 38% (§2.1). */
    val SelectorOutlineAlpha = 0.38f

}
