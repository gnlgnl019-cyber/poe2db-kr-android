package com.sunuhwi.poe2dbkr

/**
 * 스킬 젬 이름으로 인게임 모션을 고른다.
 *
 * poe2db 한글 표기와 영문 이름을 모두 받는다. 전투 시뮬레이터는 여기서 고른 모션대로
 * 투사체·궤적·회전·소환물을 그리므로, 같은 근접기라도 선회 공격(회전 전진)과
 * 소용돌이 베기(와류 생성)가 다르게 보인다.
 */
enum class SkillMotion(val label: String) {
    /** 따로 잡아 둔 모션이 없는 스킬 — 무기 모양대로 친다 */
    DEFAULT("기본 공격"),

    /** 선회 공격: 빙글빙글 돌며 앞으로 전진하는 다단 회전 베기 */
    WHIRLING_ASSAULT("선회 공격"),

    /** 돌개바람: 창을 휘둘러 전진하는 회오리를 여러 개 띄운다 */
    TWISTER("돌개바람"),

    /** 소용돌이 베기: 제자리에서 크게 휘둘러 와류를 남긴다 */
    WHIRLING_SLASH("소용돌이 베기"),

    /** 폭풍의 종: 연계를 채운 뒤 지팡이 종을 떨어뜨린다 */
    TEMPEST_BELL("폭풍의 종"),

    /** 전기불꽃: 지면을 지그재그로 기어가는 번개 덩어리 */
    SPARK("전기불꽃"),

    /** 번개 화살: 착탄 지점에서 주변으로 연쇄 번개가 뻗는다 */
    LIGHTNING_ARROW("번개 화살"),

    /** 얼음 화살: 착탄 지점에서 부채꼴로 얼음 파편이 흩어진다 */
    ICE_SHOT("얼음 화살"),

    /** 혜성: 하늘에서 얼음 덩어리가 떨어진다 */
    COMET("혜성"),

    /** 화염구: 충돌하면 폭발하며 불꽃 고리를 뿌린다 */
    FIREBALL("화염구"),

    /** 폭발 유탄: 튕겨 날아간 뒤 퓨즈가 타면 터진다 */
    GRENADE("폭발 유탄"),

    /** 살상 장법: 적에게 질주해 마무리 타격으로 권능 충전을 챙긴다 */
    KILLING_PALM("살상 장법"),

    /** 회오리 사격: 하늘로 쏜 화살이 떨어진 자리에 회오리를 만든다 */
    TORNADO_SHOT("회오리 사격"),

    /** 점멸 타격: 적 옆으로 순간이동해 벤다 */
    FLICKER("점멸 타격"),

    /** 얼음 폭발: 사방으로 냉기 파동이 퍼지고 가까운 적을 밀어낸다 (나비라의 파열도 같은 모션) */
    ICE_NOVA("얼음 폭발"),

    /** 서리 폭탄: 맥동하는 보주가 4초 뒤 기폭하며 냉기 피해와 원소 노출을 남긴다 */
    FROST_BOMB("서리 폭탄"),

    /** 켈라리의 기만: 목표 지점에 주문 돌풍을 일으키고 분신을 남긴다. 다시 쓰면 분신이 터진다 */
    SPIRIT_GUST("켈라리의 기만"),

    /** 저주·징표: 몸에서 저주가 퍼져 나간다 */
    CURSE("저주"),

    /** 기름 포화: 와이번으로 변신해 기름을 순차 발사하고 기름 지대를 남긴다 */
    OIL_BARRAGE("기름 포화"),

    /** 기름 유탄: 기름 단지를 굴려 터뜨려 기름 지대를 만든다 */
    OIL_GRENADE("기름 유탄"),

    /** 연발 사격: 시위를 빠르게 당겼다 놓아 화살을 몰아 쏜다 */
    BARRAGE("연발 사격"),

    /** 주문 토템: 땅에 토템을 세워 두고 토템이 주문을 쏜다 */
    TOTEM("주문 토템"),

    /** 야수 기본 공격: 변신한 앞발·발톱으로 내리친다 */
    BEAST_MAUL("야수 강타"),

    /** 야수 함성: 고개를 젖혀 포효하고 주변을 밀어낸다 */
    BEAST_HOWL("야수 포효"),

    /** 와이번 숨결: 날개를 펴고 목을 내밀어 화염·번개를 토한다 */
    WYVERN_BREATH("와이번 숨결"),

    // ---------------------------------------------------------------- 0.5.5 · 1.0 무기 모션

    /** 내려찍기: 두 손 무기를 머리 위로 들어 땅을 내리쳐 충격파와 돌조각을 띄운다 */
    SLAM("내려찍기"),

    /** 도약 강타: 뛰어올라 내려앉으며 착지점에 구덩이를 만든다 */
    LEAP_SLAM("도약 강타"),

    /** 대지 균열: 검으로 땅을 갈라 앞으로 이어지는 틈과 솟는 칼날을 만든다 */
    FISSURE("대지 균열"),

    /** 휩쓸기: 도끼·검을 넓게 가로로 그어 앞쪽 부채꼴을 벤다 */
    CLEAVE("휩쓸기"),

    /** 연속 찌르기: 단검·클로로 파고들어 짧게 여러 번 찌른다 */
    STAB("연속 찌르기"),

    /** 창 찌르기: 창을 앞으로 내질러 한 점을 꿰뚫는다 */
    SPEAR_THRUST("창 찌르기"),

    /** 창 던지기: 창을 포물선으로 던져 꽂히는 자리를 터뜨린다 */
    SPEAR_THROW("창 던지기"),

    /** 방패 돌진: 방패를 앞세워 달려들어 밀어낸다 */
    SHIELD_CHARGE("방패 돌진"),

    /** 육척봉 회전: 봉을 머리 위로 돌려 사방을 때린다 */
    STAFF_SPIN("육척봉 회전"),

