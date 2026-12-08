package com.sunuhwi.poe2dbkr

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * 스틱맨의 관절 자세.
 *
 * 팔·다리를 막대기 하나로 긋지 않고 상완/전완, 허벅지/종아리로 나눠 꺾는다.
 * 각도는 모두 무릎·팔이 늘어뜨려진 아래 방향이 0이고, 바라보는 쪽이 양수다.
 * 무기 각도만 화면 좌표계(0 = 오른쪽, 양수 = 아래)를 쓴다.
 */
data class JointPose(
    /** 엉덩이를 앞뒤로 미는 거리 */
    val hipShift: Float = 0f,
    /** 엉덩이를 낮추는 거리 — 앉아서 힘을 모으거나 내려찍을 때 */
    val crouch: Float = 0f,
    /** 몸통을 앞으로 숙인 각도 */
    val lean: Float = 0.04f,
    /** 머리 젖힘 (몸통 각도에 더한다) */
    val headTilt: Float = 0f,
    val shoulderFront: Float = 0.35f,
    val elbowFront: Float = 0.25f,
    val shoulderBack: Float = -0.15f,
    val elbowBack: Float = 0.22f,
    val thighFront: Float = 0.10f,
    val kneeFront: Float = 0.06f,
    val thighBack: Float = -0.10f,
    val kneeBack: Float = 0.06f,
    /** 무기 각도 (바라보는 방향 기준 상대값) */
    val weapon: Float = 0.9f,
    /** 온몸 회전 — 소용돌이베기의 360도 회전 */
    val spin: Float = 0f,
    /** 몸이 떠오른 높이 */
    val rise: Float = 0f,
    /** 두 손으로 무기를 쥐는지 */
    val twoHanded: Boolean = false,
    /** 현재 자세를 화면에 얼마나 반영할지 (공격 중 1, 이동 중 0) */
    val weight: Float = 1f,
) {
    companion object {
        val IDLE = JointPose()
    }
}

/** 관절 좌표 — 그리기와 검증이 같은 계산을 쓰도록 한곳에서 낸다 */
data class SkeletonJoints(
    val hipX: Float, val hipY: Float,
    val shoulderX: Float, val shoulderY: Float,
    val neckX: Float, val neckY: Float,
    val headX: Float, val headY: Float, val headR: Float,
    val frontElbowX: Float, val frontElbowY: Float,
    val frontHandX: Float, val frontHandY: Float,
    val backElbowX: Float, val backElbowY: Float,
    val backHandX: Float, val backHandY: Float,
    val frontKneeX: Float, val frontKneeY: Float,
    val frontFootX: Float, val frontFootY: Float,
    val backKneeX: Float, val backKneeY: Float,
    val backFootX: Float, val backFootY: Float,
    /** 무기 끝 좌표 */
    val weaponTipX: Float, val weaponTipY: Float,
    val scale: Float,
) {
    val torsoLength: Float get() = abs(hipY - shoulderY)
}

/**
 * 스킬별 키프레임.
 *
 * 각 스킬은 인게임 시전 동작을 보고 잡았다 — 활은 시위를 당겼다 놓고,
 * 혜성은 두 손을 하늘로 들었다가 땅으로 내리꽂고, 전기불꽃은 마법봉을 채찍처럼 앞으로 튕긴다.
 * 어느 스킬도 같은 자세로 끝나지 않게 관절 각도를 따로 잡아 두었다.
 */
object SkillPoses {

    /** 키프레임 한 장 — t는 시전 진행도(0~1) */
    private data class Frame(
        val t: Float,
        val crouch: Float = 0f,
        val lean: Float = 0.04f,
        val head: Float = 0f,
        val shF: Float = 0.35f,
        val elF: Float = 0.25f,
        val shB: Float = -0.15f,
        val elB: Float = 0.22f,
        val thF: Float = 0.10f,
        val knF: Float = 0.06f,
        val thB: Float = -0.10f,
        val knB: Float = 0.06f,
        val wep: Float = 0.9f,
        val hip: Float = 0f,
        val rise: Float = 0f,
        val two: Boolean = false,
    )

    private fun frames(vararg frames: Frame) = frames.toList()

    // ---------------------------------------------------------------- 기본형

    private val BOW_HOLD = Frame(
        0f, lean = -0.06f, shF = 1.42f, elF = 0.06f, shB = 0.95f, elB = -1.55f,
        thF = 0.22f, thB = -0.22f, wep = 0f,
    )
    private val BOW_RELEASE = Frame(
        0.62f, lean = 0.12f, crouch = 1.5f, shF = 1.30f, elF = 0.18f, shB = -0.55f, elB = 0.35f,
        thF = 0.26f, thB = -0.26f, wep = 0f,
    )
    private val CAST_RAISE = Frame(
        0f, lean = -0.10f, head = -0.12f, shF = -0.55f, elF = 1.05f, shB = -0.30f, elB = 0.55f,
        wep = -1.15f,
    )
    private val CAST_THRUST = Frame(
        0.42f, lean = 0.24f, shF = 1.38f, elF = 0.10f, shB = -0.55f, elB = 0.70f,
        thF = 0.20f, thB = -0.26f, wep = 0f,
    )

    private fun defaultTrack(form: AttackForm): List<Frame> = when (form) {
        AttackForm.BOW -> frames(BOW_HOLD, BOW_RELEASE, BOW_HOLD.copy(t = 1f, shB = 0.6f, elB = -0.9f))
        AttackForm.CROSSBOW -> frames(
            Frame(0f, lean = 0.02f, shF = 1.36f, elF = 0.22f, shB = 1.10f, elB = 0.55f, wep = 0.02f),
            Frame(0.5f, lean = -0.14f, crouch = 1.2f, shF = 1.20f, elF = 0.30f, shB = 0.92f, elB = 0.62f, wep = 0f),
            Frame(1f, lean = 0.02f, shF = 1.34f, elF = 0.24f, shB = 1.05f, elB = 0.58f, wep = 0.02f),
        )
        AttackForm.CAST -> frames(CAST_RAISE, CAST_THRUST, CAST_RAISE.copy(t = 1f, shF = 0.2f))
        AttackForm.UNARMED -> frames(
            Frame(0f, lean = 0.10f, shF = 0.55f, elF = 0.55f, shB = -0.35f, elB = 0.85f),
            Frame(0.34f, lean = 0.26f, hip = 5f, shF = 1.50f, elF = 0.02f, shB = -0.70f, elB = 0.55f),
            Frame(1f, lean = 0.08f, shF = 0.6f, elF = 0.5f, shB = -0.3f, elB = 0.8f),
        )
        AttackForm.MELEE -> frames(
            Frame(0f, lean = -0.08f, shF = -1.05f, elF = 1.15f, shB = -0.55f, elB = 0.75f, wep = -1.35f),
            Frame(0.40f, lean = 0.30f, crouch = 2.5f, hip = 4f, shF = 1.45f, elF = 0.12f, shB = -0.30f, elB = 0.35f, wep = 0.35f),
            Frame(0.72f, lean = 0.16f, shF = 0.75f, elF = 0.35f, shB = -0.10f, elB = 0.30f, wep = 0.95f),
            Frame(1f, lean = 0.02f, shF = 0.30f, elF = 0.28f, shB = -0.15f, elB = 0.25f, wep = 0.85f),
        )
    }

    // ---------------------------------------------------------------- 스킬별 동작

    /** 소용돌이 베기: 몸을 낮춰 크게 감아 돌며 360도로 벤다 */
    private val WHIRLING_SLASH = frames(
        Frame(0f, crouch = 3.5f, lean = 0.34f, shF = -1.15f, elF = 0.35f, shB = -1.55f, elB = 0.45f,
            thF = 0.35f, knF = 0.45f, thB = -0.30f, knB = 0.40f, wep = -1.75f, hip = -3f),
        Frame(0.30f, crouch = 5f, lean = 0.45f, shF = 1.95f, elF = 0.06f, shB = 0.85f, elB = 0.20f,
            thF = 0.42f, knF = 0.55f, thB = -0.34f, knB = 0.45f, wep = 0.42f, hip = 4f),
        Frame(0.58f, crouch = 4f, lean = 0.30f, shF = 0.45f, elF = 0.10f, shB = 1.85f, elB = 0.10f,
            thF = 0.34f, knF = 0.48f, thB = -0.26f, knB = 0.38f, wep = 1.45f, hip = 2f),
        Frame(0.82f, crouch = 2f, lean = 0.16f, shF = 0.10f, elF = 0.30f, shB = 0.35f, elB = 0.35f,
            thF = 0.20f, knF = 0.22f, thB = -0.18f, knB = 0.20f, wep = 1.10f),
        Frame(1f, lean = 0.04f, shF = 0.32f, elF = 0.26f, shB = -0.15f, elB = 0.24f, wep = 0.9f),
    )

    /** 돌개바람: 두 팔을 머리 위로 모아 내려친 뒤 크게 휘돌려 회오리를 띄운다 */
    private val TWISTER = frames(
        Frame(0f, lean = -0.14f, head = -0.20f, shF = -2.55f, elF = -0.30f, shB = -2.35f, elB = -0.28f,
            thF = 0.24f, thB = -0.26f, wep = -2.35f, two = true),
        Frame(0.34f, crouch = 7f, lean = 0.55f, shF = 1.55f, elF = 0.55f, shB = 1.35f, elB = 0.60f,
            thF = 0.46f, knF = 0.62f, thB = -0.36f, knB = 0.50f, wep = 1.15f, two = true),
        Frame(0.58f, crouch = 4f, lean = 0.36f, shF = 0.10f, elF = 0.15f, shB = 1.90f, elB = 0.05f,
            thF = 0.36f, knF = 0.42f, thB = -0.30f, knB = 0.34f, wep = 0.05f, hip = 3f),
        Frame(0.80f, lean = 0.18f, shF = -0.30f, elF = 0.35f, shB = 0.45f, elB = 0.30f, wep = -0.55f),
        Frame(1f, lean = 0.04f, shF = 0.32f, elF = 0.26f, shB = -0.15f, elB = 0.24f, wep = 0.9f),
    )

    /** 전기불꽃: 마법봉을 뒤로 눕혔다가 채찍처럼 앞으로 튕긴다 (세 번 튕긴다) */
    private val SPARK = frames(
        Frame(0f, lean = -0.16f, head = -0.10f, shF = -0.70f, elF = 1.25f, shB = -0.45f, elB = 0.65f,
            thF = 0.22f, thB = -0.24f, wep = -1.55f),
        Frame(0.18f, lean = 0.22f, shF = 1.60f, elF = -0.10f, shB = -0.55f, elB = 0.85f,
            thF = 0.30f, thB = -0.28f, wep = -0.10f, hip = 3f),
        Frame(0.38f, lean = 0.06f, shF = 0.75f, elF = 0.55f, shB = -0.40f, elB = 0.70f, wep = -0.95f),
        Frame(0.56f, lean = 0.26f, shF = 1.55f, elF = -0.05f, shB = -0.55f, elB = 0.85f,
            thF = 0.32f, thB = -0.30f, wep = 0.05f, hip = 4f),
        Frame(0.76f, lean = 0.10f, shF = 0.85f, elF = 0.45f, shB = -0.40f, elB = 0.65f, wep = -0.75f),
        Frame(1f, lean = 0.04f, shF = 0.40f, elF = 0.30f, shB = -0.16f, elB = 0.24f, wep = 0.55f),
    )

