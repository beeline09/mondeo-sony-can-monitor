# 01. Образ прошивки, версии и инструментарий

## Анализируемый образ

`build/cluster-fw/img/1122-preFL-main.bin` — главный флеш приборки, extracted из VBF «Прошивка мотрал приборки 1122»
(файл `3 файла для Форскан Convers+(IPC).zip` в папке UCDS).

| Параметр | Значение |
|---|---|
| Part number | AM2T-14C026-CF (одинаковый у pre-FL 1122 и «межрест» 1122) |
| Формат источника | VBF («VBF CONVERT», Volvo-стиль заголовка), назначение — IPC, diag ID 0x720, сеть «CAN medium speed main network» |
| Сегмент erase | {0x5000, 0xFB000} — образ 1 028 096 байт, загружается с 0x5000, конец 0x100000 |
| Процессор | ARM7TDMI, big-endian, код Thumb (адреса функций в таблицах нечётные) |
| ОЗУ | 0x40000000…0x40020000; при старте обнуляется всё выше 0x40000810 |
| CAN-контроллеры | 0xFC094000 — шина 0 (**MM-CAN**, «шина ГУ»: ГУ, Bluetooth/USB-модуль, адаптер, диагностика мультимедийных модулей) и 0xFC0A0000 — шина 1 (**MS-CAN**, «шина авто»: блоки кузова, BCM, PCM…, сюда приходит тестер) |
| Иконки | data-flash 0x30000000… (0x3000xxxx в таблицах меню) |

Названия шин (поправка 2026-12-24): раньше шина 0 здесь и в `gen-*` называлась HS-CAN — это ошибка. Шина 0 — это
MM-CAN (мультимедиа и комфорт: Sony, Bluetooth/USB-модуль, адаптер), шина 1 — MS-CAN (шина авто: PCM, ABS, BCM… и
диагностический тестер, который приборка шлюзует на MM-CAN). Это видно по направлению диагностики в прошивке:
запросы 0x7DF/0x720… приходят на шине 1 и уходят на шину 0 как 0x770…0x773/0x735/0x727/0x7A4, ответы 0x778…0x77B/
0x72F/0x73D/0x7AC приходят на шине 0 и уходят на шину 1; совпадает и с блогом автора (пины 15/16+18/19 — MM-CAN,
22/23 — MS-CAN).

Шина 0/1 для *принимаемых* сообщений закодирована в таблице хэшей как `ID | bus << 11`. Для *передаваемых*
сообщений биты 11…12 слова ID — это не шина, а «тег» (группа почтовых ящиков); настоящая шина определяется через
таблицу дескрипторов 0x708C4 → контроллер (0x709B0). Подробности в [07-cluster-transmit.md](07-cluster-transmit.md).

## Версии

Все extracted образы лежат в `build/cluster-fw/img/versions/` (формат `<версия>_00005000.bin`, одинаковый размер):

| Файл | Что это | Отличия от preFL 1122 |
|---|---|---|
| `preFL-1122_00005000.bin` | дорестайлинг, «1122» (анализируемый) | — |
| `mFL-1122_00005000.bin` | «межрест» 1122, тот же part number | 79 байт в 12 диапазонах: 0x2B356, 0x30CCB–0x30F8F (диагностика/конфигурация), 0x3D43D–0x3D465, 0x6ADE8, и область данных 0xC4F00–0x427 (в preFL там таблица, в mFL — заполнение 0xEF) |
| `FL-1412_00005000.bin` | рестайлинг, CS7T-14C026-CD | другое поколение кода: совпадает ~20 % байт, строки сдвинуты примерно на +0xC7B8, нет строки «DigiSpeedo» |
| `FL-1507f_00005000.bin` | рестайлинг, из VBF `main_1507f__X9FD***********450` (имя файла — чужой VIN, замаскирован) | то же, ~19 % совпадения |

Рестайлинговые прошивки не анализировались: таблицы и адреса из этих документов для них неверны.

