> **Source-Available Portfolio (All Rights Reserved)** — Source code is publicly visible solely for technical portfolio review and authorship verification (milkydev.xyz / Inflexus.world). Copying, compiling for deployment, running on third-party servers, redistribution, and AI/LLM-assisted adaptation are prohibited. [Full terms](https://inflexus.world/abuse).

<p align="center"><img src="assets/icon.png" width="128" height="128" alt="Entity Motion Guard icon"></p>

<h1 align="center">Entity Motion Guard</h1>

<p align="center">NeoForge 1.21.1 mixin mod that drops non-finite or absurd entity movement, so one broken velocity cannot freeze the server thread.</p>

<p align="center">
  <a href="https://github.com/milkycloud-dev/entity-motion-guard/actions/workflows/build.yml"><img src="https://github.com/milkycloud-dev/entity-motion-guard/actions/workflows/build.yml/badge.svg" alt="Build"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-proprietary-lightgrey" alt="License: proprietary"></a>
</p>

<p align="center"><a href="#english">English</a> | <a href="#русский">Русский</a></p>

<a id="english"></a>

## English

### Overview

Every tick a moving entity calls `Entity.move(MoverType, Vec3)` with the distance it wants to travel. Vanilla never checks that vector. If a mod, a mount or a bad calculation leaves `Infinity` in an entity's velocity, the collision code that follows walks the path block by block:

- `BlockGetter.traverseBlocks` steps by `1 / distance`. With an infinite distance the step is `0`, the loop condition stays true, and the server thread spins forever.
- With physics mods such as Sable, `collide` also gathers colliders over a box that is billions of blocks wide.

The watchdog then dumps the same stack every 10 seconds and the server stops answering until the process is killed. The case that led to this mod was an Aether Swet that had swallowed a player: its velocity became infinite, and the server froze inside `Swet.travel -> Entity.move -> BlockGetter.clip -> traverseBlocks` for 45 minutes.

The mod checks the movement vector at the head of `Entity.move`:

1. If every axis is finite and at most the limit (512 blocks per tick by default), vanilla runs unchanged.
2. Otherwise the move becomes zero and the entity's velocity is reset, so the next tick does not try again.
3. The drop is logged as a warning with the entity type, UUID, dimension, position, the rejected vector, its rider and its vehicle. Repeats are folded into one line per minute.

Real gameplay never comes close to the limit: elytra with rockets, ender pearls and minecart boosters stay under 10 blocks per tick. Teleports do not go through `move` at all.

### Requirements

- Minecraft 1.21.1
- NeoForge 21.1 or newer, or a NeoForge-based hybrid core (Youer, Mohist)
- Java 21

### Configuration

One optional JVM flag: `-Dentitymotionguard.limit=<blocks>` changes the per-axis limit. Non-finite values are always dropped.

### Testing

Checked on an isolated Youer 1.21.1 server with The Aether and Sable, using a helper command that sets an entity's velocity at runtime:

- Without the mod an infinite velocity on a pig freezes the server inside `Entity.move` and the watchdog starts dumping threads.
- With the mod, pigs, blue Swets and golden Swets flung with `Infinity`, `-Infinity`, `1e300`, `NaN` and `600` all stay in place, the server keeps answering, and the drop is logged once.
- A Swet with a rider, flung with `Infinity`, is handled the same way.
- A normal fling of 2 blocks per tick still moves the entity.

### Known limitations

- It treats the symptom. Whatever produced the broken velocity still does so; the log line names the entity and its rider so the cause can be found.
- A vector that is large but under the limit still runs through vanilla collision. Lower the limit if a mod on your server produces such values.
- Built and tested for 1.21.1 only.

### License

View only. See [LICENSE](LICENSE) and [upstream notices](NOTICE-PATCHES.md).


<a id="русский"></a>

## Русский

### Обзор

Каждый тик движущаяся сущность вызывает `Entity.move(MoverType, Vec3)` с расстоянием, на которое хочет сдвинуться. Ваниль этот вектор не проверяет. Если мод, ездовое существо или ошибка в расчёте оставит в скорости сущности `Infinity`, следующий за этим код столкновений проходит путь по блокам:

- `BlockGetter.traverseBlocks` шагает на `1 / расстояние`. При бесконечном расстоянии шаг равен `0`, условие цикла не меняется, и серверный поток крутится вечно.
- С физическими модами вроде Sable `collide` ещё и собирает коллайдеры в коробке шириной в миллиарды блоков.

Сторож сервера каждые 10 секунд печатает один и тот же стек, и сервер не отвечает, пока процесс не убьют. Случай, из-за которого появился мод: свет из Aether проглотил игрока, его скорость стала бесконечной, и сервер завис в `Swet.travel -> Entity.move -> BlockGetter.clip -> traverseBlocks` на 45 минут.

Мод проверяет вектор движения в начале `Entity.move`:

1. Если каждая ось конечна и не больше предела (по умолчанию 512 блоков за тик), работает ванильный код.
2. Иначе движение становится нулевым, а скорость сущности сбрасывается, чтобы следующий тик не повторил попытку.
3. В лог пишется предупреждение с типом сущности, UUID, измерением, позицией, отброшенным вектором, всадником и транспортом. Повторы сводятся в одну строку в минуту.

Обычная игра к пределу даже не приближается: элитры с ракетами, жемчуг Края и ускорители вагонеток укладываются в 10 блоков за тик. Телепорты через `move` не идут вообще.

### Требования

- Minecraft 1.21.1
- NeoForge 21.1 и новее или гибридное ядро на NeoForge (Youer, Mohist)
- Java 21

### Настройка

Один необязательный флаг JVM: `-Dentitymotionguard.limit=<блоки>` меняет предел по каждой оси. Нечисловые и бесконечные значения отбрасываются всегда.

### Проверка

Проверено на отдельном сервере Youer 1.21.1 с The Aether и Sable, с вспомогательной командой, которая задаёт скорость сущности во время игры:

- Без мода бесконечная скорость у свиньи вешает сервер внутри `Entity.move`, и сторож начинает печатать дампы потоков.
- С модом свиньи, синие и золотые светы с `Infinity`, `-Infinity`, `1e300`, `NaN` и `600` остаются на месте, сервер отвечает, отброс записан в лог один раз.
- Свет со всадником и скоростью `Infinity` обрабатывается так же.
- Обычный толчок на 2 блока за тик по-прежнему двигает сущность.

### Ограничения

- Мод лечит симптом. То, что выдало сломанную скорость, продолжает это делать; строка в логе называет сущность и всадника, чтобы найти причину.
- Большой, но не превышающий предел вектор всё ещё идёт через ванильные столкновения. Если какой-то мод на сервере даёт такие значения, предел стоит уменьшить.
- Собрано и проверено только для 1.21.1.

### Лицензия

Только для ознакомления. См. [условия](LICENSE) и [права авторов исходных компонентов](NOTICE-PATCHES.md).
