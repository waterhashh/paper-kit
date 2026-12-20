package dev.waterhashh.paperkit.util

import kotlin.time.Duration

/** 3725s -> "1h 2m 5s". Units can be replaced for localized output. */
fun Duration.format(
    hours: String = "h",
    minutes: String = "m",
    seconds: String = "s",
): String {
    if (inWholeSeconds <= 0) return "0$seconds"
    return toComponents { h, m, s, _ ->
        buildList {
            if (h > 0) add("$h$hours")
            if (m > 0) add("$m$minutes")
            if (s > 0) add("$s$seconds")
        }.joinToString(" ")
    }
}
