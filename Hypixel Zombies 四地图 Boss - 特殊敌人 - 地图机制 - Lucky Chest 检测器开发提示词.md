# Hypixel Zombies 完整地图机制、Boss、特殊敌人与 HUD 检测数据库

## 数据库总原则

这是 Minecraft 1.8.9 Forge 客户端模组。

以下数据库用于：

```text
地图识别
Round 识别
Boss 识别
Mini-Boss 识别
特殊敌人识别
危险敌人识别
实体位置追踪
地图机制检测
Lucky Chest 检测
特殊武器检测
Power-Up 检测
Perk 检测
特殊事件检测
HUD Indicator 数据生成
```

数据来源必须区分：

```text
CONFIRMED
VERIFIED
PROBABLE
UNVERIFIED
UNKNOWN
```

如果不同 Wiki、论坛、旧攻略的内容冲突，不允许自行编造。

---

# 1. Zombies 总体机制

Zombies 是 4 人合作波次生存模式。

玩家：

```text
Starter Pistol
+
Knife
```

开局。

通过：

```text
击杀敌人
+
修复 Window
```

获得 Gold。

Gold 用于：

```text
开门
购买武器
购买护甲
购买 Perk
购买特殊机器
使用 Team Machine
Lucky Chest
地图特殊机关
```

玩家死亡状态：

```text
Alive
↓
Downed
↓
Revived
```

如果未及时复活，则：

```text
Downed
↓
Dead
```

所有玩家同时死亡：

```text
GAME OVER
```

不同地图的胜利条件不同。

Dead End / Bad Blood：

```text
Round 30
```

Alien Arcadium：

```text
Round 105
```

Prison：

```text
Round 30
```

或者完成：

```text
Helicopter Escape
```

---

# 2. 四张地图

必须支持：

```java
enum ZombiesMap {

    UNKNOWN,

    DEAD_END,

    BAD_BLOOD,

    ALIEN_ARCADIUM,

    PRISON
}
```

地图特色：

```text
DEAD_END
=
原始城市高楼地图
30 rounds
经典 Zombies 机制
Lucky Chest 随机刷新区域
```

```text
BAD_BLOOD
=
豪宅 / Herobrine 主题
30 rounds
Mini-Boss 较多
特殊房间机制
```

```text
ALIEN_ARCADIUM
=
外星游乐园
105 rounds
长流程
独占武器
独占技能
后期高危敌人
World Ender
```

```text
PRISON
=
监狱主题
30 rounds + Escape
Key Pass
Buildable
Teleport
Helicopter
Blackhole Gun
特殊区域机制
```

---

# 3. Dead End

## 地图特色

Dead End 是原始 Zombies 地图。

核心特征：

```text
城市高楼
多个建筑区域
窗口防守
Power Station
Lucky Chest
Garden
Rooftop
Team Machine
```

最大回合：

```text
30
```

---

# 4. Dead End 房间 / 区域

至少建立：

```text
Spawn
Office
Hotel
Gallery
Apartments
Power Station
Garden
Rooftop
```

以及运行时从实际地图结构发现的其他房间。

房间数据库：

```java
class MapRoom {

    String id;

    String displayName;

    AxisAlignedBB bounds;

    boolean unlocked;

    List<Vec3> specialPoints;

    List<Vec3> machinePoints;

    List<Vec3> luckyChestPoints;
}
```

---

# 5. Dead End 敌人

必须识别：

```text
Normal Zombie
Empowered Zombie
Pig Zombie
Magma Zombie
Li'l Bombie
Fire Zombie
Zombie Wolf
Blaze
Skeleton / Skelefish Variant
Guardian Zombie
Ender Zombie
```

主要公开资料记录：

