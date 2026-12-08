# 스킬 젬 인게임 모션 전수표

카탈로그의 액티브 스킬 젬 461개를 poe2db 태그와 설명으로 하나씩 분류한 결과다.
속성(물리·화염·냉기·번개·카오스)과 동작 형태를 따로 정하고, 그 둘로 모션·무기·소환수 행동을 고른다.

`scripts/classify_skill_gems.py`가 표를 만들고 `SkillProfiles.kt`가 앱에서 같은 표를 쓴다.
`SkillProfileAuditTest`가 461건 전수를 다시 검증한다 (표에 없는 스킬 0건, 근거 없이 번개가 되는 스킬 0건).

## 속성 분포

| 속성 | 스킬 수 |
|---|---|
| 물리 | 246 |
| 화염 | 61 |
| 냉기 | 60 |
| 번개 | 54 |
| 카오스 | 40 |

## 모션 분포

| 모션 | 스킬 수 |
|---|---|
| 버프 | 108 |
| 소환 | 38 |
| 오라 | 17 |
| 연속 찌르기 | 15 |
| 폭발 파동 | 13 |
| 기본 공격 | 11 |
| 살상 장법 | 11 |
| 폭발 유탄 | 11 |
| 저주 | 10 |
| 주문 투사체 | 10 |
| 폭발 | 10 |
| 도약 강타 | 10 |
| 혜성 | 10 |
| 쇠뇌 연사 | 10 |
| 덫 | 10 |
| 부적 | 8 |
| 화염 벽 | 8 |
| 창 던지기 | 8 |
| 주문 토템 | 7 |
| 방패 돌진 | 7 |
| 깃발 | 7 |
| 바람 칼날 | 7 |
| 명령 | 7 |
| 낙뢰 | 6 |
| 내려찍기 | 6 |
| 함성 | 6 |
| 대지 균열 | 6 |
| 화살비 | 5 |
| 회오리바람 | 5 |
| 집중 광선 | 5 |
| 야수 강타 | 5 |
| 카오스 투사체 | 4 |
| 맹독 사격 | 4 |
| 징표 | 4 |
| 보주 | 4 |
| 휩쓸기 | 4 |
| 와이번 숨결 | 4 |
| 그림자 질주 | 3 |
| 육척봉 회전 | 3 |
| 영체 단검 | 3 |
| 얼음 화살 | 2 |
| 번개 화살 | 2 |
| 연발 사격 | 2 |
| 연쇄 번개 | 2 |
| 독구름 | 2 |
| 돌개바람 | 2 |
| 연타 | 2 |
| 전염 | 1 |
| 사술 폭발 | 1 |
| 회오리 사격 | 1 |
| 서리 폭탄 | 1 |
| 전기불꽃 | 1 |
| 소용돌이 베기 | 1 |
| 기름 유탄 | 1 |
| 폭풍의 종 | 1 |
| 선회 공격 | 1 |
| 점멸 타격 | 1 |
| 야수 포효 | 1 |
| 기름 포화 | 1 |
| 도리깨 휘두르기 | 1 |
| 창 찌르기 | 1 |
| 켈라리의 기만 | 1 |
| 어둠 | 1 |
| 칼날 소용돌이 | 1 |

모션 64종 · 동작 형태 69종.

## 물리 (246)