    /** 연발 사격: 활을 앞으로 내밀고 시위를 당겼다 놓기를 빠르게 반복한다 */
    private val BARRAGE = frames(
        Frame(0f, lean = -0.05f, shF = 1.46f, elF = 0.04f, shB = 1.00f, elB = -1.60f,
            thF = 0.24f, thB = -0.24f, wep = 0f, two = true),
        Frame(0.22f, lean = 0.10f, shF = 1.34f, elF = 0.16f, shB = -0.50f, elB = 0.30f,
            thF = 0.28f, thB = -0.28f, wep = 0f),
        Frame(0.44f, lean = -0.02f, shF = 1.44f, elF = 0.08f, shB = 0.95f, elB = -1.35f, wep = 0f),
        Frame(0.66f, lean = 0.12f, shF = 1.32f, elF = 0.18f, shB = -0.45f, elB = 0.28f, wep = 0f),
        Frame(1f, lean = 0f, shF = 1.42f, elF = 0.10f, shB = 0.75f, elB = -1.05f, wep = 0f),
    )

    /** 번개 화살: 활시위를 끝까지 당겨 눈까지 끌어온 뒤 놓는다 */
    private val LIGHTNING_ARROW = frames(
        Frame(0f, lean = -0.10f, head = -0.06f, shF = 1.48f, elF = 0.02f, shB = 1.05f, elB = -1.75f,
            thF = 0.26f, thB = -0.26f, wep = 0f),
        Frame(0.34f, lean = -0.18f, head = -0.10f, shF = 1.50f, elF = 0.0f, shB = 1.05f, elB = -2.90f,
            thF = 0.30f, thB = -0.30f, wep = 0f),
        Frame(0.52f, lean = 0.18f, crouch = 1.4f, shF = 1.22f, elF = 0.24f, shB = -0.70f, elB = 0.45f,
            thF = 0.32f, thB = -0.30f, wep = 0f),
        Frame(0.78f, lean = 0.06f, shF = 1.36f, elF = 0.14f, shB = 0.30f, elB = -0.30f, wep = 0f),
        Frame(1f, lean = 0f, shF = 1.40f, elF = 0.12f, shB = 0.70f, elB = -1.00f, wep = 0f),
    )

    /** 얼음 화살: 같은 활이지만 몸을 낮게 깔고 짧게 쏜다 */
    private val ICE_SHOT = frames(
        Frame(0f, crouch = 2.5f, lean = 0.12f, shF = 1.32f, elF = 0.10f, shB = 0.90f, elB = -1.45f,
            thF = 0.34f, knF = 0.34f, thB = -0.30f, knB = 0.30f, wep = 0f),
        Frame(0.36f, crouch = 4f, lean = 0.02f, shF = 1.38f, elF = 0.06f, shB = 1.20f, elB = -1.85f,
            thF = 0.42f, knF = 0.46f, thB = -0.34f, knB = 0.38f, wep = 0f),
        Frame(0.58f, crouch = 2f, lean = -0.06f, shF = 1.28f, elF = 0.18f, shB = -0.55f, elB = 0.40f, wep = 0f),
        Frame(1f, crouch = 1f, lean = 0.08f, shF = 1.34f, elF = 0.12f, shB = 0.60f, elB = -0.80f, wep = 0f),
    )

    /** 혜성: 두 손을 하늘로 치켜들어 얼음을 부른 뒤 땅으로 내리꽂는다 */
    private val COMET = frames(
        Frame(0f, lean = -0.26f, head = -0.34f, shF = -2.70f, elF = -0.35f, shB = -2.60f, elB = -0.30f,
            thF = 0.20f, thB = -0.22f, wep = -2.55f, two = true),
        Frame(0.30f, rise = 3f, lean = -0.34f, head = -0.42f, shF = -2.90f, elF = -0.45f, shB = -2.80f, elB = -0.40f,
            thF = 0.16f, thB = -0.20f, wep = -2.75f, two = true),
        Frame(0.56f, crouch = 10f, lean = 0.78f, head = 0.10f, shF = 0.45f, elF = 0.20f, shB = 0.35f, elB = 0.25f,
            thF = 0.55f, knF = 0.80f, thB = -0.40f, knB = 0.70f, wep = 0.55f, two = true),
        Frame(0.74f, crouch = 8f, lean = 0.62f, shF = 0.60f, elF = 0.30f, shB = 0.45f, elB = 0.30f,
            thF = 0.48f, knF = 0.66f, thB = -0.36f, knB = 0.58f, wep = 0.80f, two = true),
        Frame(1f, crouch = 2f, lean = 0.16f, shF = 0.45f, elF = 0.35f, shB = -0.10f, elB = 0.30f, wep = 0.85f),
    )

    /** 폭풍의 종: 지팡이를 높이 들어 올렸다가 두 손으로 땅에 박는다 */
    private val TEMPEST_BELL = frames(
        Frame(0f, lean = -0.22f, head = -0.24f, shF = -2.30f, elF = 0.55f, shB = -2.05f, elB = 0.60f,
            wep = -2.20f, two = true),
        Frame(0.22f, rise = 2f, lean = -0.30f, shF = -2.60f, elF = 0.45f, shB = -2.40f, elB = 0.50f,
            wep = -2.45f, two = true),
        Frame(0.50f, crouch = 11f, lean = 0.70f, head = 0.16f, shF = 1.62f, elF = 0.35f, shB = 1.50f, elB = 0.40f,
            thF = 0.58f, knF = 0.86f, thB = -0.42f, knB = 0.72f, wep = 1.40f, two = true),
        Frame(0.70f, crouch = 7f, lean = 0.42f, shF = 1.05f, elF = 0.55f, shB = 0.95f, elB = 0.60f,
            thF = 0.44f, knF = 0.56f, thB = -0.32f, knB = 0.48f, wep = 1.10f, two = true),
        Frame(1f, crouch = 2f, lean = 0.12f, shF = 0.40f, elF = 0.30f, shB = -0.12f, elB = 0.26f, wep = 0.9f),
    )

    /** 살상 장법: 낮게 파고들어 손바닥을 꽂고, 반대팔로 균형을 잡는다 */
    private val KILLING_PALM = frames(
        Frame(0f, crouch = 3f, lean = 0.20f, shF = 0.70f, elF = 1.10f, shB = -0.55f, elB = 0.95f,
            thF = 0.40f, knF = 0.55f, thB = -0.34f, knB = 0.45f),
        Frame(0.28f, crouch = 6f, lean = 0.55f, hip = 7f, shF = 1.62f, elF = -0.05f, shB = -1.30f, elB = 0.55f,
            thF = 0.85f, knF = 0.20f, thB = -0.70f, knB = 0.55f),
        Frame(0.50f, crouch = 4f, lean = 0.40f, hip = 4f, shF = 1.50f, elF = 0.05f, shB = -1.05f, elB = 0.70f,
            thF = 0.70f, knF = 0.30f, thB = -0.55f, knB = 0.45f),
        Frame(1f, crouch = 1f, lean = 0.14f, shF = 0.55f, elF = 0.45f, shB = -0.25f, elB = 0.35f),
    )

    /** 점멸 타격: 낮게 숙여 칼을 옆구리에 감았다가 순식간에 뽑아 벤다 */
    private val FLICKER = frames(
        Frame(0f, crouch = 5f, lean = 0.42f, shF = -0.35f, elF = 1.35f, shB = -0.85f, elB = 0.90f,
            thF = 0.34f, knF = 0.55f, thB = -0.30f, knB = 0.48f, wep = -1.90f),
        Frame(0.24f, lean = 0.20f, shF = 1.72f, elF = 0.02f, shB = -0.60f, elB = 0.55f,
            thF = 0.55f, knF = 0.25f, thB = -0.40f, knB = 0.30f, wep = 0.15f),
        Frame(0.46f, lean = 0.10f, shF = 1.20f, elF = 0.20f, shB = -0.35f, elB = 0.40f, wep = 0.75f),
        Frame(1f, lean = 0.05f, shF = 0.40f, elF = 0.30f, shB = -0.18f, elB = 0.26f, wep = 0.9f),
    )

    /** 저주: 두 팔을 옆으로 벌리고 손바닥을 펴 저주 문양을 띄운다 */
    private val CURSE = frames(
        Frame(0f, lean = -0.12f, head = -0.18f, shF = 0.85f, elF = 0.20f, shB = -0.95f, elB = 0.25f,
            thF = 0.18f, thB = -0.18f, wep = -0.55f),
        Frame(0.42f, lean = -0.20f, head = -0.26f, shF = 1.35f, elF = 0.02f, shB = -1.35f, elB = 0.05f,
            thF = 0.22f, thB = -0.22f, wep = -0.20f),
        Frame(0.72f, lean = 0.10f, shF = 0.95f, elF = -0.25f, shB = -0.95f, elB = -0.25f, wep = -0.80f),
        Frame(1f, lean = 0.04f, shF = 0.4f, elF = 0.28f, shB = -0.2f, elB = 0.25f, wep = 0.8f),
    )

    /** 폭발 유탄: 뒤로 크게 젖혀 던지고, 던진 뒤 몸이 앞으로 쏠린다 */
    private val GRENADE = frames(
        Frame(0f, lean = -0.28f, head = -0.10f, shF = 0.55f, elF = 0.45f, shB = -2.45f, elB = 1.25f,
            thF = 0.20f, thB = -0.24f, wep = -2.30f),
        Frame(0.26f, lean = 0.36f, hip = 5f, shF = 1.05f, elF = 0.30f, shB = 1.60f, elB = 0.05f,
            thF = 0.40f, knF = 0.30f, thB = -0.34f, knB = 0.28f, wep = -0.20f),
        Frame(0.52f, lean = 0.24f, shF = 0.75f, elF = 0.40f, shB = 1.10f, elB = 0.20f, wep = -0.40f),
        Frame(1f, lean = 0.04f, shF = 0.35f, elF = 0.26f, shB = -0.15f, elB = 0.24f, wep = 0.85f),
    )