* Empowered Zombie 更快、更强。
* Pig Zombie 对火焰效果免疫。
* Magma Zombie 死亡后会产生 3 个 Magma Cube。
* Li'l Bombie 死亡会爆炸。
* Fire Zombie 能使玩家着火。
* Zombie Wolf 移动很快，并且可以较快突破窗口。
* Guardian Zombie 使用远程 Guardian Laser。
* Ender Zombie 高速、免击退，死亡可产生 Endermite。

---

# 6. Dead End 敌人分类

```text
Normal Zombie
NORMAL_ENEMY
LOW
```

```text
Empowered Zombie
SPECIAL_ENEMY
MEDIUM
```

```text
Pig Zombie
SPECIAL_ENEMY
MEDIUM
FIRE_IMMUNE
```

```text
Magma Zombie
SPECIAL_ENEMY
MEDIUM
SPLIT_ON_DEATH
```

```text
Li'l Bombie
EXPLOSIVE_ENEMY
HIGH
EXPLODES_ON_DEATH
```

```text
Fire Zombie
SPECIAL_ENEMY
HIGH
FIRE_ATTACK
```

```text
Zombie Wolf
FAST_ENEMY
HIGH
```

```text
Blaze
RANGED_ENEMY
HIGH
```

```text
Skelefish / Skeleton Variant
RANGED_ENEMY
HIGH
```

```text
Guardian Zombie
RANGED_ENEMY
CRITICAL
LASER
```

```text
Ender Zombie
CRITICAL_ENEMY
CRITICAL
FAST
KNOCKBACK_IMMUNE
```

---

# 7. Dead End Boss

Boss：

```text
Bombie
Inferno
Broodmother
```

对应：

```text
Round 10
Round 20
Round 30
```

---

## Bombie

```text
Classification:
BOSS
```

特殊：

```text
Periodic Explosion
Lil' Bombie Spawn
Knockback Immune
```

检测需要：

```text
Boss Entity
Boss Position
Boss HP
BossBar / Health Indicator
Round
Spawn Time
Spawn Position
Nearby Lil' Bombie
```

---

## Inferno

```text
Classification:
BOSS
```

特殊：

```text
Fire Attack
Fireball
Fire Trail
Knockback Immune
```

HUD 建议输出：

```text
Boss Position
Boss HP
Distance
Fire State
Threat = BOSS
```

---

## Broodmother

```text
Classification:
FINAL_BOSS
```

特殊：

```text
Laser Attack
Final Boss
```

必须优先检测。

---

# 8. Dead End Machines

必须识别：

```text
Ultimate Machine
Flame Bullets
Frozen Bullets
Speed
Fast Revive
Quick Fire / Fast-Fire
Extra Health
Extra Weapon
Team Machine
Power Switch
```

公开地图资料记录了这些机器及其区域，例如 Garden 的 Ultimate Weapon、Hotel 的 Flame/Frozen Bullets、Gallery 的 Speed、Spawn 的 Fast Revive、Apartments 的 Fast-Fire、Rooftop 的 Extra Health 和 Team Machine。

---

# 9. Dead End Machine State

每个机器：

```java
class MachineState {

    String id;

    Vec3 position;

    boolean available;

    boolean unlocked;

    boolean purchased;

    boolean activated;

    int price;
}
```

---

# 10. Dead End Lucky Chest

Lucky Chest 刷新地点不是固定一个点。

候选区域：

```text
Office
Gallery
Power Station
Apartments
Hotel
```

建立：

```java
enum DeadEndLuckyChestLocation {

    OFFICE,

    GALLERY,

    POWER_STATION,

    APARTMENTS,

    HOTEL
}
```

必须建立：

```java
LuckyChestSpawnPoint
```

包含：

```text
id
map
room
x
y
z
source
confidence
```

**绝对禁止编造坐标。**

如果没有实测坐标：

```text
UNKNOWN
```

---

# 11. Dead End 特殊事件

需要检测：

```text
Round 10 Bombie
Round 15 Blazes
Round 20 Inferno
Round 22+ Guardian / late enemies
Round 23+ Ender Zombie
Round 30 Broodmother
```