| 스킬 | 영문 | 태그 | 형태 | 모션 | 무기 | 소환수 |
|---|---|---|---|---|---|---|
| 화살비 | Rain of Arrows | 공격 효과 범위 투사체 지속형 | ARROW_RAIN | 화살비 | BOW |  |
| 칼날의 비 | Rain of Blades | 공격 버프 효과 범위 발동 지속시간 | ARROW_RAIN | 화살비 | SWORD |  |
| 쇠의 비 | Rain of Steel | 1.0 효과 범위 근접 투사체 발동 지속형 지속시간 조건부 | ARROW_RAIN | 화살비 | SWORD |  |
| 공성 폭포 | Siege Cascade | 공격 효과 범위 탄약 투사체 지속형 | ARROW_RAIN | 화살비 | CROSSBOW |  |
| 연금술사의 은혜 | Alchemist's Boon | 버프 유지형 오라 | AURA | 오라 | NONE |  |
| 신성 모독 | Blasphemy | 버프 유지형 효과 범위 오라 메타 | AURA | 오라 | NONE |  |
| 가시밭 | Briarpatch | 버프 주문 유지형 효과 범위 지속형 | AURA | 오라 | NONE |  |
| 단련 | Discipline | 버프 유지형 오라 | AURA | 오라 | NONE |  |
| 적의 | Malice | 버프 유지형 오라 지속시간 | AURA | 오라 | NONE |  |
| 압도적인 존재감 | Overwhelming Presence | 버프 유지형 오라 | AURA | 오라 | NONE |  |
| 마름쇠의 발자취 | Trail of Caltrops | 공격 버프 유지형 효과 범위 투사체 | AURA | 오라 | NONE |  |
| 저항의 깃발 | Defiance Banner | 깃발 버프 유지형 효과 범위 오라 | BANNER | 깃발 | NONE |  |
| 공포의 깃발 | Dread Banner | 깃발 버프 유지형 효과 범위 오라 | BANNER | 깃발 | NONE |  |
| 에조미어 깃발 | Ezomyte Standard | 1.0 유지형 효과 범위 오라 메타 | BANNER | 깃발 | NONE |  |
| 카루이 깃발 | Karui Standard | 1.0 버프 유지형 효과 범위 근접 강타 발동 지속시간 | BANNER | 깃발 | NONE |  |
| 마라케스 깃발 | Maraketh Standard | 1.0 버프 유지형 효과 범위 발동 지속시간 | BANNER | 깃발 | NONE |  |
| 바알 깃발 | Vaal Standard | 1.0 버프 유지형 효과 범위 발동 물리 지속시간 | BANNER | 깃발 | NONE |  |
| 전쟁 깃발 | War Banner | 깃발 버프 유지형 효과 범위 오라 | BANNER | 깃발 | NONE |  |
| 마나 고갈 | Mana Drain | 주문 | BEAM | 집중 광선 | STAFF |  |
| 권능 착취 | Power Siphon | 주문 물리 | BEAM | 집중 광선 | STAFF |  |
| 분개한 강타 | Furious Slam | 공격 형태 변환 곰 효과 범위 근접 | BEAR | 야수 강타 | NONE |  |
| 사나운 발톱 | Maul | 공격 형태 변환 곰 효과 범위 근접 | BEAR | 야수 강타 | CLAW |  |
| 광란 | Rampage | 공격 형태 변환 곰 효과 범위 근접 | BEAR | 야수 강타 | NONE |  |
| 사나운 포효 | Ferocious Roar | 함성 형태 변환 곰 효과 범위 폭발 | BEAST_HOWL | 야수 포효 | SWORD |  |
| 폭풍의 종 | Tempest Bell | 공격 효과 범위 근접 지속형 지속시간 | BELL | 폭풍의 종 | SWORD |  |
| 칼날 소용돌이 | Blade Vortex | 1.0 효과 범위 지속형 물리 지속시간 집중 유지 | BLADE_VORTEX | 칼날 소용돌이 | STAFF |  |
| 활 사격 | Bow Shot | 공격 투사체 반복 가능 | BOW | 기본 공격 | BOW |  |
| 도끼 베기 | Axe Slash | 공격 효과 범위 근접 타격 | CLEAVE | 휩쓸기 | AXE |  |
| 켈라리의 심판 | Kelari's Judgment | 명령 효과 범위 물리 집중 유지 | COMMAND | 명령 | STAFF |  |
| 나비라의 우물 | Navira's Well | 명령 지속시간 | COMMAND | 명령 | STAFF |  |
| 방어구 관통 탄환 | Armour Piercing Rounds | 공격 탄약 투사체 물리 | CROSSBOW | 기본 공격 | CROSSBOW |  |
| 석궁 사격 | Crossbow Shot | 공격 탄약 투사체 | CROSSBOW | 기본 공격 | CROSSBOW |  |
| 고속 탄환 | High Velocity Rounds | 공격 탄약 투사체 물리 지속시간 | CROSSBOW | 기본 공격 | CROSSBOW |  |
| 위협 | Intimidate | 1.0 함성 효과 범위 근접 발동 폭발 | CRY | 함성 | NONE |  |
| 지진 함성 | Seismic Cry | 함성 효과 범위 물리 폭발 | CRY | 함성 | NONE |  |
| 어둠에 잠김 | Engulf in Darkness | 1.0 효과 범위 발동 지속시간 잔류물 | CURSE | 저주 | NONE |  |
| 피할 수 없는 고뇌 | Inevitable Agony | 주문 효과 범위 지속시간 반복 가능 | CURSE | 저주 | NONE |  |
| 반발 | Repulsion | 주문 공격 효과 범위 발동 물리 | CURSE | 저주 | NONE |  |
| 연 끊기 | Untether | 주문 효과 범위 물리 지속시간 | CURSE | 저주 | NONE |  |
| 취약성 | Vulnerability | 주문 효과 범위 물리 지속시간 저주 | CURSE | 저주 | NONE |  |
| 어둠의 망토 | Cloak of Darkness | 1.0 유지형 | DARKNESS | 어둠 | NONE |  |
| 철수 | Disengage | 공격 효과 범위 근접 타격 이동 전용 | DASH | 그림자 질주 | SPEAR |  |
| 여왕의 행진 | Queen's Procession | 버프 공격 유지형 효과 범위 물리 | DASH | 그림자 질주 | SWORD |  |
| 연막 | Shroud | 효과 범위 근접 발동 지속시간 이동 전용 | DASH | 그림자 질주 | SWORD |  |
| 어둠의 칼날 | Blade of Night | 1.0 효과 범위 근접 타격 발동 지속시간 잔류물 | DASH_STRIKE | 살상 장법 | DAGGER |  |
| 피의 사냥 | Blood Hunt | 공격 효과 범위 근접 타격 물리 | DASH_STRIKE | 살상 장법 | SWORD |  |
| 타쇄하는 공포 | Crushing Fear | 공격 효과 범위 근접 타격 물리 | DASH_STRIKE | 살상 장법 | SWORD |  |
| 약자 솎아내기 | Cull The Weak | 공격 효과 범위 근접 타격 | DASH_STRIKE | 살상 장법 | SWORD |  |
| 살상 장법 | Killing Palm | 공격 효과 범위 근접 타격 물리 | DASH_STRIKE | 살상 장법 | NONE |  |
| 갈퀴질 | Rake | 공격 효과 범위 근접 타격 물리 | DASH_STRIKE | 살상 장법 | CLAW |  |
| 난도질 질주 | Rending Dash | 1.0 효과 범위 근접 물리 이동 전용 마무리 | DASH_STRIKE | 살상 장법 | SWORD |  |
| 충격 장법 | Staggering Palm | 공격 버프 효과 범위 근접 타격 | DASH_STRIKE | 살상 장법 | NONE |  |
| 심연의 맹약 | Abyssal Pact | 주문 소환수 효과 범위 물리 반복 가능 | ELEMENT_BURST | 폭발 | STAFF |  |
| 생체 폭발 | Detonate Living | 주문 효과 범위 물리 반복 가능 | ELEMENT_BURST | 폭발 | STAFF |  |
| 방혈 | Exsanguinate | 주문 물리 지속시간 연쇄 반복 가능 | ELEMENT_BURST | 폭발 | STAFF |  |
| 육체의 연회 | Feast of Flesh | 주문 버프 효과 범위 폭발 반복 가능 | ELEMENT_BURST | 폭발 | STAFF |  |
| 별들의 응답 | The Stars Answer | 주문 버프 효과 범위 발동 물리 | ELEMENT_BURST | 폭발 | STAFF |  |
| 뼈 창살 | Bone Cage | 주문 효과 범위 물리 지속시간 폭발 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 폭발성 변형 | Explosive Transmutation | 버프 주문 유지형 효과 범위 발동 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 악의 파편 | Shattering Spite | 공격 효과 범위 물리 번개 화염 | ELEMENT_NOVA | 폭발 파동 | SPEAR |  |
| 지면 분쇄 | Earthshatter | 공격 효과 범위 근접 강타 지속시간 | FISSURE | 대지 균열 | MACE |  |
| 창의 지대 | Spearfield | 공격 효과 범위 근접 지속형 지속시간 | FISSURE | 대지 균열 | SPEAR |  |
| 산산조각 | Sunder | 공격 효과 범위 근접 강타 지속시간 | FISSURE | 대지 균열 | MACE |  |
| 도리깨 타격 | Flail Strike | 공격 효과 범위 근접 타격 | FLAIL | 도리깨 휘두르기 | FLAIL |  |
| 점멸 타격 | Flicker Strike | 공격 효과 범위 근접 타격 | FLICKER | 점멸 타격 | DAGGER |  |
| 산성 혼합물 | Acidic Concoction | 공격 효과 범위 투사체 물리 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 출혈의 혼합물 | Bleeding Concoction | 공격 효과 범위 투사체 물리 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 섬광 유탄 | Flash Grenade | 공격 효과 범위 투사체 유탄 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 칼날 꽂기 | Blade Plunge | 1.0 효과 범위 근접 발동 지속형 물리 지속시간 집중 유지 | GROUND_DOT | 화염 벽 | SWORD |  |
| 얽어매기 | Entangle | 주문 효과 범위 지속형 물리 지속시간 | GROUND_DOT | 화염 벽 | STAFF |  |
| 몸부림치는 덩굴 | Thrashing Vines | 주문 효과 범위 지속형 물리 지속시간 | GROUND_DOT | 화염 벽 | STAFF |  |
| 뼈 폭발 | Bone Blast | 주문 효과 범위 물리 지속시간 반복 가능 | GROUND_RUNE | 부적 | STAFF |  |
| 신성화 | Consecrate | 주문 효과 범위 지속시간 폭발 | GROUND_RUNE | 부적 | STAFF |  |
| 재생의 의례 | Rite of Restoration | 주문 효과 범위 지속시간 단계 | GROUND_RUNE | 부적 | STAFF |  |
| 힘의 부적 | Sigil of Power | 주문 효과 범위 지속시간 단계 | GROUND_RUNE | 부적 | STAFF |  |
| 회전 칼날 | Whirling Blades | 1.0 투사체 물리 | KNIVES | 영체 단검 | DAGGER |  |
| 도약 강타 | Leap Slam | 공격 효과 범위 근접 강타 이동 전용 | LEAP_SLAM | 도약 강타 | MACE |  |
| 급습 | Pounce | 공격 소환수 형태 변환 늑대인간 효과 범위 | LEAP_SLAM | 도약 강타 | CLAW |  |
| 정의로운 강하 | Righteous Descent | 공격 효과 범위 근접 강타 물리 | LEAP_SLAM | 도약 강타 | SPEAR |  |
| 쇄도 | Stampede | 공격 효과 범위 근접 강타 지속시간 | LEAP_SLAM | 도약 강타 | MACE |  |
| 별붙이 맹공 | Starborn Onslaught | 공격 효과 범위 근접 강타 물리 | LEAP_SLAM | 도약 강타 | MACE |  |
| 뜀틀 충격 | Vaulting Impact | 공격 효과 범위 근접 강타 물리 | LEAP_SLAM | 도약 강타 | MACE |  |
| 피사냥개의 징표 | Bloodhound's Mark | 징표 공격 효과 범위 발동 물리 | MARK | 징표 | NONE |  |
| 저격수의 징표 | Sniper's Mark | 징표 지속시간 | MARK | 징표 | NONE |  |
| 선대의 혼백 | Ancestral Spirits | 소환수 발동 지속시간 | MINION | 소환 | STAFF | ancestral spirit |
| 아즈메리 늑대 | Azmerian Wolf | 소환수 반려수 유지형 물리 | MINION | 소환 | STAFF | azmerian wolf |
| 망령 속박 | Bind Spectre | 소환수 유지형 | MINION | 소환 | STAFF | bind spectre |
| 하이에나 반려수 | Cackling Companions | 소환수 반려수 유지형 물리 | MINION | 소환 | STAFF | cackling companions |
| 고르의 성약 | Covenant of Ghorr | 1.0 소환수 효과 범위 지속시간 | MINION | 소환 | STAFF | carrion flies |
| 악마 신관 | Demon Magus | 소환수 반려수 유지형 메타 | MINION | 소환 | STAFF | demon magus |
| 영원한 행진 | Eternal March | 주문 소환수 | MINION | 소환 | STAFF | eternal march |
| 켈라리의 악담 | Kelari's Malediction | 소환수 유지형 명령 지속시간 | MINION | 소환 | STAFF | carrion beetle |
| 더럽혀진 사막 켈라리 | Kelari, the Tainted Sands | 소환수 유지형 명령 물리 | MINION | 소환 | STAFF | kelari |
| 무기 현현 | Manifest Weapon | 소환수 반려수 유지형 | MINION | 소환 | STAFF | manifest weapon |
| 좀비 소환 | Raise Zombie | 소환수 물리 지속시간 | MINION | 소환 | STAFF | raise zombie |
| 로아 탈것 | Rhoa Mount | 소환수 버프 반려수 유지형 | MINION | 소환 | SPEAR | rhoa mount |
| 해골 돌격병 | Skeletal Brute | 소환수 함성 유지형 물리 청산 | MINION | 소환 | STAFF | skeletal brute |
| 해골 성직자 | Skeletal Cleric | 소환수 유지형 | MINION | 소환 | STAFF | skeletal cleric |
| 해골 강탈자 | Skeletal Reaver | 소환수 유지형 물리 | MINION | 소환 | STAFF | skeletal reaver |
| 해골 전사 | Skeletal Warrior | 소환수 유지형 물리 | MINION | 소환 | STAFF | skeletal warrior |
| 혼백 그릇 | Spirit Vessel | 소환수 반려수 유지형 메타 | MINION | 소환 | STAFF | spirit vessel |
| 종자 소환 | Summon Squire | 1.0 소환수 반려수 유지형 메타 | MINION | 소환 | STAFF | squire |
| 지원 사격 | Supporting Fire | 소환수 유지형 | MINION | 소환 | STAFF | artillery skeleton |
| 짐승 길들이기 | Tame Beast | 소환수 반려수 유지형 지속시간 | MINION | 소환 | STAFF | tame beast |
| 발굴 | Unearth | 주문 소환수 효과 범위 물리 지속시간 | MINION | 소환 | STAFF | bone construct |
| 베리시움 현신 | Verisium Manifestations | 버프 소환수 유지형 지속시간 | MINION | 소환 | STAFF | verisium manifestation |
| 야생 보호자 | Wild Protector | 소환수 반려수 유지형 물리 | MINION | 소환 | STAFF | wild protector |
| 늑대 무리 | Wolf Pack | 소환수 반려수 유지형 물리 | MINION | 소환 | STAFF | wolf pack |
| 피 묻은 칼날 | Bloodied Blade | 1.0 효과 범위 근접 타격 물리 집중 유지 | MULTI_STRIKE | 연속 찌르기 | SWORD |  |
| 출혈 | Haemorrhage | 1.0 효과 범위 근접 타격 물리 마무리 | MULTI_STRIKE | 연속 찌르기 | SWORD |  |
| 관통 | Perforate | 1.0 효과 범위 근접 타격 지속형 물리 | MULTI_STRIKE | 연속 찌르기 | SPEAR |  |
| 신속한 공격 | Rapid Assault | 공격 효과 범위 근접 타격 물리 | MULTI_STRIKE | 연속 찌르기 | SPEAR |  |
| 그림자 습격 | Shadow Assault | 1.0 효과 범위 근접 타격 | MULTI_STRIKE | 연속 찌르기 | DAGGER |  |
| 그림자 적출 | Shadow Extraction | 1.0 효과 범위 근접 타격 | MULTI_STRIKE | 연속 찌르기 | DAGGER |  |
| 세계 절단 | Worldcutter | 1.0 효과 범위 근접 타격 지속시간 집중 유지 단계 | MULTI_STRIKE | 연속 찌르기 | SWORD |  |
| 뼈 폭풍 | Bonestorm | 주문 효과 범위 투사체 물리 집중 유지 | PROJECTILE | 주문 투사체 | STAFF |  |
| 운명 정렬 | Align Fate | 버프 유지형 | SELF_BUFF | 버프 | NONE |  |
| 아니무스 교환 | Animus Exchange | 주문 | SELF_BUFF | 버프 | NONE |  |
| 아니무스 파편 | Animus Splinters | 메타 | SELF_BUFF | 버프 | NONE |  |
| 비전 막기 | Arcane Parry | 1.0 공격 유지형 효과 범위 근접 발동 물리 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 아콘 오브 차율라 | Archon of Chayula | 버프 공격 효과 범위 발동 물리 | SELF_BUFF | 버프 | NONE |  |
| 소모 | Attrition | 버프 유지형 | SELF_BUFF | 버프 | NONE |  |
| 껍질피부 | Barkskin | 버프 유지형 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 방어 기원 | Barrier Invocation | 버프 유지형 발동 기원 메타 | SELF_BUFF | 버프 | NONE |  |
| 광폭 | Berserk | 버프 유지형 | SELF_BUFF | 버프 | NONE |  |
| 점멸 | Blink | 버프 주문 유지형 이동 전용 | SELF_BUFF | 버프 | NONE |  |
| 피 종기 | Blood Boil | 버프 유지형 효과 범위 물리 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 피의 격노 | Blood Rage | 1.0 조건부 | SELF_BUFF | 버프 | NONE |  |
| 뼈 공물 | Bone Offering | 소환수 버프 효과 범위 물리 지속시간 | SELF_BUFF | 버프 | SHIELD |  |
| 지정 사격 | Called Shots | 버프 유지형 효과 범위 메타 | SELF_BUFF | 버프 | NONE |  |
| 막기 시 시전 | Cast on Block | 버프 유지형 발동 메타 | SELF_BUFF | 버프 | NONE |  |
| 호신부 사용 시 시전 | Cast on Charm Use | 버프 유지형 발동 메타 | SELF_BUFF | 버프 | NONE |  |
| 치명타 시 시전 | Cast on Critical | 버프 유지형 발동 메타 | SELF_BUFF | 버프 | NONE |  |
| 회피 구르기 시 시전 | Cast on Dodge | 버프 유지형 발동 메타 | SELF_BUFF | 버프 | NONE |  |
| 소환수 사망 시 시전 | Cast on Minion Death | 버프 소환수 유지형 발동 메타 | SELF_BUFF | 버프 | NONE |  |
| 충전 제어 | Charge Regulation | 버프 유지형 | SELF_BUFF | 버프 | NONE |  |
| 비상 계획 | Contingency Plan | 1.0 유지형 | SELF_BUFF | 버프 | NONE |  |
| 요양 | Convalescence | 주문 버프 유지형 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 베이다트의 성약 | Covenant of Beidat | 1.0 효과 범위 물리 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 크타쉬의 성약 | Covenant of K'Tash | 1.0 효과 범위 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 악마 형상 | Demon Form | 형태 변환 버프 | SELF_BUFF | 버프 | NONE |  |
| 이중성 | Duplicity | 1.0 효과 범위 발동 지속시간 집중 유지 잔류물 | SELF_BUFF | 버프 | NONE |  |
| 메아리 타격 | Echoing Strikes | 1.0 버프 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 일식 | Eclipse | 1.0 버프 조건부 | SELF_BUFF | 버프 | NONE |  |
| 비상 재장전 | Emergency Reload | 버프 지속시간 | SELF_BUFF | 버프 | CROSSBOW |  |
| 비취에 갇힘 | Encase in Jade | 주문 버프 물리 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 영원한 격노 | Eternal Rage | 버프 유지형 | SELF_BUFF | 버프 | NONE |  |
| 야생의 기원 | Feral Invocation | 버프 유지형 기원 메타 | SELF_BUFF | 버프 | NONE |  |
| 미래-과거 | Future-Past | 버프 유지형 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 혼의 춤 | Ghost Dance | 버프 유지형 | SELF_BUFF | 버프 | NONE |  |
| 불리한 거래 | Grim Bargain | 1.0 유지형 | SELF_BUFF | 버프 | NONE |  |
| 으스스한 연회 | Grim Feast | 버프 주문 소환수 유지형 잔류물 | SELF_BUFF | 버프 | NONE |  |
| 광기의 선구자 | Harbinger of Madness | 버프 유지형 효과 범위 물리 | SELF_BUFF | 버프 | NONE |  |
| 피의 전령 | Herald of Blood | 버프 공격 유지형 효과 범위 물리 | SELF_BUFF | 버프 | NONE |  |
| 위풍당당한 여왕의 전령 | Herald of the Royal Queen | 버프 공격 유지형 효과 범위 물리 | SELF_BUFF | 버프 | NONE |  |
| 공허의 집중 | Hollow Focus | 공격 버프 유지형 효과 범위 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 공허의 공명 | Hollow Resonance | 공격 효과 범위 발동 | SELF_BUFF | 버프 | NONE |  |
| 공허의 껍데기 | Hollow Shell | 주문 버프 효과 범위 폭발 | SELF_BUFF | 버프 | NONE |  |
| 명예의 칼날 | Honourbound Blade | 1.0 효과 범위 근접 발동 | SELF_BUFF | 버프 | NONE |  |
| 철의 수호 | Iron Ward | 버프 유지형 효과 범위 물리 폭발 | SELF_BUFF | 버프 | NONE |  |
| 지맥 | Leylines | 버프 유지형 효과 범위 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 생명 잔류물 | Life Remnants | 버프 유지형 잔류물 | SELF_BUFF | 버프 | NONE |  |
| 지속되는 환상 | Lingering Illusion | 버프 유지형 지속시간 잔류물 | SELF_BUFF | 버프 | NONE |  |
| 마나 잔류물 | Mana Remnants | 버프 유지형 잔류물 | SELF_BUFF | 버프 | NONE |  |
| 명상 | Meditate | 주문 집중 유지 | SELF_BUFF | 버프 | NONE |  |
| 신기루 궁수 | Mirage Archer | 버프 유지형 발동 지속시간 메타 | SELF_BUFF | 버프 | NONE |  |
| 신기루 명사수 | Mirage Deadeye | 버프 유지형 발동 지속시간 메타 | SELF_BUFF | 버프 | NONE |  |
| 굴절의 거울 | Mirror of Refraction | 버프 유지형 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 악몽 | Nightmare | 1.0 효과 범위 근접 타격 지속시간 조건부 | SELF_BUFF | 버프 | NONE |  |
| 고통의 공물 | Pain Offering | 소환수 버프 효과 범위 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 베리시움 동력 공급 | Powered by Verisium | 주문 반복 가능 | SELF_BUFF | 버프 | NONE |  |
| 원시 하사품 | Primal Bounty | 버프 발동 | SELF_BUFF | 버프 | NONE |  |
| 수확자의 기원 | Reaper's Invocation | 버프 유지형 발동 기원 메타 | SELF_BUFF | 버프 | NONE |  |
| 부인 | Refutation | 버프 주문 지속시간 반복 가능 | SELF_BUFF | 버프 | NONE |  |
| 칼구르의 잔류물 | Remnants of Kalguur | 버프 유지형 잔류물 | SELF_BUFF | 버프 | NONE |  |
| 의식 희생 | Ritual Sacrifice | 버프 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 룬의 유예 | Runic Reprieve | 주문 집중 유지 | SELF_BUFF | 버프 | NONE |  |
| 룬의 담금질 | Runic Tempering | 집중 유지 | SELF_BUFF | 버프 | NONE |  |
| 희생 | Sacrifice | 버프 소환수 유지형 | SELF_BUFF | 버프 | NONE |  |
| 핏빛 환락 | Sanguine Revelry | 버프 유지형 잔류물 | SELF_BUFF | 버프 | NONE |  |
| 야만적인 광분 | Savage Fury | 버프 유지형 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 희생양 | Scapegoat | 1.0 유지형 발동 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 주운 판금 | Scavenged Plating | 버프 유지형 물리 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 고철 수집가 | Scrap Collector | 1.0 유지형 잔류물 | SELF_BUFF | 버프 | NONE |  |
| 영혼 공물 | Soul Offering | 소환수 버프 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 주문투척 | Spellslinger | 버프 유지형 발동 기원 메타 | SELF_BUFF | 버프 | NONE |  |
| 무기 담금질 | Temper Weapon | 공격 버프 효과 범위 근접 발동 | SELF_BUFF | 버프 | MACE |  |
| 시간의 균열 | Temporal Rift | 주문 버프 유지형 | SELF_BUFF | 버프 | NONE |  |
| 시간 단절 | Time Snap | 주문 | SELF_BUFF | 버프 | NONE |  |
| 긴요한 시기 | Time of Need | 버프 유지형 | SELF_BUFF | 버프 | NONE |  |
| 트리스켈리온의 폭포 | Triskelion Cascade | 주문 버프 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 촉발 | Unleash | 주문 버프 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 고결한 방어막 | Virtuous Barrier | 버프 유지형 | SELF_BUFF | 버프 | NONE |  |
| 공허 환상 | Void Illusion | 공격 버프 유지형 효과 범위 발동 | SELF_BUFF | 버프 | NONE |  |
| 야생림의 선물 | Wildwood's Gifts | 버프 유지형 잔류물 | SELF_BUFF | 버프 | NONE |  |
| 바람의 무희 | Wind Dancer | 버프 공격 유지형 효과 범위 근접 | SELF_BUFF | 버프 | NONE |  |
| 교전 | Engage | 1.0 효과 범위 근접 타격 | SHIELD | 방패 돌진 | SHIELD |  |
| 보강하는 함성 | Fortifying Cry | 함성 공격 효과 범위 근접 발동 | SHIELD | 방패 돌진 | SHIELD |  |
| 흘려보내기 | Parry | 공격 근접 물리 지속시간 집중 유지 | SHIELD | 방패 돌진 | SHIELD |  |
| 방패 들기 | Raise Shield | 공격 효과 범위 근접 물리 집중 유지 | SHIELD | 방패 돌진 | SHIELD |  |
| 공명하는 방패 | Resonating Shield | 공격 효과 범위 근접 지속형 물리 | SHIELD | 방패 돌진 | SHIELD |  |
| 방패 돌진 | Shield Charge | 공격 효과 범위 근접 물리 집중 유지 | SHIELD | 방패 돌진 | SHIELD |  |
| 방패의 벽 | Shield Wall | 공격 효과 범위 근접 물리 지속시간 | SHIELD | 방패 돌진 | SHIELD |  |
| 뼈 박살 | Boneshatter | 공격 효과 범위 근접 타격 | SLAM | 내려찍기 | MACE |  |
| 지진 | Earthquake | 공격 효과 범위 근접 강타 지속시간 | SLAM | 내려찍기 | MACE |  |
| 단두대 | Guillotine | 1.0 효과 범위 근접 강타 물리 지속시간 | SLAM | 내려찍기 | AXE |  |
| 신들의 망치 | Hammer of the Gods | 공격 효과 범위 근접 강타 지속시간 | SLAM | 내려찍기 | MACE |  |
| 몰려오는 강타 | Rolling Slam | 공격 효과 범위 근접 강타 | SLAM | 내려찍기 | MACE |  |
| 초과 충전 강타 | Supercharged Slam | 공격 효과 범위 근접 강타 집중 유지 | SLAM | 내려찍기 | MACE |  |
| 창 투척 | Spear Throw | 공격 효과 범위 투사체 반복 가능 | SPEAR_THROW | 창 던지기 | SPEAR |  |
| 와류 기병창 | Whirlwind Lance | 공격 효과 범위 투사체 지속시간 반복 가능 | SPEAR_THROW | 창 던지기 | SPEAR |  |
| 창 찌르기 | Spear Stab | 공격 효과 범위 근접 타격 | SPEAR_THRUST | 창 찌르기 | SPEAR |  |
| 켈라리의 기만 | Kelari's Deception | 명령 효과 범위 물리 지속시간 | SPIRIT_GUST | 켈라리의 기만 | SWORD |  |
| 클로 찌르기 | Claw Stab | 공격 효과 범위 근접 타격 | STAB | 연속 찌르기 | CLAW |  |
| 단검 찌르기 | Dagger Stab | 공격 효과 범위 근접 타격 | STAB | 연속 찌르기 | DAGGER |  |
| 육척봉 타격 | Quarterstaff Strike | 공격 효과 범위 근접 타격 | STAFF_SPIN | 육척봉 회전 | QUARTERSTAFF |  |
| 방어구 파괴자 | Armour Breaker | 공격 효과 범위 근접 타격 물리 | STRIKE | 기본 공격 | SWORD |  |
| 철퇴 타격 | Mace Strike | 공격 효과 범위 근접 타격 | STRIKE | 기본 공격 | MACE |  |
| 검 베기 | Sword Slash | 공격 효과 범위 근접 타격 | STRIKE | 기본 공격 | SWORD |  |
| 회오리 사격 | Tornado Shot | 공격 효과 범위 투사체 물리 지속시간 | TORNADO_SHOT | 회오리 사격 | BOW |  |
| 선대의 전사 토템 | Ancestral Warrior Totem | 토템 공격 효과 범위 근접 지속시간 | TOTEM | 주문 토템 | MACE |  |
| 포대 쇠뇌 | Artillery Ballista | 공격 토템 효과 범위 투사체 지속형 | TOTEM | 주문 토템 | NONE |  |
| 충격파 토템 | Shockwave Totem | 공격 토템 효과 범위 근접 강타 | TOTEM | 주문 토템 | NONE |  |
| 공성 쇠뇌 | Siege Ballista | 공격 토템 효과 범위 투사체 지속형 | TOTEM | 주문 토템 | NONE |  |
| 주문 토템 | Spell Totem | 토템 주문 지속시간 조건부 메타 | TOTEM | 주문 토템 | NONE |  |
| 집속 덫 | Cluster Trap | 1.0 효과 범위 덫 투사체 발동 물리 위해 요소 | TRAP | 덫 | NONE |  |
| 충격 덫 | Concussive Trap | 1.0 효과 범위 덫 발동 지속시간 마무리 위해 요소 바람 | TRAP | 덫 | NONE |  |
| 기폭 | Detonate | 1.0 발동 | TRAP | 덫 | NONE |  |
| 파편 덫 | Shrapnel Trap | 1.0 효과 범위 덫 발동 위해 요소 | TRAP | 덫 | NONE |  |
| 회오리 | Tornado | 주문 효과 범위 물리 지속시간 바람 | TWISTER | 돌개바람 | STAFF |  |
| 돌개바람 | Twister | 공격 효과 범위 투사체 지속시간 반복 가능 | TWISTER | 돌개바람 | SPEAR |  |
| 주먹질 | Punch | 공격 효과 범위 근접 타격 | UNARMED | 연타 | NONE |  |
| 연발 사격 | Barrage | 주문 버프 지속시간 | VOLLEY | 연발 사격 | BOW |  |
| 회오리바람 | Cyclone | 1.0 효과 범위 근접 타격 지속형 집중 유지 바람 | WHIRL | 회오리바람 | QUARTERSTAFF |  |
| 공허의 형상 | Hollow Form | 공격 근접 지속형 집중 유지 메타 | WHIRL | 회오리바람 | SWORD |  |
| 해방자의 전차 | Liberator's Chariot | 1.0 공격 효과 범위 근접 물리 지속시간 집중 유지 이동 전용 조건부 | WHIRL | 회오리바람 | SWORD |  |
| 나선 사격 공세 | Spiral Volley | 공격 투사체 지속형 | WHIRL | 회오리바람 | BOW |  |
| 바람 독사의 광분 | Wind Serpent's Fury | 공격 효과 범위 근접 지속형 조건부 | WHIRL | 회오리바람 | SPEAR |  |
| 선회 공격 | Whirling Assault | 공격 효과 범위 근접 타격 | WHIRLING_ASSAULT | 선회 공격 | QUARTERSTAFF |  |
| 소용돌이 베기 | Whirling Slash | 공격 효과 범위 근접 타격 단계 | WHIRL_SLASH | 소용돌이 베기 | SWORD |  |
| 낫질 | Reap | 주문 효과 범위 물리 지속시간 | WIND | 바람 칼날 | STAFF |  |
| 모래 채찍 | Sand Scour | 1.0 효과 범위 근접 타격 지속형 집중 유지 | WIND | 바람 칼날 | SWORD |  |
| 가르는 바람 | Slicing Winds | 1.0 효과 범위 근접 타격 물리 바람 | WIND | 바람 칼날 | SWORD |  |
| 바람 폭발 | Wind Blast | 공격 효과 범위 근접 바람 | WIND | 바람 칼날 | SWORD |  |
| 포식 | Devour | 공격 형태 변환 와이번 효과 범위 근접 | WYVERN | 와이번 숨결 | NONE |  |
| 날개 돌풍 | Wing Blast | 공격 형태 변환 와이번 효과 범위 근접 | WYVERN | 와이번 숨결 | NONE |  |