    /** 기름 포화: 와이번이 기름을 토해 내듯 상체를 숙이고 두 손을 앞으로 뻗어 계속 뿜는다 */
    private val OIL_BARRAGE = frames(
        Frame(0f, crouch = 3f, lean = 0.36f, head = 0.10f, shF = 1.35f, elF = 0.30f, shB = 1.15f, elB = 0.35f,
            thF = 0.38f, knF = 0.38f, thB = -0.30f, knB = 0.34f, wep = 0.10f, two = true),
        Frame(0.22f, crouch = 4.5f, lean = 0.44f, shF = 1.52f, elF = 0.22f, shB = 1.32f, elB = 0.26f,
            thF = 0.44f, knF = 0.44f, thB = -0.34f, knB = 0.38f, wep = 0.02f, two = true),
        Frame(0.50f, crouch = 5f, lean = 0.50f, shF = 1.62f, elF = 0.18f, shB = 1.42f, elB = 0.22f,
            thF = 0.48f, knF = 0.48f, thB = -0.36f, knB = 0.40f, wep = -0.04f, two = true),
        Frame(0.76f, crouch = 3.5f, lean = 0.40f, shF = 1.44f, elF = 0.28f, shB = 1.24f, elB = 0.32f, wep = 0.06f, two = true),
        Frame(1f, crouch = 3f, lean = 0.36f, shF = 1.35f, elF = 0.30f, shB = 1.15f, elB = 0.35f, wep = 0.10f, two = true),
    )

    /** 기름 유탄: 손을 낮게 눕혀 아래로 굴려 던진다 */
    private val OIL_GRENADE = frames(
        Frame(0f, crouch = 4f, lean = 0.05f, shF = 0.40f, elF = 0.60f, shB = -1.65f, elB = 0.45f,
            thF = 0.28f, knF = 0.30f, thB = -0.26f, knB = 0.28f, wep = -1.45f),
        Frame(0.30f, crouch = 2f, lean = 0.40f, hip = 4f, shF = 1.20f, elF = 0.10f, shB = 1.20f, elB = 0.15f,
            thF = 0.38f, knF = 0.26f, thB = -0.32f, knB = 0.24f, wep = 0.30f),
        Frame(1f, crouch = 2f, lean = 0.12f, shF = 0.60f, elF = 0.35f, shB = -0.20f, elB = 0.30f, wep = 0.70f),
    )

    /** 주문 토템: 한 손을 땅에 짚어 토템을 세운다 */
    private val TOTEM = frames(
        Frame(0f, crouch = 2f, lean = 0.20f, shF = 0.60f, elF = 0.80f, shB = -0.30f, elB = 0.60f),
        Frame(0.35f, crouch = 12f, lean = 0.80f, hip = 2f, shF = 1.15f, elF = 0.95f, shB = -0.20f, elB = 1.10f,
            thF = 0.62f, knF = 0.95f, thB = -0.46f, knB = 0.80f),
        Frame(0.62f, crouch = 6f, lean = 0.42f, shF = 0.85f, elF = 0.55f, shB = -0.25f, elB = 0.55f,
            thF = 0.42f, knF = 0.52f, thB = -0.34f, knB = 0.44f),
        Frame(1f, crouch = 1f, lean = 0.10f, shF = 0.4f, elF = 0.3f, shB = -0.15f, elB = 0.24f),
    )

    /** 야수의 기본 공격: 앞발을 크게 들어 내리친다 */
    /** 회오리 사격: 활을 높이 쳐들어 하늘로 쏘아 올린다 */
    private val TORNADO_SHOT = frames(
        Frame(0f, lean = -0.24f, head = -0.30f, shF = 1.10f, elF = 0.06f, shB = 0.90f, elB = -1.60f,
            thF = 0.22f, thB = -0.24f, wep = -0.30f),
        Frame(0.34f, lean = -0.34f, head = -0.38f, shF = 1.05f, elF = 0.02f, shB = 1.15f, elB = -1.95f,
            thF = 0.26f, thB = -0.28f, wep = -0.45f),
        Frame(0.58f, lean = -0.10f, shF = 0.80f, elF = 0.16f, shB = -0.45f, elB = 0.35f, wep = -0.20f),
        Frame(1f, lean = -0.04f, shF = 1.00f, elF = 0.10f, shB = 0.60f, elB = -0.90f, wep = -0.10f),
    )

    /** 와이번 숨결 — 목을 길게 내밀고 두 손으로 뿌린다 */
    private val WYVERN_BREATH = frames(
        Frame(0f, crouch = 2f, lean = 0.10f, head = -0.18f, shF = 0.85f, elF = 0.55f, shB = 0.70f, elB = 0.60f,
            thF = 0.26f, knF = 0.28f, thB = -0.24f, knB = 0.26f),
        Frame(0.30f, crouch = 4f, lean = 0.46f, head = 0.16f, shF = 1.55f, elF = 0.14f, shB = 1.40f, elB = 0.20f,
            thF = 0.40f, knF = 0.40f, thB = -0.32f, knB = 0.34f),
        Frame(0.62f, crouch = 3f, lean = 0.38f, head = 0.06f, shF = 1.30f, elF = 0.30f, shB = 1.15f, elB = 0.34f),
        Frame(1f, crouch = 1f, lean = 0.12f, shF = 0.55f, elF = 0.35f, shB = -0.10f, elB = 0.28f),
    )

    /** 화염구: 손바닥 앞에 불덩이를 모았다가 밀어낸다 */
    private val FIREBALL = frames(
        Frame(0f, lean = -0.06f, shF = 0.25f, elF = 0.95f, shB = -0.25f, elB = 0.55f, wep = -0.35f),
        Frame(0.30f, lean = 0.12f, shF = 1.05f, elF = 0.60f, shB = -0.35f, elB = 0.65f, wep = -0.10f),
        Frame(0.52f, lean = 0.30f, shF = 1.50f, elF = 0.05f, shB = -0.55f, elB = 0.75f,
            thF = 0.28f, thB = -0.30f, wep = 0.05f),
        Frame(0.74f, lean = 0.14f, shF = 0.95f, elF = 0.30f, shB = -0.30f, elB = 0.50f, wep = 0.35f),
        Frame(1f, lean = 0.04f, shF = 0.35f, elF = 0.30f, shB = -0.15f, elB = 0.25f, wep = 0.8f),
    )

    /** 선회 공격: 두 팔을 수평으로 뻗은 채 몸을 돌려 전진한다 */
    private val WHIRLING_ASSAULT = frames(
        Frame(0f, crouch = 2.5f, lean = 0.24f, shF = 1.55f, elF = 0.20f, shB = -1.45f, elB = 0.25f,
            thF = 0.40f, knF = 0.42f, thB = -0.34f, knB = 0.36f, wep = 1.45f),
        Frame(0.34f, crouch = 4f, lean = 0.34f, shF = 1.70f, elF = 0.10f, shB = 1.55f, elB = 0.15f,
            thF = 0.55f, knF = 0.50f, thB = -0.42f, knB = 0.40f, wep = 1.60f),
        Frame(0.66f, crouch = 3f, lean = 0.28f, shF = 1.62f, elF = 0.16f, shB = -1.35f, elB = 0.20f,
            thF = 0.46f, knF = 0.44f, thB = -0.36f, knB = 0.38f, wep = 1.50f),
        Frame(1f, crouch = 1.5f, lean = 0.16f, shF = 0.70f, elF = 0.35f, shB = -0.40f, elB = 0.30f, wep = 1.10f),
    )

    private val BEAST_MAUL = frames(
        Frame(0f, lean = -0.10f, shF = -0.95f, elF = 0.75f, shB = -0.70f, elB = 0.80f, wep = -0.6f),
        Frame(0.36f, lean = 0.42f, crouch = 4f, shF = 1.30f, elF = 0.30f, shB = 1.05f, elB = 0.35f, wep = 0.5f),
        Frame(0.68f, lean = 0.22f, shF = 0.70f, elF = 0.55f, shB = 0.45f, elB = 0.60f, wep = 0.9f),
        Frame(1f, lean = 0.04f, shF = 0.3f, elF = 0.3f, shB = -0.1f, elB = 0.25f, wep = 0.8f),
    )

    /** 야수의 함성: 고개를 젖히고 가슴을 편다 */
    private val BEAST_HOWL = frames(
        Frame(0f, crouch = 3f, lean = 0.30f, head = 0.20f, shF = 0.50f, elF = 0.55f, shB = 0.45f, elB = 0.60f),
        Frame(0.30f, rise = 2f, lean = -0.30f, head = -0.40f, shF = -1.10f, elF = 0.35f, shB = -1.00f, elB = 0.40f),
        Frame(0.64f, lean = -0.22f, head = -0.30f, shF = -0.85f, elF = 0.45f, shB = -0.75f, elB = 0.5f),
        Frame(1f, lean = 0.04f, shF = 0.3f, elF = 0.3f, shB = 0.25f, elB = 0.3f),
    )

    // ---------------------------------------------------------------- 0.5.5 · 1.0 무기·주문 동작

    /** 내려찍기: 두 손 무기를 머리 위로 치켜들었다가 땅으로 내리꽂는다 */
    private val SLAM = frames(
        Frame(0f, lean = -0.20f, head = -0.22f, shF = -2.45f, elF = 0.40f, shB = -2.25f, elB = 0.45f,
            thF = 0.18f, thB = -0.20f, wep = -2.30f, two = true),
        Frame(0.26f, rise = 2.5f, lean = -0.30f, head = -0.30f, shF = -2.75f, elF = 0.30f, shB = -2.55f, elB = 0.35f,
            thF = 0.14f, thB = -0.18f, wep = -2.60f, two = true),
        Frame(0.54f, crouch = 12f, lean = 0.82f, head = 0.14f, shF = 0.60f, elF = 0.22f, shB = 0.50f, elB = 0.26f,
            thF = 0.60f, knF = 0.92f, thB = -0.44f, knB = 0.78f, wep = 0.70f, two = true),
        Frame(0.74f, crouch = 8f, lean = 0.58f, shF = 0.75f, elF = 0.34f, shB = 0.62f, elB = 0.36f,
            thF = 0.50f, knF = 0.70f, thB = -0.38f, knB = 0.62f, wep = 0.92f, two = true),
        Frame(1f, crouch = 2.5f, lean = 0.14f, shF = 0.40f, elF = 0.30f, shB = -0.12f, elB = 0.26f, wep = 0.88f),
    )