另外：

```text
Li'l Bombie Spawn
Magma Cube Split
Endermite Spawn
Guardian Laser
```

这些可以作为：

```text
SpecialEvent
```

---

# 12. Bad Blood

地图特色：

```text
Herobrine Mansion
Courtyard
Crypt
Dungeon
Library
Balcony
Great Hall
Graveyard
Power Switch
Multiple Mini-Boss
```

最大回合：

```text
30
```

Bad Blood 最大特色之一是特殊 Mini-Boss 体系。

---

# 13. Bad Blood 房间

至少：

```text
Courtyard
Mansion
Crypt
Dungeon
Library
Balcony
Great Hall
Graveyard
```

这些区域对应不同武器、机关和特殊敌人。

公开资料还记录：

* Mansion 打开后开始下雨。
* Crypt / Dungeon 有 Cave Spider。
* Library 有两个 Mini-Boss。
* Balcony 有 Power Lever。
* Great Hall 在 Round 20 开放。
* Graveyard 有 Ultimate Machine。

---

# 14. Bad Blood 敌人

至少：

```text
Normal Zombie
Zombie Pigman
Zombie Wolf
Slime Zombie
Slime
Witch
Werewolf
Wither Zombie
Wither Skeleton
Creeper
Charged Creeper
Invisible Zombie
Herobrine Minion
Cave Spider
```

---

# 15. Bad Blood 特殊敌人

## Slime Zombie

```text
SPECIAL_ENEMY
MEDIUM
KNOCKBACK
```

---

## Witch

```text
RANGED_ENEMY
HIGH
```

能力：

```text
Poison Potion
Instant Damage Potion
Speed
Healing
```

---

## Zombie Wolf

```text
FAST_ENEMY
HIGH
```

---

## Werewolf

```text
SPECIAL_ENEMY
HIGH
HIGH_HP
HIGH_DAMAGE
```

---

## Wither Zombie

```text
CRITICAL_ENEMY
HIGH_DAMAGE
```

---

## Wither Skeleton

```text
CRITICAL_ENEMY
```

特殊：

```text
Iron Armor
Helmet
Headshot interaction
特殊防御状态
```

---

## Creeper

```text
EXPLOSIVE_ENEMY
HIGH
```

---

## Charged Creeper

```text
EXPLOSIVE_ENEMY
CRITICAL
```

---

## Invisible Zombie

```text
SPECIAL_ENEMY
CRITICAL
STEALTH
```

必须追踪真实：

```text
Entity Position
```

不能依靠 Rendering Visibility。

---

## Herobrine Minion

```text
SUMMONED_ENEMY
CRITICAL
TELEPORT
```

---

## Cave Spider

```text
SPECIAL_ENEMY
MEDIUM
```

通常在 Crypt / Dungeon 等区域出现。

---

# 16. Bad Blood Mini-Boss

必须单独追踪：

```text
Lily
Ellie
Clarence
Adam
Steve
Gertrude
```

---

## Lily

```text
MINI_BOSS
HIGH
```

通常与 Ellie 一起出现。

---

## Ellie

```text
MINI_BOSS
HIGH
```

特殊：

```text
Baby Wolf / Dog type
Explosive Cocoa Bean Drops
```

---

## Clarence

```text
MINI_BOSS
HIGH
```

触发：

```text
Power Switch
```

特殊：

```text
Yellow Armor
Stone Sword
Lightning Visual
```

---

## Adam + Steve

Library Mini-Boss。

```text
MINI_BOSS
HIGH
```

必须作为两个独立 Entity 追踪。

---

## Gertrude

Graveyard Mini-Boss。

```text
MINI_BOSS
HIGH
```

特殊：

```text
Higher HP
```

---

# 17. Bad Blood Boss

```text
King Slime
Wither
Herobrine
```

---

## King Slime

```text
BOSS
Round 10
```

主要特点：

