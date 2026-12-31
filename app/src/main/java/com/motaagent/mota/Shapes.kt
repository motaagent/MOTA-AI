package com.motaagent.mota

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class V3(val x: Float, val y: Float, val z: Float)
data class Face(val points: List<V3>, val color: Int)
data class Model(val name: String, val faces: List<Face>)

/** Very simple 3D models made of boxes, pyramids, cylinders and balls. Pure Kotlin. */
object Shapes {
    private fun rgb(hex: Long) = (0xFF000000L or hex).toInt()

    fun box(x: Float, y: Float, z: Float, w: Float, h: Float, d: Float, color: Int): List<Face> {
        val p = List(8) {
            V3(x + if (it and 1 == 0) -w / 2 else w / 2, y + if (it and 2 == 0) -h / 2 else h / 2, z + if (it and 4 == 0) -d / 2 else d / 2)
        }
        return listOf(
            intArrayOf(0, 1, 3, 2), intArrayOf(4, 5, 7, 6), intArrayOf(0, 1, 5, 4),
            intArrayOf(2, 3, 7, 6), intArrayOf(0, 2, 6, 4), intArrayOf(1, 3, 7, 5)
        ).map { side -> Face(side.map { p[it] }, color) }
    }

    fun pyramid(x: Float, y: Float, z: Float, w: Float, h: Float, d: Float, color: Int): List<Face> {
        val base = listOf(
            V3(x - w / 2, y - h / 2, z - d / 2), V3(x + w / 2, y - h / 2, z - d / 2),
            V3(x + w / 2, y - h / 2, z + d / 2), V3(x - w / 2, y - h / 2, z + d / 2)
        )
        val top = V3(x, y + h / 2, z)
        return listOf(Face(base, color)) + List(4) { Face(listOf(base[it], base[(it + 1) % 4], top), color) }
    }

    fun cylinder(x: Float, y: Float, z: Float, r: Float, h: Float, color: Int): List<Face> {
        val n = 14
        fun at(i: Int, height: Float) = V3(x + r * cos(2 * PI * i / n).toFloat(), height, z + r * sin(2 * PI * i / n).toFloat())
        val sides = List(n) { Face(listOf(at(it, y - h / 2), at(it + 1, y - h / 2), at(it + 1, y + h / 2), at(it, y + h / 2)), color) }
        return sides + Face(List(n) { at(it, y - h / 2) }, color) + Face(List(n) { at(it, y + h / 2) }, color)
    }

    fun sphere(x: Float, y: Float, z: Float, r: Float, color: Int): List<Face> {
        val rows = 8
        val around = 14
        fun at(row: Int, i: Int): V3 {
            val up = PI * row / rows - PI / 2
            val turn = 2 * PI * i / around
            return V3(x + (r * cos(up) * cos(turn)).toFloat(), y + (r * sin(up)).toFloat(), z + (r * cos(up) * sin(turn)).toFloat())
        }
        return (0 until rows).flatMap { row ->
            (0 until around).map { Face(listOf(at(row, it), at(row, it + 1), at(row + 1, it + 1), at(row + 1, it)), color) }
        }
    }

    private class Preset(val names: List<String>, val label: String, val build: () -> List<Face>)