## 화염 (61)

| 스킬 | 영문 | 태그 | 형태 | 모션 | 무기 | 소환수 |
|---|---|---|---|---|---|---|
| 환영의 화살 | Phantasmal Arrow | 공격 효과 범위 투사체 화염 지속시간 | ARROW_RAIN | 화살비 | BOW |  |
| 검은 화약 공세 | Black Powder Blitz | 버프 유지형 효과 범위 물리 화염 | AURA | 오라 | NONE |  |
| 불의 순수함 | Purity of Fire | 버프 유지형 오라 화염 | AURA | 오라 | NONE |  |
| 소각 | Incinerate | 주문 효과 범위 지속형 화염 지속시간 | BEAM | 집중 광선 | STAFF |  |
| 산의 광분 | Fury of the Mountain | 공격 형태 변환 곰 효과 범위 근접 | BEAR | 야수 강타 | NONE |  |
| 용암 충격 | Molten Crash | 공격 형태 변환 곰 효과 범위 근접 | BEAR | 야수 강타 | NONE |  |
| 폭발 화살 | Detonating Arrow | 공격 효과 범위 투사체 화염 집중 유지 | BOW | 기본 공격 | BOW |  |
| 루잔의 광분 | Ruzhan's Fury | 명령 효과 범위 투사체 화염 | COMMAND | 명령 | SWORD |  |
| 루잔의 선고 | Ruzhan's Reckoning | 명령 효과 범위 화염 | COMMAND | 명령 | SWORD |  |
| 루잔의 덫 | Ruzhan's Trap | 명령 효과 범위 투사체 화염 지속시간 | COMMAND | 명령 | SWORD |  |
| 소이 사격 | Incendiary Shot | 공격 효과 범위 탄약 투사체 화염 | CROSSBOW_VOLLEY | 쇠뇌 연사 | CROSSBOW |  |
| 신속한 사격 | Rapid Shot | 공격 탄약 투사체 화염 | CROSSBOW_VOLLEY | 쇠뇌 연사 | CROSSBOW |  |
| 선대의 함성 | Ancestral Cry | 함성 공격 버프 효과 범위 근접 | CRY | 함성 | NONE |  |
| 지옥불 함성 | Infernal Cry | 함성 효과 범위 발동 화염 지속시간 | CRY | 함성 | NONE |  |
| 시체 폭발 | Detonate Dead | 주문 효과 범위 물리 화염 기폭 장치 | ELEMENT_BURST | 폭발 | STAFF |  |
| 시체 불덩이 | Volatile Dead | 주문 효과 범위 화염 반복 가능 | ELEMENT_BURST | 폭발 | STAFF |  |
| 화염파 | Flameblast | 주문 효과 범위 화염 집중 유지 폭발 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 서리불꽃 폭발 | Frostflame Nova | 주문 효과 범위 냉기 화염 폭발 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 대장간 망치 | Forge Hammer | 공격 효과 범위 근접 강타 화염 | FISSURE | 대지 균열 | MACE |  |
| 화산 균열 | Volcanic Fissure | 공격 효과 범위 근접 강타 지속형 | FISSURE | 대지 균열 | MACE |  |
| 집속 유탄 | Cluster Grenade | 공격 효과 범위 투사체 유탄 화염 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 폭발성 혼합물 | Explosive Concoction | 공격 효과 범위 투사체 화염 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 폭발 유탄 | Explosive Grenade | 공격 효과 범위 투사체 유탄 화염 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 폭발성 사격 | Explosive Shot | 공격 효과 범위 탄약 투사체 화염 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 가스 유탄 | Gas Grenade | 공격 효과 범위 투사체 유탄 화염 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 화염 벽 | Flame Wall | 주문 효과 범위 화염 지속시간 반복 가능 | GROUND_DOT | 화염 벽 | STAFF |  |
| 살아있는 폭탄 | Living Bomb | 주문 효과 범위 화염 지속시간 잔류물 | GROUND_DOT | 화염 벽 | STAFF |  |
| 화산 | Volcano | 주문 효과 범위 투사체 지속형 화염 | GROUND_DOT | 화염 벽 | STAFF |  |
| 격노의 유령 | Raging Spirits | 버프 소환수 유지형 화염 지속시간 | MINION | 소환 | STAFF | raging spirits |
| 불타는 검 루잔 | Ruzhan, the Blazing Sword | 소환수 유지형 명령 화염 | MINION | 소환 | SWORD | ruzhan |
| 해골 방화범 | Skeletal Arsonist | 소환수 유지형 화염 기폭 장치 | MINION | 소환 | STAFF | skeletal arsonist |
| 지옥불 사냥개 소환 | Summon Infernal Hound | 1.0 소환수 반려수 유지형 화염 명령 | MINION | 소환 | STAFF | infernal hound |
| 기름 유탄 | Oil Grenade | 공격 효과 범위 투사체 유탄 화염 | OIL_GRENADE | 기름 유탄 | CROSSBOW |  |
| 원소 표현 | Elemental Expression | 주문 효과 범위 투사체 발동 번개 | PROJECTILE | 주문 투사체 | STAFF |  |
| 불씨 일제 사격 | Ember Fusillade | 주문 효과 범위 투사체 화염 지속시간 | PROJECTILE | 주문 투사체 | STAFF |  |
| 화염구 | Fireball | 주문 효과 범위 투사체 화염 반복 가능 | PROJECTILE | 주문 투사체 | STAFF |  |
| 화염 화살 | Firebolt | 주문 효과 범위 투사체 화염 반복 가능 | PROJECTILE | 주문 투사체 | STAFF |  |
| 녹아내린 폭발 | Molten Blast | 공격 효과 범위 투사체 화염 | PROJECTILE | 주문 투사체 | MACE |  |
| 녹아내린 소나기 | Molten Shower | 공격 효과 범위 투사체 발동 화염 | PROJECTILE | 주문 투사체 | STAFF |  |
| 원소 융합 | Elemental Conflux | 버프 유지형 번개 냉기 화염 | SELF_BUFF | 버프 | NONE |  |
| 명중 시 화염 주문 | Fire Spell on Hit | 버프 유지형 발동 화염 메타 | SELF_BUFF | 버프 | NONE |  |
| 쌍둥이 쇄도 | Gemini Surge | 공격 효과 범위 발동 냉기 화염 | SELF_BUFF | 버프 | NONE |  |
| 재의 전령 | Herald of Ash | 버프 유지형 효과 범위 화염 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 균열 속으로 | Into the Breach | 버프 유지형 잔류물 | SELF_BUFF | 버프 | NONE |  |
| 마그마 장벽 | Magma Barrier | 버프 공격 유지형 효과 범위 근접 | SELF_BUFF | 버프 | SHIELD |  |
| 힘의 정점 | Pinnacle of Power | 주문 버프 번개 냉기 화염 | SELF_BUFF | 버프 | NONE |  |
| 화염술의 맹약 | Pyromantic Pact | 1.0 유지형 화염 | SELF_BUFF | 버프 | NONE |  |
| 원소 착취 | Siphon Elements | 버프 유지형 번개 냉기 화염 | SELF_BUFF | 버프 | NONE |  |
| 삼위일체 | Trinity | 버프 유지형 번개 냉기 화염 | SELF_BUFF | 버프 | NONE |  |
| 족쇄 풀린 화신 | Unbound Avatar | 버프 번개 냉기 화염 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 걸어다니는 대재난 | Walking Calamity | 공격 형태 변환 버프 곰 효과 범위 | SELF_BUFF | 버프 | NONE |  |
| 화염 폭풍 | Firestorm | 주문 효과 범위 지속형 화염 지속시간 | SKY_STRIKE | 혜성 | STAFF |  |
| 용광로 | Molten Forge | 1.0 효과 범위 강타 발동 지속형 지속시간 | SKY_STRIKE | 혜성 | STAFF |  |
| 폭발 창 | Explosive Spear | 공격 효과 범위 투사체 화염 지속시간 | SPEAR_THROW | 창 던지기 | SPEAR |  |
| 솔라리스의 창 | Spear of Solaris | 공격 효과 범위 투사체 지속형 화염 | SPEAR_THROW | 창 던지기 | SPEAR |  |
| 태양의 보주 | Solar Orb | 주문 효과 범위 지속형 화염 지속시간 | SPELL_ORB | 보주 | STAFF |  |
| 완벽한 타격 | Perfect Strike | 공격 효과 범위 근접 타격 화염 | STRIKE | 기본 공격 | SWORD |  |
| 박격포 대포 | Mortar Cannon | 토템 유탄 지속시간 메타 | TOTEM | 주문 토템 | NONE |  |
| 화염 덫 | Fire Trap | 1.0 효과 범위 덫 발동 화염 기폭 장치 위해 요소 | TRAP | 덫 | NONE |  |
| 화염 숨결 | Flame Breath | 공격 형태 변환 와이번 효과 범위 지속형 | WYVERN | 와이번 숨결 | NONE |  |
| 몰려오는 마그마 | Rolling Magma | 공격 형태 변환 와이번 효과 범위 투사체 | WYVERN | 와이번 숨결 | NONE |  |