    /** 도약 강타: 몸을 웅크렸다 뛰어올라 두 발을 뻗고, 착지하며 내려찍는다 */
    private val LEAP_SLAM = frames(
        Frame(0f, crouch = 8f, lean = 0.40f, shF = 0.30f, elF = 0.60f, shB = -0.30f, elB = 0.55f,
            thF = 0.55f, knF = 0.85f, thB = -0.40f, knB = 0.70f, wep = -1.30f),
        Frame(0.30f, rise = 15f, lean = -0.16f, head = -0.14f, shF = -2.30f, elF = 0.25f, shB = -2.10f, elB = 0.30f,
            thF = 0.62f, knF = 0.30f, thB = -0.50f, knB = 0.26f, wep = -2.20f, two = true),
        Frame(0.58f, rise = 6f, crouch = 4f, lean = 0.62f, head = 0.10f, shF = 0.25f, elF = 0.20f, shB = 0.20f, elB = 0.24f,
            thF = 0.48f, knF = 0.35f, thB = -0.42f, knB = 0.32f, wep = 0.30f, two = true),
        Frame(0.78f, crouch = 14f, lean = 0.86f, shF = 0.85f, elF = 0.30f, shB = 0.72f, elB = 0.34f,
            thF = 0.66f, knF = 1.00f, thB = -0.48f, knB = 0.84f, wep = 1.10f, two = true),
        Frame(1f, crouch = 3f, lean = 0.16f, shF = 0.42f, elF = 0.30f, shB = -0.10f, elB = 0.26f, wep = 0.9f),
    )

    /** 대지 균열: 검끝을 땅에 박아 넣고 앞으로 밀어 틈을 만든다 */
    private val FISSURE = frames(
        Frame(0f, crouch = 3f, lean = -0.10f, shF = -1.60f, elF = 0.55f, shB = -0.60f, elB = 0.60f, wep = -1.40f),
        Frame(0.30f, crouch = 12f, lean = 0.78f, shF = 1.10f, elF = 0.95f, shB = 0.60f, elB = 0.85f,
            thF = 0.62f, knF = 0.95f, thB = -0.44f, knB = 0.80f, wep = 1.55f, two = true),
        Frame(0.60f, crouch = 9f, lean = 0.62f, shF = 1.45f, elF = 0.30f, shB = 1.10f, elB = 0.40f,
            thF = 0.54f, knF = 0.72f, thB = -0.40f, knB = 0.62f, wep = 0.55f, two = true),
        Frame(1f, crouch = 2f, lean = 0.12f, shF = 0.38f, elF = 0.30f, shB = -0.14f, elB = 0.26f, wep = 0.85f),
    )

    /** 휩쓸기: 무기를 옆구리에 감았다가 가로로 크게 그어 벤다 */
    private val CLEAVE = frames(
        Frame(0f, crouch = 2f, lean = 0.06f, shF = -1.35f, elF = 0.95f, shB = -0.55f, elB = 0.70f,
            thF = 0.24f, thB = -0.26f, wep = -1.85f, hip = -3f),
        Frame(0.34f, crouch = 4f, lean = 0.30f, shF = 1.85f, elF = 0.06f, shB = 0.55f, elB = 0.30f,
            thF = 0.40f, knF = 0.30f, thB = -0.34f, knB = 0.28f, wep = 0.25f, hip = 5f),
        Frame(0.62f, crouch = 3f, lean = 0.20f, shF = 1.10f, elF = 0.25f, shB = -0.20f, elB = 0.35f,
            thF = 0.30f, knF = 0.24f, thB = -0.28f, knB = 0.22f, wep = 0.95f, hip = 2f),
        Frame(1f, crouch = 1f, lean = 0.06f, shF = 0.36f, elF = 0.28f, shB = -0.14f, elB = 0.25f, wep = 0.86f),
    )

    /** 연속 찌르기: 몸을 낮게 깔고 단검을 짧게 세 번 내지른다 */
    private val STAB = frames(
        Frame(0f, crouch = 3f, lean = 0.26f, shF = 0.70f, elF = 0.90f, shB = -0.45f, elB = 0.80f,
            thF = 0.34f, knF = 0.34f, thB = -0.30f, knB = 0.30f, wep = -0.30f),
        Frame(0.20f, crouch = 5f, lean = 0.52f, hip = 6f, shF = 1.72f, elF = 0.04f, shB = -0.85f, elB = 0.60f,
            thF = 0.62f, knF = 0.28f, thB = -0.46f, knB = 0.34f, wep = 0.10f),
        Frame(0.42f, crouch = 4f, lean = 0.34f, hip = 3f, shF = 1.15f, elF = 0.40f, shB = -0.60f, elB = 0.70f, wep = 0.30f),
        Frame(0.60f, crouch = 5.5f, lean = 0.56f, hip = 7f, shF = 1.78f, elF = 0.02f, shB = -0.90f, elB = 0.58f,
            thF = 0.66f, knF = 0.26f, thB = -0.48f, knB = 0.32f, wep = 0.06f),
        Frame(0.80f, crouch = 3f, lean = 0.30f, shF = 1.05f, elF = 0.45f, shB = -0.50f, elB = 0.72f, wep = 0.35f),
        Frame(1f, crouch = 1.5f, lean = 0.12f, shF = 0.50f, elF = 0.40f, shB = -0.22f, elB = 0.30f, wep = 0.70f),
    )

    /** 창 찌르기: 창을 겨드랑이에 끼고 앞으로 내질러 밀어붙인다 */
    private val SPEAR_THRUST = frames(
        Frame(0f, crouch = 3f, lean = -0.04f, shF = 0.95f, elF = 0.85f, shB = 0.55f, elB = 0.60f,
            thF = 0.26f, knF = 0.20f, thB = -0.32f, knB = 0.26f, wep = -0.55f, two = true),
        Frame(0.30f, crouch = 7f, lean = 0.64f, hip = 8f, shF = 1.92f, elF = 0.02f, shB = 1.55f, elB = 0.05f,
            thF = 0.82f, knF = 0.18f, thB = -0.62f, knB = 0.30f, wep = 0.02f, two = true),
        Frame(0.58f, crouch = 5f, lean = 0.44f, hip = 5f, shF = 1.60f, elF = 0.16f, shB = 1.20f, elB = 0.20f,
            thF = 0.62f, knF = 0.26f, thB = -0.50f, knB = 0.28f, wep = 0.14f, two = true),
        Frame(1f, crouch = 2f, lean = 0.10f, shF = 0.55f, elF = 0.45f, shB = 0.20f, elB = 0.30f, wep = 0.70f),
    )

    /** 창 던지기: 창을 어깨 뒤로 빼 돌렸다가 온몸으로 던진다 */
    private val SPEAR_THROW = frames(
        Frame(0f, crouch = 2f, lean = -0.22f, head = -0.10f, shF = 0.80f, elF = 0.70f, shB = -2.20f, elB = 0.75f,
            thF = 0.22f, thB = -0.28f, wep = -2.10f),
        Frame(0.32f, crouch = 5f, lean = 0.50f, hip = 6f, shF = 1.70f, elF = 0.08f, shB = 1.35f, elB = 0.15f,
            thF = 0.66f, knF = 0.26f, thB = -0.52f, knB = 0.30f, wep = 0.10f),
        Frame(0.60f, crouch = 3f, lean = 0.26f, shF = 1.30f, elF = 0.25f, shB = 0.40f, elB = 0.45f, wep = 0.45f),
        Frame(1f, crouch = 1f, lean = 0.08f, shF = 0.55f, elF = 0.40f, shB = -0.18f, elB = 0.28f, wep = 0.80f),
    )

    /** 방패 돌진: 방패를 세우고 어깨로 밀어붙이며 달려든다 */
    private val SHIELD_CHARGE = frames(
        Frame(0f, crouch = 6f, lean = 0.34f, head = 0.06f, shF = 1.35f, elF = 0.55f, shB = 1.10f, elB = 0.60f,
            thF = 0.55f, knF = 0.55f, thB = -0.42f, knB = 0.45f, wep = 0.30f),
        Frame(0.36f, crouch = 8f, lean = 0.60f, head = 0.12f, shF = 1.62f, elF = 0.25f, shB = 1.35f, elB = 0.30f,
            thF = 0.78f, knF = 0.34f, thB = -0.58f, knB = 0.30f, wep = 0.10f),
        Frame(0.66f, crouch = 5f, lean = 0.40f, shF = 1.30f, elF = 0.45f, shB = 0.80f, elB = 0.50f,
            thF = 0.52f, knF = 0.42f, thB = -0.40f, knB = 0.36f, wep = 0.45f),
        Frame(1f, crouch = 2f, lean = 0.12f, shF = 0.50f, elF = 0.35f, shB = -0.12f, elB = 0.26f, wep = 0.80f),
    )

    /** 육척봉 회전: 봉을 머리 위로 넘겨 사방으로 돌린다 */
    private val STAFF_SPIN = frames(
        Frame(0f, crouch = 3f, lean = 0.16f, shF = -1.90f, elF = 0.35f, shB = -1.55f, elB = 0.40f,
            thF = 0.26f, thB = -0.28f, wep = -1.90f, two = true),
        Frame(0.28f, crouch = 5f, lean = 0.34f, shF = 1.75f, elF = 0.10f, shB = 1.45f, elB = 0.14f,
            thF = 0.42f, knF = 0.30f, thB = -0.36f, knB = 0.28f, wep = 0.35f, two = true, hip = 4f),
        Frame(0.52f, crouch = 4f, lean = 0.22f, shF = 1.20f, elF = 0.20f, shB = -1.70f, elB = 0.25f,
            thF = 0.34f, thB = -0.32f, wep = 1.55f, two = true, hip = -3f),
        Frame(0.76f, crouch = 3f, lean = 0.16f, shF = 0.50f, elF = 0.30f, shB = 1.30f, elB = 0.28f,
            thF = 0.26f, thB = -0.26f, wep = 1.05f, two = true),
        Frame(1f, crouch = 1f, lean = 0.06f, shF = 0.36f, elF = 0.28f, shB = -0.14f, elB = 0.25f, wep = 0.86f),
    )

    /** 도리깨 휘두르기: 사슬을 풀어 머리 위로 크게 돌린 뒤 내리친다 */
    private val FLAIL_SWING = frames(
        Frame(0f, crouch = 2f, lean = -0.14f, shF = -2.65f, elF = 0.55f, shB = -1.20f, elB = 0.50f,
            thF = 0.20f, thB = -0.26f, wep = -2.45f),
        Frame(0.30f, rise = 3f, lean = -0.26f, head = -0.16f, shF = -2.95f, elF = 0.40f, shB = -1.80f, elB = 0.35f,
            thF = 0.18f, thB = -0.22f, wep = -2.80f),
        Frame(0.56f, crouch = 9f, lean = 0.70f, shF = 0.90f, elF = 0.20f, shB = -0.30f, elB = 0.45f,
            thF = 0.58f, knF = 0.78f, thB = -0.44f, knB = 0.66f, wep = 1.25f),
        Frame(0.78f, crouch = 5f, lean = 0.38f, shF = 0.60f, elF = 0.40f, shB = -0.10f, elB = 0.40f, wep = 1.00f),
        Frame(1f, crouch = 2f, lean = 0.10f, shF = 0.40f, elF = 0.30f, shB = -0.14f, elB = 0.26f, wep = 0.88f),
    )