## Рабочее пространство `build/cluster-fw/` (git-ignored)

Скрипты разбора опубликованы в репозитории — `docs/ai-agents/cluster-fw/tools/` (файлы `.py`, `ghidra-scripts/`, `msgcentre/`, `nav/`);
образы прошивки, проект Ghidra, декомпилят и индексы — только в рабочем пространстве, они в репозиторий не входят.
Чтобы повторить разбор, скрипты копируют в `build/cluster-fw/tools/` (или делают туда символическую ссылку) и запускают
из `build/cluster-fw/` с относительными путями, как в таблице ниже.

| Путь | Содержимое |
|---|---|
| `img/` | исходные VBF, извлечённые образы preFL: `1122-preFL-main.bin` (анализируемый, 1 МБ) и `1122-preFL-flash.bin` (2 МБ — **внешняя data-flash 0x30000000**: шрифты, иконки и тексты дисплея, а не внутренний флеш; см. [10-materials.md](10-materials.md), в т. ч. как вырезать образ из VBF — старые `*.vbf.bin` неверны), `versions/` |
| `ghidra-proj/ClusterIPC` | проект Ghidra 11.4.2 (нужен JDK 21); сам Ghidra в `tools/ghidra-11.4.2` |
| `tools/ghidra-scripts/` | `PrepCluster.java` (подготовка: big-endian, base 0x5000, создание функций), `SeedCode.java`, `TopConstants.java`, `AnalysisReport.java`, `ExportAll.java` (полный экспорт декомпилята) |
| `ghidra-logs/` | журналы headless-анализа и экспорта |
| `out/decomp.c` | полный декомпилят: 74 МБ, 12 480 функций; шапка каждой функции `// ===== FUN_xxxxxxxx arm? size=N` |
| `out/decomp.c.idx` | индекс: `адрес смещение_в_файле режим` |
| `out/decomp.c.xref`, `.callers`, `.ramxref`, `.signals`, `.sigmap.tsv`, `.sigmap.get` | индексы, построенные скриптами ниже |
| `out/msgtable-bus0.txt`, `rxtable.txt`, `bus0-signals.txt`, `strings.txt`, `constants.txt` | ранние выгрузки |
| `dl/`, `x/`, `tools/dl.py`, `tools/unzip_safe.py`, `tools/vbf2bin.py` | загрузка и распаковка материалов папки, разбор VBF (тело 2.x: адрес, длина, содержимое — с подписью `7C C7 55 AA AA 55 C7 F0` в начале) |

## Скрипты `tools/` (все запускаются `python3 -I`, пути — аргументами)