## 냉기 (60)

| 스킬 | 영문 | 태그 | 형태 | 모션 | 무기 | 소환수 |
|---|---|---|---|---|---|---|
| 얼음의 심장 | Heart of Ice | 주문 버프 유지형 오라 냉기 | AURA | 오라 | NONE |  |
| 얼음의 순수함 | Purity of Ice | 버프 유지형 오라 냉기 | AURA | 오라 | NONE |  |
| 저격 | Snipe | 공격 효과 범위 투사체 냉기 집중 유지 | BOW | 기본 공격 | BOW |  |
| 나비라의 파열 | Navira's Fracturing | 명령 효과 범위 냉기 | COMMAND | 명령 | STAFF |  |
| 나비라의 오아시스 | Navira's Oasis | 명령 효과 범위 지속시간 | COMMAND | 명령 | STAFF |  |
| 빙하 볼트 | Glacial Bolt | 공격 효과 범위 탄약 투사체 냉기 | CROSSBOW | 기본 공격 | CROSSBOW |  |
| 파편 탄환 | Fragmentation Rounds | 공격 효과 범위 탄약 투사체 청산 | CROSSBOW_VOLLEY | 쇠뇌 연사 | CROSSBOW |  |
| 우박폭풍 탄환 | Hailstorm Rounds | 공격 효과 범위 탄약 투사체 지속형 | CROSSBOW_VOLLEY | 쇠뇌 연사 | CROSSBOW |  |
| 얼음 파편 | Ice Shards | 공격 효과 범위 탄약 투사체 지속형 | CROSSBOW_VOLLEY | 쇠뇌 연사 | CROSSBOW |  |
| 영구 결빙 볼트 | Permafrost Bolts | 공격 효과 범위 탄약 투사체 냉기 | CROSSBOW_VOLLEY | 쇠뇌 연사 | CROSSBOW |  |
| 진혼곡 | Requiem | 공격 효과 범위 탄약 투사체 냉기 | CROSSBOW_VOLLEY | 쇠뇌 연사 | CROSSBOW |  |
| 한기의 울부짖음 | Arctic Howl | 함성 형태 변환 버프 늑대인간 효과 범위 | CRY | 함성 | NONE |  |
| 달의 축복 | Lunar Blessing | 함성 공격 형태 변환 버프 늑대인간 | CRY | 함성 | NONE |  |
| 격파 장법 | Shattering Palm | 공격 효과 범위 근접 타격 발동 | DASH_STRIKE | 살상 장법 | NONE |  |
| 돌발 | Snap | 주문 효과 범위 번개 냉기 화염 | ELEMENT_BURST | 폭발 | STAFF |  |
| 원통한 망자 | Bitter Dead | 주문 효과 범위 냉기 반복 가능 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 원소 작렬 | Elemental Sundering | 공격 효과 범위 근접 번개 냉기 | ELEMENT_NOVA | 폭발 파동 | SPEAR |  |
| 얼음 폭발 | Ice Nova | 주문 효과 범위 냉기 지속시간 폭발 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 취약성의 순간 | Moment of Vulnerability | 주문 효과 범위 폭발 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 시간 동결 | Time Freeze | 주문 효과 범위 지속시간 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 서리 폭탄 | Frost Bomb | 주문 효과 범위 냉기 지속시간 보주 | FROST_BOMB | 서리 폭탄 | STAFF |  |
| 산산조각의 혼합물 | Shattering Concoction | 공격 효과 범위 투사체 냉기 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 빙하 폭포 | Glacial Cascade | 공격 효과 범위 근접 냉기 청산 | GROUND_DOT | 화염 벽 | QUARTERSTAFF |  |
| 서리 방벽 | Frost Wall | 주문 효과 범위 냉기 지속시간 | GROUND_RUNE | 부적 | STAFF |  |
| 탈출 사격 | Escape Shot | 공격 효과 범위 투사체 발동 냉기 | ICE_SHOT | 얼음 화살 | BOW |  |
| 얼음 화살 | Ice Shot | 공격 투사체 냉기 반복 가능 | ICE_SHOT | 얼음 화살 | BOW |  |
| 얼어붙은 궤적 | Frozen Locus | 공격 효과 범위 근접 냉기 지속시간 | LEAP_SLAM | 도약 강타 | QUARTERSTAFF |  |
| 동결의 징표 | Freezing Mark | 징표 버프 냉기 지속시간 | MARK | 징표 | NONE |  |
| 최후의 신기루 나비라 | Navira, the Last Mirage | 소환수 유지형 명령 냉기 | MINION | 소환 | STAFF | navira |
| 해골 서리 마법사 | Skeletal Frost Mage | 소환수 유지형 냉기 | MINION | 소환 | STAFF | skeletal frost mage |
| 수호결속 소환수 | Wardbound Minions | 주문 소환수 지속시간 반복 가능 | MINION | 소환 | STAFF | wardbound caster |
| 얼음 타격 | Ice Strike | 공격 효과 범위 근접 타격 냉기 | MULTI_STRIKE | 연속 찌르기 | QUARTERSTAFF |  |
| 발기기 | Shred | 공격 형태 변환 늑대인간 효과 범위 근접 | MULTI_STRIKE | 연속 찌르기 | CLAW |  |
| 동결의 파편 | Freezing Shards | 주문 투사체 냉기 반복 가능 | PROJECTILE | 주문 투사체 | STAFF |  |
| 서리 화살침 | Frost Darts | 주문 효과 범위 투사체 냉기 청산 | PROJECTILE | 주문 투사체 | STAFF |  |
| 서리 구체 | Frostbolt | 주문 효과 범위 투사체 냉기 반복 가능 | PROJECTILE | 주문 투사체 | STAFF |  |
| 한기의 방어구 | Arctic Armour | 버프 주문 유지형 지속형 냉기 | SELF_BUFF | 버프 | NONE |  |
| 원소 상태 이상 시 시전 | Cast on Elemental Ailment | 버프 유지형 발동 번개 냉기 | SELF_BUFF | 버프 | NONE |  |
| 전투 격분 | Combat Frenzy | 버프 유지형 | SELF_BUFF | 버프 | NONE |  |
| 원소 기원 | Elemental Invocation | 버프 유지형 발동 번개 냉기 | SELF_BUFF | 버프 | NONE |  |
| 원소 쇄도 | Elemental Surge | 공격 효과 범위 발동 번개 냉기 | SELF_BUFF | 버프 | NONE |  |
| 얼음의 전령 | Herald of Ice | 버프 공격 유지형 효과 범위 냉기 | SELF_BUFF | 버프 | NONE |  |
| 얼음촉 화살 | Ice-Tipped Arrows | 주문 공격 버프 효과 범위 투사체 | SELF_BUFF | 버프 | SPEAR |  |
| 심야의 북극성 | Midnight Zenith | 버프 유지형 효과 범위 냉기 지속시간 | SELF_BUFF | 버프 | NONE |  |
| 파편 청소부 | Shard Scavenger | 버프 유지형 물리 번개 냉기 | SELF_BUFF | 버프 | NONE |  |
| 마술의 수호 | Sorcery Ward | 주문 버프 유지형 번개 냉기 | SELF_BUFF | 버프 | NONE |  |
| 솟구치는 심야 | Soaring Midnight | 공격 효과 범위 근접 강타 투사체 | SHIELD_THROW | 창 던지기 | SHIELD |  |
| 혜성 | Comet | 주문 효과 범위 냉기 반복 가능 | SKY_STRIKE | 혜성 | STAFF |  |
| 과거의 조각 | Fragments Of The Past | 공격 효과 범위 투사체 발동 지속형 | SKY_STRIKE | 혜성 | STAFF |  |
| 으스스한 기둥 | Grim Pillars | 주문 효과 범위 냉기 지속시간 폭발 | SKY_STRIKE | 혜성 | STAFF |  |
| 얼음태풍 | Icestorm | 주문 효과 범위 지속형 냉기 지속시간 | SKY_STRIKE | 혜성 | STAFF |  |
| 하늘 붕괴 | Skyfall | 주문 소환수 효과 범위 물리 냉기 | SKY_STRIKE | 혜성 | STAFF |  |
| 빙하 창 | Glacial Lance | 공격 효과 범위 투사체 냉기 지속시간 | SPEAR_THROW | 창 던지기 | SPEAR |  |
| 겨울의 눈 | Eye of Winter | 주문 투사체 냉기 | SPELL_ORB | 보주 | STAFF |  |
| 서리의 송곳니 | Fangs of Frost | 공격 효과 범위 근접 타격 냉기 | STAB | 연속 찌르기 | DAGGER |  |
| 동결 덫 | Freezing Trap | 1.0 효과 범위 덫 투사체 발동 냉기 위해 요소 | TRAP | 덫 | NONE |  |
| 얼어붙는 포화 | Freezing Salvo | 공격 효과 범위 투사체 냉기 반복 가능 | VOLLEY | 연발 사격 | BOW |  |
| 서리의 파도 | Wave of Frost | 공격 효과 범위 근접 냉기 | WIND | 바람 칼날 | QUARTERSTAFF |  |
| 십자 베기 | Cross Slash | 공격 형태 변환 늑대인간 효과 범위 근접 | WOLF | 휩쓸기 | CLAW |  |
| 달의 공격 | Lunar Assault | 공격 형태 변환 늑대인간 효과 범위 근접 | WOLF | 휩쓸기 | CLAW |  |

