package dev.waterhashh.paperkit.util

import org.bukkit.plugin.Plugin
import org.bukkit.scheduler.BukkitTask

fun Plugin.sync(block: () -> Unit): BukkitTask =
    server.scheduler.runTask(this, Runnable(block))

fun Plugin.async(block: () -> Unit): BukkitTask =
    server.scheduler.runTaskAsynchronously(this, Runnable(block))

fun Plugin.later(ticks: Long, block: () -> Unit): BukkitTask =
    server.scheduler.runTaskLater(this, Runnable(block), ticks)

fun Plugin.timer(delay: Long, period: Long, block: () -> Unit): BukkitTask =
    server.scheduler.runTaskTimer(this, Runnable(block), delay, period)