    /** 도리깨 휘두르기: 사슬 도리깨를 크게 돌려 내리친다 */
    FLAIL_SWING("도리깨 휘두르기"),

    /** 연타: 맨손으로 몸을 틀며 연속으로 때린다 */
    PUNCH("연타"),

    /** 함성: 고개를 젖혀 외치고 충격 고리로 주변을 밀어낸다 */
    WAR_CRY("함성"),

    /** 깃발: 땅에 깃발을 꽂고 일정 시간 동안 오라를 드리운다 */
    BANNER("깃발"),

    /** 화살비: 하늘로 쏜 화살이 목표 지점에 쏟아진다 */
    ARROW_RAIN("화살비"),

    /** 맹독 사격: 독을 묻힌 화살이 꽂혀 독구름과 덩굴을 남긴다 */
    POISON_SHOT("맹독 사격"),

    /** 쇠뇌 연사: 볼트를 짧게 끊어 여러 발 쏜다 */
    CROSSBOW_VOLLEY("쇠뇌 연사"),

    /** 연쇄 번개: 적에서 적으로 번개가 이어져 튄다 */
    CHAIN_BOLT("연쇄 번개"),

    /** 서리 화살: 얼음 창을 쏘아 꽂히면 결정이 터진다 */
    FROST_BOLT("서리 화살"),

    /** 화염 벽: 앞을 가로지르는 불길을 세운다 */
    FLAME_WALL("화염 벽"),

    /** 집중 광선: 집중 유지로 전방에 가느다란 광선을 계속 뿜는다 */
    CHANNEL_BEAM("집중 광선"),

    /** 신성 폭발: 빛기둥이 내리꽂혀 주변을 밝히며 터진다 */
    HOLY_BURST("신성 폭발"),

    /** 사술 폭발: 보랏빛 사술 덩어리가 터져 카오스 피해를 준다 */
    HEX_BURST("사술 폭발"),

    /** 소환: 소환진을 펼쳐 소환수를 세운다 */
    SUMMON("소환"),

    /** 명령: 손을 뻗어 반려수·소환수에게 목표를 찍어 준다 */
    COMMAND("명령"),

    /** 오라: 몸에서 오라 고리가 계속 맥동한다 */
    AURA_PULSE("오라"),

    /** 덫: 덫을 던져 놓고 밟히면 터뜨린다 */
    TRAP("덫"),

    /** 칼날 소용돌이: 추출한 칼날이 몸 주위를 돌며 벤다 */
    BLADE_VORTEX("칼날 소용돌이"),

    /** 영체 단검: 뒤로 물러나며 부채꼴로 단검을 던진다 */
    ETHEREAL_KNIVES("영체 단검"),

    /** 회오리바람: 집중 유지로 제자리에서 돌며 앞으로 나아간다 */
    CYCLONE("회오리바람"),

    /** 그림자 질주: 그림자에 몸을 숨긴 채 적 뒤로 파고들어 벤다 */
    SHADOW_DASH("그림자 질주"),

    /** 어둠: 몸을 어둠으로 감싸 은신하고 어둠을 태워 강해진다 */
    DARKNESS("어둠"),

    /** 성약: 바닥에 의식진을 펼치고 일정 시간 오라를 유지한다 */
    COVENANT("성약"),

    /** 바람 칼날: 바람을 칼날 삼아 앞으로 초승달을 날린다 */
    WIND_BLADE("바람 칼날"),

    // ---------------------------------------------------------------- 속성·형태 세분화 (0.6 · 1.0)

    /** 자신에게 거는 버프 — 몸에서 룬 고리가 맴돌고 무기에 빛이 돈다 */
    SELF_BUFF("버프"),

    /** 징표 — 대상 하나의 머리 위에 표식을 찍고 화살이 내려온다 */
    MARK("징표"),

    /** 대상 지점에서 터지는 폭발 — 속성에 따라 색과 파편이 다르다 */
    ELEMENT_BURST("폭발"),

    /** 제자리에서 사방으로 퍼지는 폭발 파동 */
    ELEMENT_NOVA("폭발 파동"),

    /** 하늘에서 내리꽂히는 번개 */
    LIGHTNING_STRIKE("낙뢰"),

    /** 손에서 곧게 날아가는 번개 투사체 */
    LIGHTNING_BOLT("번개 투사체"),

    /** 뼈·물리 투사체 */
    PHYSICAL_BOLT("물리 투사체"),

    /** 카오스 투사체 */
    CHAOS_BOLT("카오스 투사체"),

    /** 전염 — 대상에게 붙어 퍼지는 카오스 지속 피해 */
    CHAOS_SPREAD("전염"),

    /** 천천히 떠다니며 맥동하는 보주 */
    SPELL_ORB("보주"),

    /** 바닥에 새기는 부적 — 범위 안의 적을 계속 괴롭힌다 */
    GROUND_RUNE("지면 룬"),

    /** 독·가스 구름 — 바닥에 남아 계속 중독시킨다 */
    POISON_CLOUD("독구름"),

    // ---------------------------------------------------------------- 461종 표의 전용 모션 (2026-12-08)

    /** 집중 사격 — 시위를 오래 당겨 힘을 모은 화살 한 발 (저격) */
    SNIPE("집중 사격"),

    /** 폭발 화살 — 화살이 꽂힌 자리에 화약이 붙었다가 터진다 */
    DETONATING_ARROW("폭발 화살"),

    /** 방어구 파괴 — 어깨로 밀어내며 철퇴를 내려꽂아 방어구를 부순다 */
    ARMOUR_BREAK("방어구 파괴"),

    /** 완벽한 타격 — 힘을 모아 머리 위로 들어 내려치는 일격 */
    PERFECT_STRIKE("완벽한 타격"),