    /** 연타: 몸을 틀며 좌・우 주먹을 번갈아 내지른다 */
    private val PUNCH = frames(
        Frame(0f, crouch = 3f, lean = 0.18f, shF = 0.60f, elF = 0.70f, shB = -0.30f, elB = 0.85f,
            thF = 0.30f, knF = 0.30f, thB = -0.28f, knB = 0.28f),
        Frame(0.18f, crouch = 4f, lean = 0.44f, hip = 6f, shF = 1.62f, elF = 0.02f, shB = -0.90f, elB = 0.60f,
            thF = 0.58f, knF = 0.26f, thB = -0.44f, knB = 0.30f),
        Frame(0.38f, crouch = 3f, lean = 0.26f, shF = 0.55f, elF = 0.65f, shB = 0.90f, elB = 0.25f, hip = -2f),
        Frame(0.58f, crouch = 4.5f, lean = 0.48f, hip = 7f, shF = 0.70f, elF = 0.50f, shB = 1.55f, elB = 0.05f,
            thF = 0.60f, knF = 0.24f, thB = -0.46f, knB = 0.28f),
        Frame(0.78f, crouch = 3f, lean = 0.24f, shF = 0.75f, elF = 0.55f, shB = -0.40f, elB = 0.80f),
        Frame(1f, crouch = 1.5f, lean = 0.08f, shF = 0.45f, elF = 0.35f, shB = -0.20f, elB = 0.30f),
    )

    /** 함성: 고개를 젖혀 가슴을 열고 외친다 */
    private val WAR_CRY = frames(
        Frame(0f, crouch = 4f, lean = 0.36f, head = 0.16f, shF = 0.45f, elF = 0.60f, shB = 0.40f, elB = 0.62f,
            thF = 0.36f, knF = 0.36f, thB = -0.30f, knB = 0.30f),
        Frame(0.30f, rise = 2.5f, lean = -0.34f, head = -0.44f, shF = -1.25f, elF = 0.30f, shB = -1.10f, elB = 0.35f,
            thF = 0.24f, knF = 0.16f, thB = -0.26f, knB = 0.18f),
        Frame(0.60f, lean = -0.26f, head = -0.34f, shF = -0.90f, elF = 0.45f, shB = -0.78f, elB = 0.48f),
        Frame(1f, lean = 0.04f, shF = 0.35f, elF = 0.30f, shB = 0.20f, elB = 0.28f),
    )

    /** 깃발: 무릎을 굽혀 깃대를 땅에 꽂고 손을 얹는다 */
    private val BANNER = frames(
        Frame(0f, crouch = 3f, lean = 0.14f, shF = 0.70f, elF = 0.80f, shB = -0.20f, elB = 0.55f, wep = -0.90f),
        Frame(0.34f, crouch = 13f, lean = 0.74f, hip = 3f, shF = 1.20f, elF = 0.95f, shB = 0.30f, elB = 0.90f,
            thF = 0.66f, knF = 1.00f, thB = -0.48f, knB = 0.86f, wep = 1.35f),
        Frame(0.60f, crouch = 9f, lean = 0.50f, shF = 0.95f, elF = 0.70f, shB = 0.20f, elB = 0.70f,
            thF = 0.50f, knF = 0.72f, thB = -0.38f, knB = 0.62f, wep = 1.10f),
        Frame(1f, crouch = 3f, lean = 0.16f, shF = 0.45f, elF = 0.40f, shB = -0.16f, elB = 0.28f, wep = 0.85f),
    )

    /** 화살비: 활을 높이 들어 하늘로 쏘아 올린다 */
    private val ARROW_RAIN = frames(
        Frame(0f, lean = -0.20f, head = -0.26f, shF = 1.12f, elF = 0.05f, shB = 0.95f, elB = -1.70f,
            thF = 0.22f, thB = -0.24f, wep = -0.55f),
        Frame(0.30f, lean = -0.34f, head = -0.40f, shF = 1.02f, elF = 0.02f, shB = 1.20f, elB = -2.10f,
            thF = 0.26f, thB = -0.26f, wep = -0.80f),
        Frame(0.54f, lean = -0.06f, shF = 0.85f, elF = 0.18f, shB = -0.35f, elB = 0.30f, wep = -0.30f),
        Frame(1f, lean = -0.04f, shF = 1.00f, elF = 0.12f, shB = 0.60f, elB = -0.90f, wep = -0.10f),
    )

    /** 맹독 사격: 몸을 낮추고 시위를 짧게 당겨 아래로 쏘아 꽂는다 */
    private val POISON_SHOT = frames(
        Frame(0f, crouch = 5f, lean = 0.18f, shF = 1.30f, elF = 0.12f, shB = 0.85f, elB = -1.30f,
            thF = 0.40f, knF = 0.42f, thB = -0.34f, knB = 0.36f, wep = 0f),
        Frame(0.34f, crouch = 7f, lean = 0.10f, shF = 1.36f, elF = 0.06f, shB = 1.10f, elB = -1.95f,
            thF = 0.46f, knF = 0.50f, thB = -0.38f, knB = 0.42f, wep = 0f),
        Frame(0.56f, crouch = 4f, lean = 0.26f, shF = 1.18f, elF = 0.22f, shB = -0.60f, elB = 0.40f, wep = 0f),
        Frame(1f, crouch = 2f, lean = 0.10f, shF = 1.28f, elF = 0.14f, shB = 0.55f, elB = -0.80f, wep = 0f),
    )

    /** 쇠뇌 연사: 쇠뇌를 어깨에 붙이고 반동을 받아낸다 */
    private val CROSSBOW_VOLLEY = frames(
        Frame(0f, crouch = 3f, lean = 0.10f, shF = 1.34f, elF = 0.24f, shB = 1.05f, elB = 0.60f,
            thF = 0.30f, knF = 0.22f, thB = -0.30f, knB = 0.24f, wep = 0.02f),
        Frame(0.22f, lean = -0.16f, crouch = 4f, shF = 1.22f, elF = 0.32f, shB = 0.92f, elB = 0.66f, wep = 0f),
        Frame(0.44f, lean = 0.12f, shF = 1.36f, elF = 0.20f, shB = 1.08f, elB = 0.58f, wep = 0.03f),
        Frame(0.66f, lean = -0.12f, crouch = 3.5f, shF = 1.24f, elF = 0.30f, shB = 0.94f, elB = 0.64f, wep = 0f),
        Frame(1f, lean = 0.04f, shF = 1.30f, elF = 0.24f, shB = 1.00f, elB = 0.60f, wep = 0.02f),
    )

    /** 연쇄 번개: 손을 앞으로 뻗어 번개줄기를 이어 붙인다 */
    private val CHAIN_BOLT = frames(
        Frame(0f, lean = -0.12f, head = -0.10f, shF = -0.45f, elF = 1.10f, shB = -0.25f, elB = 0.60f, wep = -1.20f),
        Frame(0.28f, lean = 0.24f, shF = 1.55f, elF = 0.06f, shB = -0.55f, elB = 0.80f,
            thF = 0.32f, thB = -0.30f, wep = -0.05f),
        Frame(0.52f, lean = 0.20f, shF = 1.35f, elF = 0.22f, shB = -0.45f, elB = 0.70f, wep = -0.25f),
        Frame(0.76f, lean = 0.26f, shF = 1.58f, elF = 0.04f, shB = -0.58f, elB = 0.82f, wep = 0.02f),
        Frame(1f, lean = 0.06f, shF = 0.45f, elF = 0.35f, shB = -0.18f, elB = 0.26f, wep = 0.75f),
    )

    /** 서리 화살: 두 손으로 얼음 결정을 모아 앞으로 밀어낸다 */
    private val FROST_BOLT = frames(
        Frame(0f, lean = -0.08f, shF = 0.30f, elF = 1.00f, shB = -0.20f, elB = 0.60f, wep = -0.40f),
        Frame(0.30f, lean = 0.16f, shF = 1.15f, elF = 0.55f, shB = -0.35f, elB = 0.68f, wep = -0.15f),
        Frame(0.52f, lean = 0.34f, crouch = 2f, shF = 1.60f, elF = 0.02f, shB = -0.60f, elB = 0.72f,
            thF = 0.28f, thB = -0.30f, wep = 0.10f),
        Frame(0.76f, lean = 0.14f, shF = 1.00f, elF = 0.30f, shB = -0.30f, elB = 0.50f, wep = 0.40f),
        Frame(1f, lean = 0.04f, shF = 0.38f, elF = 0.30f, shB = -0.16f, elB = 0.26f, wep = 0.82f),
    )

    /** 화염 벽: 손을 땅에 그어 불길을 일으킨 뒤 밀어 올린다 */
    private val FLAME_WALL = frames(
        Frame(0f, crouch = 2f, lean = 0.08f, shF = 0.20f, elF = 0.90f, shB = -0.30f, elB = 0.60f, wep = -0.30f),
        Frame(0.34f, crouch = 8f, lean = 0.62f, hip = 4f, shF = 1.30f, elF = 0.85f, shB = 0.70f, elB = 0.80f,
            thF = 0.58f, knF = 0.86f, thB = -0.42f, knB = 0.72f, wep = 1.25f),
        Frame(0.64f, crouch = 4f, lean = 0.20f, shF = 1.55f, elF = 0.20f, shB = 0.35f, elB = 0.40f, wep = -0.30f),
        Frame(1f, crouch = 1f, lean = 0.06f, shF = 0.40f, elF = 0.30f, shB = -0.14f, elB = 0.26f, wep = 0.70f),
    )

    /** 집중 광선: 두 손을 앞으로 모아 뻗은 채 계속 뿜는다 */
    private val CHANNEL_BEAM = frames(
        Frame(0f, crouch = 3f, lean = 0.24f, shF = 1.20f, elF = 0.55f, shB = 1.00f, elB = 0.60f,
            thF = 0.36f, knF = 0.30f, thB = -0.34f, knB = 0.28f, wep = 0.10f, two = true),
        Frame(0.34f, crouch = 4.5f, lean = 0.36f, shF = 1.55f, elF = 0.30f, shB = 1.35f, elB = 0.36f,
            thF = 0.44f, knF = 0.40f, thB = -0.38f, knB = 0.34f, wep = 0f, two = true),
        Frame(0.68f, crouch = 3.5f, lean = 0.28f, shF = 1.40f, elF = 0.40f, shB = 1.20f, elB = 0.45f, wep = 0.06f, two = true),
        Frame(1f, crouch = 3f, lean = 0.24f, shF = 1.20f, elF = 0.55f, shB = 1.00f, elB = 0.60f, wep = 0.10f, two = true),
    )