    private val presets = listOf(
        Preset(listOf("কিউব", "ঘনক", "বাক্স", "cube", "box"), "কিউব") { box(0f, 0f, 0f, 4f, 4f, 4f, rgb(0x4F8DF7)) },
        Preset(listOf("গোলক", "বল", "পৃথিবী", "sphere", "ball", "globe"), "গোলক") { sphere(0f, 0f, 0f, 3f, rgb(0x2EC4B6)) },
        Preset(listOf("পিরামিড", "pyramid"), "পিরামিড") { pyramid(0f, 0f, 0f, 5f, 4.5f, 5f, rgb(0xE9B949)) },
        Preset(listOf("সিলিন্ডার", "cylinder"), "সিলিন্ডার") { cylinder(0f, 0f, 0f, 2.2f, 5f, rgb(0x9B7BEA)) },
        Preset(listOf("ঘর", "বাড়ি", "বাসা", "house", "home", "ghor", "bari"), "ঘর") {
            box(0f, -1f, 0f, 5f, 3f, 4f, rgb(0xE8D5B5)) + pyramid(0f, 1.6f, 0f, 6f, 2.2f, 5f, rgb(0xC0473A)) +
                box(0f, -1.6f, 2.05f, 1f, 1.8f, 0.1f, rgb(0x7A4A2B)) + box(-1.6f, -0.8f, 2.05f, 1f, 1f, 0.1f, rgb(0x5BC0EB)) +
                box(1.6f, -0.8f, 2.05f, 1f, 1f, 0.1f, rgb(0x5BC0EB))
        },
        Preset(listOf("গাছ", "tree", "gach"), "গাছ") {
            cylinder(0f, -1.8f, 0f, 0.5f, 2.6f, rgb(0x8B5A2B)) + sphere(0f, 0.8f, 0f, 2f, rgb(0x3FA34D)) +
                sphere(1.2f, 0.1f, 0.4f, 1.2f, rgb(0x55B85F)) + sphere(-1.2f, 0.2f, -0.3f, 1.3f, rgb(0x2E8B40))
        },
        Preset(listOf("গাড়ি", "car", "gari"), "গাড়ি") {
            box(0f, -0.5f, 0f, 6f, 1.3f, 3f, rgb(0xE5484D)) + box(-0.4f, 0.7f, 0f, 3.2f, 1.2f, 2.8f, rgb(0x8FD3F4)) +
                listOf(-2f, 2f).flatMap { x -> listOf(-1.5f, 1.5f).flatMap { z -> sphere(x, -1.3f, z, 0.7f, rgb(0x333842)) } }
        },
        Preset(listOf("টেবিল", "table"), "টেবিল") {
            box(0f, 0.8f, 0f, 6f, 0.4f, 3.6f, rgb(0xB5773E)) +
                listOf(-2.6f, 2.6f).flatMap { x -> listOf(-1.4f, 1.4f).flatMap { z -> box(x, -0.9f, z, 0.4f, 3f, 0.4f, rgb(0x8B5A2B)) } }
        },
        Preset(listOf("রোবট", "robot"), "রোবট") {
            box(0f, 0f, 0f, 2.6f, 2.6f, 1.6f, rgb(0x9AA5B1)) + box(0f, 2.2f, 0f, 1.8f, 1.4f, 1.4f, rgb(0xC5CDD6)) +
                sphere(-0.4f, 2.3f, 0.8f, 0.22f, rgb(0x00E5FF)) + sphere(0.4f, 2.3f, 0.8f, 0.22f, rgb(0x00E5FF)) +
                box(-1.8f, 0.1f, 0f, 0.6f, 2.4f, 0.6f, rgb(0x6B7785)) + box(1.8f, 0.1f, 0f, 0.6f, 2.4f, 0.6f, rgb(0x6B7785)) +
                box(-0.7f, -2.2f, 0f, 0.7f, 1.8f, 0.7f, rgb(0x6B7785)) + box(0.7f, -2.2f, 0f, 0.7f, 1.8f, 0.7f, rgb(0x6B7785))
        }
    )

    val available get() = presets.joinToString(", ") { it.label }

    /** A built-in model when the request is just its name, or null. */
    fun preset(subject: String): Model? {
        val asked = CommandParser.normalize(subject).split(" ")
        // "ঘরের" or "গাড়িটা" still mean the same thing; "বলদ" does not mean a ball.
        val endings = listOf("", "টা", "টি", "ের", "র").map { CommandParser.normalize(it) }
        val found = presets.firstOrNull { p ->
            asked.size <= 2 && p.names.any { name -> endings.any { CommandParser.normalize(name) + it in asked } }
        } ?: return null
        return Model(found.label, found.build())
    }

    /**
     * Reads a model the AI described, one part a line:
     * box|pyramid x y z width height depth #RRGGBB, cylinder x y z radius height #RRGGBB,
     * sphere x y z radius #RRGGBB. Lines that do not fit are skipped.
     */
    fun read(name: String, text: String): Model? {
        val faces = text.lines().flatMap { line ->
            val p = line.trim().split(Regex("[\\s,]+"))
            val color = p.last().removePrefix("#").takeIf { it.length == 6 }?.toLongOrNull(16)?.let { rgb(it) }
            val n = p.drop(1).dropLast(1).map { it.toFloatOrNull()?.takeIf { v -> v in -10f..10f } }
            if (color == null || n.any { it == null }) return@flatMap emptyList<Face>()
            val v = n.map { it!! }
            when {
                p[0] == "box" && v.size == 6 -> box(v[0], v[1], v[2], v[3], v[4], v[5], color)
                p[0] == "pyramid" && v.size == 6 -> pyramid(v[0], v[1], v[2], v[3], v[4], v[5], color)
                p[0] == "cylinder" && v.size == 5 -> cylinder(v[0], v[1], v[2], v[3], v[4], color)
                p[0] == "sphere" && v.size == 4 -> sphere(v[0], v[1], v[2], v[3], color)
                else -> emptyList()
            }
        }
        return if (faces.isEmpty()) null else Model(name, faces.take(2500))
    }
}