    /** 쇠뇌 사격 — 볼트 한 발을 장전해 쏘고 반동에 몸이 젖혀진다 */
    CROSSBOW_SHOT("쇠뇌 사격"),

    /** 낙하 폭격 — 하늘에서 속성 덩어리가 여러 발 떨어진다 */
    SKY_BOMBARD("낙하 폭격"),

    /** 지대 마법 — 바닥에 속성 지대를 깔아 계속 괴롭힌다 */
    GROUND_ZONE("지대 마법"),
    ;

    val isMelee: Boolean
        get() = this == WHIRLING_ASSAULT || this == WHIRLING_SLASH || this == TEMPEST_BELL ||
            this == KILLING_PALM || this == FLICKER || this == BEAST_MAUL ||
            this == BEAST_HOWL || this == DEFAULT || this == SLAM || this == LEAP_SLAM ||
            this == CLEAVE || this == STAB || this == SPEAR_THRUST || this == SHIELD_CHARGE ||
            this == STAFF_SPIN || this == FLAIL_SWING || this == PUNCH || this == FISSURE ||
            this == CYCLONE || this == SHADOW_DASH || this == ARMOUR_BREAK || this == PERFECT_STRIKE

    /** 준비 단계가 있는 콤보 스킬인지 (봇이 순서를 짜 준다) */
    val isComboPiece: Boolean
        get() = this == WHIRLING_SLASH || this == TWISTER || this == TEMPEST_BELL ||
            this == KILLING_PALM || this == CURSE || this == OIL_BARRAGE || this == BARRAGE
}

/** 콤보에서 이 스킬이 맡는 자리 */
enum class ComboRole {
    /** 주력 딜링 */
    MAIN,

    /** 다음 스킬을 위한 준비 (와류·연계·권능 충전) */
    BUILD,

    /** 준비를 소모하는 마무리 */
    BURST,

    /** 저주·징표처럼 먼저 걸어 두는 스킬 */
    CURSE,
}

/** 빌드에 같이 들어 있는 액티브 스킬 하나 */
data class KitSkill(
    val name: String,
    val motion: SkillMotion,
    /** PoB가 계산한 이 스킬의 DPS (없으면 0) */
    val dps: Double,
    val role: ComboRole,
)

/** 봇이 돌리는 콤보 한 칸 */
data class ComboStep(
    val label: String,
    val motion: SkillMotion,
    val role: ComboRole,
    /** 이 칸을 몇 번 반복하는지 */
    val repeats: Int = 1,
    /** 화면에 같이 적을 짧은 설명 */
    val note: String = "",
    /** 이 스킬의 DPS — 빌드 콤보 재료에 없을 때(콤보 설정으로 넣은 스킬) 쓴다 */
    val dps: Double = 0.0,
)

object SkillMotions {

    private fun has(text: String, vararg keys: String) = keys.any { text.contains(it) }

