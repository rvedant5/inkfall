package com.rv.inkfall.world

import com.rv.inkfall.GameConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChunkValidatorTest {

    @Test
    fun allTemplatesPassNormalAndMirrored() {
        for (template in ChunkTemplates.all()) {
            assertTrue("template ${template.id} normal should be passable", ChunkValidator.isPassable(template, false))
            assertTrue("template ${template.id} mirrored should be passable", ChunkValidator.isPassable(template, true))
        }
    }

    @Test
    fun startTemplateIsPassable() {
        assertTrue(ChunkValidator.isPassable(ChunkTemplates.start, false))
    }

    @Test
    fun blockedTemplateIsRejected() {
        val wall = mutableListOf<Ledge>()
        var x = 0f
        while (x < GameConfig.WORLD_WIDTH) {
            wall += Ledge(x, 30f, (x + 8f).coerceAtMost(GameConfig.WORLD_WIDTH), 30f, 6f)
            x += 8f
        }
        val blocked = ChunkTemplate(id = 99, tier = 1, ledges = wall)
        assertFalse(ChunkValidator.isPassable(blocked, false))
    }

    @Test
    fun templatesMeetLedgeRules() {
        for (template in ChunkTemplates.all()) {
            assertTrue("template ${template.id} normal ledge rules", LedgeRules.isTemplateSafe(template))
            assertTrue("template ${template.id} mirrored ledge rules", LedgeRules.isTemplateSafe(template.mirrored()))
        }
    }
}