## 번개 (54)

| 스킬 | 영문 | 태그 | 형태 | 모션 | 무기 | 소환수 |
|---|---|---|---|---|---|---|
| 노호 | Fulmination | 버프 유지형 오라 번개 | AURA | 오라 | NONE |  |
| 충격장 | Galvanic Field | 버프 주문 효과 범위 지속형 번개 | AURA | 오라 | NONE |  |
| 번개의 순수함 | Purity of Lightning | 버프 유지형 오라 번개 | AURA | 오라 | NONE |  |
| 연쇄 번개 | Arc | 주문 투사체 번개 연쇄 반복 가능 | CHAIN | 연쇄 번개 | STAFF |  |
| 감전연쇄 화살 | Shockchain Arrow | 공격 효과 범위 투사체 번개 연쇄 | CHAIN | 연쇄 번개 | BOW |  |
| 분리 | Rend | 공격 형태 변환 와이번 효과 범위 근접 | CLEAVE | 휩쓸기 | CLAW |  |
| 충격 파편 | Galvanic Shards | 공격 탄약 투사체 번개 연쇄 | CROSSBOW_VOLLEY | 쇠뇌 연사 | CROSSBOW |  |
| 감전 파열 탄환 | Shockburst Rounds | 공격 효과 범위 탄약 투사체 번개 | CROSSBOW_VOLLEY | 쇠뇌 연사 | CROSSBOW |  |
| 태풍 파열 볼트 | Stormblast Bolts | 공격 효과 범위 탄약 투사체 번개 | CROSSBOW_VOLLEY | 쇠뇌 연사 | CROSSBOW |  |
| 착취 타격 | Siphoning Strike | 공격 효과 범위 근접 타격 번개 | DASH_STRIKE | 살상 장법 | QUARTERSTAFF |  |
| 칼날 도관 | Blade Conduit | 1.0 효과 범위 번개 지속시간 폭발 | ELEMENT_BURST | 폭발 | SWORD |  |
| 피폐의 폭발 | Enervating Nova | 주문 효과 범위 번개 지속시간 폭발 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 번개 도관 | Lightning Conduit | 주문 효과 범위 번개 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 발라코의 책임 | Valako's Charge | 주문 효과 범위 발동 번개 연쇄 | ELEMENT_NOVA | 폭발 파동 | STAFF |  |
| 대지 가르기 | Earthrend | 1.0 효과 범위 근접 발동 지속형 지속시간 | FISSURE | 대지 균열 | SWORD |  |
| 전격의 혼합물 | Fulminating Concoction | 공격 효과 범위 투사체 번개 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 전도성 유탄 | Voltaic Grenade | 공격 효과 범위 투사체 유탄 번개 | GRENADE | 폭발 유탄 | CROSSBOW |  |
| 마나 폭풍 | Mana Tempest | 주문 버프 번개 폭풍 | GROUND_DOT | 화염 벽 | STAFF |  |
| 피뢰침 | Lightning Rod | 공격 효과 범위 투사체 지속형 번개 | GROUND_RUNE | 부적 | BOW |  |
| 전도성 방어막 | Voltaic Barrier | 공격 효과 범위 발동 번개 연쇄 | GROUND_RUNE | 부적 | STAFF |  |
| 떨어지는 천둥 | Falling Thunder | 공격 효과 범위 근접 강타 투사체 | LEAP_SLAM | 도약 강타 | QUARTERSTAFF |  |
| 천둥 같은 도약 | Thunderous Leap | 공격 효과 범위 근접 강타 번개 | LEAP_SLAM | 도약 강타 | SPEAR |  |
| 혈기 쇄도 | Vivid Stampede | 공격 효과 범위 발동 번개 지속시간 | LEAP_SLAM | 도약 강타 | SWORD |  |
| 전기 처형의 화살 | Electrocuting Arrow | 공격 효과 범위 투사체 번개 지속시간 | LIGHTNING_ARROW | 번개 화살 | BOW |  |
| 번개 화살 | Lightning Arrow | 공격 효과 범위 투사체 번개 연쇄 | LIGHTNING_ARROW | 번개 화살 | BOW |  |
| 전도성 룬 | Conductive Runes | 공격 효과 범위 번개 지속시간 위해 요소 | LIGHTNING_STRIKE | 낙뢰 | SWORD |  |
| 낙뢰 | Lightning Bolt | 주문 효과 범위 번개 반복 가능 | LIGHTNING_STRIKE | 낙뢰 | STAFF |  |
| 번개 차원 이동 | Lightning Warp | 주문 효과 범위 번개 지속시간 잔류물 | LIGHTNING_STRIKE | 낙뢰 | STAFF |  |
| 자성 포화 | Magnetic Salvo | 공격 효과 범위 투사체 번개 | LIGHTNING_STRIKE | 낙뢰 | BOW |  |
| 플라스마 폭발 | Plasma Blast | 공격 효과 범위 탄약 투사체 번개 | LIGHTNING_STRIKE | 낙뢰 | CROSSBOW |  |
| 폭풍 소환사 화살 | Stormcaller Arrow | 공격 효과 범위 투사체 번개 지속시간 | LIGHTNING_STRIKE | 낙뢰 | BOW |  |
| 전도성 징표 | Voltaic Mark | 징표 버프 번개 지속시간 | MARK | 징표 | NONE |  |
| 아즈메리 무리 | Azmerian Swarms | 버프 소환수 유지형 물리 번개 | MINION | 소환 | STAFF | azmerian swarms |
| 해골 폭풍 마법사 | Skeletal Storm Mage | 소환수 유지형 번개 | MINION | 소환 | STAFF | skeletal storm mage |
| 폭풍의 질풍 | Tempest Flurry | 공격 효과 범위 근접 타격 번개 | MULTI_STRIKE | 연속 찌르기 | QUARTERSTAFF |  |
| 기름 포화 | Oil Barrage | 공격 형태 변환 와이번 효과 범위 투사체 | OIL | 기름 포화 | NONE |  |
| 대마법사 | Archmage | 버프 유지형 번개 | SELF_BUFF | 버프 | NONE |  |
| 천둥의 전령 | Herald of Thunder | 버프 공격 유지형 효과 범위 번개 | SELF_BUFF | 버프 | NONE |  |
| 천둥신의 진노 | Thundergod's Wrath | 버프 유지형 발동 번개 메타 | SELF_BUFF | 버프 | NONE |  |
| 종말 | Apocalypse | 버프 주문 효과 범위 발동 번개 | SKY_STRIKE | 혜성 | STAFF |  |
| 원소 폭풍 | Elemental Storm | 주문 효과 범위 발동 번개 냉기 | SKY_STRIKE | 혜성 | STAFF |  |
| 뇌우 | Thunderstorm | 주문 효과 범위 지속형 번개 지속시간 | SKY_STRIKE | 혜성 | STAFF |  |
| 전기불꽃 | Spark | 주문 투사체 번개 지속시간 반복 가능 | SPARK | 전기불꽃 | STAFF |  |
| 번개 창 | Lightning Spear | 공격 효과 범위 투사체 번개 반복 가능 | SPEAR_THROW | 창 던지기 | SPEAR |  |
| 폭풍의 창 | Storm Lance | 공격 효과 범위 투사체 지속형 번개 | SPEAR_THROW | 창 던지기 | SPEAR |  |
| 구형 번개 | Ball Lightning | 주문 효과 범위 투사체 지속형 번개 | SPELL_ORB | 보주 | STAFF |  |
| 폭풍 보주 | Orb of Storms | 주문 효과 범위 지속형 번개 지속시간 | SPELL_ORB | 보주 | STAFF |  |
| 원시 타격 | Primal Strikes | 공격 효과 범위 근접 타격 번개 | STAB | 연속 찌르기 | SPEAR |  |
| 충전 지팡이 | Charged Staff | 주문 공격 버프 효과 범위 번개 | STAFF_SPIN | 육척봉 회전 | QUARTERSTAFF |  |
| 몰려드는 폭풍 | Gathering Storm | 공격 효과 범위 근접 번개 지속시간 | STAFF_SPIN | 육척봉 회전 | QUARTERSTAFF |  |
| 감전 덫 | Electrocution Trap | 1.0 효과 범위 덫 발동 번개 위해 요소 | TRAP | 덫 | NONE |  |
| 치직대는 손바닥 | Crackling Palm | 버프 공격 유지형 효과 범위 번개 | UNARMED | 연타 | NONE |  |
| 전하 참격 | Charged Slash | 1.0 효과 범위 근접 타격 투사체 번개 | WIND | 바람 칼날 | SWORD |  |
| 폭풍 파도 | Storm Wave | 공격 효과 범위 근접 번개 | WIND | 바람 칼날 | QUARTERSTAFF |  |