| Скрипт | Что делает | Типовой вызов |
|---|---|---|
| `fn.py` | печатает декомпилированные функции по адресам (чётным), подставляя значения литералов `DAT_xxxxxxxx=0xVALUE` и строки/байты по указателям | `fn.py out/decomp.c img/1122-preFL-main.bin 2bd7a,2c0bc` |
| `xref.py` | `build` → `.xref` (функция → значение литерала), `.callers` (кого → кто); `ram <addr>` — функции, чьи литералы равны адресу; `val <v>` — где используется константа | `xref.py out/decomp.c img/… build` |
| `ramxref.py` | то же с учётом `DAT_x + off` (поля структур через базовый указатель); `ram <lo> <hi>`, `fn <addrs>` | `ramxref.py … ram 4000A47C 4000A47E` |
| `msgtable.py` | таблица принимаемых сообщений | `msgtable.py img/1122-preFL-main.bin [bus]` |
| `signals.py` | слой сигналов: copy-out → поля → getters → потребители; `msg <raw buffer>`, `field <addr>`, `getters <lo> <hi>`, `who <fns>`, `dbg` | `signals.py out/decomp.c who 62c54` |
| `sigmap.py` | **битовая карта**: интерпретирует C-текст copy-out и raw getters, каждый бит поля доводит до бита кадра; `build` (≈10 мин), `rawget`, `msg <id>`, `table`, `dbg <fns>` | `sigmap.py out/decomp.c msg 2D5` |
| `strrange.py` | строки, на которые ссылаются функции в диапазоне адресов | `strrange.py out/decomp.c.idx out/decomp.c img/… 5c600 69a00 4` |
| `be_dis.py` | дизассемблер objdump (arm-none-eabi) big-endian, режим thumb/arm, только чётные адреса | `be_dis.py img/… 0x5000 0x2bcd6 0x72 thumb` |
| `mkdoc.py` | генерирует `docs/ai-agents/cluster-fw/gen-rx-table.md`, `gen-tx-table.md`, `gen-signals.md` | `mkdoc.py out/decomp.c docs/ai-agents/cluster-fw` |
| `callers.py` | кто кого вызывает по тексту декомпилята: `callers.py out/decomp.c 69358,69e50` — кто вызывает перечисленные; `-callees <addr>` — кого вызывает функция | `callers.py out/decomp.c 694d8`
| `fieldxref.py` | кто читает и пишет поля структуры в ОЗУ: `fieldxref.py out/decomp.c img/1122-preFL-main.bin <lo> <hi>` — диапазон байтов; понимает `DAT_x + off` и локальные псевдонимы базового указателя (`iVar1 = DAT_…`), выдаёт `FIELD=R/W` по функциям | `fieldxref.py … 4000AD30 4000AD48` |
| `site_mscan_frames.py` | черновики описаний кадров MS-CAN для сайта (текст по битам) из `mechanics.json` | `site_mscan_frames.py mechanics.json <dir>` |
| `dataflash_strings.py` | тексты data-flash (файл `*-flash.vbf`): `dump [lo hi]`, `unique [lo hi]`, `doc <out.md>` → `gen-dataflash-strings.md` | `dataflash_strings.py doc img/1122-preFL-flash.bin docs/ai-agents/cluster-fw/gen-dataflash-strings.md` |

Порядок воспроизведения с нуля: `vbf2bin.py` → Ghidra headless (`PrepCluster.java`, `SeedCode.java`, `ExportAll.java`) →
`xref.py build` → `ramxref.py build` → `signals.py build` → `sigmap.py build` (+`rawget`) → `mkdoc.py` → `dataflash_strings.py doc`.

Приём, без которого я дважды ошибся: раскладку битов в буферах TX/RX сверяйте с дизассемблером (`be_dis.py`,
пятый аргумент — любой, значит Thumb), а не с декомпилятом: `ldrh/strh` на big-endian даёт старший байт слова
по младшему адресу, и Ghidra печатает битовые поля слова без привязки к байтам кадра. Там, где в тексте
декомпилята `*(ushort *)(DAT_x + 4)`, биты 8…15 слова — байт буфера с индексом +4, биты 0…7 — байт +5.

## Особенности декомпилята, о которых надо помнить

* Сдвиги: `(x << a) >> b` в тексте — это выделение бит `b-a … 31-a`; Ghidra печатает `>>` и для арифметического, и для логического сдвига (внутри `cast (uint)` сдвиг всегда логический).
* `DAT_xxxxxxxx=0xVALUE` — литерал из пула констант; `DAT_x[k]` в выражении вида `uVar1 = DAT_…=0x40006F70[1]` — обращение по *типизированному* указателю: `k` считается в элементах типа переменной слева (`ushort` → 2 байта), т.е. смещение 2, а не 1.
* Литеральные значения печатаются в верхнем регистре — регулярные выражения должны допускать `[0-9A-F]`.
* Маленькие «функции» размером 2 байта по чётным адресам (`FUN_0004b7c4` и т.п.) — это `bx lr`-заглушки/пул литералов, а не код.
* Верхние строки декомпилята некоторых функций содержат мусор от регистров (`unaff_r*`, `in_r12`) — ориентироваться на вызовы и записи в память.