    /** 신성 폭발: 두 팔을 벌려 빛을 부른 뒤 아래로 눌러 터뜨린다 */
    private val HOLY_BURST = frames(
        Frame(0f, lean = -0.18f, head = -0.30f, shF = -1.35f, elF = 0.25f, shB = -1.20f, elB = 0.28f, wep = -1.10f),
        Frame(0.32f, rise = 3f, lean = -0.30f, head = -0.42f, shF = -1.75f, elF = 0.15f, shB = -1.60f, elB = 0.20f,
            thF = 0.18f, thB = -0.20f, wep = -1.50f),
        Frame(0.60f, crouch = 8f, lean = 0.60f, head = 0.06f, shF = 1.25f, elF = 0.55f, shB = 1.10f, elB = 0.58f,
            thF = 0.54f, knF = 0.74f, thB = -0.40f, knB = 0.60f, wep = 1.30f),
        Frame(1f, crouch = 2f, lean = 0.10f, shF = 0.42f, elF = 0.30f, shB = -0.12f, elB = 0.26f, wep = 0.86f),
    )

    /** 사술 폭발: 두 손을 모아 보랏빛 덩어리를 빚어 밀어낸다 */
    private val HEX_BURST = frames(
        Frame(0f, crouch = 3f, lean = 0.20f, head = 0.14f, shF = 0.45f, elF = 1.05f, shB = 0.35f, elB = 1.00f,
            thF = 0.30f, knF = 0.34f, thB = -0.28f, knB = 0.30f),
        Frame(0.32f, crouch = 5f, lean = 0.34f, head = 0.20f, shF = 0.90f, elF = 0.80f, shB = 0.80f, elB = 0.75f),
        Frame(0.58f, crouch = 3f, lean = 0.40f, shF = 1.55f, elF = 0.10f, shB = 1.35f, elB = 0.16f,
            thF = 0.36f, thB = -0.32f, wep = 0.10f),
        Frame(1f, crouch = 1f, lean = 0.08f, shF = 0.42f, elF = 0.32f, shB = -0.14f, elB = 0.26f),
    )

    /** 소환: 두 손을 땅으로 내려 소환진에 힘을 넣는다 */
    private val SUMMON = frames(
        Frame(0f, crouch = 2f, lean = 0.10f, shF = 0.40f, elF = 0.60f, shB = -0.30f, elB = 0.50f),
        Frame(0.36f, crouch = 11f, lean = 0.70f, shF = 1.05f, elF = 1.05f, shB = 0.85f, elB = 1.00f,
            thF = 0.62f, knF = 0.92f, thB = -0.46f, knB = 0.78f),
        Frame(0.66f, crouch = 8f, lean = 0.52f, shF = 0.80f, elF = 0.85f, shB = 0.60f, elB = 0.82f,
            thF = 0.48f, knF = 0.66f, thB = -0.36f, knB = 0.56f),
        Frame(1f, crouch = 2f, lean = 0.10f, shF = 0.40f, elF = 0.32f, shB = -0.14f, elB = 0.26f),
    )

    /** 명령: 한 팔을 앞으로 뻗어 목표를 찍는다 */
    private val COMMAND = frames(
        Frame(0f, lean = 0.06f, shF = 0.55f, elF = 0.45f, shB = -0.20f, elB = 0.30f),
        Frame(0.30f, lean = 0.10f, head = -0.14f, shF = 1.68f, elF = 0.02f, shB = -0.55f, elB = 0.40f,
            thF = 0.26f, thB = -0.24f),
        Frame(0.62f, lean = 0.06f, shF = 1.50f, elF = 0.10f, shB = -0.40f, elB = 0.35f),
        Frame(1f, lean = 0.04f, shF = 0.40f, elF = 0.32f, shB = -0.16f, elB = 0.26f),
    )

    /** 오라: 가슴을 열고 팔을 살짝 벌린 채 힘을 순환시킨다 */
    private val AURA_PULSE = frames(
        Frame(0f, crouch = 1f, lean = -0.04f, head = -0.08f, shF = 0.55f, elF = 0.45f, shB = -0.55f, elB = 0.45f),
        Frame(0.34f, rise = 1.5f, lean = -0.12f, head = -0.16f, shF = 0.90f, elF = 0.25f, shB = -0.90f, elB = 0.25f,
            thF = 0.18f, thB = -0.18f),
        Frame(0.68f, lean = -0.02f, shF = 0.70f, elF = 0.36f, shB = -0.70f, elB = 0.36f),
        Frame(1f, lean = -0.04f, shF = 0.55f, elF = 0.45f, shB = -0.55f, elB = 0.45f),
    )

    /** 덫: 몸을 낮추고 손을 아래로 뻗어 덫을 놓는다 */
    private val TRAP = frames(
        Frame(0f, crouch = 4f, lean = 0.06f, shF = 0.45f, elF = 0.65f, shB = -1.60f, elB = 0.45f,
            thF = 0.30f, knF = 0.32f, thB = -0.28f, knB = 0.30f, wep = -1.35f),
        Frame(0.28f, crouch = 2f, lean = 0.44f, hip = 4f, shF = 1.15f, elF = 0.15f, shB = 1.10f, elB = 0.18f,
            thF = 0.40f, knF = 0.26f, thB = -0.34f, knB = 0.24f, wep = 0.25f),
        Frame(0.58f, crouch = 6f, lean = 0.30f, shF = 0.85f, elF = 0.60f, shB = 0.60f, elB = 0.55f, wep = 0.60f),
        Frame(1f, crouch = 2f, lean = 0.10f, shF = 0.40f, elF = 0.32f, shB = -0.14f, elB = 0.26f, wep = 0.80f),
    )

    /** 칼날 소용돌이: 팔을 벌린 채 몸 주위로 칼날을 돌린다 */
    private val BLADE_VORTEX = frames(
        Frame(0f, crouch = 3f, lean = 0.16f, shF = 1.30f, elF = 0.30f, shB = -1.30f, elB = 0.30f,
            thF = 0.30f, knF = 0.26f, thB = -0.30f, knB = 0.26f, wep = 1.20f),
        Frame(0.34f, crouch = 4f, lean = 0.22f, shF = 1.55f, elF = 0.12f, shB = 1.45f, elB = 0.14f,
            thF = 0.40f, knF = 0.32f, thB = -0.36f, knB = 0.30f, wep = 1.60f, hip = 3f),
        Frame(0.68f, crouch = 3.5f, lean = 0.18f, shF = 1.40f, elF = 0.20f, shB = -1.20f, elB = 0.24f,
            thF = 0.34f, knF = 0.28f, thB = -0.32f, knB = 0.28f, wep = 1.35f, hip = -3f),
        Frame(1f, crouch = 2f, lean = 0.12f, shF = 0.70f, elF = 0.35f, shB = -0.40f, elB = 0.30f, wep = 1.10f),
    )

    /** 영체 단검: 뒤로 젖혔다가 팔을 크게 돌려 단검을 부채꼴로 던진다 */
    private val ETHEREAL_KNIVES = frames(
        Frame(0f, crouch = 3f, lean = -0.16f, shF = -0.80f, elF = 0.95f, shB = -0.60f, elB = 0.85f,
            thF = 0.30f, knF = 0.34f, thB = -0.34f, knB = 0.32f, wep = -1.10f),
        Frame(0.32f, crouch = 5f, lean = 0.46f, shF = 1.80f, elF = 0.05f, shB = 1.30f, elB = 0.20f,
            thF = 0.52f, knF = 0.24f, thB = -0.44f, knB = 0.26f, wep = 0.05f),
        Frame(0.60f, crouch = 3f, lean = 0.24f, shF = 1.25f, elF = 0.25f, shB = 0.50f, elB = 0.35f, wep = 0.40f),
        Frame(1f, crouch = 1f, lean = 0.06f, shF = 0.45f, elF = 0.32f, shB = -0.16f, elB = 0.26f, wep = 0.80f),
    )

    /** 회오리바람: 두 팔을 뻗은 채 몸을 돌려 앞으로 나아간다 */
    private val CYCLONE = frames(
        Frame(0f, crouch = 5f, lean = 0.34f, shF = 1.45f, elF = 0.15f, shB = -1.40f, elB = 0.20f,
            thF = 0.48f, knF = 0.44f, thB = -0.40f, knB = 0.38f, wep = 1.40f),
        Frame(0.30f, crouch = 7f, lean = 0.46f, shF = 1.65f, elF = 0.08f, shB = 1.55f, elB = 0.10f,
            thF = 0.62f, knF = 0.52f, thB = -0.50f, knB = 0.44f, wep = 1.60f, hip = 3f),
        Frame(0.62f, crouch = 6f, lean = 0.40f, shF = 1.55f, elF = 0.12f, shB = -1.30f, elB = 0.16f,
            thF = 0.54f, knF = 0.48f, thB = -0.44f, knB = 0.40f, wep = 1.50f, hip = -2f),
        Frame(1f, crouch = 4f, lean = 0.26f, shF = 0.80f, elF = 0.35f, shB = -0.50f, elB = 0.30f, wep = 1.15f),
    )

    /** 그림자 질주: 몸을 낮게 숙여 칼을 뒤로 빼고 파고들며 벤다 */
    private val SHADOW_DASH = frames(
        Frame(0f, crouch = 7f, lean = 0.50f, head = 0.16f, shF = -0.45f, elF = 1.30f, shB = -0.95f, elB = 0.95f,
            thF = 0.52f, knF = 0.62f, thB = -0.44f, knB = 0.56f, wep = -1.95f),
        Frame(0.28f, crouch = 5f, lean = 0.30f, head = 0.06f, shF = 1.75f, elF = 0.02f, shB = -0.65f, elB = 0.50f,
            thF = 0.72f, knF = 0.20f, thB = -0.58f, knB = 0.28f, wep = 0.10f),
        Frame(0.54f, crouch = 4f, lean = 0.18f, shF = 1.20f, elF = 0.22f, shB = -0.40f, elB = 0.40f, wep = 0.80f),
        Frame(1f, crouch = 2f, lean = 0.08f, shF = 0.42f, elF = 0.30f, shB = -0.18f, elB = 0.26f, wep = 0.88f),
    )

    /** 어둠: 두 팔로 몸을 감싸 어둠에 잠긴다 */
    private val DARKNESS = frames(
        Frame(0f, crouch = 2f, lean = 0.10f, head = 0.10f, shF = 0.90f, elF = 1.25f, shB = 0.70f, elB = 1.20f,
            thF = 0.24f, knF = 0.28f, thB = -0.24f, knB = 0.26f),
        Frame(0.36f, crouch = 7f, lean = 0.46f, head = 0.26f, shF = 1.30f, elF = 1.55f, shB = 1.10f, elB = 1.50f,
            thF = 0.44f, knF = 0.60f, thB = -0.38f, knB = 0.52f),
        Frame(0.68f, crouch = 5f, lean = 0.34f, head = 0.18f, shF = 1.10f, elF = 1.30f, shB = 0.90f, elB = 1.26f,
            thF = 0.34f, knF = 0.44f, thB = -0.30f, knB = 0.38f),
        Frame(1f, crouch = 2f, lean = 0.10f, shF = 0.45f, elF = 0.40f, shB = -0.15f, elB = 0.30f),
    )