```text
Slime Spawn
```

检测：

```text
King Slime Position
HP
Slime Spawn
```

---

## Wither

```text
BOSS
Round 20
```

特殊：

```text
特殊 Boss Entity
Great Hall
```

需要检测：

```text
Position
HP
Round
Boss State
```

---

## Herobrine

```text
FINAL_BOSS
Round 30
CRITICAL
```

特殊：

```text
Teleport
Lightning
Summon Minions
Summon Invisible Zombies
```

因此：

```text
Herobrine
+
Herobrine Minion
+
Invisible Zombie
```

应该允许同时出现在 Threat Tracker 中。

---

# 18. Bad Blood 特殊地图状态

必须检测：

```text
Power Switch
Great Hall Unlock
Library Unlock
Graveyard
Clarence Spawn
Adam Spawn
Steve Spawn
Gertrude Spawn
```

此外：

```text
Mansion Open
↓
Rain State
```

可以作为：

```java
BadBloodWeatherState
```

---

# 19. Alien Arcadium

Alien Arcadium 是最长的 Zombies 地图。

最大：

```text
105 Rounds
```

Round 101：

```text
World Ender
```

Round 105：

```text
游戏结束
```

公开资料确认 AA 使用独特武器、技能、Perks、装甲成长与长流程敌人。

---

# 20. Alien Arcadium 房间

至少：

```text
Park Entrance
Bumper Cars
Ferris Wheel
Roller Coaster
```

其中：

```text
Bumper Cars
=
Perk Machines
```

```text
Ferris Wheel
=
Ultimate Machine
```

```text
Roller Coaster
=
Lucky Chest
```

---

# 21. Alien Arcadium 敌人

至少：

```text
Alien
Eye Hunter
Pig Zombie
Worm Zombie
Space Grunt
Space Blaster
Chagluglu
Ghast
Zombie Wolf
Da Bomb
Blaze
Fire Lord
Molten Zombie
Guardian Zombie
Charged Creeper
Rainbow Giant
The Old One
```

公开资料给出了这些敌人的出现区间以及各自机制。

---

# 22. Alien Arcadium 特殊敌人等级

```text
Alien
LOW
```

```text
Eye Hunter
RANGED
MEDIUM
```

```text
Worm Zombie
SPECIAL
MEDIUM
SPAWNER
```

死亡后产生：

```text
Worm Variant
```

---

## Space Blaster

```text
RANGED
HIGH
```

后期还存在更危险的小型 Variant。

---

## Chagluglu

```text
SPECIAL
MEDIUM
```

---

## Ghast

```text
RANGED
HIGH
```

特殊：

```text
Flying / Floating
```

---

## Zombie Wolf

```text
FAST
CRITICAL
```

---

## Da Bomb

```text
EXPLOSIVE
CRITICAL
```

---

## Blaze

```text
RANGED
CRITICAL
```

AA 中的 Blaze 比 Dead End 更强。

---

## Fire Lord

```text
CRITICAL
FIRE
```

特殊：

```text
Magma Cube Spawn
High Damage
```

---

## Molten Zombie

```text
CRITICAL
FIRE
```

---

## Guardian Zombie

```text
RANGED
CRITICAL
LASER
```

AA Guardian Zombie 比 Dead End 的更危险。

---

## Charged Creeper

```text
EXPLOSIVE
CRITICAL
```

受到射击可能触发爆炸，应列为高优先级目标。

---

## Rainbow Giant

```text
CRITICAL
SPECIAL_ENEMY
```

属于极高生命/威胁实体。

---

## The Old One

```text
CRITICAL_ENEMY
CRITICAL
```

公开资料称其属于 AA 第二危险等级的敌人。

---

# 23. Alien Arcadium Boss

唯一 Final Boss：

```text
WORLD ENDER
```

Round：

```text
101
```

必须：

```text
FINAL_BOSS
INSTANT_FAIL
```

