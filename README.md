<div align="center">

# ⚔️ Mine & Blade: Battlegear 2 - Reforged

**Classic combat, dual wielding, shields, and custom arrows — rebuilt for Minecraft 1.12.2**

![Minecraft](https://img.shields.io/badge/Minecraft-1.12.2-62B47A?style=for-the-badge&logo=minecraft&logoColor=white)
![Forge](https://img.shields.io/badge/Forge-1.12.2-3B5166?style=for-the-badge)
![License](https://img.shields.io/badge/License-GPL--3.0-blue?style=for-the-badge)

</div>

---

> **Mine & Blade: Battlegear 2 - Reforged** is an unofficial port of the classic combat mod **Mine & Blade: Battlegear 2** to **Minecraft 1.12.2 (Forge)**.
> Designed to bring back balanced, engaging melee and ranged combat with dual wielding, stamina-based shields, and specialized quiver mechanics.

---

## ✨ Key Features

| Feature | Description |
| :--- | :--- |
| **⚔️ Dual Wielding** | Manage up to **3 weapon sets** and switch anytime with `R`. Access the Battlemode GUI via the `BG` button in your inventory. |
| **🛡️ Shields** | Block incoming damage within a **120° front arc** using a stamina bar. Retrieve stuck arrows or perform a **Shield Bash** (`Z`). |
| **🪓 New Weapons** | Includes the **Waraxe**, **Mace**, **Spear**, and **Dagger** — each with distinct combat roles. |
| **🏹 Quiver & Arrows** | Store 4x more arrows, dye your quiver, wear it on your back, and cycle through **7 custom arrow types** (`Z`). |
| **⛓️ Chainmail** | Craftable chainmail armor using iron chain links. |

---

## ⚔️ Weapons & Armour

* **Waraxe** — Deals less base damage than a sword, but penetrates armored enemies more effectively.
* **Mace** — Blunt weapon built for dazing opponents.
* **Spear** — Extended reach to keep enemies at a distance.
* **Dagger** — Rapid attack speed with lower per-hit damage.
* **Chainmail Armour** — Place `2 Iron Ingots` vertically to craft `3 Chain Links`, then assemble your armor.

---

## 🏹 Custom Arrows

*Fireable only from a **Quiver**. Press **`Z`** (default) with a bow equipped to switch slots.*

| Arrow Type | Effect |
| :--- | :--- |
| **Fire Arrow** | Sets targets on fire |
| **Explosive Arrow** | Explodes on impact |
| **Ender Arrow** | Teleports targets around |
| **Poison Arrow** | Inflicts the Wither effect |
| **Piercing Arrow** | Pierces through armor and glass blocks |
| **Mystery Arrow** | Applies random, unpredictable effects |
| **Leech Arrow** | Drains enemy health to heal you |

---

## 🎮 Controls

* **`R`** — Toggle Battlemode / Switch weapon sets
* **`Z`** — Shield Bash *(with shield)* or Switch Arrow Slot *(with bow & quiver)*
* **`Left Click`** — Attack with Mainhand weapon
* **`Right Click`** — Attack with Offhand weapon or Block with Shield

---

## 🛠️ Building from Source

```bash
# 1. Clone the repository
git clone [https://github.com/mami05-source/Mine-Blade-Battlegear-2-Reforged.git](https://github.com/mami05-source/Mine-Blade-Battlegear-2-Reforged.git)
cd Mine-Blade-Battlegear-2-Reforged

# 2. Setup your IDE workspace
gradlew genIntellijRuns   # For IntelliJ IDEA
gradlew genEclipseRuns    # For Eclipse

# 3. Build the mod JAR
gradlew build