    /**
     * poe2db에 올라온 스킬 젬마다 붙여 둔 모션.
     *
     * 이름을 하나하나 적어 두는 이유는, '전염'·'사술 폭발'처럼 이름만 보고는
     * 어떤 동작인지 알 수 없는 스킬이 많기 때문이다. 표에 없는 새 스킬은
     * 아래 키워드 규칙으로 가장 비슷한 동작을 고른다.
     */
    private val NAMED: Map<String, SkillMotion> = buildMap {
        fun add(motion: SkillMotion, vararg names: String) {
            names.forEach { name ->
                val key = name.lowercase().trim()
                if (key.isNotEmpty() && !containsKey(key)) put(key, motion)
            }
        }

        // WHIRLING_ASSAULT
        add(
            SkillMotion.WHIRLING_ASSAULT,
            "선회 공격", "Whirling Assault",
        )
        // WHIRLING_SLASH
        add(
            SkillMotion.WHIRLING_SLASH,
            "소용돌이 베기", "Whirling Slash",
        )
        // TWISTER
        add(
            SkillMotion.TWISTER,
            "돌개바람", "Twister",
        )
        // TEMPEST_BELL
        add(
            SkillMotion.TEMPEST_BELL,
            "폭풍의 종", "Tempest Bell",
        )
        // SPARK
        add(
            SkillMotion.SPARK,
            "전기불꽃", "Spark",
        )
        // LIGHTNING_ARROW
        add(
            SkillMotion.LIGHTNING_ARROW,
            "번개 화살", "Lightning Arrow",
        )
        // ICE_SHOT
        add(
            SkillMotion.ICE_SHOT,
            "탈출 사격", "얼음 화살", "Ice Shot",
        )
        // TORNADO_SHOT
        add(
            SkillMotion.TORNADO_SHOT,
            "회오리 사격", "Tornado Shot",
        )
        // FIREBALL
        add(
            SkillMotion.FIREBALL,
            "폭발 화살", "녹아내린 폭발", "화염구", "불씨 일제 사격", "화염 화살", "녹아내린 소나기", "Fireball",
        )
        // COMET
        add(
            SkillMotion.COMET,
            "혜성", "Comet",
        )
        // FROST_BOMB
        add(
            SkillMotion.FROST_BOMB,
            "서리 폭탄", "Frost Bomb",
        )
        // ICE_NOVA
        add(
            SkillMotion.ICE_NOVA,
            "얼음 폭발", "나비라의 파열", "Ice Nova",
        )
        // SPIRIT_GUST
        add(
            SkillMotion.SPIRIT_GUST,
            "켈라리의 기만", "Kelari's Deception",
        )
        // GRENADE
        add(
            SkillMotion.GRENADE,
            "폭발 유탄", "섬광 유탄", "가스 유탄", "집속 유탄", "전도성 유탄", "Explosive Grenade",
        )
        // OIL_BARRAGE
        add(
            SkillMotion.OIL_BARRAGE,
            "기름 포화", "Oil Barrage",
        )
        // OIL_GRENADE
        add(
            SkillMotion.OIL_GRENADE,
            "기름 유탄", "Oil Grenade",
        )
        // BARRAGE
        add(
            SkillMotion.BARRAGE,
            "연발 사격", "활 사격", "Barrage",
        )
        // KILLING_PALM
        add(
            SkillMotion.KILLING_PALM,
            "살상 장법", "Killing Palm",
        )
        // FLICKER
        add(
            SkillMotion.FLICKER,
            "점멸 타격", "Flicker Strike",
        )
        // CURSE
        add(
            SkillMotion.CURSE,
            "망자의 속삭임",
            "쇠약화", "취약성", "절망", "저격수의 징표", "전도성 징표", "동결의 징표", "원소 약화", "시간의 사슬",
            "피사냥개의 징표", "Despair", "Enfeeble", "Vulnerability", "Flammability", "Conductivity", "Elemental Weakness",
            "Temporal Chains", "Sniper's Mark",
        )
        // TOTEM
        add(
            SkillMotion.TOTEM,
            "어둠의 제웅", "충격파 토템", "선대의 전사 토템", "포대 쇠뇌", "공성 쇠뇌", "박격포 대포", "주문 토템",
            "Spell Totem", "Shockwave Totem", "Ancestral Warrior Totem", "Dark Effigy",
        )
        // BEAST_MAUL
        add(
            SkillMotion.BEAST_MAUL,
            "사나운 발톱", "Maul",
        )
        // BEAST_HOWL
        add(
            SkillMotion.BEAST_HOWL,
            "사나운 포효", "한기의 울부짖음", "Ferocious Roar", "Arctic Howl",
        )
        // WYVERN_BREATH
        add(
            SkillMotion.WYVERN_BREATH,
            "화염 숨결", "몰려오는 마그마", "날개 돌풍", "포식", "분리",
            "Flame Breath", "Rolling Magma", "Wing Blast", "Devour",
        )
        // SLAM
        add(
            SkillMotion.SLAM,
            "단두대",
            "뼈 박살", "지진", "몰려오는 강타", "지면 분쇄", "산산조각", "쇄도", "초과 충전 강타", "신들의 망치",
            "별붙이 맹공", "대장간 망치", "완벽한 타격", "타쇄하는 공포", "산의 광분", "광란", "용암 충격",
            "걸어다니는 대재난", "분개한 강타", "방어구 파괴자", "원소 작렬", "달의 공격", "철퇴 타격", "힘의 부적",
            "하늘 붕괴", "세계 절단", "기요틴", "용광로",
            "Boneshatter", "Earthquake", "Rolling Slam", "Sunder", "Hammer of the Gods", "Stampede", "Guillotine",
            "Worldcutter", "Earthrend", "Intimidate",
        )
        // LEAP_SLAM
        add(
            SkillMotion.LEAP_SLAM,
            "도약 강타", "천둥 같은 도약", "뜀틀 충격", "정의로운 강하", "솟구치는 심야", "떨어지는 천둥", "Leap Slam",
        )
        // FISSURE
        add(
            SkillMotion.FISSURE,
            "화산 균열", "대지 균열", "화산", "칼날 꽂기", "대지 가르기",
        )
        // CLEAVE
        add(
            SkillMotion.CLEAVE,
            "명예의 칼날", "피 묻은 칼날", "전하 참격", "출혈",
            "도끼 베기", "검 베기", "낫질", "피의 칼날", "모래 채찍", "관통", "신속한 공격", "십자 베기",
        )
        // STAB
        add(
            SkillMotion.STAB,
            "독사 강타", "메아리 타격",
            "단검 찌르기", "클로 찌르기", "갈퀴질", "차율라의 손", "발기기",
        )
        // SPEAR_THRUST
        add(
            SkillMotion.SPEAR_THRUST,
            "창 찌르기", "약자 솎아내기", "피의 사냥", "서리의 송곳니", "원시 타격", "착취 타격",
            "바람 독사의 광분", "얼음 타격",
        )
        // SPEAR_THROW
        add(
            SkillMotion.SPEAR_THROW,
            "창 투척", "폭풍의 창", "폭발 창", "솔라리스의 창", "와류 기병창", "번개 창", "빙하 창", "창의 지대",
        )
        // SHIELD_CHARGE
        add(
            SkillMotion.SHIELD_CHARGE,
            "방패 돌진", "방패의 벽", "공명하는 방패", "방패 들기",
        )
        // STAFF_SPIN
        add(
            SkillMotion.STAFF_SPIN,
            "육척봉 타격", "폭풍의 질풍", "몰려드는 폭풍", "폭풍 파도", "바람 폭발", "충전 지팡이",
        )
        // FLAIL_SWING
        add(
            SkillMotion.FLAIL_SWING,
            "도리깨 타격",
        )
        // PUNCH
        add(
            SkillMotion.PUNCH,
            "주먹질", "격파 장법", "충격 장법", "치직대는 손바닥",
        )
        // WAR_CRY
        add(
            SkillMotion.WAR_CRY,
            "지옥불 함성", "보강하는 함성", "지진 함성", "선대의 함성", "달의 축복", "위협",
            "Infernal Cry", "Seismic Cry", "Ancestral Cry", "Intimidate",
        )
        // BANNER
        add(
            SkillMotion.BANNER,
            "공포의 깃발", "전쟁 깃발", "저항의 깃발", "카루이 깃발", "바알 깃발", "마라케스 깃발", "에조미어 깃발",
            "Dread Banner", "War Banner", "Defiance Banner", "Karui Standard", "Vaal Standard", "Maraketh Standard",
            "Ezomyte Standard",
        )
        // ARROW_RAIN
        add(
            SkillMotion.ARROW_RAIN,
            "화살비", "나선 사격 공세", "칼날의 비", "얼어붙는 포화", "환영의 화살", "쇠의 비", "Rain of Arrows",
            "Rain of Steel",
        )
        // POISON_SHOT
        add(
            SkillMotion.POISON_SHOT,
            "맹독 일제 사격",
            "독 폭발 화살", "맹독성 종양", "덩굴 화살", "가스 화살", "맹독성 영역", "독성 운반자", "가시밭",
            "몸부림치는 덩굴", "얽어매기", "Poisonburst Arrow", "Vine Arrow", "Gas Arrow", "Toxic Growth",
        )
        // CROSSBOW_VOLLEY
        add(
            SkillMotion.CROSSBOW_VOLLEY,
            "석궁 사격", "방어구 관통 탄환", "파편 탄환", "영구 결빙 볼트", "고속 탄환", "소이 사격", "충격 파편",
            "얼음 파편", "신속한 사격", "폭발성 사격", "빙하 볼트", "태풍 파열 볼트", "우박폭풍 탄환", "감전 파열 탄환",
            "플라스마 폭발", "공성 폭포", "진혼곡", "산성 혼합물", "출혈의 혼합물", "폭발성 혼합물", "전격의 혼합물",
            "산산조각의 혼합물", "자성 포화", "검은 화약 공세",
        )
        // CHAIN_BOLT
        add(
            SkillMotion.CHAIN_BOLT,
            "연쇄 번개", "낙뢰", "번개 도관", "피폐의 폭발", "번개 차원 이동", "구형 번개", "뇌우", "전도성 방어막",
            "원소 폭풍", "원소 표현", "피뢰침", "폭풍 소환사 화살", "전기 처형의 화살", "감전연쇄 화살", "폭풍 보주",
            "충격장", "권능 착취", "원소 쇄도", "혈기 쇄도", "쌍둥이 쇄도", "발라코의 책임",
        )
        // FROST_BOLT
        add(
            SkillMotion.FROST_BOLT,
            "서리 화살침", "서리 구체", "겨울의 눈", "동결의 파편", "서리 방벽", "얼음태풍", "얼어붙은 궤적",
            "빙하 폭포", "서리의 파도", "서리불꽃 폭발", "Frostbolt", "Ice Spear",
        )
        // FLAME_WALL
        add(
            SkillMotion.FLAME_WALL,
            "화염 벽", "화염 폭풍", "태양의 보주", "살아있는 폭탄", "Flame Wall", "Firestorm",
        )
        // CHANNEL_BEAM
        add(
            SkillMotion.CHANNEL_BEAM,
            "영혼 적출",
            "소각", "화염파", "위축", "영혼 분리", "뼈 폭풍", "저격", "룬의 유예", "명상", "흘려보내기",
            "켈라리의 심판", "공허의 형상", "Incinerate", "Wither", "Snipe", "Bonestorm",
        )
        // HOLY_BURST
        add(
            SkillMotion.HOLY_BURST,
            "칼날 도관",
            "신성화", "재생의 의례", "별들의 응답", "시간 동결", "취약성의 순간", "돌발", "으스스한 기둥", "공허의 껍데기",
            "트리스켈리온의 폭포", "비취에 갇힘", "악의 파편",
        )
        // HEX_BURST
        add(
            SkillMotion.HEX_BURST,
            "사술 폭발", "어둠의 서약", "시체 폭발", "생체 폭발", "육체의 연회", "부패", "전염", "정수 흡수",
            "뼈 창살", "뼈 폭발", "원통한 망자", "피할 수 없는 고뇌", "연 끊기", "부인", "카오스 화살",
            "똬리를 트는 볼트", "방혈", "파괴의 주문", "시체 불덩이", "종말", "의식 희생", "혼돈의 쇄도",
            "부정한 의식", "Profane Ritual",
            "Hexblast", "Contagion", "Essence Drain", "Detonate Dead", "Bone Blast",
        )
        // SUMMON
        add(
            SkillMotion.SUMMON,
            "해골 저격수", "발굴", "해골 방화범", "좀비 소환", "해골 서리 마법사", "망령 속박", "해골 강탈자",
            "해골 폭풍 마법사", "해골 돌격병", "해골 성직자", "해골 전사", "심연의 맹약", "수호결속 소환수",
            "영원한 행진", "선대의 혼백", "지옥불 사냥개 소환", "아즈메리 늑대", "야생 보호자", "하이에나 반려수",
            "연무의 큰까마귀", "짐승 길들이기", "늑대 무리", "무기 현현", "악마 신관", "혼백 그릇", "고조되는 음모",
            "아즈메리 무리", "지원 사격", "종자 소환", "고통의 공물", "뼈 공물", "영혼 공물", "격노의 유령", "로아 탈것",
            "베리시움 현신", "터지는 늪 두꺼비",
            "Raise Zombie", "Summon Skeleton", "Summon Skeletal Warrior", "Summon Squire", "Summon Infernal Hound",
            "Demon Magus", "Bind Spectre", "Raging Spirits",
        )
        // COMMAND
        add(
            SkillMotion.COMMAND,
            "루잔의 광분", "루잔의 선고", "나비라의 우물", "나비라의 오아시스", "불타는 검 루잔",
            "더럽혀진 사막 켈라리", "최후의 신기루 나비라", "켈라리의 악담",
        )
        // AURA_PULSE
        add(
            SkillMotion.AURA_PULSE,
            "비전 막기", "희생양", "고철 수집가", "화염술의 맹약", "비상 계획", "피의 격노",
            "고사시키는 존재", "요양", "단련", "노호", "부정함", "적의", "얼음의 심장", "불의 순수함", "얼음의 순수함",
            "번개의 순수함", "압도적인 존재감", "연금술사의 은혜", "천둥의 전령", "얼음의 전령", "재의 전령", "피의 전령",
            "역병의 전령", "전투 격분", "광폭", "영원한 격노", "삼위일체", "원소 융합", "원소 착취", "대마법사",
            "마술의 수호", "시간의 균열", "운명 정렬", "껍질피부", "한기의 방어구", "주운 판금", "철의 수호",
            "마그마 장벽", "바람의 무희", "신성 모독", "긴요한 시기", "소모", "충전 제어", "혼의 춤", "야만적인 광분",
            "으스스한 연회", "굶주린 무리", "희생", "방어 기원", "소환수 사망 시 시전", "치명타 시 시전", "원소 기원",
            "야생의 기원", "수확자의 기원", "주문투척", "지정 사격", "회피 구르기 시 시전", "막기 시 시전",
            "호신부 사용 시 시전", "천둥신의 진노", "명중 시 화염 주문", "신기루 명사수", "공허의 집중", "공허의 공명",
            "공허 환상", "폭발성 변형", "원시 하사품", "무기 담금질", "촉발", "마나 잔류물", "칼구르의 잔류물",
            "야생림의 선물", "생명 잔류물", "핏빛 환락", "균열 속으로", "피 종기", "파편 청소부", "지맥", "지속되는 환상",
            "마나 고갈", "시간 단절", "아니무스 교환", "베리시움 동력 공급", "얼음촉 화살", "신기루 궁수",
            "원소 상태 이상 시 시전", "비상 재장전", "마나 폭풍", "굴절의 거울", "과거의 조각", "반발", "아콘 오브 차율라",
            "고결한 방어막", "족쇄 풀린 화신", "악마 형상", "여왕의 행진", "미래-과거", "광기의 선구자", "심야의 북극성",
            "힘의 정점", "룬의 담금질", "위풍당당한 여왕의 전령", "아니무스 파편",
        )
        // TRAP
        add(
            SkillMotion.TRAP,
            "기폭",
            "다트 덫", "화염 덫", "집속 덫", "감전 덫", "동결 덫", "충격 덫", "공허 덫", "파편 덫", "맹독 덫",
            "루잔의 덫", "마름쇠의 발자취", "전도성 룬",
            "Dart Traps", "Fire Trap", "Cluster Trap", "Electrocution Trap", "Freezing Trap", "Concussive Trap",
            "Null Trap", "Shrapnel Trap", "Poison Trap", "Caltrops",
        )
        // BLADE_VORTEX
        add(
            SkillMotion.BLADE_VORTEX,
            "칼날 소용돌이", "Blade Vortex",
        )
        // ETHEREAL_KNIVES
        add(
            SkillMotion.ETHEREAL_KNIVES,
            "영체 단검", "Ethereal Knives",
        )
        // CYCLONE
        add(
            SkillMotion.CYCLONE,
            "회오리바람", "해방자의 전차", "Cyclone", "Liberator's Chariot",
        )
        // SHADOW_DASH
        add(
            SkillMotion.SHADOW_DASH,
            "그림자 습격", "어둠의 칼날", "난도질 질주", "교전", "회전 칼날", "그림자 적출", "이중성", "점멸", "철수", "급습",
            "Shadow Assault", "Blade of Night", "Rending Dash", "Engage", "Whirling Blades", "Shadow Extraction",
            "Duplicity", "Blink",
        )
        // DARKNESS
        add(
            SkillMotion.DARKNESS,
            "어둠의 망토", "어둠에 잠김", "은신", "일식", "악몽", "그림자 장막", "연막",
            "Cloak of Darkness", "Engulf in Darkness", "Conceal", "Eclipse", "Nightmare", "Shroud",
        )
        // COVENANT
        add(
            SkillMotion.COVENANT,
            "고르의 성약", "베이다트의 성약", "크타쉬의 성약", "불리한 거래", "영혼 적출",
            "Covenant of Ghorr", "Covenant of Beidat", "Covenant of K'Tash", "Grim Bargain", "Soul Extraction",
        )
        // WIND_BLADE
        add(
            SkillMotion.WIND_BLADE,
            "가르는 바람",
            "바람 칼날", "모래 폭풍", "모래 갈퀴", "회오리", "칼날의 바람",
            "Slicing Winds", "Wind Blades", "Sand Scour", "Sandstorm", "Eroding Sands",
        )
    }