其检测优先级应该高于所有其他实体。

必须记录：

```text
Spawn Time
Current Time
Elapsed Time
Remaining Kill Window
Position
HP
Distance
```

公开资料描述它必须在约 5 秒窗口内击杀，否则会导致全队死亡。

---

# 24. Alien Arcadium Lucky Chest

固定区域：

```text
Roller Coaster
```

Lucky Chest 武器池包括：

```text
Flamethrower
Double Barrel Shotgun
Rainbow Rifle
The Puncher
Zombie Zapper
Gold Digger
```

以及特殊技能：

```text
Lightning Rod
Heal Skill
```

因此必须检测：

```text
LuckyChestState
LuckyChestPosition
LuckyChestOpen
LuckyChestWeapon
```

---

# 25. Alien Arcadium 特殊 Power-Up

专属：

```text
Shopping Spree
Carpenter
Bonus Gold
```

以及：

```text
Insta-Kill
Max Ammo
Double Gold
```

普通 Power-Up。

公开资料记录 Shopping Spree、Carpenter、Bonus Gold 为 AA 专属，并分别有特殊触发条件。

必须检测：

```text
PowerUp Type
Position
Spawn Time
Active Time
Remaining Time
```

---

# 26. Alien Arcadium Perks

至少：

```text
Speed
Frozen Bullets
Quick Fire
Quick Revive
Extra Health
```

AA 的 Extra Health 可以多级购买。

---

# 27. Alien Arcadium Armor

AA 使用升级式护甲：

```text
Leather Set
Gold Set
Iron Set
Diamond Boots
Diamond Helmet
Diamond Leggings
Diamond Chestplate
```

其中高级 Diamond 部件价格差异非常大。

如果 HUD 要显示：

```text
Armor Progress
```

需要检测：

```text
Armor Tier
Pieces
Upgrades
```

---

# 28. Prison

Prison 是独立机制最多的地图之一。

核心：

```text
Prison
+
Key Pass
+
Buildable Parts
+
Teleporters
+
Power
+
Boiler
+
Electrified Water
+
Helicopter Escape
+
Blackhole Gun
```

---

# 29. Prison 地图特殊规则

公开资料记录：

```text
Round 30 完成
```

或者：

```text
Helicopter Escape
```

都可以完成地图。

Prison 的一个非常重要的特殊性质是：

```text
玩家所在区域的窗口
```

会决定敌人生成区域。

这意味着：

```text
Current Room
+
Player Position
```

对于敌人 Spawn Context 尤其重要。

---

# 30. Prison 房间

至少：

```text
Cell Block
Corridors
Cafeteria
Kitchen
Yard
Basement Corridors
The Deep
Boiler Room
Offices
Manager's Office
The Courts
Alleyway
Head Manager's Office
```

其中：

```text
The Deep
=
Power Switch
Electrified Water
```

```text
Boiler Room
=
Boiler
Blaze Spawn
```

```text
Manager's Office
=
Helicopter Escape
```

这些机制在公开资料中均有记录。

---

# 31. Prison Key Pass

必须检测：

```text
Green Key Pass
Yellow Key Pass
Red Key Pass
Black Key Pass
```

建立：

```java
class KeyPassState {

    String id;

    boolean obtained;

    boolean crafted;

    boolean used;

    Vec3 position;
}
```

---

# 32. Prison Buildable Parts

必须追踪：

```text
Buildable Parts
```

目标：

```text
Part Collected
Part Missing
Buildable Ready
Built
```

---

# 33. Prison Teleporters

公开资料记录 Prison 的特殊 Teleporter 机制。

因此：

```text
TeleporterState
```

至少：

```text
Teleporter ID
Position
Active
Used
Activated
Turret Interaction
```

---

# 34. Prison Turret

Prison 有特殊 Buildable Turret。

需要追踪：

```text
Turret Part
Turret Built
Turret Active
Turret Position
Turret Duration
```