## 카오스 (40)

| 스킬 | 영문 | 태그 | 형태 | 모션 | 무기 | 소환수 |
|---|---|---|---|---|---|---|
| 부정함 | Impurity | 버프 유지형 오라 카오스 | AURA | 오라 | NONE |  |
| 독성 운반자 | Plague Bearer | 버프 유지형 효과 범위 물리 카오스 | AURA | 오라 | NONE |  |
| 고사시키는 존재 | Withering Presence | 버프 유지형 오라 카오스 지속시간 | AURA | 오라 | NONE |  |
| 영혼 적출 | Soul Extraction | 1.0 효과 범위 지속형 카오스 지속시간 집중 유지 | BEAM | 집중 광선 | STAFF |  |
| 위축 | Wither | 주문 효과 범위 카오스 지속시간 집중 유지 | BEAM | 집중 광선 | STAFF |  |
| 카오스 화살 | Chaos Bolt | 주문 투사체 카오스 반복 가능 | CHAOS_BOLT | 카오스 투사체 | STAFF |  |
| 똬리를 트는 볼트 | Coiling Bolts | 주문 투사체 카오스 반복 가능 | CHAOS_BOLT | 카오스 투사체 | STAFF |  |
| 정수 흡수 | Essence Drain | 주문 투사체 카오스 지속시간 반복 가능 | CHAOS_BOLT | 카오스 투사체 | STAFF |  |
| 영혼 분리 | Soulrend | 주문 투사체 카오스 지속시간 반복 가능 | CHAOS_BOLT | 카오스 투사체 | STAFF |  |
| 전염 | Contagion | 주문 효과 범위 카오스 지속시간 반복 가능 | CHAOS_SPREAD | 전염 | STAFF |  |
| 절망 | Despair | 주문 효과 범위 카오스 지속시간 저주 | CURSE | 저주 | NONE |  |
| 원소 약화 | Elemental Weakness | 주문 효과 범위 번개 냉기 화염 | CURSE | 저주 | NONE |  |
| 쇠약화 | Enfeeble | 주문 효과 범위 지속시간 저주 반복 가능 | CURSE | 저주 | NONE |  |
| 시간의 사슬 | Temporal Chains | 주문 효과 범위 지속시간 저주 반복 가능 | CURSE | 저주 | NONE |  |
| 망자의 속삭임 | Whispers of the Damned | 1.0 효과 범위 카오스 지속시간 확산 | CURSE | 저주 | NONE |  |
| 차율라의 손 | Hand of Chayula | 공격 효과 범위 근접 타격 카오스 | DASH_STRIKE | 살상 장법 | NONE |  |
| 어둠의 서약 | Dark Pact | 주문 소환수 효과 범위 카오스 폭발 | ELEMENT_BURST | 폭발 | STAFF |  |
| 부정한 의식 | Profane Ritual | 주문 효과 범위 카오스 지속시간 반복 가능 | GROUND_RUNE | 부적 | STAFF |  |
| 사술 폭발 | Hexblast | 주문 효과 범위 카오스 청산 반복 가능 | HEX_BLAST | 사술 폭발 | STAFF |  |
| 영체 단검 | Ethereal Knives | 1.0 투사체 물리 카오스 | KNIVES | 영체 단검 | DAGGER |  |
| 맹독 일제 사격 | Pestilent Volley | 1.0 효과 범위 투사체 카오스 지속시간 마무리 | KNIVES | 영체 단검 | DAGGER |  |
| 터지는 늪 두꺼비 | Bursting Fen Toad | 공격 효과 범위 발동 물리 카오스 | MINION | 소환 | STAFF | witchtoad |
| 연무의 큰까마귀 | Mist Raven | 소환수 반려수 유지형 물리 카오스 | MINION | 소환 | STAFF | mist raven |
| 굶주린 무리 | Ravenous Swarm | 버프 소환수 유지형 물리 카오스 | MINION | 소환 | STAFF | ravenous swarm |
| 해골 저격수 | Skeletal Sniper | 소환수 유지형 물리 화염 카오스 | MINION | 소환 | STAFF | skeletal sniper |
| 고조되는 음모 | Spiraling Conspiracy | 소환수 유지형 효과 범위 물리 카오스 | MINION | 소환 | STAFF | mist raven swarm |
| 부패 | Decompose | 주문 효과 범위 화염 카오스 지속시간 | POISON_CLOUD | 독구름 | BOW |  |
| 맹독성 영역 | Toxic Domain | 버프 공격 효과 범위 물리 카오스 | POISON_CLOUD | 독구름 | BOW |  |
| 가스 화살 | Gas Arrow | 공격 효과 범위 투사체 화염 카오스 | POISON_SHOT | 맹독 사격 | BOW |  |
| 독 폭발 화살 | Poisonburst Arrow | 공격 효과 범위 투사체 카오스 지속시간 | POISON_SHOT | 맹독 사격 | BOW |  |
| 맹독성 종양 | Toxic Growth | 공격 효과 범위 투사체 카오스 반복 가능 | POISON_SHOT | 맹독 사격 | BOW |  |
| 덩굴 화살 | Vine Arrow | 공격 효과 범위 투사체 카오스 지속시간 | POISON_SHOT | 맹독 사격 | BOW |  |
| 혼돈의 쇄도 | Chaotic Surge | 공격 효과 범위 발동 카오스 | SELF_BUFF | 버프 | NONE |  |
| 역병의 전령 | Herald of Plague | 버프 유지형 카오스 전령 | SELF_BUFF | 버프 | NONE |  |
| 파괴의 주문 | Mantra of Destruction | 버프 카오스 지속시간 조건부 | SELF_BUFF | 버프 | QUARTERSTAFF |  |
| 독사 강타 | Viper Strike | 1.0 효과 범위 근접 타격 발동 카오스 | STAB | 연속 찌르기 | DAGGER |  |
| 어둠의 제웅 | Dark Effigy | 토템 주문 효과 범위 투사체 카오스 | TOTEM | 주문 토템 | NONE |  |
| 다트 덫 | Dart Traps | 1.0 발동 투사체 위해 요소 | TRAP | 덫 | NONE |  |
| 공허 덫 | Null Trap | 1.0 효과 범위 덫 발동 카오스 지속시간 위해 요소 | TRAP | 덫 | NONE |  |
| 맹독 덫 | Poison Trap | 1.0 효과 범위 덫 발동 화염 카오스 기폭 장치 위해 요소 | TRAP | 덫 | NONE |  |
