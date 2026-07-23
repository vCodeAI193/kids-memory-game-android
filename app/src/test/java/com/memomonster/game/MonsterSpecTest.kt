package com.memomonster.game

import com.memomonster.game.model.MONSTER_COLOR_COUNT
import com.memomonster.game.model.MonsterSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MonsterSpecTest {

    @Test
    fun `alle 16 standard monster sind eindeutig`() {
        val specs = (0 until 16).map { MonsterSpec.fromId(it) }
        assertEquals(16, specs.toSet().size)
    }

    @Test
    fun `abgeleitete werte liegen in gueltigen bereichen`() {
        (0 until 16).forEach { id ->
            val spec = MonsterSpec.fromId(id)
            assertTrue(spec.colorIndex in 0 until MONSTER_COLOR_COUNT)
            assertTrue(spec.bodyShape in 0..2)
            assertTrue(spec.variant in 0..4)
            assertTrue(spec.eyeCount in 2..3)
        }
    }
}