但是不允许：

```text
自动使用 Turret
```

HUD 只能显示状态。

---

# 35. Prison Power

必须检测：

```text
Power Switch
Power Active
Power Off
```

Power 激活后才允许某些机关继续进行。

---

# 36. Prison The Deep

The Deep：

```text
Red Key Pass
+
Power Switch
+
Electrified Water
```

特别危险：

```text
Electrified Water
=
INSTANT / HIGH HAZARD
```

HUD 可以把这个区域作为：

```text
HazardZone
```

但不能自动控制玩家移动。

---

# 37. Prison Boiler Room

Boiler：

```text
启动
↓
排水
↓
The Deep 状态变化
```

同时：

```text
Blaze Spawn
```

必须记录：

```text
Boiler Active
Water Drained
Blaze Spawn Event
```

---

# 38. Prison Escape

Escape：

```text
Manager's Office
↓
Helicopter
↓
Escape Sequence
```

需要检测：

```text
Escape Available
Escape Started
Escape Timer
Current Escape State
Escape Completed
```

---

# 39. Prison Secret Weapon

Prison 有：

```text
Blackhole Gun
```

这是 Prison 的特殊秘密武器。

公开 Wiki 记录其获取需要多个步骤，包括：

```text
Power
Turret
Teleporter
特殊机关
秘密位置
```

并且它是 Prison 独有的秘密武器。

数据库：

```java
class BlackholeGunState {

    boolean unlocked;

    boolean available;

    Vec3 position;
}
```

---

# 40. Prison Weapons

至少识别：

```text
Nail Gun
Rail Gun
Double Barrel Shotgun
The Baller
Blackhole Gun
```

公开资料记录 Nail Gun、Rail Gun、The Baller、Blackhole Gun 等 Prison 专属/特色武器。

---

# 41. Prison 武器特殊状态

### Nail Gun

```text
SHORT_RANGE
MULTI_PROJECTILE
```

### Rail Gun

```text
PIERCING
HIGH_PRIORITY
```

### Double Barrel Shotgun

```text
HIGH_DAMAGE
LUCKY_CHEST / PRISON_PURCHASE
```

### The Baller

```text
SPECIAL_MELEE
CROWD_CONTROL
```

### Blackhole Gun

```text
SPECIAL_WEAPON
PULL
AREA_DAMAGE
SECRET_WEAPON
```

HUD 如果显示武器状态，应仅显示：

```text
Weapon
Ammo
Ultimate Tier
Special State
```

---

# 42. 通用 Power-Up

全地图需要至少识别：

```text
Insta-Kill
Max Ammo
Double Gold
```

AA 额外：

```text
Shopping Spree
Carpenter
Bonus Gold
```

公开资料记录这些 Power-Up 以及其持续时间/地图限制。

---

# 43. Insta-Kill

状态：

```text
ACTIVE
```

持续：

```text
10 seconds
```

但并不是所有敌人都受影响，例如 Boss / 部分特殊敌人不一定会被 Insta-Kill 一击杀死。

因此 HUD 必须区分：

```text
PowerUp Active
```

而不要假设：

```text
All Enemy = One Hit Kill
```

---

# 44. Max Ammo

功能：

```text
全队弹药补充
```

HUD：

```text
PowerUp detected
Position
Collected
```

---

# 45. Double Gold

持续：

```text
30 seconds
```

HUD：

```text
Double Gold
Remaining Time
```

---

# 46. Shopping Spree

只属于：

```text
Alien Arcadium
```

持续：

```text
20 seconds
```

特殊：

```text
Lucky Chest reduced price
```

因此检测：

```text
POWER_UP
SHOPPING_SPREE
ACTIVE
REMAINING_TIME
```

---

# 47. Carpenter

AA 专属。

效果：

```text
Repair all windows
+
Give Gold
```

HUD 只显示：

```text
Carpenter Active
```

---

# 48. Bonus Gold

