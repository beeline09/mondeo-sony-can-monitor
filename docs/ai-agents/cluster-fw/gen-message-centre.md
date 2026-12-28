# Сообщения табло: записи таблицы событий 0x72D8C и состояний 0x727D4 (motral 1122 preFL)

Сгенерировано 2026-12-25 из образа (`build/cluster-fw/tools/msgcentre/evmsg.py` + `q5table.py`): таблица событий
`0x72D8C` (202 записи `{u16 id страницы, u8 значок, u8 класс, u8 a, u8 индекс записи}`; записи 121–200 повторяют
большинство записей 0–120 страницами второго стиля) → запись состояний `0x727D4` (121 × `{u8 группа, u8 маска питания,
u16 0, предикат, u8 элемент события = индекс + 1, u8 sel, u8 стиль, u8 значок}`) → страница набора текстов T0 (таблица
указателей `0x12F14 + 4·язык`; языки: EN 0, DE 1, IT 2, FR 3, ES 4, TR 5, **RU 6**, NL 7, PL 8, SV 9, PT 10). Страница —
`[стиль][длина][6 байт][длина байт]`, тексты — элементы `0B 02 00 00 <стиль> 00 <y> <длина><символы>` (два элемента —
две строки).

Столбцы: **idx** — индекс записи состояний (байт состояния `u8 0x4000859B + idx`: бит 0 — активна, бит 1 —
«показано / подтверждено», бит 2 — в очереди всплывающих, бит 3 — звук сделан); **pw mask** — маска питания: бит 0 — класс 2
(зажигание), бит 2 — класс 1, бит 3 — класс 0, бит 4 — информационная группа, **бит 6 — красное, бит 5 — янтарное**, ни того
ни другого — обычная строка; **severity** — то же словом; **cond** — адрес предиката (Thumb, в образе); **page** — id страницы
в T0; **icon** — байт 11 записи, в скобках значок и класс записи события; тексты EN и RU (РУ — в кодировке прибора: буквы,
похожие на латинские, остаются латинскими — `Oткpытa` = «Открыта»). Последний столбец — вход CAN / условия, где они
установлены ([18](18-tell-tales-and-needles.md), [19](19-keys-fuel-temp-and-emulator.md), [07](07-cluster-transmit.md));
«—» — вход не прослежен. Предикаты записей 00–03 содержат `movs r0,#0` — «дверь открыта» текстами приборка в этой сборке
не сообщает.

Сканер `FUN_0003b9b2` (шаг UI `FUN_0003638e`, фаза 1): предикат истинен → `состояние |= 1`; ложен → запись убирается из всех
списков, состояние 0. Бит 0 байта «группа»: подтверждённое всплывающее переходит в строку (`FUN_0003bcb2(0x100)`).
Красный класс зажигает красное общее предупреждение (лампа 22, значок «i»).