    /**
     * 스킬 이름(보조 젬·그룹 이름 포함)으로 모션을 고른다.
     * 표에 있는 이름을 먼저 보고, 없으면 키워드로 가장 비슷한 동작을 고른다.
     */
    fun detect(vararg names: String): SkillMotion {
        val text = names.joinToString(" ").lowercase()
        if (text.isBlank()) return SkillMotion.DEFAULT
        // 도이드리의 파멸(암울한 결과)은 두꺼비가 싸우는 스킬이다 — 플레이어는 평타·상으로 돕는다.
        // (소켓 그룹 이름에 다른 스킬이 섞여 있어도 이 판정이 먼저다)
        if (has(text, "doedre", "암울한 결과", "dark consequences")) return SkillMotion.DEFAULT
        // 카탈로그 표에 있는 스킬은 표가 고른 동작을 그대로 쓴다 (설명까지 확인한 값이다).
        for (name in names) {
            if (name.isBlank()) continue
            SkillProfiles.tableLookup(name)?.let { return it.motion }
        }
        // 이름 하나가 표에 그대로 있으면 그것을 쓴다 (가장 정확하다).
        for (name in names) {
            NAMED[name.lowercase().trim()]?.let { return it }
        }
        // 그룹 이름에 스킬 이름이 섞여 있거나, 영문 이름에 수식어가 붙은 경우.
        NAMED.entries.firstOrNull { text.contains(it.key) }?.let { return it.value }
        return when {
            has(text, "trap", "덫") -> SkillMotion.TRAP
            has(text, "covenant", "성약") -> SkillMotion.COVENANT
            has(text, "standard", "banner", "깃발") -> SkillMotion.BANNER
            has(text, "warcry", "함성") -> SkillMotion.WAR_CRY
            has(text, "vortex", "소용돌이") -> SkillMotion.BLADE_VORTEX
            has(text, "knives", "단검") -> SkillMotion.ETHEREAL_KNIVES
            has(text, "cyclone", "회오리바람") -> SkillMotion.CYCLONE
            has(text, "slam", "강타") -> SkillMotion.SLAM
            has(text, "leap", "도약") -> SkillMotion.LEAP_SLAM
            has(text, "spear", "창") -> SkillMotion.SPEAR_THRUST
            has(text, "shield", "방패") -> SkillMotion.SHIELD_CHARGE
            has(text, "minion", "summon", "소환") -> SkillMotion.SUMMON
            has(text, "aura", "오라") -> SkillMotion.AURA_PULSE
            has(text, "beam", "광선") -> SkillMotion.CHANNEL_BEAM
            has(text, "arrow", "bow", "화살") -> SkillMotion.ARROW_RAIN
            has(text, "bolt", "번개") -> SkillMotion.CHAIN_BOLT
            has(text, "frost", "ice", "서리", "얼음") -> SkillMotion.FROST_BOLT
            has(text, "flame", "fire", "화염") -> SkillMotion.FIREBALL
            has(text, "chaos", "카오스", "사술") -> SkillMotion.HEX_BURST
            has(
                text, "whirling assault", "선회 공격",
            ) -> SkillMotion.WHIRLING_ASSAULT
            has(text, "whirling slash", "소용돌이 베기", "회오리 베기") -> SkillMotion.WHIRLING_SLASH
            has(text, "twister", "돌개바람") -> SkillMotion.TWISTER
            has(text, "tempest bell", "폭풍의 종") -> SkillMotion.TEMPEST_BELL
            has(text, "tornado shot", "회오리 사격") -> SkillMotion.TORNADO_SHOT
            has(text, "lightning arrow", "번개 화살") -> SkillMotion.LIGHTNING_ARROW
            has(text, "ice shot", "얼음 화살") -> SkillMotion.ICE_SHOT
            has(text, "spark", "전기불꽃", "전기 불꽃") -> SkillMotion.SPARK
            has(text, "frost bomb", "서리 폭탄") -> SkillMotion.FROST_BOMB
            has(
                text, "ice nova", "얼음 폭발", "얼음 신성",
                "navira's fracturing", "naviras fracturing", "나비라의 파열",
            ) -> SkillMotion.ICE_NOVA
            has(text, "kelari's deception", "kelaris deception", "켈라리의 기만") -> SkillMotion.SPIRIT_GUST
            has(text, "comet", "혜성") -> SkillMotion.COMET
            has(text, "fireball", "화염구") -> SkillMotion.FIREBALL
            has(text, "explosive grenade", "폭발 유탄", "폭발 수류탄") -> SkillMotion.GRENADE
            has(text, "killing palm", "살상 장법") -> SkillMotion.KILLING_PALM
            has(text, "flicker strike", "점멸 타격") -> SkillMotion.FLICKER
            // 기름 계열은 형태 변환(와이번) 스킬이다 — 기름 유탄보다 기름 포화를 먼저 본다.
            has(text, "oil barrage", "기름 포화") -> SkillMotion.OIL_BARRAGE
            has(text, "oil grenade", "기름 유탄", "기름 폭탄") -> SkillMotion.OIL_GRENADE
            has(text, "barrage", "연발 사격") -> SkillMotion.BARRAGE
            has(
                text, "curse", "저주", "징표", "mark", "despair", "flammability", "conductivity",
                "절망", "화염 취약", "전도",
            ) -> SkillMotion.CURSE
            has(text, "spell totem", "주문 토템", "totem") -> SkillMotion.TOTEM
            has(text, "ferocious roar", "사나운 포효", "arctic howl", "한기의 울부짖음") -> SkillMotion.BEAST_HOWL
            has(text, "maul", "사나운 발톱") -> SkillMotion.BEAST_MAUL
            has(
                text, "flame breath", "화염 숨결", "rolling magma", "몰려오는 마그마",
                "wing blast", "날개 돌풍", "devour", "포식", "rend", "분리",
            ) -> SkillMotion.WYVERN_BREATH
            else -> SkillMotion.DEFAULT
        }
    }

