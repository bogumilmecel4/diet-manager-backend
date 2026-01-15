package utils.extensions

import kotlin.math.round

fun Float.roundTo1(): Float = round(this * 10) / 10
