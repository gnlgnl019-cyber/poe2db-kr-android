package com.sunuhwi.poe2dbkr

import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 스킬 랩이 실제 카탈로그로 어떤 숫자를 내는지 눈으로 확인하는 시험.
 *
 * 힘·민첩·지능 0, 장비·패시브 없이 무기 + 스킬 젬 + 보조 젬만으로 계산한 값이라
 * 인게임 툴팁(스탯·패시브·장비가 다 붙은 값)보다 작다. 무기·젬·보조 젬 사이의
 * 비교가 목적이다.
 */
class SkillLabExamplesTest {

    private val items: List<CatalogItem> by lazy {
        val file = File("src/main/assets/poe2db_kr.json")
        assertTrue(file.exists())
        val root = JSONObject(file.readText())
        val array = root.optJSONArray("items")
        val out = ArrayList<CatalogItem>()
        for (i in 0 until (array?.length() ?: 0)) {
            val o = array?.optJSONObject(i) ?: continue
            fun strings(key: String): List<String> {
                val list = o.optJSONArray(key) ?: return emptyList()
                return (0 until list.length()).mapNotNull { index ->
                    list.optString(index).takeIf { it.isNotEmpty() }
                }
            }
            out += CatalogItem(
                name = o.optString("name"),
                nameEn = o.optString("nameEn"),
                cat = o.optString("cat"),
                catLabel = o.optString("catLabel"),
                tags = strings("tags"),
                summary = o.optString("summary"),
                meta = o.optString("meta"),
                stats = strings("stats"),
                icon = o.optString("icon"),
                url = o.optString("url"),
            )
        }
        out
    }

    @Test
    fun printLabExamples() {
        val weapons = SkillLab.weapons(items)
        val skills = SkillLab.skills(items)
        val supports = SkillLab.supports(items)

        fun skill(nameEn: String) = skills.first { it.nameEn.replace("_", " ") == nameEn }
        fun support(nameEn: String) = supports.firstOrNull { it.nameEn.replace("_", " ") == nameEn }

        val bestBow = weapons.filter { it.type == WeaponVisualType.BOW && it.flatDamage > 0 }
            .maxByOrNull { it.flatDamage }!!
        val whiteBow = weapons.filter { !it.unique && it.type == WeaponVisualType.BOW && it.flatDamage > 0 }
            .maxByOrNull { it.flatDamage }!!
        val bestUniqueBow = weapons.filter { it.unique && it.type == WeaponVisualType.BOW }
            .maxByOrNull { w -> SkillLab.compute(w, skill("Lightning Arrow"), emptyList()).dps }!!
        val staff = weapons.filter { !it.unique && it.type == WeaponVisualType.QUARTERSTAFF && it.flatDamage > 0 }
            .maxByOrNull { it.flatDamage }!!
        val mace = weapons.filter { !it.unique && it.type == WeaponVisualType.MACE && it.flatDamage > 0 }
            .maxByOrNull { it.flatDamage }!!

        val arrow = skill("Lightning Arrow")
        val fireball = skill("Fireball")
        val arc = skill("Arc")
        val cyclone = skill("Cyclone")
        val focus = support("Elemental Focus")
        val rapid = supports.firstOrNull { it.attackSpeedPct > 0 && "공격" in it.tags }

        val rows = ArrayList<String>()
        fun row(label: String, result: SkillLab.SlotDps, notes: String = "") {
            rows += "%-46s DPS %-12s %s".format(
                label,
                SkillLab.shortDps(result.dps),
                notes.ifBlank { if (result.warnings.isEmpty()) "" else "⚠" },
            )
        }

        row("흰색 ${whiteBow.name} + 번개 화살", SkillLab.compute(whiteBow, arrow, emptyList()))
        row("고유 ${bestUniqueBow.name} + 번개 화살", SkillLab.compute(bestUniqueBow, arrow, emptyList()))
        if (focus != null) {
            row(
                "고유 ${bestUniqueBow.name} + 번개 화살 + 원소 집중",
                SkillLab.compute(bestUniqueBow, arrow, listOf(focus)),
            )
        }
        row("흰색 ${staff.name} + 회오리바람", SkillLab.compute(staff, cyclone, emptyList()))
        row("흰색 ${mace.name} + 회오리바람", SkillLab.compute(mace, cyclone, emptyList()))
        row("주문 화염구 (무기 없음)", SkillLab.compute(null, fireball, emptyList()))
        if (focus != null) row("주문 화염구 + 원소 집중", SkillLab.compute(null, fireball, listOf(focus)))
        row("주문 연쇄 번개 (무기 없음)", SkillLab.compute(null, arc, emptyList()))
        if (rapid != null) {
            row("흰색 ${whiteBow.name} + 번개 화살 + ${rapid.name}", SkillLab.compute(whiteBow, arrow, listOf(rapid)))
        }
        println("[LAB] " + rows.joinToString("\n[LAB] "))

        assertTrue(rows.isNotEmpty())
        assertTrue(
            "고유 활이 흰색 활보다 세야 한다",
            SkillLab.compute(bestUniqueBow, arrow, emptyList()).dps >
                SkillLab.compute(whiteBow, arrow, emptyList()).dps,
        )
    }
}