AA 专属。

给全队：

```text
500 Gold
```

一局只能出现一次。

---

# 49. 通用 Perks

至少：

```text
Speed
Frozen Bullets
Quick Fire
Fast / Quick Revive
Extra Health
Extra Weapon
Flame Bullets
```

不同地图可能有所不同。

检测：

```text
Owned
Active
Tier
Lost
```

---

# 50. Weapon Detector

从 Minecraft 1.8.9：

```text
ItemStack
```

获取：

```text
Display Name
Lore
Enchantment
Damage
Slot
NBT
```

如果 Hypixel Zombies 的武器无法直接通过 ItemStack 唯一确定：

使用：

```text
Name
+
Lore
+
Enchantment
+
Slot
+
Current Weapon
```

综合识别。

---

# 51. Boss Target 数据

每个 Boss 最终统一为：

```java
class BossState {

    String id;

    String displayName;

    int entityId;

    UUID uuid;

    double x;
    double y;
    double z;

    double distance;

    double horizontalAngle;
    double verticalAngle;

    float health;
    float maxHealth;
    float healthPercent;

    int spawnRound;

    long spawnTick;

    long activeTicks;

    ThreatLevel threat;

    EntityClassification classification;

    float confidence;

    List<DetectionEvidence> evidence;
}
```

---

# 52. Special Enemy 数据

统一：

```java
class TrackedThreat {

    String id;

    String displayName;

    int entityId;

    UUID uuid;

    double x;
    double y;
    double z;

    double distance;

    double horizontalAngle;
    double verticalAngle;

    float health;
    float maxHealth;

    ThreatLevel threat;

    EntityClassification classification;

    boolean visible;

    boolean alive;

    float confidence;
}
```

---

# 53. 地图机制数据

统一：

```java
class MapMechanicState {

    ZombiesMap map;

    String id;

    String displayName;

    Vec3 position;

    boolean available;

    boolean unlocked;

    boolean active;

    boolean completed;

    int price;

    float confidence;
}
```

---

# 54. Hazard Zone

特殊危险区域也允许统一检测：

```java
class HazardZone {

    String id;

    ZombiesMap map;

    AxisAlignedBB bounds;

    ThreatLevel threat;

    boolean active;

    String description;
}
```

例如：

```text
Prison:
Electrified Water

Prison:
Fire Area

Bad Blood:
特殊 Boss 区域
```

但 Hazard Zone 只作为 HUD 数据。

---

# 55. Boss / Enemy 优先级

所有威胁排序：

```text
INSTANT_FAIL
↓
FINAL_BOSS
↓
BOSS
↓
CRITICAL
↓
HIGH
↓
MEDIUM
↓
LOW
```

同级：

```text
距离近
↓
Confidence 高
↓
Boss
↓
Special Enemy
```

---

# 56. IndicatorTarget

最终 HUD 使用：

```java
class IndicatorTarget {

    String id;

    UUID uuid;

    double x;
    double y;
    double z;

    double distance;

    double horizontalAngle;
    double verticalAngle;

    IndicatorType type;

    ThreatLevel threat;

    float health;

    float maxHealth;

    float confidence;
}
```

---

# 57. HUD 现有左右竖线

现有 HUD 已经有：

```text
Left Indicator
+
Right Indicator
```

没有目标：

```text
左线
  \
   \
    合并
   /
  /
右线
↓
消失
```

有目标：

```text
Target Detected
↓
检测目标位置
↓
计算目标水平角度
↓
输出 IndicatorTarget
↓
现有 HUD 决定左右指示
```

检测模块：

**不要绘制线条。**

不要修改：

```text
动画
颜色
透明度
位置
宽度
长度
缓动
```

---

# 58. Map Special Data

每张地图必须允许返回：

```java
MapSpecialData
```

包含：

```text
Map
Rooms
Machines
Lucky Chest
Special Weapons
Special Perks
Power-Ups
Buildables
Key Passes
Bosses
Mini Bosses
Special Enemies
Hazards
Escape State
Special Events
```