    /** 성약: 두 팔을 벌려 하늘로 의식진을 그린다 */
    private val COVENANT = frames(
        Frame(0f, crouch = 3f, lean = 0.16f, head = 0.08f, shF = 0.70f, elF = 0.60f, shB = 0.60f, elB = 0.62f,
            thF = 0.30f, knF = 0.34f, thB = -0.30f, knB = 0.32f),
        Frame(0.34f, rise = 2.5f, lean = -0.26f, head = -0.34f, shF = -1.45f, elF = 0.20f, shB = -1.30f, elB = 0.24f,
            thF = 0.22f, knF = 0.18f, thB = -0.24f, knB = 0.20f),
        Frame(0.66f, lean = -0.18f, head = -0.24f, shF = -1.10f, elF = 0.40f, shB = -0.98f, elB = 0.42f),
        Frame(1f, crouch = 2f, lean = 0.04f, shF = 0.40f, elF = 0.32f, shB = -0.14f, elB = 0.26f),
    )

    /** 바람 칼날: 무기를 대각선으로 크게 그어 바람을 날린다 */
    private val WIND_BLADE = frames(
        Frame(0f, crouch = 3f, lean = 0.10f, shF = -1.55f, elF = 0.70f, shB = -0.50f, elB = 0.60f,
            thF = 0.26f, thB = -0.28f, wep = -2.05f, hip = -5f),
        Frame(0.32f, crouch = 5f, lean = 0.42f, shF = 1.85f, elF = 0.04f, shB = 0.70f, elB = 0.25f,
            thF = 0.46f, knF = 0.32f, thB = -0.38f, knB = 0.30f, wep = 0.60f, hip = 7f),
        Frame(0.60f, crouch = 3f, lean = 0.24f, shF = 1.30f, elF = 0.20f, shB = -0.10f, elB = 0.35f, wep = 1.05f),
        Frame(1f, crouch = 1f, lean = 0.06f, shF = 0.38f, elF = 0.30f, shB = -0.16f, elB = 0.26f, wep = 0.86f),
    )

    // ---------------------------------------------------------------- 461종 표의 전용 동작

    /** 집중 사격: 활을 끝까지 당겨 오래 견디다 놓는다 — 당기는 시간이 길다 */
    private val SNIPE = frames(
        Frame(0f, lean = -0.08f, shF = 1.48f, elF = 0.02f, shB = 1.05f, elB = -1.70f,
            thF = 0.30f, thB = -0.28f, wep = 0f),
        Frame(0.55f, lean = -0.16f, head = -0.08f, crouch = 1.5f, shF = 1.50f, elF = 0f, shB = 1.10f, elB = -2.95f,
            thF = 0.36f, thB = -0.32f, wep = 0f),
        Frame(0.68f, lean = 0.22f, crouch = 2.5f, shF = 1.20f, elF = 0.26f, shB = -0.75f, elB = 0.50f,
            thF = 0.34f, thB = -0.30f, wep = 0f),
        Frame(1f, lean = 0f, shF = 1.40f, elF = 0.12f, shB = 0.70f, elB = -1.00f, wep = 0f),
    )

    /** 폭발 화살: 활을 낮게 들고 짧게 쏜 뒤 손을 앞으로 뻗어 기폭을 알린다 */
    private val DETONATING_ARROW = frames(
        Frame(0f, crouch = 2f, lean = 0.10f, shF = 1.30f, elF = 0.12f, shB = 0.85f, elB = -1.30f,
            thF = 0.32f, thB = -0.28f, wep = 0f),
        Frame(0.34f, lean = -0.04f, shF = 1.34f, elF = 0.16f, shB = -0.60f, elB = 0.40f, wep = 0f),
        Frame(0.60f, lean = 0.24f, hip = 4f, shF = 1.62f, elF = 0.02f, shB = -0.70f, elB = 0.60f, wep = 0f),
        Frame(1f, lean = 0.06f, shF = 0.55f, elF = 0.40f, shB = -0.20f, elB = 0.30f, wep = 0.2f),
    )

    /** 방어구 파괴: 어깨를 앞으로 넣어 밀치고 철퇴를 짧게 내려꽂는다 */
    private val ARMOUR_BREAK = frames(
        Frame(0f, lean = -0.12f, shF = -0.80f, elF = 1.05f, shB = -0.50f, elB = 0.70f,
            wep = -1.15f, thF = 0.26f, thB = -0.26f),
        Frame(0.34f, crouch = 5f, lean = 0.52f, hip = 6f, shF = 1.40f, elF = 0.20f, shB = 0.90f, elB = 0.45f,
            wep = 0.55f, thF = 0.52f, knF = 0.60f, thB = -0.40f, knB = 0.50f),
        Frame(0.62f, crouch = 3f, lean = 0.34f, hip = 3f, shF = 1.20f, elF = 0.30f, shB = 0.35f, elB = 0.40f,
            wep = 1.05f),
        Frame(1f, lean = 0.05f, shF = 0.40f, elF = 0.30f, shB = -0.15f, elB = 0.26f, wep = 0.9f),
    )

    /** 완벽한 타격: 무릎을 깊이 굽혀 힘을 모았다가 두 손으로 머리 위에서 내려친다 */
    private val PERFECT_STRIKE = frames(
        Frame(0f, crouch = 6f, lean = 0.30f, head = 0.10f, shF = -1.10f, elF = 0.90f, shB = -1.30f, elB = 0.85f,
            wep = -1.90f, thF = 0.42f, knF = 0.62f, thB = -0.36f, knB = 0.55f, two = true),
        Frame(0.46f, crouch = 10f, lean = 0.10f, head = -0.16f, shF = -2.60f, elF = 0.30f, shB = -2.45f, elB = 0.30f,
            wep = -2.60f, thF = 0.50f, knF = 0.75f, thB = -0.42f, knB = 0.65f, two = true),
        Frame(0.66f, crouch = 12f, lean = 0.80f, head = 0.14f, shF = 0.40f, elF = 0.20f, shB = 0.30f, elB = 0.24f,
            wep = 0.60f, thF = 0.62f, knF = 0.86f, thB = -0.44f, knB = 0.74f, two = true),
        Frame(0.84f, crouch = 7f, lean = 0.48f, shF = 0.60f, elF = 0.35f, shB = 0.10f, elB = 0.30f, wep = 0.95f, two = true),
        Frame(1f, crouch = 2f, lean = 0.12f, shF = 0.40f, elF = 0.30f, shB = -0.12f, elB = 0.26f, wep = 0.9f),
    )

    /** 쇠뇌 사격: 볼트를 장전해 겨누고 반동에 상체가 젖혀진다 */
    private val CROSSBOW_SHOT = frames(
        Frame(0f, lean = 0.06f, shF = 1.30f, elF = 0.28f, shB = 1.05f, elB = 0.60f, wep = 0.05f,
            thF = 0.24f, thB = -0.24f),
        Frame(0.30f, lean = -0.18f, crouch = 1.5f, shF = 1.24f, elF = 0.34f, shB = 0.95f, elB = 0.66f, wep = 0f,
            thF = 0.30f, thB = -0.28f),
        Frame(0.52f, lean = -0.28f, shF = 1.12f, elF = 0.42f, shB = 0.85f, elB = 0.72f, wep = -0.06f),
        Frame(1f, lean = 0.04f, shF = 1.32f, elF = 0.26f, shB = 1.06f, elB = 0.58f, wep = 0.04f),
    )

    /** 낙하 폭격: 두 팔을 하늘로 뻗어 부르고, 떨어지는 동안 손을 아래로 누른다 */
    private val SKY_BOMBARD = frames(
        Frame(0f, lean = -0.22f, head = -0.30f, shF = -2.60f, elF = -0.20f, shB = -2.45f, elB = -0.20f,
            wep = -2.45f, thF = 0.20f, thB = -0.22f),
        Frame(0.30f, rise = 2f, lean = -0.30f, head = -0.38f, shF = -2.85f, elF = -0.30f, shB = -2.70f, elB = -0.28f,
            wep = -2.70f),
        Frame(0.62f, crouch = 5f, lean = 0.42f, head = 0.06f, shF = 0.75f, elF = 0.25f, shB = 0.35f, elB = 0.30f,
            wep = 0.45f, thF = 0.40f, knF = 0.50f, thB = -0.32f, knB = 0.40f),
        Frame(1f, crouch = 1f, lean = 0.10f, shF = 0.42f, elF = 0.32f, shB = -0.12f, elB = 0.26f, wep = 0.85f),
    )

    /** 지대 마법: 손끝으로 바닥에 원을 그리고 유지한다 */
    private val GROUND_ZONE = frames(
        Frame(0f, crouch = 3f, lean = 0.16f, shF = 0.80f, elF = 0.55f, shB = -0.30f, elB = 0.60f,
            wep = 0.5f, thF = 0.30f, knF = 0.34f, thB = -0.28f, knB = 0.30f),
        Frame(0.34f, crouch = 4f, lean = 0.30f, shF = 1.35f, elF = 0.30f, shB = 0.20f, elB = 0.45f, wep = 0.15f),
        Frame(0.60f, crouch = 2f, lean = 0.10f, shF = 0.60f, elF = 0.65f, shB = -0.35f, elB = 0.55f, wep = -0.35f),
        Frame(1f, lean = 0.04f, shF = 0.36f, elF = 0.28f, shB = -0.15f, elB = 0.25f, wep = 0.85f),
    )

