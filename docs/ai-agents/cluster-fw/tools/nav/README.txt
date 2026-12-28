Скрипты сверки картинки приборки со стендом. Сервер стенда — ConversPlusSimulator (tools/cluster_web.py),
по умолчанию порт 8765 (key.sh и nav_page_watch.py читают его из $STAND_PORT / $STAND_URL).

  state_shot.py BASE_URL OUT.png [scale]     кадр дисплея из /api/state в PNG (как на странице); нужен Pillow
  fbpng.py                                  кадр (индексы палитры) и палитра из /api/state → изображение
  key.sh KEY [hold_s] [pause_s]              нажать и отпустить кнопку приборки через /api/cmd
  nav_page_watch.py OUTDIR SECONDS [restart] записывать каждое состояние экрана (restart ≠ 0 — с перезапуском прошивки)
  nav_match.py CAPDIR PNGALL OUT.tsv        лучшее совпадение окна иконки (334,36; 58×80) для каждого кадра
  nav_layers.py CAPS PNGALL OUTDIR          проверка двухслойных стрелок + исходные 58×80
  nav_offset.py CAPS PNGALL                 найти точное смещение окна иконки
  nav_process2.py OUTDIR [SHEET.png]        PNG 106×143 для приложения из $NAV_CAPS (по умолчанию /tmp/zc_main/navcaps4)
  build_doc20.py DRAFT DST CAPS PNGALL DOCS собрать главу 20 документации (со сверкой всех 57 кадров)

PNGALL — папка png_all/ с декодированными картинками (глава 20; в репозиторий не входит).
Скрипты, говорившие с адаптером текстовым протоколом (nav_capture, nav_session, stand_client), убраны вместе с ним.
