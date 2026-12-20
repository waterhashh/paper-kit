package dev.waterhashh.paperkit.command

/** Marks a class as a command. Its methods are picked up with [Default] and [Subcommand]. */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Command(
    val name: String,
    val aliases: Array<String> = [],
    val permission: String = "",
    val description: String = "",
)

/** Runs when no subcommand matches, e.g. plain `/kits`. */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Default(val permission: String = "")

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Subcommand(
    val name: String,
    val aliases: Array<String> = [],
    val permission: String = "",
)

/** Argument may be omitted, the parameter must be nullable. */
@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class Optional

/** Last String parameter that takes the rest of the input, spaces included. */
@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class Greedy

/** Overrides the name shown in usage, otherwise the parameter name is used. */
@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class Name(val value: String)