    /** 이 모션을 빌드 콤보에서 어떤 자리로 쓰는지 */
    fun roleOf(motion: SkillMotion): ComboRole = when (motion) {
        SkillMotion.CURSE -> ComboRole.CURSE
        SkillMotion.WHIRLING_SLASH, SkillMotion.KILLING_PALM, SkillMotion.OIL_GRENADE,
        SkillMotion.FROST_BOMB, SkillMotion.TRAP, SkillMotion.BANNER, SkillMotion.SUMMON,
        SkillMotion.AURA_PULSE, SkillMotion.COVENANT, SkillMotion.DARKNESS, SkillMotion.COMMAND,
        SkillMotion.SELF_BUFF, SkillMotion.MARK, SkillMotion.GROUND_RUNE, SkillMotion.POISON_CLOUD,
        SkillMotion.GROUND_ZONE, SkillMotion.SNIPE, SkillMotion.DETONATING_ARROW,
        -> ComboRole.BUILD
        SkillMotion.TWISTER, SkillMotion.TEMPEST_BELL, SkillMotion.OIL_BARRAGE, SkillMotion.BARRAGE,
        SkillMotion.SLAM, SkillMotion.LEAP_SLAM, SkillMotion.BLADE_VORTEX, SkillMotion.HOLY_BURST,
        SkillMotion.SKY_BOMBARD, SkillMotion.PERFECT_STRIKE, SkillMotion.ARMOUR_BREAK,
        -> ComboRole.BURST
        SkillMotion.TOTEM -> ComboRole.BUILD
        else -> ComboRole.MAIN
    }