    private fun trackFor(motion: SkillMotion, form: AttackForm): List<Frame> {
        val named = when (motion) {
            SkillMotion.WHIRLING_SLASH -> WHIRLING_SLASH
            SkillMotion.TWISTER -> TWISTER
            SkillMotion.SPARK -> SPARK
            SkillMotion.BARRAGE -> BARRAGE
            SkillMotion.LIGHTNING_ARROW -> LIGHTNING_ARROW
            SkillMotion.ICE_SHOT -> ICE_SHOT
            SkillMotion.TORNADO_SHOT -> TORNADO_SHOT
            SkillMotion.COMET -> COMET
            SkillMotion.TEMPEST_BELL -> TEMPEST_BELL
            SkillMotion.KILLING_PALM -> KILLING_PALM
            SkillMotion.FLICKER -> FLICKER
            SkillMotion.CURSE -> CURSE
            SkillMotion.GRENADE -> GRENADE
            SkillMotion.OIL_BARRAGE -> OIL_BARRAGE
            SkillMotion.FIREBALL -> FIREBALL
            SkillMotion.WHIRLING_ASSAULT -> WHIRLING_ASSAULT
            SkillMotion.OIL_GRENADE -> OIL_GRENADE
            SkillMotion.TOTEM -> TOTEM
            SkillMotion.BEAST_MAUL -> BEAST_MAUL
            SkillMotion.BEAST_HOWL -> BEAST_HOWL
            SkillMotion.WYVERN_BREATH -> WYVERN_BREATH
            SkillMotion.SLAM -> SLAM
            SkillMotion.LEAP_SLAM -> LEAP_SLAM
            SkillMotion.FISSURE -> FISSURE
            SkillMotion.CLEAVE -> CLEAVE
            SkillMotion.STAB -> STAB
            SkillMotion.SPEAR_THRUST -> SPEAR_THRUST
            SkillMotion.SPEAR_THROW -> SPEAR_THROW
            SkillMotion.SHIELD_CHARGE -> SHIELD_CHARGE
            SkillMotion.STAFF_SPIN -> STAFF_SPIN
            SkillMotion.FLAIL_SWING -> FLAIL_SWING
            SkillMotion.PUNCH -> PUNCH
            SkillMotion.WAR_CRY -> WAR_CRY
            SkillMotion.BANNER -> BANNER
            SkillMotion.ARROW_RAIN -> ARROW_RAIN
            SkillMotion.POISON_SHOT -> POISON_SHOT
            SkillMotion.CROSSBOW_VOLLEY -> CROSSBOW_VOLLEY
            SkillMotion.CHAIN_BOLT -> CHAIN_BOLT
            SkillMotion.FROST_BOLT -> FROST_BOLT
            SkillMotion.FLAME_WALL -> FLAME_WALL
            SkillMotion.CHANNEL_BEAM -> CHANNEL_BEAM
            SkillMotion.HOLY_BURST -> HOLY_BURST
            SkillMotion.HEX_BURST -> HEX_BURST
            SkillMotion.SUMMON -> SUMMON
            SkillMotion.COMMAND -> COMMAND
            SkillMotion.AURA_PULSE -> AURA_PULSE
            SkillMotion.TRAP -> TRAP
            SkillMotion.BLADE_VORTEX -> BLADE_VORTEX
            SkillMotion.ETHEREAL_KNIVES -> ETHEREAL_KNIVES
            SkillMotion.CYCLONE -> CYCLONE
            SkillMotion.SHADOW_DASH -> SHADOW_DASH
            SkillMotion.DARKNESS -> DARKNESS
            SkillMotion.COVENANT -> COVENANT
            SkillMotion.WIND_BLADE -> WIND_BLADE
            SkillMotion.SNIPE -> SNIPE
            SkillMotion.DETONATING_ARROW -> DETONATING_ARROW
            SkillMotion.ARMOUR_BREAK -> ARMOUR_BREAK
            SkillMotion.PERFECT_STRIKE -> PERFECT_STRIKE
            SkillMotion.CROSSBOW_SHOT -> CROSSBOW_SHOT
            SkillMotion.SKY_BOMBARD -> SKY_BOMBARD
            SkillMotion.GROUND_ZONE -> GROUND_ZONE
            else -> emptyList()
        }
        return if (named.isNotEmpty()) named else defaultTrack(form)
    }

    private fun ease(t: Float): Float = t * t * (3f - 2f * t)

    private fun sample(track: List<Frame>, phase: Float): Frame {
        if (track.isEmpty()) return Frame(0f)
        val p = phase.coerceIn(0f, 1f)
        var i = 0
        while (i < track.size - 1 && p > track[i + 1].t) i++
        val a = track[i]
        val b = track[min(track.size - 1, i + 1)]
        val span = (b.t - a.t).takeIf { it > 0.0001f } ?: 1f
        val k = ease(((p - a.t) / span).coerceIn(0f, 1f))
        fun mix(x: Float, y: Float) = x + (y - x) * k
        return Frame(
            t = p,
            crouch = mix(a.crouch, b.crouch),
            lean = mix(a.lean, b.lean),
            head = mix(a.head, b.head),
            shF = mix(a.shF, b.shF),
            elF = mix(a.elF, b.elF),
            shB = mix(a.shB, b.shB),
            elB = mix(a.elB, b.elB),
            thF = mix(a.thF, b.thF),
            knF = mix(a.knF, b.knF),
            thB = mix(a.thB, b.thB),
            knB = mix(a.knB, b.knB),
            wep = mix(a.wep, b.wep),
            hip = mix(a.hip, b.hip),
            rise = mix(a.rise, b.rise),
            two = if (k < 0.5f) a.two else b.two,
        )
    }

    /**
     * 지금 프레임의 관절 자세를 만든다.
     *
     * @param attack 1에서 0으로 줄어드는 공격 애니메이션 값
     * @param channel 기름 포화처럼 집중 유지 중일 때의 경과 시간(초)
     */
    fun pose(
        motion: SkillMotion,
        form: AttackForm,
        attack: Float,
        walk: Float,
        moving: Boolean,
        time: Float,
        channel: Float = 0f,
    ): JointPose {
        val a = attack.coerceIn(0f, 1f)
        // 시전 중에는 0→1로 진행하고, 끝나면 서 있는 자세로 돌아간다.
        val phase = when {
            channel > 0f -> ((channel * 1.55f) % 1f)
            a > 0.01f -> (1f - a)
            else -> 0f
        }
        val track = trackFor(motion, form)
        val f = sample(track, phase)
        val swing = if (moving) sin(walk) else sin(walk * 0.62f) * 0.28f
        val swing2 = if (moving) sin(walk + 3.1416f) else -sin(walk * 0.62f) * 0.28f

        // 서 있는 자세: 걸음에 맞춰 다리가 번갈아 들리고 팔이 살짝 반대로 흔들린다.
        val idleThF = 0.10f + swing * 0.46f
        val idleKnF = 0.06f + max(0f, -swing) * 0.55f
        val idleThB = -0.10f + swing2 * 0.46f
        val idleKnB = 0.06f + max(0f, -swing2) * 0.55f
        // 시전 앞부분은 키프레임을 그대로 쓰고, 끝날 때만 서 있는 자세로 돌아간다.
        val w = if (a > 0.01f || channel > 0f) (a * 2.2f).coerceIn(0f, 1f) else 0f
        val idleArm = swing * 0.25f

        fun mix(x: Float, y: Float) = x + (y - x) * w
        val breath = sin(time * 1.7f) * 0.012f
        return JointPose(
            hipShift = f.hip * w,
            crouch = f.crouch * w,
            lean = mix(0.04f + breath, f.lean),
            headTilt = mix(0f, f.head),
            shoulderFront = mix(0.35f - idleArm, f.shF),
            elbowFront = mix(0.25f, f.elF),
            shoulderBack = mix(-0.15f + idleArm, f.shB),
            elbowBack = mix(0.22f, f.elB),
            thighFront = mix(idleThF, f.thF),
            kneeFront = mix(idleKnF, f.knF),
            thighBack = mix(idleThB, f.thB),
            kneeBack = mix(idleKnB, f.knB),
            weapon = mix(0.9f + sin(time * 1.3f) * 0.03f, f.wep),
            spin = 0f,
            rise = f.rise * w,
            twoHanded = f.two && w > 0.35f,
            weight = w,
        )
    }

    /** 소용돌이 계열은 몸통 자체가 돈다 — 그리기·검증이 같이 쓴다 */
    fun bodySpin(motion: SkillMotion, attack: Float, spin: Float = 0f): Float {
        if (motion != SkillMotion.WHIRLING_SLASH && motion != SkillMotion.WHIRLING_ASSAULT &&
            motion != SkillMotion.CYCLONE
        ) return 0f
        val a = attack.coerceIn(0f, 1f)
        val turn = (1f - a) * 6.2832f
        return spin + turn
    }

    /** 관절 좌표 계산 — 그리기와 테스트가 같은 값을 본다. */
    fun skeleton(x: Float, y: Float, s: Float, pose: JointPose, facing: Float): SkeletonJoints {
        val dir = if (cos(facing) >= 0f) 1f else -1f
        val legLen = 17f * s
        val torsoLen = 19f * s
        val headR = 6.4f * s
        val rise = pose.rise * s
        val hipX = x + dir * pose.hipShift * s
        val hipY = y - legLen + pose.crouch * s - rise
        val lean = pose.lean
        val shX = hipX + dir * sin(lean) * torsoLen
        val shY = hipY - cos(lean) * torsoLen
        val headA = lean + pose.headTilt
        val headX = shX + dir * sin(headA) * headR * 1.25f
        val headY = shY - cos(headA) * headR * 1.25f

        val upper = 7.6f * s
        val fore = 7.4f * s
        fun limb(sx: Float, sy: Float, a1: Float, a2: Float): FloatArray {
            val ex = sx + dir * sin(a1) * upper
            val ey = sy + cos(a1) * upper
            val hx = ex + dir * sin(a1 + a2) * fore
            val hy = ey + cos(a1 + a2) * fore
            return floatArrayOf(ex, ey, hx, hy)
        }
        val front = limb(shX, shY, pose.shoulderFront, pose.elbowFront)
        val back = limb(shX, shY, pose.shoulderBack, pose.elbowBack)

        val thigh = legLen * 0.5f
        val shin = legLen * 0.5f
        fun leg(a1: Float, bend: Float): FloatArray {
            val kx = hipX + dir * sin(a1) * thigh
            val ky = hipY + cos(a1) * thigh
            val fa = a1 - bend
            val fx = kx + dir * sin(fa) * shin
            val fy = ky + cos(fa) * shin
            return floatArrayOf(kx, ky, fx, fy)
        }
        val lgF = leg(pose.thighFront, pose.kneeFront)
        val lgB = leg(pose.thighBack, pose.kneeBack)

        val wAng = facing + pose.weapon
        val reach = weaponReachLength(s) * 0.92f
        return SkeletonJoints(
            hipX = hipX, hipY = hipY,
            shoulderX = shX, shoulderY = shY,
            neckX = shX, neckY = shY,
            headX = headX, headY = headY, headR = headR,
            frontElbowX = front[0], frontElbowY = front[1],
            frontHandX = front[2], frontHandY = front[3],
            backElbowX = back[0], backElbowY = back[1],
            backHandX = back[2], backHandY = back[3],
            frontKneeX = lgF[0], frontKneeY = lgF[1],
            frontFootX = lgF[2], frontFootY = lgF[3],
            backKneeX = lgB[0], backKneeY = lgB[1],
            backFootX = lgB[2], backFootY = lgB[3],
            weaponTipX = front[2] + cos(wAng) * reach,
            weaponTipY = front[3] + sin(wAng) * reach,
            scale = s,
        )
    }

    /** 무기 그리기 함수들이 쓰는 길이(px) — 무기 끝 좌표 검증에도 쓴다 */
    fun weaponReachLength(s: Float): Float = 30f * s
}