---

# 59. 运行时数据完整性

如果数据库里面没有某个 Entity：

```text
UNKNOWN
```

记录：

```text
Map
Round
EntityType
Raw Name
Equipment
Position
Health
Metadata
Nearby Room
```

然后允许开发者以后添加。

不能：

```text
Unknown Entity
↓
猜测是 Boss
```

---

# 60. 最终目标

最终：

```text
Minecraft 1.8.9
        ↓
Forge Event / Minecraft Client
        ↓
Zombies Detection Layer
        ↓
Map Detector
Entity Tracker
Boss Tracker
Special Enemy Tracker
Round Tracker
Mechanic Tracker
Lucky Chest Tracker
Power-Up Tracker
Weapon Tracker
        ↓
ZombiesHudData
        ↓
Existing HUD
        ↓
Existing Indicator
```

必须完整覆盖：

```text
Dead End
Bad Blood
Alien Arcadium
Prison
```

并且每张地图都必须知道：

```text
地图特色
房间
普通敌人
特殊敌人
Mini-Boss
Boss
Final Boss
Boss 回合
特殊能力
特殊武器
Perks
Power-Ups
机器
地图机关
特殊区域
Hazard
Lucky Chest
Buildable
Key Pass
Escape
特殊事件
```

---

# 61. 绝对禁止遗漏的信息

开发任何地图检测功能时，必须检查数据库是否已经包含：

```text
[ ] 地图名称

[ ] 最大 Round

[ ] Round Boss

[ ] Mini-Boss

[ ] 特殊敌人

[ ] 普通敌人

[ ] 敌人 Threat Level

[ ] 敌人特殊能力

[ ] Boss 特殊能力

[ ] Boss Spawn Round

[ ] Boss Position

[ ] Boss HP

[ ] Mini-Boss Spawn 条件

[ ] 特殊房间

[ ] 特殊机器

[ ] Power Switch

[ ] Perks

[ ] Power-Ups

[ ] Lucky Chest

[ ] Lucky Chest 候选位置

[ ] Lucky Chest 武器池

[ ] 特殊武器

[ ] Buildable

[ ] Key Pass

[ ] Teleporter

[ ] Hazard Zone

[ ] Escape

[ ] 地图特殊胜利条件

[ ] 特殊事件

[ ] 未知实体记录
```

---

# 62. 开发时的资料原则

所有机制资料必须区分：

```text
Official / Verified
Community Wiki
Forum Guide
Player Research
Unverified
```

当前公开资料能够确认的内容必须写入数据库；无法确认的内容保留：

```text
UNKNOWN
```

尤其不要自行编造：

```text
Prison 未验证敌人
Prison 世界坐标
Lucky Chest 坐标
Boss HP
内部 Entity ID
内部 NBT
服务器自定义 Metadata
```

这些东西必须通过：

```text
Minecraft 1.8.9 客户端
+
实际 World
+
Entity Debug
+
开发者实测
```

进一步确认。

---

# 63. 最终约束

**这是 Minecraft 1.8.9 Forge Mod。**

**不要使用 Fabric。**

**不要使用现代 Minecraft API。**

**不要修改已有 HUD 的视觉设计适配现有的所有hud的设置代码 和根据clickgui里的相关的颜色设置而变。**

**只负责准确检测和输出 Zombies 游戏状态。**

尤其是：

```text
地图
+
Boss
+
特殊敌人
+
位置
+
距离
+
方向
+
HP
+
地图机制
+
Lucky Chest
+
Power-Up
+
Perk
+
武器
+
特殊房间
+
特殊事件
```

全部必须进入统一的数据层。

HUD 只负责：

```text
绘制
动画
颜色
布局
左右竖线
目标显示
```

**检测层负责“知道发生了什么”，HUD 负责“如何显示”。**