    /** 와류를 남기는 스킬 (돌개바람이 먹는다) */
    fun makesWhirlwind(motion: SkillMotion) = motion == SkillMotion.WHIRLING_SLASH

    /** 이 모션의 스킬은 한 번에 몇 대를 때리는지 (모션 길이에 맞춘 다단 히트) */
    fun hitCount(motion: SkillMotion): Int = when (motion) {
        SkillMotion.WHIRLING_ASSAULT -> 4
        SkillMotion.WHIRLING_SLASH -> 2
        SkillMotion.TWISTER -> 3
        SkillMotion.OIL_BARRAGE -> 3
        SkillMotion.BARRAGE -> 3
        SkillMotion.STAB -> 3
        SkillMotion.PUNCH -> 3
        SkillMotion.STAFF_SPIN -> 3
        SkillMotion.CROSSBOW_VOLLEY -> 3
        SkillMotion.CYCLONE -> 3
        SkillMotion.BLADE_VORTEX -> 2
        SkillMotion.ARROW_RAIN -> 2
        SkillMotion.SKY_BOMBARD -> 3
        SkillMotion.GROUND_ZONE -> 2
        else -> 1
    }
}

/**
 * 빌드에 같이 들어 있는 스킬을 읽어 콤보 순서를 짠다.
 *
 * 인게임에서 준비 단계가 필요한 조합만 묶는다.
 *  - 소용돌이 베기 → 돌개바람 : 와류를 2번 쌓고 돌개바람으로 터뜨린다
 *  - 폭풍의 종 : 주력기로 연계 4를 채운 뒤 종을 떨어뜨리고 다시 때린다
 *  - 저주 → 주력기
 *  - 살상 장법 → 권능 충전 소모기(점멸 타격 등)
 */