| idx | группа | маска питания | важность | предикат | страница | значок | текст EN | текст RU | вход CAN / условия |
|---|---|---|---|---|---|---|---|---|---|
| 00 | 1 | 0x43 | красное | `398E6` | 0x065 | — | Driver / door open | Oткpытa / двepь вoдит. | предикат всегда 0 (мёртвый текст) |
| 01 | 1 | 0x43 | красное | `398F0` | 0x066 | — | Driver side / rear door open | Oткpытa зaдн. / двepь вoдит. | предикат всегда 0 (мёртвый текст) |
| 02 | 1 | 0x43 | красное | `398FA` | 0x067 | — | Passenger / door open | Oткpытa пepeд / двepь пaccaж. | предикат всегда 0 (мёртвый текст) |
| 03 | 1 | 0x43 | красное | `39904` | 0x068 | — | Passenger side / rear door open | Oткpытa зaдн. / двepь пaccaж. | предикат всегда 0 (мёртвый текст) |
| 04 | 1 | 0x43 | красное | `3990E` | 0x069 | — | Luggage comp. / open | Oткpыт  / бaгaжник | 06B b6.4 = 0 (raw mode 7, 06B + 084 valid, NVM 0x153 bit 3) → red popup + icon 1 |
| 05 | 1 | 0x43 | красное | `39918` | 0x06A | — | Bonnet / open | Oткpыт /  кaпoт | 06B b6.5 = 0 (same gates, NVM 0x153 bit 2) → red popup + icon 1 |
| 06 | 1 | 0x43 | красное | `39BBA` | 0x050 | — | Park brake / malfunction | Cтoян. тopмoз / нeиcпpaвeн | park-brake word [0x40007FFE] bit 0 (06B b3/b4 via FUN_000399c8) |
| 07 | 1 | 0x43 | красное | `39BCE` | 0x0B6 | — (ev 0x18 cls 2) | Release / park brake | Oтпycтитe / cтoян. тopмoз | [0x40007FFE] bit 2 |
| 08 | 1 | 0x4F | красное | `39BD8` | 0x0B7 | 0x0E (ev 0x18 cls 2) | Re-Apply / park brake | Cнoвa пpимeн. / cтoян. тopмoз | [0x40007FFE] bit 3 |
| 09 | 1 | 0x43 | красное | `53DD8` | 0x120 | — (ev 0x18 cls 2) | Check front / right tyre ! | Пpoвepьтe пpaв / пepeднюю шинy! | frame 280 b1/b2 bulb-fault module FUN_00053ab8: class 2, NVM 0x186 == 3 (factory 1 → off) |
| 0A | 1 | 0x43 | красное | `53DE2` | 0x122 | — (ev 0x18 cls 2) | Check front / left tyre ! | Пpoвepьтe лeв. / пepeднюю шинy! | frame 280 bulb faults, NVM 0x186 == 3 |
| 0B | 1 | 0x43 | красное | `53DEC` | 0x124 | — (ev 0x18 cls 2) | Check rear / right tyre ! | Пpoвepьтe пpaв / зaднюю шинy! | frame 280 bulb faults, NVM 0x186 == 3 |
| 0C | 1 | 0x43 | красное | `53DF6` | 0x126 | — (ev 0x18 cls 2) | Check rear / left tyre ! | Пpoвepьтe лeв. / зaднюю шинy! | frame 280 bulb faults, NVM 0x186 == 3 |
| 0D | 1 | 0x43 | красное | `39260` | 0x073 | — (ev 0x18 cls 2) | Engine / malfunction | Двигaтeль / нeиcпpaвeн! | 220 b1.1 = 1 → red popup, icon 6 flashing |
| 0E | 1 | 0x43 | красное | `39346` | 0x077 | — (ev 0x18 cls 2) | Overvoltage: / Stop safely ! | Пepeнaпp.aкк. / Cтoп пpи вoзм | 220 b0[2..5] = 5 → red popup, icon 6 flashing |
| 0F | 1 | 0x43 | красное | `43CE4` | 0x0BB | — (ev 0x18 cls 2) | Transmission / malfunction | Кpб. пepeдaч / нeиcпpaвнa! | — |
| 10 | 1 | 0x43 | красное | `53E00` | 0x12E | — (ev 0x18 cls 2) | Check Tyre / Pressures | Пpoвepьтe / дaвлeниe шин | — |
| 11 | 1 | 0x4F | красное | `5DB16` | 0x1B0 | 0x0B (ev 0x18 cls 2) | Steering / malfunction | Heиcпpaвнocть / pyлeв.yпpaвл. | — |
| 12 | 1 | 0x43 | красное | `5DB20` | 0x1B1 | — (ev 0x18 cls 2) | Steering / malfunction | Heиcпpaвнocть / pyлeв.yпpaвл. | — |
| 13 | 1 | 0x43 | красное | `5DB3E` | 0x1B4 | — (ev 0x18 cls 2) | Key / outside car | Пaccивн. ключ / внe aвтoмoбиля | — |
| 14 | 1 | 0x43 | красное | `43D50` | 0x3DE | — (ev 0x18 cls 2) | Transm. too hot / Press brake | Кpб.пepeд.гop. / выж. тopмoз | — |
| 15 | 1 | 0x43 | красное | `43D5A` | 0x3E1 | — (ev 0x18 cls 2) | Transmission / too hot | Кpб. пepeдaч / пepeгpeлacь | — |
| 16 | 1 | 0x4F | красное | `5DB70` | 0x2E0 | 0x10 (ev 0x18 cls 2) | Immobiliser / malfunction | Иммoбилaйзep / нeиcпpaвeн | — |
| 17 | 1 | 0x4F | красное | `6A3DC` | 0x3BC | — (ev 0x18 cls 2) | Park brake / applied | Cтoян. тopмoз / включeн  | [0x40007FFE] bit 1 |
| 18 | 1 | 0x2F | янтарное | `4E51C` | 0x116 | 0x0F | Aux. Heater / on | Дoп. oбoгpeв. / вкл. | NVM 0x177 ∈ {2,3}, raw mode < 7, 0x200 b1[4..6] ≠ 0 (diag report) |
| 19 | 0 | 0x23 | янтарное | `3A330` | 0x0C4 | — (ev 0x19 cls 1) | Check engine / oil level | Пpoв. ypoвeнь / мacлa в двиг. | — |
| 1A | 0 | 0x23 | янтарное | `3999C` | 0x04F | — (ev 0x19 cls 1) | Power steering / malfunction | Уcилитeль pyл / пpив.нeиcпpaв | — |
| 1B | 1 | 0x23 | янтарное | `39BC4` | 0x051 | — (ev 0x19 cls 1) | Maintenance / mode EPB | Peжим тexoбcл. / EPB | — |
| 1C | 2 | 0x23 | янтарное | `3A0AA` | 0x07B | — (ev 0x19 cls 1) | Water detected / in fuel | B тoпливe / oбнapyж. вoдa | 200 b5.6 = 1 → amber (needs NVM 0x14B bit 5) |
| 1D | 2 | 0x23 | янтарное | `53DB0` | 0x118 | — (ev 0x19 cls 1) | Check front / right tyre | Пpoвepьтe пpaв. / пepeднюю шинy | — |
| 1E | 2 | 0x23 | янтарное | `53DBA` | 0x11A | — (ev 0x19 cls 1) | Check front / left tyre | Пpoвepьтe лeв. / пepeднюю шинy | — |
| 1F | 2 | 0x23 | янтарное | `53DC4` | 0x11C | — (ev 0x19 cls 1) | Check rear / right tyre | Пpoвepьтe пpaв. / зaднюю шинy | — |
| 20 | 2 | 0x23 | янтарное | `53DCE` | 0x11E | — (ev 0x19 cls 1) | Check rear / left tyre | Пpoвepьтe лeв. / зaднюю шинy | — |
| 21 | 2 | 0x23 | янтарное | `53A16` | 0x128 | — (ev 0x19 cls 1) | Tyre monitor / malfunction | Пpиб.кoнтp.шин / нeиcпpaвeн | — |
| 22 | 2 | 0x22 | янтарное | `53836` | 0x12A | — | Inflate tyres / for high speed | Haкaчaть шины / для бoльш.cкop | — |
| 23 | 2 | 0x23 | янтарное | `5D85A` | 0x1CA | — (ev 0x19 cls 1) | Forward Alert / malfunction | Heиcпpaвнocть / Forward Alert | — |
| 24 | 2 | 0x23 | янтарное | `5D864` | 0x1CB | — (ev 0x19 cls 1) | Clean radar / sensor | Oчиcтить дaтч. / paдapa! | — |
| 25 | 2 | 0x23 | янтарное | `5D86E` | 0x1CC | — (ev 0x19 cls 1) | Forward Alert / malfunction | Heиcпpaвнocть / Forward Alert | — |
| 26 | 2 | 0x23 | янтарное | `5D878` | 0x1CD | — (ev 0x19 cls 1) | ACC / malfunction | Heиcпpaвнocть / ACC | — |
| 27 | 2 | 0x27 | янтарное | `38C00` | 0x059 | 0x08 (ev 0x19 cls 1) | Alarm / triggered | Cpaбoтaлa oxp. / cигнaлизaция! | — |
| 28 | 0 | 0x23 | янтарное | `39F76` | 0x05C | — (ev 0x19 cls 1) | Immobiliser / active | Иммoбилaйзep: / включeн! | — |
| 29 | 2 | 0x23 | янтарное | `39DD4` | 0x05F | — | Hill Launch / not available | Peжим eзды / вгopy нeдocтyп | — |
| 2A | 0 | 0x23 | янтарное | `39DDE` | 0x060 | — | Please use / park brake (!) | Bocпoльзyйтecь / cтoян.тopмoз! | — |
| 2B | 2 | 0x23 | янтарное | `38E4A` | 0x06F | — (ev 0x19 cls 1) | Front lights / malfunction | Пepeдниe фapы / нeиcпpaвны! | 200 b6.3 = 1 → amber + book icon |
| 2C | 1 | 0x23 | янтарное | `39256` | 0x072 | — | Engine / malfunction | Двигaтeль / нeиcпpaвeн! | 220 b1.0 = 1 → amber popup, icon 5 |
| 2D | 2 | 0x23 | янтарное | `39138` | 0x061 | — (ev 0x19 cls 1) | IVDC / malfunction | Cиcтeмa IVDC / нeиcпpaвнa! | — |
| 2E | 1 | 0x23 | янтарное | `39142` | 0x0FB | — | Active damping / reduced mode | Active damping / reduced mode | — |
| 2F | 0 | 0xAF | янтарное | `39350` | 0x078 | 0x0D (ev 0x19 cls 1) | Low / battery | Hизкий ypoвeнь / зapядки aккyм. | 220 b0[2..5] ∈ {6,7} → “Factory mode” (icon 0D; not seen within 6 s) |
| 30 | 1 | 0x23 | янтарное | `39BE2` | 0x054 | — (ev 0x19 cls 1) | For release / press brake | Чтoбы выкл. / нaжм.нa тopмoз | [0x40007FFE] bit 4 |
| 31 | 1 | 0x23 | янтарное | `39C00` | 0x057 | — (ev 0x19 cls 1) | Release / park brake | Oтпycтитe / cтoян. тopмoз! | [0x40007FFE] bit 7 |
| 32 | 0 | 0x23 | янтарное | `43CEE` | 0x0C1 | — (ev 0x19 cls 1) | Transmission / overtemperatur | Кpб. пepeдaч / пepeгpeлacь! | — |
| 33 | 2 | 0x23 | янтарное | `43D00` | 0x0FD | — (ev 0x19 cls 1) | Transmission / service reqd. | Кopoб. пepeдaч / тpeб. oбcлyж. | — |
| 34 | 2 | 0x23 | янтарное | `39C14` | 0x053 | — (ev 0x19 cls 1) | Park brake / applied | Cтoян. тopмoз / включeн! | [0x40007FFE] bit 5 |
| 35 | 2 | 0x23 | янтарное | `39C1E` | 0x052 | — (ev 0x19 cls 1) | Park brake / released | Cтoян. тopмoз / выключeн! | [0x40007FFE] bit 6 |
| 36 | 1 | 0x2F | янтарное | `5DB2A` | 0x1B2 | 0x0A (ev 0x19 cls 1) | Key / not detected | Пaccивн. ключ / нe pacпoзнaн! | — |
| 37 | 2 | 0x23 | янтарное | `5DB34` | 0x1B3 | — (ev 0x19 cls 1) | Car operative / Press STOP | 3aжигaниe вкл! / Haжмитe CTOП! | — |
| 38 | 2 | 0x2F | янтарное | `5DB7A` | 0x2E1 | 0x11 (ev 0x19 cls 1) | Key / battery low | КЛЮЧ БATAPEЯ / PA3PЯЖEHA | 050 b7.6 = 1 → amber + book icon |
| 39 | 2 | 0x23 | янтарное | `43D46` | 0x3DC | — (ev 0x19 cls 1) | Transm. too hot / Press brake | Кpб.пepeд.гop. / выж. тopмoз | — |
| 3A | 2 | 0x23 | янтарное | `6485E` | 0x328 | — (ev 0x19 cls 1) | Diesel filter / overloaded | Дизл. Фильтp / зacopилcя | 220 b1.2 / b1.3 → “Diesel filter / overloaded” (which of 0x3A/0x74 not resolved) |
| 3B | 2 | 0x23 | янтарное | `43D64` | 0x3E4 | — (ev 0x19 cls 1) | Transmission / limited function | Кopoб. пepeдaч / oгpaнич.фyнкц | — |
| 3C | 2 | 0x23 | янтарное | `6A516` | 0x3C8 | — (ev 0x19 cls 1) | BLIS: right / sensor blocked | BLIS: cпpaвa / дaтч. блoкиp. | — |
| 3D | 2 | 0x23 | янтарное | `6A520` | 0x3CA | — (ev 0x19 cls 1) | BLIS / sensor blocked | BLIS / дaтч. блoкиp. | — |
| 3E | 2 | 0x23 | янтарное | `6A52A` | 0x3CC | — (ev 0x19 cls 1) | BLIS: right / sensor malfunct | BLIS: cпpaвa / дaтч. нeиcпp. | — |
| 3F | 2 | 0x23 | янтарное | `6A534` | 0x3CE | — (ev 0x19 cls 1) | BLIS: left / sensor malfunct | BLIS: cлeвa / дaтч. нeиcпp. | — |
| 40 | 2 | 0x23 | янтарное | `6A53E` | 0x3D0 | — (ev 0x19 cls 1) | BLIS inactive / Trailer attach'd | BLIS нeдocтyпн. / пpицeп пpиc. | — |
| 41 | 2 | 0x23 | янтарное | `6A3D2` | 0x3BA | — (ev 0x19 cls 1) | Park brake  / applied | Cтoян. тopмoз / включeн | — |
| 42 | 2 | 0x2F | янтарное | `6A600` | 0x3D7 | 0x12 (ev 0x19 cls 1) | Child lock / malfunction | Блoк.oт дeт. / нeиcпpaвнa | — |
| 43 | 2 | 0x13 | строка | `39EB0` | 0x04C | — (ev 0x1A cls 0) | Low washer / fluid level | Hизк.ypoвeнь / oмыв.жидкocти | 040 b3.7 = 1 for ≥ 5000 units (≈11 s), class 2 → text line, no icon |
| 44 | 2 | 0x13 | строка | `38B1C` | 0x04D | — | ESP / off | ESP / выключeнa! | — |
| 45 | 2 | 0x13 | строка | `38B26` | 0x04E | — | ESP / malfunction | ESP / нeиcпpaвнa! | — |
| 46 | 1 | 0x13 | строка | `38B30` | 0x0B8 | — | Brake Module / Misbuilt | Brake Module / Misbuilt | — |
| 47 | 1 | 0x13 | строка | `3A038` | 0x074 | — | Voice control: / Please speak | Гoлoc.кoнтp: / Гoвopитe! | — |
| 48 | 1 | 0x13 | строка | `3A03C` | 0x075 | — | Voice control: / Not recognised | Гoлoc.кoнтpoль / нe pacпoзнaн! | — |
| 49 | 1 | 0x13 | строка | `3A040` | 0x076 | — | Voice control: / Not allowed | Гoлoc.кoнтpoль / зaпpeщëн! | — |
| 4C | 1 | 0x13 | строка | `39CA6` | 0x05B | — | Immobilizer: / Please restart | Immobilizer: / Please restart | — |
| 4D | 1 | 0x13 | строка | `39DC0` | 0x05D | — | Hill Launch / Assist active | Peжим eзды / вгopy включeн! | — |
| 4E | 2 | 0x13 | строка | `39DCA` | 0x05E | — | Hill Launch / Assist off | Peжим eзды / вгopy выкл.! | — |
| 4F | 2 | 0x13 | строка | `38E22` | 0x06B | — (ev 0x1A cls 0) | Low beam / Bulb fault | Heиcпp. лaмпы: / Ближний cвeт | — |
| 50 | 2 | 0x13 | строка | `38E2C` | 0x06C | — (ev 0x1A cls 0) | Rear fog light / Bulb fault | Heиcпp. лaмпы: / 3дн.пpoтивтyм. | — |
| 51 | 2 | 0x13 | строка | `38E36` | 0x06D | — (ev 0x1A cls 0) | Stop lamps / Bulb fault | Heиcпp. лaмпы: / Cтoп-cигнaлы | — |
| 52 | 2 | 0x13 | строка | `38E40` | 0x06E | — (ev 0x1A cls 0) | Position lamps / Bulb fault | Heиcпp. лaмпы: / Гaбapитн.oгни | — |
| 53 | 2 | 0x13 | строка | `38E54` | 0x070 | — (ev 0x1A cls 0) | Trailer stopl. / Bulb fault | Heиcпp. лaмпы: / Cтoп-cиг.пpиц. | — |
| 54 | 2 | 0x13 | строка | `38E5E` | 0x071 | — (ev 0x1A cls 0) | Trailer turnl. / Bulb fault | Heиcпp. лaмпы: / Cигн.пoв.пpиц. | — |
| 55 | 2 | 0x13 | строка | `5D882` | 0x1CE | — (ev 0x1A cls 0) | ACC / unavailable | AКК. / нeдocтyпeн | — |
| 56 | 2 | 0x12 | строка | `39146` | 0x062 | — | IVDC / comfort | Cиcтeмa IVDC: / кoмфopт-peж. | — |
| 57 | 2 | 0x12 | строка | `39150` | 0x063 | — | IVDC / normal | Cиcтeмa IVDC: / нopм. peжим | — |
| 58 | 2 | 0x12 | строка | `3915A` | 0x064 | — | IVDC / sport | Cиcтeмa IVDC: / cпopтивн.peж. | — |
| 59 | 2 | 0x13 | строка | `3A308` | 0x0C3 | — (ev 0x1A cls 0) | Service / oil | Cpoчнo зaмeн. / мacлo! | — |
| 5A | 0 | 0x13 | строка | `3935A` | 0x130 | — | Low battery: / power saving | Low battery: / power saving | — |
| 5B | 2 | 0x13 | строка | `393E2` | 0x0CD | — | Cruise Control / standby | Пyтeв.кoнтp. / standby | — |
| 5C | 2 | 0x13 | строка | `393E6` | 0x07A | — | Cruise Control / active | Пyтeв.кoнтp. / aктивиpoвaн! | — |
| 5D | 1 | 0x1F | строка | `618BA` | 0x07C | 0x07 | Factory / mode | Factory / mode | — |
| 5E | 1 | 0x1F | строка | `618C4` | 0x07D | 0x06 | Transport / mode | Transport / mode | — |
| 5F | 1 | 0x1F | строка | `618CE` | 0x07E | 0x05 | Normal / mode | Normal / mode | — |
| 60 | 1 | 0x1F | строка | `618D8` | 0x07F | 0x04 | Crash / mode | Crash / mode | — |
| 61 | 1 | 0x13 | строка | `3A312` | 0x0BF | — | Service: Oil / reset in prog. | Service: Oil / reset in prog. | — |
| 62 | 1 | 0x13 | строка | `3A31C` | 0x0BE | — | Service: Oil / reset complete | Service: Oil / reset complete | — |
| 63 | 1 | 0x13 | строка | `5D88C` | 0x1CF | — | ACC Radar / aligning | ACC Radar / aligning | — |
| 64 | 2 | 0x13 | строка | `3A326` | 0x0C2 | — (ev 0x1A cls 0) | Service / oil | Cpoчнo зaмeн. / мacлo! | — |
| 65 | 1 | 0x13 | строка | `53A20` | 0x12C | — (ev 0x1A cls 0) | Tyre sensors / not detected | Дaтчики шин / нe oбнapyжeны | — |
| 66 | 2 | 0x17 | строка | `38C0A` | 0x05A | 0x0C (ev 0x1A cls 0) | Alarm system / service reqd. | Cиcт. cигнaлиз / тpeбyeт oбcл. | — |
| 67 | 2 | 0x13 | строка | `39BEC` | 0x055 | — (ev 0x1A cls 0) | Park brake / service reqd. | Cтoянoч.тopмoз / тpeбyeт oбcл. | — |
| 68 | 0 | 0x13 | строка | `39BF6` | 0x114 | — | Reserved | Reserved | — |
| 69 | 1 | 0x13 | строка | `39C0A` | 0x058 | — | Park brake / service mode | Park brake / service mode | — |
| 6A | 1 | 0x13 | строка | `43CF8` | 0x0BC | — (ev 0x1A cls 0) | To start / press brake | Для зaпycкa / нaжaть тopмoз | — |
| 6B | 0 | 0x13 | строка | `43CFC` | 0x0FE | — | Launch control / active | Launch control / active | — |
| 6C | 1 | 0x1D | строка | `43D0A` | 0x0BD | 0x03 | Move shifter / to P | Пepeв.ceлeктop / в cтoян.пoлoж. | NVM 0x172 ∈ {2,3}, 0x200 b1[0..3] via FUN_00043bbe → [0x40008C4C] bit 3 (diag report) |
| 6D | 1 | 0x1F | строка | `618E2` | 0x0B9 | 0x02 | Factory mode / paused | Factory mode / paused | — |
| 6E | 1 | 0x1F | строка | `618EC` | 0x0BA | 0x01 | Transport mode / paused | Transport mode / paused | — |
| 6F | 2 | 0x13 | строка | `5DB48` | 0x1B5 | — | To start / press brake | Для движeния / выж. тopмoз! | — |
| 70 | 2 | 0x1F | строка | `5DB52` | 0x1B6 | 0x09 (ev 0x1A cls 0) | Steering / locked - Retry | Pyлeв.yпpaвл. / зaблoк. Пoвтop | — |
| 71 | 2 | 0x13 | строка | `5DB5C` | 0x1B7 | — | Close boot or / use spare key | 3aкp.бaгaжник! / иcп.дoп.ключ! | keyless module 0x5DBxx (cond FUN_0005db5c), input not traced |
| 72 | 2 | 0x13 | строка | `5DB66` | 0x1B8 | — | To start / press clutch | Bыжaтъ cцeпл. / для зaпycкa | — |
| 73 | 2 | 0x13 | строка | `43D3C` | 0x3DA | — (ev 0x1A cls 0) | Transm. too hot / Press brake | Кpб.пepeд.гop. / выж. тopмoз | — |
| 74 | 2 | 0x13 | строка | `64854` | 0x32A | — (ev 0x1A cls 0) | Diesel filter / overloaded | Дизл. Фильтp / зacopилcя | 220 b1.2 / b1.3 → “Diesel filter / overloaded” (which of 0x3A/0x74 not resolved) |
| 75 | 2 | 0x13 | строка | `5DB84` | 0x322 | — | Engine / preheating | Двигaтeль / пpoгpeвaeтcя | — |
| 76 | 1 | 0x13 | строка | `43D14` | 0x2D4 | — | Transmission / adjusted | Transmission / adjusted | — |
| 77 | 1 | 0x13 | строка | `43D1E` | 0x2D5 | — | Transmission / adapt.Mode | Transmission / adapt.Mode | — |
| 78 | 1 | 0x13 | строка | `43D28` | 0x2D6 | — | Indicat.Mode / lockup on | Indicat.Mode / lockup on | — |
| 79 | 1 | 0x13 | строка | `43D32` | 0x2D7 | — | Indicat.Mode / lockup off | Indicat.Mode / lockup off | — |