object ComboPlanner {

    /** 연계 4 — 폭풍의 종을 쓸 수 있는 최소 연계 */
    const val BELL_COMBO = 4

    /** 연계를 생성하지 않고 흐르면 연계가 사라지는 시간 (poe2db: 8초) */
    const val BELL_COMBO_TIMEOUT = 8f

    /** 돌개바람이 먹을 와류 단계 목표 */
    const val WHIRLWIND_STAGES = 2

    fun plan(mainMotion: SkillMotion, kit: List<KitSkill>): List<ComboStep> {
        val steps = ArrayList<ComboStep>()
        val mainLabel = if (mainMotion == SkillMotion.DEFAULT) "주력 타격" else mainMotion.label

        val slash = kit.firstOrNull { it.motion == SkillMotion.WHIRLING_SLASH }
        val twister = kit.firstOrNull { it.motion == SkillMotion.TWISTER }
        // 주력기가 소용돌이 베기면 그 스킬로 와류를 쌓고, 아니면 빌드에 든 소용돌이 베기로 쌓는다.
        val builderMotion = when {
            slash != null -> SkillMotion.WHIRLING_SLASH
            mainMotion == SkillMotion.WHIRLING_SLASH -> SkillMotion.WHIRLING_SLASH
            else -> null
        }
        if (builderMotion != null && twister != null) {
            steps.add(
                ComboStep(
                    label = slash?.name ?: mainLabel,
                    motion = SkillMotion.WHIRLING_SLASH,
                    role = if (slash != null) ComboRole.BUILD else ComboRole.MAIN,
                    repeats = WHIRLWIND_STAGES,
                    note = "와류 ${WHIRLWIND_STAGES}단계",
                )
            )
            steps.add(ComboStep(twister.name, SkillMotion.TWISTER, ComboRole.BURST, note = "와류 소모"))
        } else if (twister != null) {
            steps.add(ComboStep(twister.name, SkillMotion.TWISTER, ComboRole.BURST))
        } else if (slash != null) {
            steps.add(ComboStep(slash.name, SkillMotion.WHIRLING_SLASH, ComboRole.BUILD, note = "와류 준비"))
        }

        val bell = kit.firstOrNull { it.motion == SkillMotion.TEMPEST_BELL }
        if (bell != null && bell.motion != mainMotion) {
            steps.add(ComboStep(mainLabel, mainMotion, ComboRole.MAIN, repeats = BELL_COMBO, note = "연계 $BELL_COMBO"))
            steps.add(ComboStep(bell.name, SkillMotion.TEMPEST_BELL, ComboRole.BURST, note = "종 강타"))
            steps.add(ComboStep(mainLabel, mainMotion, ComboRole.MAIN, repeats = 2, note = "종 울리기"))
        }

        kit.firstOrNull { it.motion == SkillMotion.CURSE }?.let { curse ->
            steps.add(0, ComboStep(curse.name, SkillMotion.CURSE, ComboRole.CURSE, note = "저주 먼저"))
        }

        val palm = kit.firstOrNull { it.motion == SkillMotion.KILLING_PALM }
        val chargeSpender = mainMotion == SkillMotion.FLICKER ||
            kit.any { it.motion == SkillMotion.FLICKER }
        if (palm != null && chargeSpender) {
            steps.add(ComboStep(palm.name, SkillMotion.KILLING_PALM, ComboRole.BUILD, note = "권능 충전"))
        }

        if (steps.none { it.role == ComboRole.MAIN }) {
            steps.add(ComboStep(mainLabel, mainMotion, ComboRole.MAIN, repeats = 2))
        }
        // 준비 단계만 있고 주력기가 없으면 콤보가 끝나고 딜이 멈춘다. 주력기를 뒤에 붙인다.
        if (steps.none { it.motion == mainMotion }) {
            steps.add(ComboStep(mainLabel, mainMotion, ComboRole.MAIN, repeats = 2))
        }
        return steps
    }
    /** 화면에 한 줄로 보여 줄 콤보 설명 */
    fun summary(plan: List<ComboStep>): String =
        plan.joinToString(" → ") { step -> step.label }
}
