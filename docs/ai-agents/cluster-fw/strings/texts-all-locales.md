# Тексты приборки по языкам

Код — имя набора, номер строки в наборе и адрес английского текста (data-flash: 0x30000000 + смещение; для меню — адрес записи в главном образе). Буквы — коды шрифта приборки: 0x8B… — кириллица без латинских двойников, 0x0B…0x1F и 0x07 — латинские буквы с диакритикой; кириллица под латинскими кодами (А В Е К М Н О Р С Т Х а е о р с у х) восстановлена по словам, где есть своя кириллическая буква. Блоки языков в data-flash: EN 0ADA38…0B7CE8, DE 0B7CE8…0BDC60, IT 0BDC60…0C2FB0, FR 0C2FB0…0C83AC, ES 0C83AC…0CD67C, TR 0CD67C…0D28CC, RU 0D28CC…0D7B68, NL 0D7B68…0DCEF8, PL 0DCEF8…0E2020, SV 0E2020…0E7468, PT 0E7468…10A9C0.

Генерация: `tools/texts.py table img/1122-preFL-flash.bin <этот файл> --main img/1122-preFL-main.bin`.

## Выровненные наборы

### VOLUME (10)

| Код | EN | DE | IT | FR | ES | TR | RU | NL | PL | SV | PT |
|---|---|---|---|---|---|---|---|---|---|---|---|
| VOL-01 @0AD853 | Volume | Lautstärke | Volume | Volume | Volumen | Ses seviyesi | Громкость | Volume | Głośność | Volym | Volume de som |
| VOL-02 @0AD877 | Volume TA | Lautstärke TA | Volume TA | Volume TA | Volumen TA | TA ses seviyesi | Громкость TA | Volume TA | Głośność TA | Volym TA | Vol. de som TA |
| VOL-03 @0AD89F | Volume phone | Laut. Telefon | Volume telefono | Vol. Téléphone | Volum. telf. | Tel. ses seviyesi | Громк. телеф. | Volume telefoon | Głośn. telefonu | Telefonvolym | Vol.som telef. |
| VOL-04 @0AD8C7 | Volume nav. | Lautst. Nav. | Volume nav. | Vol. Navigation | Volum. nav. | Nav. ses seviyesi | Громк.навиг.сист | Volume nav. | Głośn. nawig. | Volym nav. | Vol.som naveg. |
| VOL-05 @0AD8EF | Volume voice | Laut. Sprache | Volume voce | Vol. Com. voc. | Volumen de voz | Kon. ses sev. | Громк. голоса | Volume stem | Głośn. dŹwiĖku | Volym språk | Vol. de voz |
| VOL-06 @0AD93F | Volume | Lautstärke | Volume | Volume | Volumen | Ses seviyesi | Громкость | Volume | Głośność | Volym | Volume de som |
| VOL-07 @0AD96B | Volume TA | Lautstärke TA | Volume TA | Volume TA | Volumen TA | TA ses seviyesi | Громкость TA | Volume TA | Głośność TA | Volym TA | Vol. de som TA |
| VOL-08 @0AD99B | Volume phone | Laut. Telefon | Volume telefono | Vol. Téléphone | Volum. telf. | Tel. ses seviyesi | Громк. телеф. | Volume telefoon | Głośn. telefonu | Telefonvolym | Vol.som telef. |
| VOL-09 @0AD9CB | Volume nav. | Lautst. Nav. | Volume nav. | Vol. Navigation | Volum. nav. | Nav. ses seviyesi | Громк.навиг.сист | Volume nav. | Głośn. nawig. | Volym nav. | Vol.som naveg. |
| VOL-10 @0AD9FB | Volume voice | Laut. Sprache | Volume voce | Vol. Com. voc. | Volumen de voz | Kon. ses sev. | Громк. голоса | Volume stem | Głośn. dŹwiĖku | Volym språk | Vol. de voz |

### PHONE (28)

| Код | EN | DE | IT | FR | ES | TR | RU | NL | PL | SV | PT |
|---|---|---|---|---|---|---|---|---|---|---|---|
| PHONE-01 @0ADA39 | Phone | Telefon | Telefono  | Téléphone | Teléfono  | Telefon | Телефон | Telefoon  | nieobsługiwane  | Telefon | Telefone  |
| PHONE-02 @0ADA3F | Connected | Verbunden | Connesso  | Connecté  | Conectado | Bağlandı  | Соединенный | Verbonden | Telefon w | Ansluten  | Ligação estabelecida  |
| PHONE-03 @0ADA49 | End call  | Auflegen  | Fine ch.  | Raccr.  | Colgar  | Bitir | 3ак.зво | Inhaken | trybie prywatnym  | Avsluta | Term.ch.  |
| PHONE-04 @0ADA53 | Conference  | Wählen  | Composiz. | Composer  | Marcando  | Arıyor  | Набор номера  | Bellen  | Wycisz dŹwiĖk | Ringer upp  | A marcar  |
| PHONE-05 @0ADA5F | Dialling  | Eingehend | In arrivo | Appel entrant | Entrante  | Gelen arama | Входящий  | Inkomend  | Konferencja | Inkommande  | Entrada de chamada  |
| PHONE-06 @0ADA69 | Incoming  | Annehm. | Accetta | Accepter  | Aceptar | Kabul et  | Принять | Aannem. | Sterowanie głosowe  | Godkänn | Atd.ch. |
| PHONE-07 @0ADA73 | Accept  | Ablehnen  | Rifiuta | Refuser | Rechaz. | Reddet  | Отказ.  | Weigeren  | NiemoŻliwe  | Inte OK | Rej.ch. |
| PHONE-08 @0ADA7B | Reject  | nicht bereit  | Non pronto  | Pas prêt  | No está listo | Hazır değil | He готов  | Niet gereed | ProszĖ mówić  | inte klar | Não está disponível |
| PHONE-09 @0ADA83 | not ready | Nummer nicht  | Numero  | Numéro non  | Número no | Numara  | Номер абонентать  | Nummer niet | Telefon:  | Numret  | O número não  |
| PHONE-10 @0ADA8D | Number  | erreichbar  | non raggiungibile | disponible  | localizable | ulaşılamaz  | недоступен  | bereikbaar  | Telefon jest  | kan inte nås  | responde  |
| PHONE-11 @0ADA95 | unobtainable  | Keine Verbindung  | Nessun collegamento | Pas de liaison  | Sin conexión  | Telefona  | Нет связи c | Geen verbinding |  | Ingen anslutning  | Telefone  |
| PHONE-12 @0ADAA3 | No link to  | zum Telefon | al telefono | avec le téléphone | con el teléfono | bağlantı yok  | телефоном | met telefoon  |  | till telefon  | sem conexão |
| PHONE-13 @0ADAAF | phone | Initialisiere | Inizializzazione  | Etablissement de la | Inicializada  | Bağlantıyı  | Инициализация | Initialiseren |  | Initiering  | A inicializar |
| PHONE-14 @0ADAB5 | Initialising  | Verbindung  | Collegamento  | communication | conexión  | başlat  | соединения  | verbinding  |  | anslutning  | a ligação |
| PHONE-15 @0ADAC3 | connection  | belegt  | è occupato  | occupé  | ocupado | meşgul  | занят | bezet |  | upptagen  | está ocupado  |
| PHONE-16 @0ADACF | busy  | VR aktiv  | VR attivo | VR actif  | Recon. voz actv.  | VR aktif  | B телефоне  | VR actief |  | VR-aktiv  | Modo VR activo  |
| PHONE-17 @0ADAD5 | VR active | im Telefon  | nel telefono  | dans le téléphone | teléfono  | telefonda | VR активирован  | in telefoon |  | i telefonen | no telefone |
| PHONE-18 @0ADADF | in phone  | Gerät nicht | L'apparecchio non è | Appareil non  | Aparato no  | Cihaz | Устройство  | Toestel niet  |  | Apparaten | Aparelho não é  |
| PHONE-19 @0ADAE9 | Device not  | unterstützt | supportato  | accepté | soportado | desteklenmiyor  | не поддерживается | ondersteund |  | stöds inte  | compatível  |
| PHONE-20 @0ADAF5 | supported | Telefon im  | Telefono  | Téléphone en  | Teléfono en | Telefon | Телефон в | Telefoon in |  | Telefon i | Telefone no |
| PHONE-21 @0ADAFF | Phone in  | privat Mode | in modalità privata | mode privé  | modo privado  | özel modda  | частном режиме  | privémodus  |  | privatläge  | modo discreto |
| PHONE-22 @0ADB09 | private | Audio mute  | Audio muto  | Couper son  | Audio en modo silencio  | Audio mute  | 3вук выключен | Stilschakeling  |  | Tyst läge | Sem som |
| PHONE-23 @0ADB11 | Audio mute  | Konferenz | Conferenza  | Conférence  | Conferencia | Konferans | Конференция | Conferentie |  | Konferens | Conferência |
| PHONE-24 @0ADB1D | Voice Ctrl  | Sprachkommando  | Comando vocale  | Commande vocale | Control por voz | Sesli yönlendirme | Голосов. управ  | Stembediening |  | Språkstyrning | Controlo-voz  |
| PHONE-25 @0ADB29 | Pls. Speak  | Nicht möglich | Non consentito  | Impossible  | No es posible | Mümkün değil  | He разрешено  | Niet toegestaan |  | Inte tillåten | Não autorizado  |
| PHONE-26 @0ADB35 | Not allow.  | Bitte sprechen  | Parlare | Parler maintenant | Hable, por favor  | Lütfen konuşun  | Пожал., говорите  | aub spreken |  | Vänligen tala | Fale, s.f.f.  |
| PHONE-27 @0ADB41 | Phone:  | Telefon:  | Telefono: | Téléphone : | Teléfono: | Telefon:  | Телефон:  | Telefoon: |  | Telefon:  | Telefone: |
| PHONE-28 @0ADB49 | Phone | Telefon ist | Il telefono | Téléphone | El teléfono está  | Telefon | Телефон | Telefoon is |  | Telefonen | Telefone  |

### AUX-CD (12)

| Код | EN | DE | IT | FR | ES | TR | RU | NL | PL | SV | PT |
|---|---|---|---|---|---|---|---|---|---|---|---|
| AUX-CD-01 @0B1BD7 | Seeking...  |  | Cerca...  | Recherche...  | Buscando... | Arıyor... | Поиск...  | Zoeken... |  | Söker...  |  |
| AUX-CD-02 @0B1BE3 | Insert CD |  | Inserisci CD  | Introduire CD | Introducir CD | CD tak  | Вставить CD | Plaatsen CD |  | Mata in CD  |  |
| AUX-CD-03 @0B1BED | Changer - CD  |  | Changer - CD  | Changeur CD | Cargador de CD's  | Cd değiştirici  | Устр. Смены CD  | Wisselaar - CD  |  | Växlare- CD |  |
| AUX-CD-04 @0B1BFB | VIN Error |  | Errore VIN  | Erreur VIN  | Error VIN | VIN hatası  | Ошибка VIN  | VIN-fout  |  | VIN-fel |  |
| AUX-CD-05 @0B1C05 | Mech. Error |  | Errore meccanico  | Erreur mécanique  | Error mecánico  | Mekanik hata  | Ошибка механики | Mech. fout  |  | Mek.fel |  |
| AUX-CD-06 @0B1C11 | Overheated  |  | Sovrariscaldamento  | Surchauffe  | Sobrecalentamiento  | Aşırı ısınma  | Перегрев  | Oververhitting  |  | Överhettning  |  |
| AUX-CD-07 @0B1C1D | Bad CD  |  | CD difettoso  | CD erroné | CD erróneo  | Yanlış CD | Плохой CD | Slechte CD  |  | Felaktig CD |  |
| AUX-CD-08 @0B1C25 | Loading CD  |  | Caricamento CD  | Chargement du CD  | Cargando CD | CD yükle  | 3агрузка CD | Laden CD  |  | Laddar CD |  |
| AUX-CD-09 @0B1C31 | Reading CD  |  | Lettura CD  | Lecture CD  | Leyendo CD  | CD oku  | Чтение CD | Lezen CD  |  | Läser CD  |  |
| AUX-CD-10 @0B1C3D | Check CD  |  | Verifica CD | Contrôler CD  | Comprob. CD | CD kontrol et | Проверка CD | Controleren CD  |  | Kontrollera CD  |  |
| AUX-CD-11 @0B1C47 | CD not readable |  | CD non leggibile  | CD illisible  | CD ilegible | CD okunamıyor | Нечитаемый CD | CD onleesbaar |  | CD oläsbar  |  |
| AUX-CD-12 @0B1C57 | No CD |  | Nessun CD | Pas de CD | Ningún CD | CD yok  | Нет CD  | Geen CD |  | Ingen CD  |  |

### SERVICE (11)

| Код | EN | DE | IT | FR | ES | TR | RU | NL | PL | SV | PT |
|---|---|---|---|---|---|---|---|---|---|---|---|
| SERVICE-01 @0B2865 | Next Service  | Ölwechsel | Cambio olio | Vidange | Cambio de aceite  | Yağ değişimi  | Смена масла | Olieverversing  | Wymiana Oleju | Oljeservice | Mudar o óleo  |
| SERVICE-02 @0B2873 | Service Info  | Wechsel | Service successivo  | Prochaine vidange | Próximo cambio  | Sonraki yağ değişimi  | Следующ. техобсл. | Volgende beurt  | Wymiana | Nästa service | Próxima revisão |
| SERVICE-03 @0B2881 | not | Wartungs-Info | Service Info  | Info révision | Información de servicio | Servis bilgisi  | Информация  | Onderhoudsinfo  | Informacja dot. Serwisu | Serviceinfo | Informação s/revisão  |
| SERVICE-04 @0B2885 | available | nicht | non | non | no  | hazır | o техобслуживании | niet  | nie-  | inte  | não |
| SERVICE-05 @0B288F | Service oil | verfügbar | disponibile | disponible  | disponible  | değil | недоступна  | beschikbaar | dostĖpna  | tillgänglig | disponível  |
| SERVICE-06 @0B289B | now ! | Bitte jetzt | Cambiare olio | Effectuer vidange | Cambie el aceite  | Lütfen şimdi  | Сменить масло | Ververs olie  | ProszĖ teraz  | Oljeservice | Mude o óleo |
| SERVICE-07 @0B28A1 | due | Öl wechseln ! | ora!  | maintenant !  | inmediatamente  | yağ değiştirin  | немедленно! | nu !  | wymienić olej ! | nu !  | imediatamente!  |
| SERVICE-08 @0B28A5 | days  | in  | in  | dans  | en  | due   | через | in  | za  | om  | em  |
| SERVICE-09 @0B28AB | or  | Tagen | giorni  | jours | días  | gün olarak  | дней  | dagen | dni | dagar | dias  |
| SERVICE-10 @0B28AF | day | oder  |  | ou  |  | veya  | или | of  | lub | eller | ou  |
| SERVICE-11 |  | Tag |  | jours |  | gün olarak  | день  | dag | dzień | dag | dias  |

### Меню — имена пунктов главного образа (10 слотов: EN DE IT FR ES TR RU NL PL SV)

| Код | EN | DE | IT | FR | ES | TR | RU | NL | PL | SV |
|---|---|---|---|---|---|---|---|---|---|---|
| MENU-07BA40 | Navigation | Navigation | Navigazione | Navigation | Navegación | Navigasyon | Навигация | Navigatie | Nawigacja | Navigation |
| MENU-07BA88 | CD | CD | CD   | CD | CD | CD | Компакт-диск | CD | CD | CD |
| MENU-07BAD0 | CD Changer | CD Wechsler | CD Changer | Changeur CD | Cargador de CDs | CD değiştirici | Устройст. смены CD | CD-wisselaar | Zmieniacz płyt CD | CD-växlare |
| MENU-07BB18 | SD card | SD card | SD card | SD card | SD card | SD card | SD card | SD card | SD card | SD card |
| MENU-07BB60 | Radio | Radio | Radio | Radio | Radio | Radyo | Радио | Radio | Radio | Radio |
| MENU-07BBA8 | Auxiliary input | Auxiliary Eingang | Entrata ausiliaria | Entrée auxiliaire | Entrada auxiliar | ılave giriş | Дополнит. вход | Aux-ingang | wejście Auxiliary  | Hjälpingång |
| MENU-07BBF0 | Phone | Telefon | Telefono | Téléphone | Teléfono | Telefon | Телефон | Telefoon | Telefon | Telefon |
| MENU-07BC38 | Trip computer | Bordcomputer | Computer di bordo | Ordinateur de bord | Ordenador de a bordo | Araç bilgisayarı | Дорожный компютер | Tripcomputer | Komputer pokładowy | Färddator |
| MENU-07BC80 | Settings | Einstellungen | Impostazioni | Réglages | Configuraciones | Ayarlar | Настройки | Instellingen | Ustawienia | Inställningar |
| MENU-07BCC8 | Auxiliary input | Auxiliary Eingang | Entrata ausiliaria | Entrée auxiliaire | Entrada auxiliar | ılave giriş | Дополнит. вход | Aux-ingang | wejście Auxiliary  | Hjälpingång |
| MENU-07BDE0 |  |  |  |  | 0 |  |  |  |  | 0 |
| MENU-07BE10 | Nach Hause | Base | Retour dom. | Casa | Başa dön | Дoмa | Naar huis | Do domu | Hem | Retorno casa |
| MENU-07BE28 | Naar huis | Do domu | Hem | Retorno casa | ⟨01⟩Gp ⟨01⟩Gp ⟨01⟩Gp ⟨01⟩Gp ⟨01⟩Gp  |  |  |  |  |  |
| MENU-07BE58 | Zielspeicher | Favoriti utente | Favoris util. | Favorit. usuar. | Kullanıcı fav. | Люб. пoльзв. | Favor.Gebruik. | Ulubione uŻyt. | Favoriter | Fav. do utiliz. |
| MENU-07BE70 | Favor.Gebruik. | Ulubione uŻyt. | Favoriter | Fav. do utiliz. | ⟨01⟩Gp ⟨01⟩Gp ⟨01⟩Gp ⟨01⟩Gp  |  |  |  |  |  |
| MENU-07BEA0 | Zielspeich. A-Z | Favoriti A-Z | Favorits A-Z | Favoritos A-Z | Favoriler A-Z | Фaвopиты A-Z | Favor. A-Z | Ulubione A-Z | Favoriter A-Z | Fav. de A a Z |
| MENU-07BEB8 | Favor. A-Z | Ulubione A-Z | Favoriter A-Z | Fav. de A a Z | ⟨01⟩Gp ⟨01⟩Gp ⟨01⟩Gp  |  |  |  |  |  |
| MENU-07BEE8 | Letzte Ziele | Ultima dest. | Dern. dest. | Últimos dest. | Son hedefler | Пocл.иcпoльз | Laatste best. | Ost. okr. cele | Sist använda | Último destino |
| MENU-07BF00 | Laatste best. | Ost. okr. cele | Sist använda | Último destino | ⟨01⟩Gp ⟨01⟩Gp  |  |  |  |  |  |
| MENU-07BF30 | Zielführ. Ende | Cancella guida | Term. guidage | Guía cancel. | Hed. reh. sonl. | Oтм. пpoвoдн. | Beg.веёind. | Koniec prow. | Avsluta guide | Ccl.guia dest. |
| MENU-080A10 |  | 0 |  | Station List | Station List | Station List | Station List | Station List | Station List | Station List |
| MENU-080A58 |  |  |  | FM | FM | FM | FM | FM | FM | FM |
| MENU-080AA0 |  |  |  | FM1 | FM1 | FM1 | FM1 | FM1 | FM1 | FM1 |
| MENU-080AE8 |  |  |  | FM2 | FM2 | FM2 | FM2 | FM2 | FM2 | FM2 |
| MENU-080B30 |  |  |  | FM3 | FM3 | FM3 | FM3 | FM3 | FM3 | FM3 |
| MENU-080B78 |  |  |  | FM-AST | FM-AST | FM-AST | FM-AST | FM-AST | FM-AST | FM-AST |
| MENU-080BC0 |  |  |  | DAB | DAB | DAB | DAB | DAB | DAB | DAB |
| MENU-080C08 |  |  |  | AM | AM | AM | AM | AM | AM | AM |
| MENU-080C50 |  |  |  | AM-AST | AM-AST | AM-AST | AM-AST | AM-AST | AM-AST | AM-AST |
| MENU-081A90 | Verbind.Status | Stato chiam. | Etat liaison | Estado llam. | Bağl. durumu | Cтaтyc звoн. | Oproepstatus | Status poł⟨05⟩cz. | Samtalsstatus | Progr.chama. |
| MENU-081AD8 | Wahlwiederhol. | Rip. ult. num. | Rép. der. appel | Repet. llam. | Seçimi tekrarla | Пepeзвoнить | Kiesherhaling | Pon. wybier. | Återuppringn. | Ligar novam. |
| MENU-081B20 | Telefonbuch | Rubrica | Annuaire | Agenda | Telefon reh. | Teлeф. книгa | Telefoonboek | Spis telefonów | Telefonbok | List. telefon. |
| MENU-081B68 | Entgangene Anrufe | Chiamate perse | Appels manqués | Llamadas perdidas | Cevapsız arama | Пpoпyщ. вызoвы | Gemiste oproepen | Poł⟨05⟩cz. nieodebr. | Missade samtal | Chamad perdidas |
| MENU-081BB0 | Eingeg. Anrufe | Ult. chiam. ric. | Appels reçus | Llam. entr. | Gelen aramalar | Bxoд. звoн. | Bin.gek.opr. | Rozm. przych. | Sist in-samtal | Cham.receb. |
| MENU-081BF8 | Gewählte Num. | Ult. ch. eff. | Num. compos. | Llam. salient. | Aranan num. | Иcx. звoн. | Gev. Nrs. | Wybier. num. | Sist ut-samtal | Núm. marc. |

## Прочие тексты — страницы и строки между ними по языкам (333)

| Где | Окно | EN | DE | IT | FR | ES | TR | RU | NL | PL | SV | PT |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| страница 51 | '51 | Loading data `@0B096D` | Helligkeit `@0B6146` | Attenuazione `@0BB416` | Luminosité `@0C135A` | Intensidad `@0C6766` | Karartma `@0CBB02` | Светлость `@0D0D1A` | Dimmen `@0D5FF6` | Ściemnianie `@0DB256` | Nedtoning `@0E050A` | Red.int.luz `@0E57CA` |
| страница 51 | '51 | Loading data `@0B09A1` | Helligkeit `@0B617A` | Attenuazione `@0BB44A` | Luminosité `@0C138E` | Intensidad `@0C679A` | Karartma `@0CBB32` | Светлость `@0D0D4E` | Dimmen `@0D6026` | Ściemnianie `@0DB28A` | Nedtoning `@0E053E` | Red.int.luz `@0E57FE` |
| страница 51 | '51 |  | Helligkeit `@0B61AE` | Attenuazione `@0BB47E` | Luminosité `@0C13C2` | Intensidad `@0C67CE` | Karartma `@0CBB62` | Светлость `@0D0D82` | Dimmen `@0D6056` | Ściemnianie `@0DB2BE` | Nedtoning `@0E0572` | Red.int.luz `@0E5832` |
| страница 51 | '51 |  | Helligkeit `@0B61E2` | Attenuazione `@0BB4B2` | Luminosité `@0C13F6` | Intensidad `@0C6802` | Karartma `@0CBB92` | Светлость `@0D0DB6` | Dimmen `@0D6086` | Ściemnianie `@0DB2F2` | Nedtoning `@0E05A6` | Red.int.luz `@0E5866` |
| страница 51 | '51 |  | Helligkeit `@0B6216` | Attenuazione `@0BB4E6` | Luminosité `@0C142A` | Intensidad `@0C6836` | Karartma `@0CBBC2` | Светлость `@0D0DEA` | Dimmen `@0D60B6` | Ściemnianie `@0DB326` | Nedtoning `@0E05DA` | Red.int.luz `@0E589A` |
| страница 51 | '51 |  | Helligkeit `@0B624A` | Attenuazione `@0BB51A` | Luminosité `@0C145E` | Intensidad `@0C686A` | Karartma `@0CBBF2` | Светлость `@0D0E1E` | Dimmen `@0D60E6` | Ściemnianie `@0DB35A` | Nedtoning `@0E060E` | Red.int.luz `@0E58CE` |
| страница 51 | '51 |  | Helligkeit `@0B627E` | Attenuazione `@0BB54E` | Luminosité `@0C1492` | Intensidad `@0C689E` | Karartma `@0CBC22` | Светлость `@0D0E52` | Dimmen `@0D6116` | Ściemnianie `@0DB38E` | Nedtoning `@0E0642` | Red.int.luz `@0E5902` |
| страница 51 | '51 |  | Helligkeit `@0B62B2` | Attenuazione `@0BB582` | Luminosité `@0C14C6` | Intensidad `@0C68D2` | Karartma `@0CBC52` | Светлость `@0D0E86` | Dimmen `@0D6146` | Ściemnianie `@0DB3C2` | Nedtoning `@0E0676` | Red.int.luz `@0E5936` |
| страница 51 | '51 |  | Helligkeit `@0B62E6` | Attenuazione `@0BB5B6` | Luminosité `@0C14FA` | Intensidad `@0C6906` | Karartma `@0CBC82` | Светлость `@0D0EBA` | Dimmen `@0D6176` | Ściemnianie `@0DB3F6` | Nedtoning `@0E06AA` | Red.int.luz `@0E596A` |
| страница 51 | '51 |  | Helligkeit `@0B631A` | Attenuazione `@0BB5EA` | Luminosité `@0C152E` | Intensidad `@0C693A` | Karartma `@0CBCB2` | Светлость `@0D0EEE` | Dimmen `@0D61A6` | Ściemnianie `@0DB42A` | Nedtoning `@0E06DE` | Red.int.luz `@0E599E` |
| страница 51 | '51 |  | Helligkeit `@0B634E` | Attenuazione `@0BB61E` | Luminosité `@0C1562` | Intensidad `@0C696E` | Karartma `@0CBCE2` | Светлость `@0D0F22` | Dimmen `@0D61D6` | Ściemnianie `@0DB45E` | Nedtoning `@0E0712` | Red.int.luz `@0E59D2` |
| страница 51 | '51 |  | Helligkeit `@0B6382` | Attenuazione `@0BB652` | Luminosité `@0C1596` | Intensidad `@0C69A2` | Karartma `@0CBD12` | Светлость `@0D0F56` | Dimmen `@0D6206` | Ściemnianie `@0DB492` | Nedtoning `@0E0746` | Red.int.luz `@0E5A06` |
| страница 51 | '51 |  | Helligkeit `@0B63B6` | Attenuazione `@0BB686` | Luminosité `@0C15CA` | Intensidad `@0C69D6` | Karartma `@0CBD42` | Светлость `@0D0F8A` | Dimmen `@0D6236` | Ściemnianie `@0DB4C6` | Nedtoning `@0E077A` | Red.int.luz `@0E5A3A` |
| страница 51 | '51 |  | Helligkeit `@0B63EA` | Attenuazione `@0BB6BA` | Luminosité `@0C15FE` | Intensidad `@0C6A0A` | Karartma `@0CBD72` | Светлость `@0D0FBE` | Dimmen `@0D6266` | Ściemnianie `@0DB4FA` | Nedtoning `@0E07AE` | Red.int.luz `@0E5A6E` |
| страница 51 | '51 |  | Helligkeit `@0B641E` | Attenuazione `@0BB6EE` | Luminosité `@0C1632` | Intensidad `@0C6A3E` | Karartma `@0CBDA2` | Светлость `@0D0FF2` | Dimmen `@0D6296` | Ściemnianie `@0DB52E` | Nedtoning `@0E07E2` | Red.int.luz `@0E5AA2` |
| страница 51 | '51 |  | Helligkeit `@0B6452` | Attenuazione `@0BB722` | Luminosité `@0C1666` | Intensidad `@0C6A72` | Karartma `@0CBDD2` | Светлость `@0D1026` | Dimmen `@0D62C6` | Ściemnianie `@0DB562` | Nedtoning `@0E0816` | Red.int.luz `@0E5AD6` |
| страница 51 | '51 |  | Helligkeit `@0B6486` | Attenuazione `@0BB756` | Luminosité `@0C169A` | Intensidad `@0C6AA6` | Karartma `@0CBE02` | Светлость `@0D105A` | Dimmen `@0D62F6` | Ściemnianie `@0DB596` | Nedtoning `@0E084A` | Red.int.luz `@0E5B0A` |
| страница 51 | '51 |  | Helligkeit `@0B64BA` | Attenuazione `@0BB78A` | Luminosité `@0C16CE` | Intensidad `@0C6ADA` | Karartma `@0CBE32` | Светлость `@0D108E` | Dimmen `@0D6326` | Ściemnianie `@0DB5CA` | Nedtoning `@0E087E` | Red.int.luz `@0E5B3E` |
| страница 51 | '51 |  | Helligkeit `@0B64EE` | Attenuazione `@0BB7BE` | Luminosité `@0C1702` | Intensidad `@0C6B0E` | Karartma `@0CBE62` | Светлость `@0D10C2` | Dimmen `@0D6356` | Ściemnianie `@0DB5FE` | Nedtoning `@0E08B2` | Red.int.luz `@0E5B72` |
| страница 51 | '51 |  | Helligkeit `@0B6522` | Attenuazione `@0BB7F2` | Luminosité `@0C1736` | Intensidad `@0C6B42` | Karartma `@0CBE92` | Светлость `@0D10F6` | Dimmen `@0D6386` | Ściemnianie `@0DB632` | Nedtoning `@0E08E6` | Red.int.luz `@0E5BA6` |
| страница 51 | '51 |  | Helligkeit `@0B6556` | Attenuazione `@0BB826` | Luminosité `@0C176A` | Intensidad `@0C6B76` | Karartma `@0CBEC2` | Светлость `@0D112A` | Dimmen `@0D63B6` | Ściemnianie `@0DB666` | Nedtoning `@0E091A` | Red.int.luz `@0E5BDA` |
| страница 51 | '51 |  | Lade Daten `@0B65AD` | Caricamento dati `@0BB87D` | Chargem. données `@0C17C1` | Cargando datos `@0C6BCD` | Yükleme verileri `@0CBF15` | 3агрузка данных `@0D1181` | Laden gegevens `@0D6409` | Wczyt. danych `@0DB6BD` | Laddar data `@0E0971` | A carreg. dados `@0E5C31` |
| страница 51 | '51 |  | Lade Daten `@0B65E1` | Caricamento dati `@0BB8B5` | Chargem. données `@0C17F9` | Cargando datos `@0C6C05` | Yükleme verileri `@0CBF4D` | 3агрузка данных `@0D11B9` | Laden gegevens `@0D6441` | Wczyt. danych `@0DB6F1` | Laddar data `@0E09A5` | A carreg. dados `@0E5C69` |
| страница 51 | '51 | Loading data `@0B0A36` | Lade Daten `@0B6672` | Caricamento dati `@0BB94E` | Chargem. données `@0C1892` | Cargando datos `@0C6C9A` | Yükleme verileri `@0CBFE6` | 3агрузка данных `@0D124E` | Laden gegevens `@0D64D6` | Wczyt. danych `@0DB786` | Laddar data `@0E0A36` | A carreg. dados `@0E5CFE` |
| страница 17 | '17 | Loading data `@0B0A6A` | Lade Daten `@0B66A6` | Caricamento dati `@0BB986` | Chargem. données `@0C18CA` | Cargando datos `@0C6CD2` | Yükleme verileri `@0CC01E` | 3агрузка данных `@0D1286` | Laden gegevens `@0D650E` | Wczyt. danych `@0DB7BE` | Laddar data `@0E0A6A` | A carreg. dados `@0E5D36` |
| страница 51 | '51 | Loading data `@0B0A9E` | Lade Daten `@0B66DA` | Caricamento dati `@0BB9BE` | Chargem. données `@0C1902` | Cargando datos `@0C6D0A` | Yükleme verileri `@0CC056` | 3агрузка данных `@0D12BE` | Laden gegevens `@0D6546` | Wczyt. danych `@0DB7F6` | Laddar data `@0E0A9E` | A carreg. dados `@0E5D6E` |
| страница 51 | '51 | Destinat. mem. `@0B0B3C` | Zielspeicher `@0B6778` | Favoriti utente `@0BBA60` | Favoris util. `@0C19A4` | Favorit. usuar. `@0C6DAC` | Kullanıcı fav. `@0CC0F8` | Люб. пользв. `@0D1360` | Favor.Gebruik. `@0D65E8` | Ulubione uŻyt. `@0DB898` | Favoriter `@0E0B3C` | Fav. do utiliz. `@0E5E10` |
| страница 51 | '51 | Loading data `@0B0B52` | Lade Daten `@0B678C` | Caricamento dati `@0BBA77` | Chargem. données `@0C19B9` | Cargando datos `@0C6DC3` | Yükleme verileri `@0CC10E` | 3агрузка данных `@0D1374` | Laden gegevens `@0D65FE` | Wczyt. danych `@0DB8AE` | Laddar data `@0E0B4D` | A carreg. dados `@0E5E27` |
| страница 51 | '51 | Destinat. A-Z `@0B0B7C` | Zielspeich. A-Z `@0B67B4` | Favoriti A-Z `@0BBAA4` | Favorits A-Z `@0C19E8` | Favoritos A-Z `@0C6DF0` | Favoriler A-Z `@0CC13C` | Фавориты A-Z `@0D13A0` | Favor. A-Z `@0D6628` | Ulubione A-Z `@0DB8D8` | Favoriter A-Z `@0E0B74` | Fav. de A a Z `@0E5E54` |
| страница 51 | '51 | Loading data `@0B0B91` | Lade Daten `@0B67CB` | Caricamento dati `@0BBAB8` | Chargem. données `@0C19FC` | Cargando datos `@0C6E05` | Yükleme verileri `@0CC151` | 3агрузка данных `@0D13B4` | Laden gegevens `@0D663A` | Wczyt. danych `@0DB8EC` | Laddar data `@0E0B89` | A carreg. dados `@0E5E69` |
| страница 51 | '51 | Last destinat. `@0B0BBC` | Letzte Ziele `@0B67F4` | Ultima dest. `@0BBAE4` | Dern. dest. `@0C1A28` | Últimos dest. `@0C6E30` | Son hedefler `@0CC180` | Посл.использ `@0D13E0` | Laatste best. `@0D6664` | Ost. okr. cele `@0DB918` | Sist använda `@0E0BB0` | Último destino `@0E5E94` |
| страница 51 | '51 | Loading data `@0B0BD2` | Lade Daten `@0B6808` | Caricamento dati `@0BBAF8` | Chargem. données `@0C1A3B` | Cargando datos `@0C6E45` | Yükleme verileri `@0CC194` | 3агрузка данных `@0D13F4` | Laden gegevens `@0D6679` | Wczyt. danych `@0DB92E` | Laddar data `@0E0BC4` | A carreg. dados `@0E5EAA` |
| после страницы 51 |  | ĐDestin `@0B0BF6` | ĎZielsp `@0B682A` | ĘFavori `@0BBB1E` | Favori `@0C1A62` | ĘFavori `@0C6E6A` | ĐKullan `@0CC1BA` | ĎЛюб. п `@0D141A` | ĐFavor. `@0D669E` | ĐUlubio `@0DB952` | Favori `@0E0C06` | ĘFav. d `@0E5ED2` |
| после страницы 51 |  | Destin `@0B0C1E` | ĘZielsp `@0B684E` | ĎFavori `@0BBB46` | ĎFavori `@0C1A86` | Favori `@0C6E92` | Favori `@0CC1E2` | ĎФавори `@0D143E` | Laatst `@0D66EA` | ĎUlubio `@0DB97A` | ĎSist a `@0E0C2A` | Fav. d `@0E5EFA` |
| после страницы 51 |  | ĐLast d `@0B0C42` | ĎLetzte `@0B6876` | ĎUltima `@0BBB6A` | ČDern.  `@0C1AAA` | Último `@0C6EB6` | ĎSon he `@0CC206` | ĎПосл.и `@0D1462` |  | ĐOst. o `@0DB99E` |  | ĐÚltimo `@0E5F1E` |
| страница 17 | '17 | Reading CD `@0B0C7A` | Lese CD `@0B68AA` | Lettura CD `@0BBB9E` | Lecture CD `@0C1ADE` | Leyendo CD `@0C6EEA` | CD oku `@0CC23A` | Чтение CD `@0D1496` | Lezen CD `@0D671E` | Czytanie CD `@0DB9D6` | Läser CD `@0E0C5E` | A ler o CD `@0E5F56` |
| страница 17 | '17 | Loading CD `@0B0CAE` | Lade CD `@0B68DA` | Caricamento CD `@0BBBD2` | Chargement du CD `@0C1B12` | Cargando CD `@0C6F1E` | CD yükle `@0CC26A` | 3агрузка CD `@0D14CA` | Laden CD `@0D674E` | Wczytywanie CD `@0DBA0A` | Laddar CD `@0E0C8E` | A carregar o CD `@0E5F8A` |
| страница 17 | '17 | CD loaded `@0B0CE2` | CD geladen `@0B690A` | CD caricato `@0BBC0A` | CD chargé `@0C1B4A` | CD cargado `@0C6F52` | CD yüklü `@0CC29A` | CD загружен `@0D14FE` | CD geladen `@0D677E` | CD wczytana `@0DBA42` | CD laddad `@0E0CC2` | CD foi carregado `@0E5FC2` |
| страница 17 | '17 | Insert CD `@0B0D16` | CD einlegen `@0B693E` | Inserisci CD `@0BBC3E` | Introduire CD `@0C1B7E` | Introducir CD `@0C6F86` | CD tak `@0CC2CA` | Вставить CD `@0D1532` | Plaatsen CD `@0D67B2` | WłóŻ CD `@0DBA76` | Mata in CD `@0E0CF6` | Introduza um CD `@0E5FFA` |
| страница 17 | '17 | Ejecting CD `@0B0D4A` | Gebe CD aus `@0B6972` | Espelli CD `@0BBC72` | Ejecter CD `@0C1BB6` | Expulsar CD `@0C6FBE` | CD çıkar `@0CC2FA` | Извлечение CD `@0D1566` | Uitwerpen CD `@0D67E6` | Wysuwanie CD `@0DBAA6` | Matar ut CD `@0E0D2A` | A ejectar o CD `@0E6032` |
| страница 17 | '17 | Remove CD `@0B0D7E` | CD entnehmen `@0B69A6` | Rimuovi CD `@0BBCA6` | Retirer CD `@0C1BEA` | Extraer CD `@0C6FF2` | CD çıkar `@0CC32A` | Удалить CD `@0D159E` | Uitnemen CD `@0D681A` | Odbierz płytĖ `@0DBADA` | Ta bort CD `@0E0D5E` | Remova o CD `@0E606A` |
| страница 17 | '17 | CD not readable `@0B0DB2` | CD nicht lesbar `@0B69DA` | CD non leggibile `@0BBCDA` | CD illisible `@0C1C1E` | CD ilegible `@0C7026` | CD okunamıyor `@0CC35A` | Нечитаемый CD `@0D15D2` | CD onleesbaar `@0D684E` | CD nieczytelna `@0DBB12` | CD oläsbar `@0E0D92` | CD ilegível `@0E609E` |
| страница 17 | '17 | No CD `@0B0DEA` | Keine CD `@0B6A12` | Nessun CD `@0BBD12` | Pas de CD `@0C1C52` | Ningún CD `@0C705A` | CD yok `@0CC392` | Нет CD `@0D160A` | Geen CD `@0D6886` | Brak CD `@0DBB4A` | Ingen CD `@0E0DC6` | Não há CD `@0E60D2` |
| страница 17 | '17 | Check CD `@0B0E1A` | CD überprüfen `@0B6A42` | Verifica CD `@0BBD46` | Contrôler CD `@0C1C86` | Comprob. CD `@0C708E` | CD kontrol et `@0CC3C2` | Проверка CD `@0D163A` | Controleren CD `@0D68B6` | Sprawdzanie CD `@0DBB7A` | Kontrollera CD `@0E0DF6` | Controle o CD `@0E6106` |
| страница 51 | '51 | Reading CD `@0B0E4A` | Lese CD `@0B6A7A` | Lettura CD `@0BBD7A` | Lecture CD `@0C1CBA` | Leyendo CD `@0C70C2` | CD oku `@0CC3FA` | Чтение CD `@0D166E` | Lezen CD `@0D68EE` | Czytanie CD `@0DBBB2` | Läser CD `@0E0E2E` | A ler o CD `@0E613E` |
| страница 51 | '51 | Loading CD `@0B0E7E` | Lade CD `@0B6AAA` | Caricamento CD `@0BBDAE` | Chargement du CD `@0C1CEE` | Cargando CD `@0C70F6` | CD yükle `@0CC42A` | 3агрузка CD `@0D16A2` | Laden CD `@0D691E` | Wczytywanie CD `@0DBBE6` | Laddar CD `@0E0E5E` | A carregar o CD `@0E6172` |
| страница 51 | '51 | CD loaded `@0B0EB2` | CD geladen `@0B6ADA` | CD caricato `@0BBDE6` | CD chargé `@0C1D26` | CD cargado `@0C712A` | CD yüklü `@0CC45A` | CD загружен `@0D16D6` | CD geladen `@0D694E` | CD wczytana `@0DBC1E` | CD laddad `@0E0E92` | CD foi carregado `@0E61AA` |
| страница 51 | '51 | Insert CD `@0B0EE6` | CD einlegen `@0B6B0E` | Inserisci CD `@0BBE1A` | Introduire CD `@0C1D5A` | Introducir CD `@0C715E` | CD tak `@0CC48A` | Вставить CD `@0D170A` | Plaatsen CD `@0D6982` | WłóŻ CD `@0DBC52` | Mata in CD `@0E0EC6` | Introduza um CD `@0E61E2` |
| страница 51 | '51 | Ejecting CD `@0B0F1A` | Gebe CD aus `@0B6B42` | Espelli CD `@0BBE4E` | Ejecter CD `@0C1D92` | Expulsar CD `@0C7196` | CD çıkar `@0CC4BA` | Извлечение CD `@0D173E` | Uitwerpen CD `@0D69B6` | Wysuwanie CD `@0DBC82` | Matar ut CD `@0E0EFA` | A ejectar o CD `@0E621A` |
| страница 51 | '51 | Remove CD `@0B0F4E` | CD entnehmen `@0B6B76` | Rimuovi CD `@0BBE82` | Retirer CD `@0C1DC6` | Extraer CD `@0C71CA` | CD çıkar `@0CC4EA` | Удалить CD `@0D1776` | Uitnemen CD `@0D69EA` | Odbierz płytĖ `@0DBCB6` | Ta bort CD `@0E0F2E` | Remova o CD `@0E6252` |
| страница 51 | '51 | Bad CD `@0B0F82` | Falsche CD `@0B6BAA` | CD difettoso `@0BBEB6` | CD erroné `@0C1DFA` | CD erróneo `@0C71FE` | Yanlış CD `@0CC51A` | Плохой CD `@0D17AA` | Slechte CD `@0D6A1E` | BłĖdna płyta CD `@0DBCEE` | Felaktig CD `@0E0F62` | CD com defeito `@0E6286` |
| страница 51 | '51 | CD not readable `@0B0FB2` | CD nicht lesbar `@0B6BDE` | CD non leggibile `@0BBEEA` | CD illisible `@0C1E2E` | CD ilegible `@0C7232` | CD okunamıyor `@0CC54E` | Нечитаемый CD `@0D17DE` | CD onleesbaar `@0D6A52` | CD nieczytelna `@0DBD26` | CD oläsbar `@0E0F96` | CD ilegível `@0E62BE` |
| страница 51 | '51 | Overheated `@0B0FEA` | Überhitzung `@0B6C16` | Sovrariscaldamento `@0BBF22` | Surchauffe `@0C1E62` | Sobrecalentamiento `@0C7266` | Aşırı ısınma `@0CC586` | Перегрев `@0D1816` | Oververhitting `@0D6A8A` | Przegrzanie `@0DBD5E` | Överhettning `@0E0FCA` | Sobreaquecimento `@0E62F2` |
| страница 51 | '51 | Mech. Error `@0B101E` | Mech. Fehler `@0B6C4A` | Errore meccanico `@0BBF5E` | Erreur mécanique `@0C1E96` | Error mecánico `@0C72A2` | Mekanik hata `@0CC5BA` | Ошибка механики `@0D1846` | Mech. fout `@0D6AC2` |  | Mek.fel `@0E0FFE` | Falha mecânica `@0E632A` |
| страница 51 | '51 | VIN Error `@0B1052` | VIN Fehler `@0B6C7E` | Errore VIN `@0BBF96` | Erreur VIN `@0C1ECE` | Error VIN `@0C72DA` | VIN hatası `@0CC5EE` | Ошибка VIN `@0D187E` | VIN-fout `@0D6AF6` |  | VIN-fel `@0E102E` | Erro VIN `@0E6362` |
| страница 51 | '51 | No CD `@0B1086` | Keine CD `@0B6CB2` | Nessun CD `@0BBFCA` | Pas de CD `@0C1F02` | Ningún CD `@0C730E` | CD yok `@0CC622` | Нет CD `@0D18B2` | Geen CD `@0D6B26` | Brak CD `@0DBDF6` | Ingen CD `@0E105E` | Não há CD `@0E6392` |
| страница 51 | '51 | Check CD `@0B10B6` | CD überprüfen `@0B6CE2` | Verifica CD `@0BBFFE` | Contrôler CD `@0C1F36` | Comprob. CD `@0C7342` | CD kontrol et `@0CC652` | Проверка CD `@0D18E2` | Controleren CD `@0D6B56` | Sprawdzanie CD `@0DBE26` | Kontrollera CD `@0E108E` | Controle o CD `@0E63C6` |
| страница 51 | '51 | AUX - USB `@0B12D8` | AUX - USB `@0B6EF0` |  | AUX - USB `@0C2140` | AUX - USB `@0C754C` | AUX - USB `@0CC860` | AUX - USB `@0D1AEC` | AUX - USB `@0D6D64` | AUX - USB `@0DC034` | AUX - USB `@0E129C` | AUX - USB `@0E65D4` |
| страница 51 | '51 | Initialising... `@0B12E9` | Initialisiere... `@0B6F01` |  | Etablissement de la `@0C2151` | Inicializada `@0C755D` | Bağlantıyı `@0CC871` | Инициализация `@0D1AFD` | Initialiseren `@0D6D75` | Inicjalizacja `@0DC045` | Initiering `@0E12AD` | A inicializar `@0E65E5` |
| страница 51 | '51 | AUX - USB `@0B1314` | AUX - USB `@0B6F30` |  | AUX - USB `@0C2180` | AUX - USB `@0C7588` | AUX - USB `@0CC898` | AUX - USB `@0D1B28` | AUX - USB `@0D6DA0` | AUX - USB `@0DC070` | AUX - USB `@0E12D4` | AUX - USB `@0E6610` |
| страница 51 | '51 | Not supported `@0B1325` | Nicht unterstützt `@0B6F41` |  | Non accepté `@0C2191` | No soportado `@0C7599` | Desteklenmedi `@0CC8A9` | He поддерж. `@0D1B39` | Niet onderst. `@0D6DB1` | Nieobsługiw. `@0DC081` | Stöds inte `@0E12E5` | Funç. desc. `@0E6621` |
| страница 51 | '51 | AUX - USB `@0B1350` | AUX - USB `@0B6F70` |  | AUX - USB `@0C21B8` | AUX - USB `@0C75C4` | AUX - USB `@0CC8D4` | AUX - USB `@0D1B60` | AUX - USB `@0D6DDC` | AUX - USB `@0DC0AC` | AUX - USB `@0E130C` | AUX - USB `@0E6648` |
| страница 51 | '51 | No files `@0B1361` | Keine Dateien `@0B6F81` |  | Aucune données `@0C21C9` | No hay archivos `@0C75D5` | Cihazda dosya `@0CC8E5` | Нет файлов `@0D1B71` | Geen bestanden `@0D6DED` | Brak `@0DC0BD` | Inga filer `@0E131D` | Nao existem  `@0E6659` |
| страница 51 | '51 | AUX - USB `@0B1388` | AUX - USB `@0B6FAC` |  | AUX - USB `@0C21F4` | AUX - USB `@0C7600` | AUX - USB `@0CC910` | AUX - USB `@0D1B98` | AUX - USB `@0D6E18` |  | AUX - USB `@0E1344` | AUX - USB `@0E6684` |
| страница 51 | '51 | Read error `@0B1399` | Lesefehler `@0B6FBD` |  | Erreur de lecture `@0C2205` | Error al leer `@0C7611` | Okuma hatası `@0CC921` | Ошибка чтения `@0D1BA9` | Leesfout `@0D6E29` |  | Läsningsfel `@0E1355` | Erro de leitura `@0E6695` |
| страница 51 | '51 | AUX - USB `@0B13C0` | AUX - USB `@0B6FE4` |  | AUX - USB `@0C2234` | AUX - USB `@0C763C` | AUX - USB `@0CC94C` | AUX - USB `@0D1BD4` | AUX - USB `@0D6E50` | AUX - USB `@0DC11C` | AUX - USB `@0E137C` | AUX - USB `@0E66C0` |
| страница 51 | '51 | No tracks `@0B13D1` | Keine Titel `@0B6FF5` |  | Aucun titre `@0C2245` | No hay pistas `@0C764D` | Cihazda hic bir `@0CC95D` | Нет доаожек `@0D1BE5` | Geen nummers `@0D6E61` | Brak `@0DC12D` | Inga spaar `@0E138D` | Nao existem faixas `@0E66D1` |
| страница 51 | '51 | AUX - USB `@0B13F8` | AUX - USB `@0B701C` |  | AUX - USB `@0C226C` | AUX - USB `@0C7678` | AUX - USB `@0CC988` | AUX - USB `@0D1C0C` | AUX - USB `@0D6E8C` |  | AUX - USB `@0E13B4` | AUX - USB `@0E6700` |
| страница 51 | '51 | Disconnected `@0B1409` | Getrennt `@0B702D` |  | Déconnecté `@0C227D` | Desconectado `@0C7689` | Bağlı değil `@0CC999` | Разъединен `@0D1C1D` | Niet aangesloten `@0D6E9D` |  | Frånkopplad `@0E13C5` | Desconect `@0E6711` |
| страница 51 | '51 |  | AUX - USB `@0B7074` |  | AUX - USB `@0C22C4` | AUX - USB `@0C76D4` | AUX - USB `@0CC9E0` | AUX - USB `@0D1C64` | AUX - USB `@0D6EEC` | AUX - USB `@0DC1A8` | AUX - USB `@0E140C` | AUX - USB `@0E6758` |
| страница 51 | '51 |  | Lade Daten `@0B7087` |  | Chargem. données `@0C22D7` | Cargando datos `@0C76E7` | Yükleme verileri `@0CC9F3` | 3агаузка данных `@0D1C77` | Laden gegevens `@0D6EFF` | Wczyt. danych `@0DC1BB` | Laddar data `@0E141F` | A carreg. dados `@0E676B` |
| страница 51 | '51 |  | AUX - iPod `@0B70B0` |  | AUX - iPod `@0C2304` | AUX - iPod `@0C7714` | AUX - iPod `@0CCA20` | AUX - iPod `@0D1CA4` | AUX - iPod `@0D6F2C` | AUX - iPod `@0DC1E4` | AUX - iPod `@0E1448` | AUX - iPod `@0E6798` |
| страница 51 | '51 |  | Initialisiere... `@0B70C2` |  | Initialisation...  `@0C2316` | Inicializando... `@0C7726` | Başlatılıyor...  `@0CCA32` | Инициализация... `@0D1CB6` | Initialiseren  `@0D6F3E` | Inicjalizacja... `@0DC1F6` | Initierar... `@0E145A` | A inicializar  `@0E67AA` |
| страница 51 | '51 |  | AUX - iPod `@0B70F0` |  | AUX - iPod `@0C2344` | AUX - iPod `@0C7754` | AUX - iPod `@0CCA60` | AUX - iPod `@0D1CE4` | AUX - iPod `@0D6F68` | AUX - iPod `@0DC224` | AUX - iPod `@0E1484` | AUX - iPod `@0E67D4` |
| страница 51 | '51 |  | Nicht unterstützt  `@0B7102` |  | Non accepté  `@0C2356` | No soportado `@0C7766` | Desteklenmedi  `@0CCA72` | He поддерж.  `@0D1CF6` | Niet onderst.  `@0D6F7A` | Nieobsługiw. `@0DC236` | Stöds inte `@0E1496` | Função desconhec `@0E67E6` |
| страница 51 | '51 |  | AUX - iPod `@0B7130` |  | AUX - iPod `@0C2380` | AUX - iPod `@0C7790` | AUX - iPod `@0CCA9C` | AUX - iPod `@0D1D20` | AUX - iPod `@0D6FA4` | AUX - iPod `@0DC260` | AUX - iPod `@0E14BC` | AUX - iPod `@0E6814` |
| страница 51 | '51 |  | Keine Dateien  `@0B7142` |  | Aucunes données  `@0C2392` | No hay archivos  `@0C77A2` | Dosya yok  `@0CCAAE` | Нет файлов `@0D1D32` | Geen bestanden `@0D6FB6` | Brak plików  `@0DC272` | Inga filer `@0E14CE` | Arquivo não existe `@0E6826` |
| страница 51 | '51 |  | AUX - iPod `@0B716C` |  | AUX - iPod `@0C23C0` | AUX - iPod `@0C77D0` | AUX - iPod `@0CCAD4` | AUX - iPod `@0D1D58` | AUX - iPod `@0D6FE0` |  | AUX - iPod `@0E14F4` | AUX - iPod `@0E6854` |
| страница 51 | '51 |  | Lesefehler `@0B717E` |  | Erreur de lecture  `@0C23D2` | Error al leer  `@0C77E2` | Okuma hatası `@0CCAE6` | Ошибка чтения  `@0D1D6A` | Leesfout `@0D6FF2` |  | Läsningsfel  `@0E1506` | Erro de leitura  `@0E6866` |
| страница 51 | '51 | AUX - USB `@0B151C` | AUX - iPod `@0B71A4` |  | AUX - iPod `@0C2400` | AUX - iPod `@0C780C` | AUX - iPod `@0CCB10` | AUX - iPod `@0D1D94` | AUX - iPod `@0D7018` | AUX - iPod `@0DC2E0` | AUX - iPod `@0E1530` | AUX - iPod `@0E6894` |
| страница 51 | '51 | Loading Data `@0B152F` | Keine Titel  `@0B71B6` |  | Aucun titre  `@0C2412` | No hay pistas  `@0C781E` | Parça yok  `@0CCB22` | Нет дорожек  `@0D1DA6` | Geen nummers `@0D702A` | Brak ścieŻek `@0DC2F2` | Inga spår  `@0E1542` | Nenhum título  `@0E68A6` |
| страница 51 | '51 | AUX - iPod `@0B1558` | AUX - iPod `@0B71E0` |  | AUX - iPod `@0C243C` | AUX - iPod `@0C7848` | AUX - iPod `@0CCB48` | AUX - iPod `@0D1DD0` | AUX - iPod `@0D7054` |  | AUX - iPod `@0E1568` | AUX - iPod `@0E68D0` |
| страница 51 | '51 | Initialising...  `@0B156A` | Getrennt `@0B71F2` |  | Déconnecté `@0C244E` | Desconectado `@0C785A` | Bağlı değil  `@0CCB5A` | Разъединен `@0D1DE2` | Niet aangesloten `@0D7066` |  | Frånkopplad  `@0E157A` | Desconect  `@0E68E2` |
| страница 51 | '51 | AUX - iPod `@0B1598` | AUX - iPod `@0B7218` |  | AUX - iPod `@0C2474` | AUX - iPod `@0C7884` | AUX - iPod `@0CCB84` | AUX - iPod `@0D1E08` | AUX - iPod `@0D7094` | AUX - iPod `@0DC354` | AUX - iPod `@0E15A4` | AUX - iPod `@0E6908` |
| страница 51 | '51 | Not supported  `@0B15AA` | Lade Daten `@0B722C` |  | Chargem. données `@0C2488` | Cargando datos `@0C7898` | Yükleme verileri `@0CCB98` | 3агрузка данных  `@0D1E1C` | Laden gegevens `@0D70A8` | Wczytywanie danych `@0DC368` | Laddar data  `@0E15B8` | A carregar os dados  `@0E691C` |
| страница 51 | '51 |  | AUX - iPod `@0B7256` |  | AUX - iPod `@0C24B6` | AUX - iPod `@0C78C6` | AUX - iPod `@0CCBC6` | AUX - iPod `@0D1E4A` | AUX - iPod `@0D70D6` | AUX - iPod `@0DC39A` | AUX - iPod `@0E15E2` | AUX - iPod `@0E694E` |
| после страницы 51 |  |  | ćZeit 1 `@0B7271` |  | ćHeure  `@0C24D1` | ćHora 1 `@0C78E1` | ćZaman  `@0CCBE1` | ćВремя  `@0D1E65` | ćTijd 1 `@0D70F1` | ćCzas 1 `@0DC3B5` | ČTid &  `@0E1639` | Č1° Per `@0E69A5` |
| после страницы 51 |  |  | ćZeit 2 `@0B7291` |  | ĎHeure  `@0C2513` | ćHora 2 `@0C7901` | ćZaman  `@0CCC01` | ćВремя  `@0D1E85` | ćTijd 2 `@0D7111` | ćCzas 2 `@0DC3D5` | OK = ändra `@0E1667` | Č2° Per `@0E69C9` |
| после страницы 51 |  |  | Zeit & `@0B72B1` |  | OK = Modifier `@0C2543` | Hora y `@0C7921` | OK = Değiştir `@0CCC4F` | ĎДата и `@0D1EA5` | Tijd & `@0D7131` | ĘGodzin `@0DC3F5` | Tid 1 `@0E1696` | ČHora e `@0E69ED` |
| после страницы 51 |  |  | OK = Ändern `@0B72E3` |  | Heure 1 `@0C2576` | OK = cambiar `@0C7953` | Zaman 1 `@0CCC82` | OK=изменить `@0D1ED7` | OK=wijzig `@0D7163` | OK = zmiana `@0DC427` | upp/ner=ändra `@0E16AA` | OK = alterar `@0E6A1B` |
| после страницы 51 |  |  | Zeit 1 `@0B7312` |  | up/down = Modifier `@0C258C` | Hora 1 `@0C7986` | up/down = Değiştir `@0CCC98` | Время 1 `@0D1F06` | Tijd 1 `@0D7192` | Czas 1 `@0DC456` | OK=bekräfta `@0E16BF` | up/down = alterar `@0E6A67` |
| после страницы 51 |  |  | up/down = Ändern `@0B7327` |  | OK = Confirmer `@0C25A6` | Arriba/abajo=camb. `@0C799B` | OK = Onayla `@0CCCB2` | вверх/вн=Изм `@0D1F1C` | up/down = wijzigen `@0D71A7` | up/down = zmiana `@0DC46B` | Tid 1 `@0E16F2` | OK = confirmar `@0E6A80` |
| после страницы 51 |  |  | OK = Beenden `@0B733F` |  | Heure 1 `@0C25DA` | OK = finalizar `@0C79B5` | Zaman 1 `@0CCCE6` | OK=подтвердить `@0D1F30` | OK=bevestig `@0D71C1` | OK = zakończ `@0DC483` | upp/ner=ändra `@0E1706` | up/down = alterar `@0E6ACF` |
| после страницы 51 |  |  | Zeit 1 `@0B7372` |  | up/down = Modifier `@0C25F0` | Hora 1 `@0C79EA` | up/down = Değiştir `@0CCCFC` | Время 1 `@0D1F66` | Tijd 1 `@0D71F2` | Czas 1 `@0DC4B6` | OK=bekräfta `@0E171B` | OK = confirmar `@0E6AE8` |
| после страницы 51 |  |  | up/down = Ändern `@0B7387` |  | OK = Confirmer `@0C260A` | Arriba/abajo=camb. `@0C79FF` | OK = Onayla `@0CCD16` | вверх/вн=Изм `@0D1F7C` | up/down = wijzigen `@0D7207` | up/down = zmiana `@0DC4CB` | Tid 1 `@0E174E` | up/down = alterar `@0E6B37` |
| после страницы 51 |  |  | OK = Beenden `@0B739F` |  | Heure 1 `@0C263E` | OK = finalizar `@0C7A19` | Zaman 1 `@0CCD4A` | OK=подтвердить `@0D1F90` | OK=bevestig `@0D7221` | OK = zakończ `@0DC4E3` | upp/ner=ändra `@0E1762` | OK = confirmar `@0E6B50` |
| после страницы 51 |  |  | Zeit 1 `@0B73D2` |  | up/down = Modifier `@0C2654` | Hora 1 `@0C7A4E` | up/down = Değiştir `@0CCD60` | Время 1 `@0D1FC6` | Tijd 1 `@0D7252` | Czas 1 `@0DC516` | OK=bekräfta `@0E1777` | up/down = alterar `@0E6B9F` |
| после страницы 51 |  |  | up/down = Ändern `@0B73E7` |  | OK = Confirmer `@0C266E` | Arriba/abajo=camb. `@0C7A63` | OK = Onayla `@0CCD7A` | вверх/вн=Изм `@0D1FDC` | up/down = wijzigen `@0D7267` | up/down = zmiana `@0DC52B` | Tid 1 `@0E17AA` | OK = confirmar `@0E6BB8` |
| после страницы 51 |  |  | OK = Beenden `@0B73FF` |  | Heure 1 `@0C26A2` | OK = finalizar `@0C7A7D` | Zaman 1 `@0CCDAE` | OK=подтвердить `@0D1FF0` | OK=bevestig `@0D7281` | OK = zakończ `@0DC543` | upp/ner=ändra `@0E17BE` | OK = alterar `@0E6BE7` |
| после страницы 51 |  |  | Zeit 1 `@0B7432` |  | up/down = Modifier `@0C26B8` | Hora 1 `@0C7AB2` | up/down = Değiştir `@0CCDC4` | Время 1 `@0D2026` | Tijd 1 `@0D72B2` | Czas 1 `@0DC576` | OK=bekräfta `@0E17D3` | up/down = alterar `@0E6C33` |
| после страницы 51 |  |  | up/down = Ändern `@0B7447` |  | OK = Confirmer `@0C26D2` | Arriba/abajo=camb. `@0C7AC7` | OK = Onayla `@0CCDDE` | вверх/вн=Изм `@0D203C` | up/down = wijzigen `@0D72C7` | up/down = zmiana `@0DC58B` | OK = ändra `@0E17FF` | OK = confirmar `@0E6C4C` |
| после страницы 51 |  |  | OK = Beenden `@0B745F` |  | OK = Modifier `@0C26FF` | OK = finalizar `@0C7AE1` | OK = Değiştir `@0CCE0B` | OK=подтвердить `@0D2050` | OK=bevestig `@0D72E1` | OK = zakończ `@0DC5A3` | Tid 2 `@0E182E` | up/down = alterar `@0E6C9B` |
| после страницы 51 |  |  | OK = Ändern `@0B748B` |  | up/down = Modifier `@0C274A` | OK = cambiar `@0C7B0F` | Zaman 2 `@0CCE3E` | OK=изменить `@0D207F` | OK=wijzig `@0D730B` | OK = zmiana `@0DC5CF` | upp/ner=ändra `@0E1842` | OK = confirmar `@0E6CB4` |
| после страницы 51 |  |  | Zeit 2 `@0B74BA` |  | OK = Confirmer `@0C2764` | Hora 2 `@0C7B42` | up/down = Değiştir `@0CCE54` | Время 2 `@0D20AE` | Tijd 2 `@0D733A` | Czas 2 `@0DC5FE` | OK=bekräfta `@0E1857` | up/down = alterar `@0E6D03` |
| после страницы 51 |  |  | up/down = Ändern `@0B74CF` |  | up/down = Modifier `@0C27B2` | Arriba/abajo=camb. `@0C7B57` | OK = Onayla `@0CCE6E` | вверх/вн=Изм `@0D20C4` | up/down = wijzigen `@0D734F` | up/down = zmiana `@0DC613` | Tid 2 `@0E188A` | OK = confirmar `@0E6D1C` |
| после страницы 51 |  |  | OK = Beenden `@0B74E7` |  | OK = Confirmer `@0C27CC` | OK = finalizar `@0C7B71` | Zaman 2 `@0CCEA2` | OK=подтвердить `@0D20D8` | OK=bevestig `@0D7369` | OK = zakończ `@0DC62B` | upp/ner=ändra `@0E189E` | up/down = alterar `@0E6D6B` |
| после страницы 51 |  |  | Zeit 2 `@0B751A` |  | up/down = Modifier `@0C281A` | Hora 2 `@0C7BA6` | up/down = Değiştir `@0CCEB8` | Время 2 `@0D210E` | Tijd 2 `@0D739A` | Czas 2 `@0DC65E` | OK=bekräfta `@0E18B3` | OK = confirmar `@0E6D84` |
| после страницы 51 |  |  | up/down = Ändern `@0B752F` |  | OK = Confirmer `@0C2834` | Arriba/abajo=camb. `@0C7BBB` | OK = Onayla `@0CCED2` | вверх/вн=Изм `@0D2124` | up/down = wijzigen `@0D73AF` | up/down = zmiana `@0DC673` | Tid 2 `@0E18E6` |  |
| после страницы 51 |  |  | OK = Beenden `@0B7547` |  | up/down = Modifier `@0C2882` | OK = finalizar `@0C7BD5` | Zaman 2 `@0CCF06` | OK=подтвердить `@0D2138` | OK=bevestig `@0D73C9` | OK = zakończ `@0DC68B` | upp/ner=ändra `@0E18FA` |  |
| после страницы 51 |  |  | Zeit 2 `@0B757A` |  | OK = Confirmer `@0C289C` | Hora 2 `@0C7C0A` | up/down = Değiştir `@0CCF1C` | Время 2 `@0D216E` | Tijd 2 `@0D73FA` | Czas 2 `@0DC6BE` | OK=bekräfta `@0E190F` |  |
| после страницы 51 |  |  | up/down = Ändern `@0B758F` |  |  | Arriba/abajo=camb. `@0C7C1F` | OK = Onayla `@0CCF36` | вверх/вн=Изм `@0D2184` | up/down = wijzigen `@0D740F` | up/down = zmiana `@0DC6D3` | Tid 2 `@0E1942` |  |
| после страницы 51 |  |  | OK = Beenden `@0B75A7` |  |  | OK = finalizar `@0C7C39` | Zaman 2 `@0CCF6A` | OK=подтвердить `@0D2198` | OK=bevestig `@0D7429` | OK = zakończ `@0DC6EB` | upp/ner=ändra `@0E1956` |  |
| после страницы 51 |  |  | Zeit 2 `@0B75DA` |  |  | Hora 2 `@0C7C6E` | up/down = Değiştir `@0CCF80` | Время 2 `@0D21CE` | Tijd 2 `@0D745A` | Czas 2 `@0DC71E` | OK=bekräfta `@0E196B` |  |
| после страницы 51 |  |  | up/down = Ändern `@0B75EF` |  |  | Arriba/abajo=camb. `@0C7C83` | OK = Onayla `@0CCF9A` | вверх/вн=Изм `@0D21E4` | up/down = wijzigen `@0D746F` | up/down = zmiana `@0DC733` |  |  |
| после страницы 51 |  |  | OK = Beenden `@0B7607` |  |  | OK = finalizar `@0C7C9D` |  | OK=подтвердить `@0D21F8` | OK=bevestig `@0D7489` | OK = zakończ `@0DC74B` |  |  |
| страница 51 | '51 | AUX - iPod `@0B160C` | Zeit & Datum `@0B7640` |  | Heure & date `@0C28D8` | Hora y fecha `@0C7CD8` | Saat/Tarih `@0CCFD4` | Дата и время `@0D2234` | Tijd & datum `@0D74C0` | Godzina i data `@0DC784` | Tid & datum `@0E19A4` | Hora e Data `@0E6DC0` |
| страница 51 | '51 | Read error `@0B161E` | OK = Ändern `@0B7656` |  | OK = Modifier `@0C28EE` | OK = cambiar `@0C7CEE` | OK = Değiştir `@0CCFE8` | OK=изменить `@0D224A` | OK=wijzig `@0D74D6` | OK = zmiana `@0DC79C` | OK = ändra `@0E19B9` | OK = alterar `@0E6DD5` |
| после страницы 51 |  |  ErrorČOverheated ćBad CD ČLoading CD ČReading `@0B1C0A` | ĎZeit & Dat `@0B7685` |  | ĎHeure & da `@0C2921` | ĎHora y fec `@0C7D1D` | up/down = Değiştir `@0CD02C` | ĎДата и вре `@0D2279` | ĎTijd & dat `@0D7505` | ĐGodzina i  `@0DC7CD` | ČTid & datu `@0E19E9` | ČHora e Dat `@0E6E05` |
| после страницы 51 |  |  | up/down = Ändern `@0B769A` |  | up/down = Modifier `@0C2936` | Arriba/abajo=camb. `@0C7D32` | OK = Onayla `@0CD046` | вверх/вн=Изм `@0D228E` | up/down = wijzigen `@0D751A` | up/down = zmiana `@0DC7E4` | upp/ner=ändra `@0E19FD` | up/down = alterar `@0E6E19` |
| после страницы 51 |  |  | OK = Beenden `@0B76B2` |  | OK = Confirmer `@0C2950` | OK = finalizar `@0C7D4C` | up/down = Değiştir `@0CD08C` | OK=подтвердить `@0D22A2` | OK=bevestig `@0D7534` | OK = zakończ `@0DC7FC` | OK=bekräfta `@0E1A12` | OK = confirmar `@0E6E32` |
| после страницы 51 |  |  | ĎZeit & Dat `@0B76E5` |  | ĎHeure & da `@0C2985` | ĎHora y fec `@0C7D81` | OK = Onayla `@0CD0A6` | ĎДата и вре `@0D22D5` | ĎTijd & dat `@0D7565` | ĐGodzina i  `@0DC82D` | ČTid & datu `@0E1A45` | ČHora e Dat `@0E6E65` |
| после страницы 51 |  |  | up/down = Ändern `@0B76FA` |  | up/down = Modifier `@0C299A` | Arriba/abajo=camb. `@0C7D96` | up/down = Değiştir `@0CD0EC` | вверх/вн=Изм `@0D22EA` | up/down = wijzigen `@0D757A` | up/down = zmiana `@0DC844` | upp/ner=ändra `@0E1A59` | up/down = alterar `@0E6E79` |
| после страницы 51 |  |  | OK = Beenden `@0B7712` |  | OK = Confirmer `@0C29B4` | OK = finalizar `@0C7DB0` | OK = Onayla `@0CD106` | OK=подтвердить `@0D22FE` | OK=bevestig `@0D7594` | OK = zakończ `@0DC85C` | OK=bekräfta `@0E1A6E` | OK = confirmar `@0E6E92` |
| после страницы 51 |  |  | ĎZeit & Dat `@0B7745` |  | ĎHeure & da `@0C29E9` | ĎHora y fec `@0C7DE5` | up/down = Değiştir `@0CD14C` | ĎДата и вре `@0D2331` | ĎTijd & dat `@0D75C5` | ĐGodzina i  `@0DC88D` | ČTid & datu `@0E1AA1` | ČHora e Dat `@0E6EC5` |
| после страницы 51 |  |  | up/down = Ändern `@0B775A` |  | up/down = Modifier `@0C29FE` | Arriba/abajo=camb. `@0C7DFA` | OK = Onayla `@0CD166` | вверх/вн=Изм `@0D2346` | up/down = wijzigen `@0D75DA` | up/down = zmiana `@0DC8A4` | upp/ner=ändra `@0E1AB5` | up/down = alterar `@0E6ED9` |
| после страницы 51 |  |  | OK = Beenden `@0B7772` |  | OK = Confirmer `@0C2A18` | OK = finalizar `@0C7E14` | up/down = Değiştir `@0CD1AC` | OK=подтвердить `@0D235A` | OK=bevestig `@0D75F4` | OK = zakończ `@0DC8BC` | OK=bekräfta `@0E1ACA` | OK = confirmar `@0E6EF2` |
| после страницы 51 |  |  | ĎZeit & Dat `@0B77A5` |  | ĎHeure & da `@0C2A4D` | ĎHora y fec `@0C7E49` | OK = Onayla `@0CD1C6` | ĎДата и вре `@0D238D` | ĎTijd & dat `@0D7625` | ĐGodzina i  `@0DC8ED` | ČTid & datu `@0E1AFD` | ČHora e Dat `@0E6F25` |
| после страницы 51 |  |  | up/down = Ändern `@0B77BA` |  | up/down = Modifier `@0C2A62` | Arriba/abajo=camb. `@0C7E5E` | up/down = Değiştir `@0CD20C` | вверх/вн=Изм `@0D23A2` | up/down = wijzigen `@0D763A` | up/down = zmiana `@0DC904` | upp/ner=ändra `@0E1B11` | up/down = alterar `@0E6F39` |
| после страницы 51 |  |  | OK = Beenden `@0B77D2` |  | OK = Confirmer `@0C2A7C` | OK = finalizar `@0C7E78` | OK = Onayla `@0CD226` | OK=подтвердить `@0D23B6` | OK=bevestig `@0D7654` | OK = zakończ `@0DC91C` | OK=bekräfta `@0E1B26` | OK = confirmar `@0E6F52` |
| после страницы 51 |  |  | ĎZeit & Dat `@0B7805` |  | ĎHeure & da `@0C2AB1` | ĎHora y fec `@0C7EAD` | up/down = Değiştir `@0CD26C` | ĎДата и вре `@0D23E9` | ĎTijd & dat `@0D7685` | ĐGodzina i  `@0DC94D` | ČTid & datu `@0E1B59` | ČHora e Dat `@0E6F85` |
| после страницы 51 |  |  | up/down = Ändern `@0B781A` |  | up/down = Modifier `@0C2AC6` | Arriba/abajo=camb. `@0C7EC2` | OK = Onayla `@0CD286` | вверх/вн=Изм `@0D23FE` | up/down = wijzigen `@0D769A` | up/down = zmiana `@0DC964` | upp/ner=ändra `@0E1B6D` | up/down = alterar `@0E6F99` |
| после страницы 51 |  |  | OK = Beenden `@0B7832` |  | OK = Confirmer `@0C2AE0` | OK = finalizar `@0C7EDC` | up/down = Değiştir `@0CD2CC` | OK=подтвердить `@0D2412` | OK=bevestig `@0D76B4` | OK = zakończ `@0DC97C` | OK=bekräfta `@0E1B82` | OK = confirmar `@0E6FB2` |
| после страницы 51 |  |  | ĎZeit & Dat `@0B7865` |  | ĎHeure & da `@0C2B15` | ĎHora y fec `@0C7F11` | OK = Onayla `@0CD2E6` | ĎДата и вре `@0D2445` | ĎTijd & dat `@0D76E5` | ĐGodzina i  `@0DC9AD` | ČTid & datu `@0E1BB5` | ČHora e Dat `@0E6FE5` |
| после страницы 51 |  |  | up/down = Ändern `@0B787A` |  | up/down = Modifier `@0C2B2A` | Arriba/abajo=camb. `@0C7F26` | up/down = Değiştir `@0CD32C` | вверх/вн=Изм `@0D245A` | up/down = wijzigen `@0D76FA` | up/down = zmiana `@0DC9C4` | upp/ner=ändra `@0E1BC9` | up/down = alterar `@0E6FF9` |
| после страницы 51 |  |  | OK = Beenden `@0B7892` |  | OK = Confirmer `@0C2B44` | OK = finalizar `@0C7F40` | OK = Onayla `@0CD346` | OK=подтвердить `@0D246E` | OK=bevestig `@0D7714` | OK = zakończ `@0DC9DC` | OK=bekräfta `@0E1BDE` | OK = confirmar `@0E7012` |
| после страницы 51 |  |  | ĎZeit & Dat `@0B78C5` |  | ĎHeure & da `@0C2B79` | ĎHora y fec `@0C7F75` | up/down = Değiştir `@0CD38C` | ĎДата и вре `@0D24A1` | ĎTijd & dat `@0D7745` | ĐGodzina i  `@0DCA0D` | ČTid & datu `@0E1C11` | ČHora e Dat `@0E7045` |
| после страницы 51 |  |  | up/down = Ändern `@0B78DA` |  | up/down = Modifier `@0C2B8E` | Arriba/abajo=camb. `@0C7F8A` | OK = Onayla `@0CD3A6` | вверх/вн=Изм `@0D24B6` | up/down = wijzigen `@0D775A` | up/down = zmiana `@0DCA24` | upp/ner=ändra `@0E1C25` | up/down = alterar `@0E7059` |
| после страницы 51 |  |  | OK = Beenden `@0B78F2` |  | OK = Confirmer `@0C2BA8` | OK = finalizar `@0C7FA4` | up/down = Değiştir `@0CD3EC` | OK=подтвердить `@0D24CA` | OK=bevestig `@0D7774` | OK = zakończ `@0DCA3C` | OK=bekräfta `@0E1C3A` | OK = confirmar `@0E7072` |
| после страницы 51 |  |  | ĎZeit & Dat `@0B7925` |  | ĎHeure & da `@0C2BDD` | ĎHora y fec `@0C7FD9` | OK = Onayla `@0CD406` | ĎДата и вре `@0D24FD` | ĎTijd & dat `@0D77A5` | ĐGodzina i  `@0DCA6D` | ČTid & datu `@0E1C6D` | ČHora e Dat `@0E70A5` |
| после страницы 51 |  |  | up/down = Ändern `@0B793A` |  | up/down = Modifier `@0C2BF2` | Arriba/abajo=camb. `@0C7FEE` | Nav.  `@0CD419` | вверх/вн=Изм `@0D2512` | up/down = wijzigen `@0D77BA` | up/down = zmiana `@0DCA84` | upp/ner=ändra `@0E1C81` | up/down = alterar `@0E70B9` |
| после страницы 51 |  |  | OK = Beenden `@0B7952` |  | OK = Confirmer `@0C2C0C` | OK = finalizar `@0C8008` | TMC `@0CD41F` | OK=подтвердить `@0D2526` | OK=bevestig `@0D77D4` | OK = zakończ `@0DCA9C` | OK=bekräfta `@0E1C96` | OK = confirmar `@0E70D2` |
| после страницы 51 |  |  | ĎZeit & Dat `@0B7985` |  | ĎHeure & da `@0C2C41` | ĎHora y fec `@0C803D` | Telefon `@0CD67D` | ĎДата и вре `@0D2559` | ĎTijd & dat `@0D7805` | ĐGodzina i  `@0DCACD` | ČTid & datu `@0E1CC9` | ČHora e Dat `@0E7105` |
| после страницы 51 |  |  | up/down = Ändern `@0B799A` |  | up/down = Modifier `@0C2C56` | Arriba/abajo=camb. `@0C8052` | Bağlandı  `@0CD685` | вверх/вн=Изм `@0D256E` | up/down = wijzigen `@0D781A` | up/down = zmiana `@0DCAE4` | upp/ner=ändra `@0E1CDD` | up/down = alterar `@0E7119` |
| после страницы 51 |  |  | OK = Beenden `@0B79B2` |  | OK = Confirmer `@0C2C70` | OK = finalizar `@0C806C` | Bitir `@0CD68F` | OK=подтвердить `@0D2582` | OK=bevestig `@0D7834` | OK = zakończ `@0DCAFC` | OK=bekräfta `@0E1CF2` | OK = confirmar `@0E7132` |
| после страницы 51 |  |  | ĎZeit & Dat `@0B79E5` |  | ĎHeure & da `@0C2CA5` | ĎHora y fec `@0C80A1` | Arıyor  `@0CD695` | ĎДата и вре `@0D25B5` | ĎTijd & dat `@0D7865` | ĐGodzina i  `@0DCB2D` | ČTid & datu `@0E1D25` | ČHora e Dat `@0E7165` |
| после страницы 51 |  |  | up/down = Ändern `@0B79FA` |  | up/down = Modifier `@0C2CBA` | Arriba/abajo=camb. `@0C80B6` | Gelen arama `@0CD69D` | вверх/вн=Изм `@0D25CA` | up/down = wijzigen `@0D787A` | up/down = zmiana `@0DCB44` | upp/ner=ändra `@0E1D39` | up/down = alterar `@0E7179` |
| после страницы 51 |  |  | OK = Beenden `@0B7A12` |  | OK = Confirmer `@0C2CD4` | OK = finalizar `@0C80D0` | Kabul et  `@0CD6A9` | OK=подтвердить `@0D25DE` | OK=bevestig `@0D7894` | OK = zakończ `@0DCB5C` | OK=bekräfta `@0E1D4E` | OK = confirmar `@0E7192` |
| после страницы 51 |  |  | ĎZeit & Dat `@0B7A45` |  | ĎHeure & da `@0C2D09` | ĎHora y fec `@0C8105` | Reddet  `@0CD6B3` | ĎДата и вре `@0D2611` | ĎTijd & dat `@0D78C5` | ĐGodzina i  `@0DCB8D` | ČTid & datu `@0E1D81` | ČHora e Dat `@0E71C5` |
| после страницы 51 |  |  | up/down = Ändern `@0B7A5A` |  | up/down = Modifier `@0C2D1E` | Arriba/abajo=camb. `@0C811A` | Hazır değil `@0CD6BB` | вверх/вн=Изм `@0D2626` | up/down = wijzigen `@0D78DA` | up/down = zmiana `@0DCBA4` | upp/ner=ändra `@0E1D95` | up/down = alterar `@0E71D9` |
| после страницы 51 |  |  | OK = Beenden `@0B7A72` |  | OK = Confirmer `@0C2D38` | OK = finalizar `@0C8134` | Numara  `@0CD6C7` | OK=подтвердить `@0D263A` | OK=bevestig `@0D78F4` | OK = zakończ `@0DCBBC` | OK=bekräfta `@0E1DAA` | OK = confirmar `@0E71F2` |
| после страницы 51 |  |  | Nav.  `@0B7A85` |  | Nav.  `@0C2D4D` | Nav.  `@0C8149` | ulaşılamaz  `@0CD6CF` | TMC `@0D2655` | Nav.  `@0D7905` | TMC `@0DCBD5` | Nav.  `@0E1DBD` | TMC `@0E720B` |
| после страницы 51 |  |  | TMC `@0B7A8B` |  | TMC `@0C2D53` | TMC `@0C814F` | Telefona  `@0CD6DB` | Телефон `@0D28CD` | TMC `@0D790B` | Telefon `@0DCE31` | TMC `@0E1DC3` | Telefone  `@0E7469` |
| после страницы 51 |  |  | Telefon `@0B7CE9` |  | Téléphone `@0C2FB1` | Teléfono  `@0C83AD` | bağlantı yok  `@0CD6E5` | Соединенный `@0D28D5` | Telefoon  `@0D7B69` | Zak. poł. `@0DCE43` | Telefon `@0E2021` | Ligação estabelecida  `@0E7473` |
| после страницы 51 |  |  | Verbunden `@0B7CF1` |  | Connecté  `@0C2FBB` | Conectado `@0C83B7` | Bağlantıyı  `@0CD6F3` | 3ак.зво `@0D28E1` | Verbonden `@0D7B73` | Wyb. numeru `@0DCE4D` | Ansluten  `@0E2029` | Term.ch.  `@0E7489` |
| после страницы 51 |  |  | Auflegen  `@0B7CFB` |  | Raccr.  `@0C2FC5` | Colgar  `@0C83C1` | başlat  `@0CD6FF` | Набор номера  `@0D28E9` | Inhaken `@0D7B7D` | przychodzi  `@0DCE59` | Avsluta `@0E2033` | A marcar  `@0E7493` |
| после страницы 51 |  |  | Wählen  `@0B7D05` |  | Composer  `@0C2FCD` | Marcando  `@0C83C9` | meşgul  `@0CD707` | Входящий  `@0D28F7` | Bellen  `@0D7B85` | Akceptuj  `@0DCE65` | Ringer upp  `@0E203B` | Entrada de chamada  `@0E749D` |
| после страницы 51 |  |  | Eingehend `@0B7D0D` |  | Appel entrant `@0C2FD7` | Entrante  `@0C83D3` | VR aktif  `@0CD70F` | Принять `@0D2901` | Inkomend  `@0D7B8D` | Odrzuć  `@0DCE6F` | Inkommande  `@0E2047` | Atd.ch. `@0E74B1` |
| после страницы 51 |  |  | Annehm. `@0B7D17` |  | Accepter  `@0C2FE5` | Aceptar `@0C83DD` | telefonda `@0CD719` | Отказ.  `@0D2909` | Aannem. `@0D7B97` | Nie gotowy  `@0DCE77` | Godkänn `@0E2053` | Rej.ch. `@0E74B9` |
| после страницы 51 |  |  | Ablehnen  `@0B7D1F` |  | Refuser `@0C2FEF` | Rechaz. `@0C83E5` | Cihaz `@0CD723` | He готов  `@0D2911` | Weigeren  `@0D7B9F` | Numer `@0DCE83` | Inte OK `@0E205B` | Não está disponível `@0E74C1` |
| после страницы 51 |  |  | nicht bereit  `@0B7D29` |  | Pas prêt  `@0C2FF7` | No está listo `@0C83ED` | desteklenmiyor  `@0CD729` | Номер абонентать  `@0D291B` | Niet gereed `@0D7BA9` | z telefonem `@0DCEA7` | inte klar `@0E2063` | O número não  `@0E74D5` |
| после страницы 51 |  |  | Nummer nicht  `@0B7D37` |  | Numéro non  `@0C3001` | Número no `@0C83FB` | Telefon `@0CD739` | недоступен  `@0D292D` | Nummer niet `@0D7BB5` | Inicjalizacja `@0DCEB3` | Numret  `@0E206D` | responde  `@0E74E3` |
| после страницы 51 |  |  | erreichbar  `@0B7D45` |  | disponible  `@0C300D` | localizable `@0C8405` | özel modda  `@0CD741` | Нет связи c `@0D2939` | bereikbaar  `@0D7BC1` | zajĖty  `@0DCECD` | kan inte nås  `@0E2075` | Telefone  `@0E74ED` |
| после страницы 51 |  |  | Keine Verbindung  `@0B7D51` |  | Pas de liaison  `@0C3019` | Sin conexión  `@0C8411` | Audio mute  `@0CD74D` | телефоном `@0D2945` | Geen verbinding `@0D7BCD` | VR aktywny  `@0DCED5` | Ingen anslutning  `@0E2083` | sem conexão `@0E74F7` |
| после страницы 51 |  |  | zum Telefon `@0B7D63` |  | avec le téléphone `@0C3029` | con el teléfono `@0C841F` | Konferans `@0CD759` | Инициализация `@0D294F` | met telefoon  `@0D7BDD` | w telefonie `@0DCEE1` | till telefon  `@0E2095` | A inicializar `@0E7503` |
| после страницы 51 |  |  | Initialisiere `@0B7D6F` |  | Etablissement de la `@0C303B` | Inicializada  `@0C842F` | Sesli yönlendirme `@0CD763` | соединения  `@0D295D` | Initialiseren `@0D7BEB` | nieobsługiwane  `@0DCEF9` | Initiering  `@0E20A3` | a ligação `@0E7511` |
| после страницы 51 |  |  | Verbindung  `@0B7D7D` |  | communication `@0C304F` | conexión  `@0C843D` | Mümkün değil  `@0CD775` | занят `@0D2969` | verbinding  `@0D7BF9` | Telefon w `@0DCF09` | anslutning  `@0E20AF` | está ocupado  `@0E751B` |
| после страницы 51 |  |  | belegt  `@0B7D89` |  | occupé  `@0C305D` | ocupado `@0C8447` | Lütfen konuşun  `@0CD783` | B телефоне  `@0D296F` | bezet `@0D7C05` | trybie prywatnym  `@0DCF13` | upptagen  `@0E20BB` | Modo VR activo  `@0E7529` |
| после страницы 51 |  |  | VR aktiv  `@0B7D91` |  | VR actif  `@0C3065` | Recon. voz actv.  `@0C844F` | Telefon:  `@0CD793` | VR активирован  `@0D297B` | VR actief `@0D7C0B` | Wycisz dŹwiĖk `@0DCF25` | VR-aktiv  `@0E20C5` | no telefone `@0E7539` |
| после страницы 51 |  |  | im Telefon  `@0B7D9B` |  | dans le téléphone `@0C306F` | teléfono  `@0C8461` | Telefon `@0CD79D` | Устройство  `@0D298B` | in telefoon `@0D7C15` | Konferencja `@0DCF33` | i telefonen `@0E20CF` | Aparelho não é  `@0E7545` |
| после страницы 51 |  |  | Gerät nicht `@0B7DA7` |  | Appareil non  `@0C3081` | Aparato no  `@0C846B` |  | не поддерживается `@0D2997` | Toestel niet  `@0D7C21` | Sterowanie głosowe  `@0DCF3F` | Apparaten `@0E20DB` | compatível  `@0E7555` |
| после страницы 51 |  |  | unterstützt `@0B7DB3` |  | accepté `@0C308F` | soportado `@0C8477` |  | Телефон в `@0D29A9` | ondersteund `@0D7C2F` | NiemoŻliwe  `@0DCF53` | stöds inte  `@0E20E5` | Telefone no `@0E7561` |
| после страницы 51 |  |  | Telefon im  `@0B7DBF` |  | Téléphone en  `@0C3097` | Teléfono en `@0C8481` |  | частном режиме  `@0D29B3` | Telefoon in `@0D7C3B` | ProszĖ mówić  `@0DCF5F` | Telefon i `@0E20F1` | modo discreto `@0E756D` |
| после страницы 51 |  |  | privat Mode `@0B7DCB` |  | mode privé  `@0C30A5` | modo privado  `@0C848D` |  | 3вук выключен `@0D29C3` | privémodus  `@0D7C47` | Telefon:  `@0DCF6D` | privatläge  `@0E20FB` | Sem som `@0E757B` |
| после страницы 51 |  |  | Audio mute  `@0B7DD7` |  | Couper son  `@0C30B1` | Audio en modo silencio  `@0C849B` |  | Конференция `@0D29D1` | Stilschakeling  `@0D7C53` | Telefon jest  `@0DCF77` | Tyst läge `@0E2107` | Conferência `@0E7583` |
| после страницы 51 |  |  | Konferenz `@0B7DE3` |  | Conférence  `@0C30BD` | Conferencia `@0C84B3` |  | Голосов. управ  `@0D29DD` | Conferentie `@0D7C63` |  | Konferens `@0E2111` | Controlo-voz  `@0E758F` |
| после страницы 51 |  |  | Sprachkommando  `@0B7DED` |  | Commande vocale `@0C30C9` | Control por voz `@0C84BF` |  | He разрешено  `@0D29ED` | Stembediening `@0D7C6F` |  | Språkstyrning `@0E211B` | Não autorizado  `@0E759D` |
| после страницы 51 |  |  | Nicht möglich `@0B7DFD` |  | Impossible  `@0C30D9` | No es posible `@0C84CF` |  | Пожал., говорите  `@0D29FB` | Niet toegestaan `@0D7C7D` |  | Inte tillåten `@0E2129` | Fale, s.f.f.  `@0E75AD` |
| после страницы 51 |  |  | Bitte sprechen  `@0B7E0B` |  | Parler maintenant `@0C30E5` | Hable, por favor  `@0C84DD` |  | Телефон:  `@0D2A0D` | aub spreken `@0D7C8D` |  | Vänligen tala `@0E2137` | Telefone: `@0E75BB` |
| после страницы 51 |  |  | Telefon:  `@0B7E1B` |  | Téléphone : `@0C30F7` | Teléfono: `@0C84EF` |  | Телефон `@0D2A17` | Telefoon: `@0D7C99` |  | Telefon:  `@0E2145` | Telefone  `@0E75C5` |
| после страницы 66 |  |  | Telefon `@0B8495` | Telefono  `@0BE425` | Téléphone `@0C3771` | Teléfono  `@0C8B71` | Telefon `@0CDE09` | Телефон `@0D3085` | Telefoon  `@0D8315` | Telefon `@0DD5E9` | Telefon `@0E27BD` | Telefone  `@0E7C35` |
| после страницы 66 |  |  | Verbunden `@0B849D` | Connesso  `@0BE42F` | Connecté  `@0C377B` | Conectado `@0C8B7B` | Bağlandı  `@0CDE11` | Соединен. `@0D308D` | Verbonden `@0D831F` | ZakPoł  `@0DD5FB` | Ansluten  `@0E27C5` | Lig. estabel. `@0E7C3F` |
| после страницы 66 |  |  | Aufleg. `@0B84A7` | Fine ch.  `@0BE439` | Raccr.  `@0C3785` | Colgar  `@0C8B85` | Bitir `@0CDE1B` | Кон `@0D3097` | Inhak.  `@0D8329` | Konferencja `@0DD603` | Avsluta `@0E27CF` | Term.ch.  `@0E7C4D` |
| после страницы 66 |  |  | Konferenz `@0B84AF` | Conferenza  `@0BE443` | Conférence  `@0C378D` | Conferencia `@0C8B8D` | Konferans `@0CDE21` | Конференц.  `@0D309B` | Conferentie `@0D8331` | Wyb. numeru `@0DD60F` | Konferens `@0E27D7` | Conferência `@0E7C57` |
| после страницы 66 |  |  | Wählen  `@0B84B9` | Composiz. `@0BE44F` | Composer  `@0C3799` | Marcando  `@0C8B99` | Arıyor  `@0CDE2B` | Наб. номера `@0D30A7` | Bellen  `@0D833D` | Dokladnie `@0DD61B` | Ringer upp  `@0E27E1` | A marcar  `@0E7C63` |
| после страницы 66 |  |  | Eingehend `@0B84C1` | In arrivo `@0BE459` | App. entrant  `@0C37A3` | Entrante  `@0C8BA3` | Gelen arama `@0CDE33` | Входящий  `@0D30B3` | Inkomend  `@0D8345` | Akcept. `@0DD625` | Inkommande  `@0E27ED` | Entr. cham. `@0E7C6D` |
| после страницы 66 |  |  | Anneh.  `@0B84CB` | Accetta `@0BE463` | Accep.  `@0C37B1` | Acept.  `@0C8BAD` | Kabul `@0CDE3F` | Прин. `@0D30BD` | Accept. `@0D834F` | Odrzuć  `@0DD62D` | OK  `@0E27F9` | Atd.ch. `@0E7C79` |
| после страницы 66 |  |  | Ablehn. `@0B84D3` | Rifiuta `@0BE46B` | Refus.  `@0C37B9` | Rechz.  `@0C8BB5` | Reddet  `@0CDE45` | Отказ.  `@0D30C3` | Weiger. `@0D8357` | not ready `@0DD635` | Inte OK `@0E27FD` | Rej.ch. `@0E7C81` |
| после страницы 66 |  |  | not ready `@0B84DB` | not ready `@0BE473` | not ready `@0C37C1` | not ready `@0C8BBD` | not ready `@0CDE4D` | not ready `@0D30CB` | not ready `@0D835F` | Number  `@0DD63F` | not ready `@0E2805` | not ready `@0E7C89` |
| после страницы 66 |  |  | Number  `@0B84E5` | Number  `@0BE47D` | Number  `@0C37CB` | Number  `@0C8BC7` | Number  `@0CDE57` | Number  `@0D30D5` | Number  `@0D8369` | unobtainable  `@0DD647` | Number  `@0E280F` | Number  `@0E7C93` |
| после страницы 66 |  |  | unobtainable  `@0B84ED` | unobtainable  `@0BE485` | unobtainable  `@0C37D3` | unobtainable  `@0C8BCF` | unobtainable  `@0CDE5F` | unobtainable  `@0D30DD` | unobtainable  `@0D8371` | No link to  `@0DD655` | unobtainable  `@0E2817` | unobtainable  `@0E7C9B` |
| после страницы 66 |  |  | No link to  `@0B84FB` | No link to  `@0BE493` | No link to  `@0C37E1` | No link to  `@0C8BDD` | No link to  `@0CDE6D` | No link to  `@0D30EB` | No link to  `@0D837F` | phone `@0DD661` | No link to  `@0E2825` | No link to  `@0E7CA9` |
| после страницы 66 |  |  | phone `@0B8507` | phone `@0BE49F` | phone `@0C37ED` | phone `@0C8BE9` | phone `@0CDE79` | phone `@0D30F7` | phone `@0D838B` | Initialising  `@0DD667` | phone `@0E2831` | phone `@0E7CB5` |
| после страницы 66 |  |  | Initialising  `@0B850D` | Initialising  `@0BE4A5` | Initialising  `@0C37F3` | Initialising  `@0C8BEF` | Initialising  `@0CDE7F` | Initialising  `@0D30FD` | Initialising  `@0D8391` | connection  `@0DD675` | Initialising  `@0E2837` | Initialising  `@0E7CBB` |
| после страницы 66 |  |  | connection  `@0B851B` | connection  `@0BE4B3` | connection  `@0C3801` | connection  `@0C8BFD` | connection  `@0CDE8D` | connection  `@0D310B` | connection  `@0D839F` | busy  `@0DD681` | connection  `@0E2845` | connection  `@0E7CC9` |
| после страницы 66 |  |  | busy  `@0B8527` | busy  `@0BE4BF` | busy  `@0C380D` | busy  `@0C8C09` | busy  `@0CDE99` | busy  `@0D3117` | busy  `@0D83AB` | VR active `@0DD687` | busy  `@0E2851` | busy  `@0E7CD5` |
| после страницы 66 |  |  | VR active `@0B852D` | VR active `@0BE4C5` | VR active `@0C3813` | VR active `@0C8C0F` | VR active `@0CDE9F` | VR active `@0D311D` | VR active `@0D83B1` | in phone  `@0DD691` | VR active `@0E2857` | VR active `@0E7CDB` |
| после страницы 66 |  |  | in phone  `@0B8537` | in phone  `@0BE4CF` | in phone  `@0C381D` | in phone  `@0C8C19` | in phone  `@0CDEA9` | in phone  `@0D3127` | in phone  `@0D83BB` | Device not  `@0DD69B` | in phone  `@0E2861` | in phone  `@0E7CE5` |
| после страницы 66 |  |  | Device not  `@0B8541` | Device not  `@0BE4D9` | Device not  `@0C3827` | Device not  `@0C8C23` | Device not  `@0CDEB3` | Device not  `@0D3131` | Device not  `@0D83C5` | supported `@0DD6A7` | Device not  `@0E286B` | Device not  `@0E7CEF` |
| после страницы 66 |  |  | supported `@0B854D` | supported `@0BE4E5` | supported `@0C3833` | supported `@0C8C2F` | supported `@0CDEBF` | supported `@0D313D` | supported `@0D83D1` | Phone in  `@0DD6B1` | supported `@0E2877` | supported `@0E7CFB` |
| после страницы 66 |  |  | Phone in  `@0B8557` | Phone in  `@0BE4EF` | Phone in  `@0C383D` | Phone in  `@0C8C39` | Phone in  `@0CDEC9` | Phone in  `@0D3147` | Phone in  `@0D83DB` | private `@0DD6BB` | Phone in  `@0E2881` | Phone in  `@0E7D05` |
| после страницы 66 |  |  | private `@0B8561` | private `@0BE4F9` | private `@0C3847` | private `@0C8C43` | private `@0CDED3` | private `@0D3151` | private `@0D83E5` | Wyc. dŹwiĖk `@0DD6C3` | private `@0E288B` | private `@0E7D0F` |
| после страницы 66 |  |  | Audio mute  `@0B8569` | Audio muto  `@0BE501` | Couper son  `@0C384F` | Silencio  `@0C8C4B` | Audio mute  `@0CDEDB` | 3вук выкл.  `@0D3159` | Stilschak.  `@0D83ED` | Ster. głos. `@0DD6CF` | Tyst läge `@0E2893` | Sem som `@0E7D17` |
| после страницы 66 |  |  | Sprachkom.  `@0B8575` | Com. voc. `@0BE50D` | Comm. voc.  `@0C385B` | Control voz `@0C8C55` | Sesli yönl. `@0CDEE7` | Гол.упр `@0D3165` | Stembedien. `@0D83F9` | Mówić `@0DD6DB` | Språkstyrn. `@0E289D` | Contr.-voz  `@0E7D1F` |
| после страницы 66 |  |  | Bitte sprech. `@0B8581` | Parlare `@0BE517` | Parl. maint.  `@0C3867` | Hable `@0C8C61` | Konuşun `@0CDEF3` | Говор `@0D316D` | aub spreken `@0D8405` | NiemoŻliwe  `@0DD6E1` | V. v. tala  `@0E28A9` | Fale, s.f.f.  `@0E7D2B` |
| после страницы 66 |  |  | Nicht mögl. `@0B858F` | Non cons. `@0BE51F` | Impossible  `@0C3875` | Imposible `@0C8C67` | ız. Yok `@0CDEFB` | He разреш.  `@0D3173` | Niet toeg.  `@0D8411` | Telefon:  `@0DD6ED` | Inte tillåten `@0E28B5` | Não autoriz.  `@0E7D39` |
| после страницы 66 |  |  | Telefon:  `@0B859B` | Telefono: `@0BE529` | Téléphone : `@0C3881` | Teléfono: `@0C8C71` | Telefon:  `@0CDF03` | Телефон:  `@0D317F` | Telefoon: `@0D841D` | Phone `@0DD6F7` | Telefon:  `@0E28C3` | Telefone: `@0E7D47` |
| после страницы 66 |  |  | Phone `@0B85A5` | Phone `@0BE533` | Phone `@0C388D` | Phone `@0C8C7B` | Phone `@0CDF0D` | Phone `@0D3189` | Phone `@0D8427` |  | Phone `@0E28CD` | Phone `@0E7D51` |
| после страницы B0 |  |  | Seeking...  `@0B8C1D` | Cerca...  `@0BEBA9` | Recherche...  `@0C3F05` | Buscando... `@0C92F1` | Arıyor... `@0CE585` | Поиск...  `@0D3801` | Zoeken... `@0D8A9D` | Wyszukiwanie... `@0DDD6D` | Söker...  `@0E2F45` | à procura...  `@0E83C9` |
| после страницы B0 |  |  | Radio - `@0B8C4B` | Radio - `@0BEBD9` | Radio - `@0C3F35` | Radio - `@0C9321` | Radyo - `@0CE5B3` | Радио - `@0D3831` | Radio - `@0D8AC9` | Radio - `@0DDDA5` | Radio - `@0E2F75` | Rádio - `@0E83F9` |
| после страницы B0 |  |  | Scan  `@0B8C53` | Scansione `@0BEBE1` | Balayage  `@0C3F3D` | Explorar  `@0C9329` | Tara  `@0CE5BB` | Поиск `@0D3839` | Scan  `@0D8AD1` | Skanowanie  `@0DDDAD` | Skanna  `@0E2F7D` | Procurar  `@0E8401` |
| после страницы 64 |  |  | Ölwechsel `@0B9101` | Cambio olio `@0BF095` | Vidange `@0C43F1` | Cambio de aceite  `@0C97DD` | Yağ değişimi  `@0CEA69` | Смена масла `@0D3CE9` | Olieverversing  `@0D8F81` | Wymiana Oleju `@0DE261` | Oljeservice `@0E342D` | Mudar o óleo  `@0E88B5` |
| после страницы 64 |  |  | Wechsel `@0B910B` | Service successivo  `@0BF0A1` | Prochaine vidange `@0C43F9` | Próximo cambio  `@0C97EF` | Sonraki yağ değişimi  `@0CEA77` | Следующ. техобсл. `@0D3CF5` | Volgende beurt  `@0D8F91` | Wymiana `@0DE26F` | Nästa service `@0E3439` | Próxima revisão `@0E88C3` |
| после страницы 64 |  |  | Wartungs-Info `@0B9113` | Service Info  `@0BF0B5` | Info révision `@0C440B` | Información de servicio `@0C97FF` | Servis bilgisi  `@0CEA8D` | Информация  `@0D3D07` | Onderhoudsinfo  `@0D8FA1` | Informacja dot. Serwisu `@0DE277` | Serviceinfo `@0E3447` | Informação s/revisão  `@0E88D3` |
| после страницы 64 |  |  | nicht `@0B9121` | non `@0BF0C3` | non `@0C4419` | no  `@0C9817` | hazır `@0CEA9D` | o техобслуживании `@0D3D13` | niet  `@0D8FB1` | nie-  `@0DE28F` | inte  `@0E3453` | não `@0E88E9` |
| после страницы 64 |  |  | verfügbar `@0B9127` | disponibile `@0BF0C7` | disponible  `@0C441D` | disponible  `@0C981B` | değil `@0CEAA3` | недоступна  `@0D3D25` | beschikbaar `@0D8FB7` | dostĖpna  `@0DE295` | tillgänglig `@0E3459` | disponível  `@0E88ED` |
| после страницы 64 |  |  | Bitte jetzt `@0B9131` | Cambiare olio `@0BF0D3` | Effectuer vidange `@0C4429` | Cambie el aceite  `@0C9827` | Lütfen şimdi  `@0CEAA9` | Сменить масло `@0D3D31` | Ververs olie  `@0D8FC3` | ProszĖ teraz  `@0DE29F` | Oljeservice `@0E3465` | Mude o óleo `@0E88F9` |
| после страницы 64 |  |  | Öl wechseln ! `@0B913D` | ora!  `@0BF0E1` | maintenant !  `@0C443B` | inmediatamente  `@0C9839` | yağ değiştirin  `@0CEAB7` | немедленно! `@0D3D3F` | nu !  `@0D8FD1` | wymienić olej ! `@0DE2AD` | nu !  `@0E3471` | imediatamente!  `@0E8905` |
| после страницы 64 |  |  | in  `@0B914B` | in  `@0BF0E7` | dans  `@0C4449` | en  `@0C9849` | due   `@0CEAC7` | через `@0D3D4B` | in  `@0D8FD7` | za  `@0DE2BD` | om  `@0E3477` | em  `@0E8915` |
| после страницы 64 |  |  | Tagen `@0B914F` | giorni  `@0BF0EB` | jours `@0C444F` | días  `@0C984D` | gün olarak  `@0CEACD` | дней  `@0D3D51` | dagen `@0D8FDB` | dni `@0DE2C1` | dagar `@0E347B` | dias  `@0E8919` |
| после страницы 64 |  |  | oder  `@0B9155` | giorno  `@0BF0F5` | ou  `@0C4455` | días  `@0C9855` | veya  `@0CEAD9` | или `@0D3D57` | of  `@0D8FE1` | lub `@0DE2C5` | eller `@0E3481` | ou  `@0E891F` |
| после страницы 64 |  |  | Tag `@0B915B` |  | jours `@0C4459` |  | gün olarak  `@0CEADF` | день  `@0D3D5B` | dag `@0D8FE5` | dzień `@0DE2C9` | dag `@0E3487` | dias  `@0E8923` |
| после страницы 57 |  |  | Lange OK =  `@0B9369` | Lungh. OK= `@0BF305` | OK long =  `@0C4669` | Pul.larg.OK= `@0C9A65` | Uzun OK=  `@0CECF5` | Держ. OK =  `@0D3F61` | OK lang indr.  `@0D91F1` | DłuŻej OK = `@0DE4D9` | Håll in OK = `@0E3695` | Long. OK =  `@0E8B31` |
| после страницы 57 |  |  | Tagesz. rückset. `@0B937A` | Resetta odom. `@0BF315` | Réinit.comp.jour. `@0C4679` | Reset.cuent.día `@0C9A77` | km sayacı. Sıfırla `@0CED04` | Обнул. одометр `@0D3F72` | Dagtell. resetten `@0D9205` | Wyzer. licz.dzien. `@0DE4EA` | Återst. trippmät. `@0E36A7` | Reinc.odóm.viag. `@0E8B42` |
| после страницы 57 |  |  | Lange OK = `@0B93A4` | Lungh. OK=  `@0BF33C` | OK long = `@0C46A4` | Pul.larg.OK=  `@0C9AA0` | Uzun OK= `@0CED30` | Держ. OK = `@0D3F9C` | OK lang indr. `@0D9230` | DłuŻej OK =  `@0DE518` | Håll in OK =  `@0E36D4` | Long. OK = `@0E8B6C` |
| после страницы 57 |  |  | Tagesz. rückset. `@0B93B4` | Resetta odom. `@0BF34D` | Réinit.comp.jour. `@0C46B3` | Reset.cuent.día `@0C9AB3` | km sayacı. Sıfırla `@0CED3E` | Обнул. Одометр `@0D3FAC` | Dagtell. resetten `@0D9243` | Wyzer. licz.dzien. `@0DE52A` | Återst. trippmät. `@0E36E7` | Reinc.odóm.viag. `@0E8B7C` |
| после страницы 57 |  |  | Halten löscht `@0B93EB` | Ten. pr. res. `@0BF37F` | Maint. rem. zéro  `@0C46EB` | Puls. larg. reset `@0C9AE7` | Dur sil `@0CED77` | Для сбр. Держ `@0D3FDF` | Vast. v. reset  `@0D927B` | Przytrz. kasuje `@0DE563` | Håll för återst.  `@0E371F` | Pr.p/reinicializ. `@0E8BB3` |
| после страницы 57 |  |  | Halten löscht `@0B941F` | Ten. pr. res. `@0BF3B3` | Maint. rem. zéro  `@0C4723` | Puls. larg. reset `@0C9B1F` | Dur sil `@0CEDA3` | Для сбр. Держ `@0D4013` | Vast. v. reset  `@0D92AF` | Przytrz. kasuje `@0DE597` | Håll för återst.  `@0E3757` | Pr.p/reinicializ. `@0E8BEB` |
| после страницы 57 |  |  | Halten löscht `@0B9453` | Ten. pr. res. `@0BF3E7` | Maint. rem. zéro  `@0C475B` | Puls. larg. reset `@0C9B57` | Dur sil `@0CEDCF` | Для сбр. Держ `@0D4047` | Vast. v. reset  `@0D92E3` | Przytrz. kasuje `@0DE5CB` | Håll för återst.  `@0E378F` | Pr.p/reinicializ. `@0E8C23` |
| после страницы 57 |  |  | Halten löscht `@0B9487` | Ten. pr. res. `@0BF41B` | Maint. rem. zéro  `@0C4793` | Puls. larg. reset `@0C9B8F` | Dur sil `@0CEDFB` | Для сбр. Держ `@0D407B` | Vast. v. reset  `@0D9317` | Przytrz. kasuje `@0DE5FF` | Håll för återst.  `@0E37C7` | Pr.p/reinicializ. `@0E8C5B` |
| после страницы 57 |  |  | Halten löscht `@0B94BB` | Ten. pr. res. `@0BF44F` | Maint. rem. zéro  `@0C47CB` | Puls. larg. reset `@0C9BC7` | Dur sil `@0CEE27` | Для сбр. Держ `@0D40AF` | Vast. v. reset  `@0D934B` | Przytrz. kasuje `@0DE633` | Håll för återst.  `@0E37FF` | Pr.p/reinicializ. `@0E8C93` |
| после страницы 57 |  |  | Gelöscht  `@0B94EF` | Resetta `@0BF483` | Effacée `@0C4803` | Reposicionado `@0C9BFF` | Silindi `@0CEE53` | Обнулить  `@0D40E3` | Teruggesteld  `@0D937F` | UsuniĖto  `@0DE667` | Återställd  `@0E3837` | Reposto a zero  `@0E8CCB` |
| после страницы 57 |  |  | Halten löscht `@0B951F` | Ten. pr. res. `@0BF4AF` | Maint. rem. zéro  `@0C482F` | Puls. larg. reset `@0C9C33` | Dur sil `@0CEE7F` | Для сбр. Держ `@0D4113` | Vast. v. reset  `@0D93B3` | Przytrz. kasuje `@0DE697` | Håll för återst.  `@0E3867` | Pr.p/reinicializ. `@0E8CFF` |
| после страницы 57 |  |  | Halten löscht `@0B9553` | Ten. pr. res. `@0BF4E3` | Maint. rem. zéro  `@0C4867` | Puls. larg. reset `@0C9C6B` | Dur sil `@0CEEAB` | Для сбр. Держ `@0D4147` | Vast. v. reset  `@0D93E7` | Przytrz. kasuje `@0DE6CB` | Håll för återst.  `@0E389F` | Pr.p/reinicializ. `@0E8D37` |
| после страницы 57 |  |  | Halten löscht `@0B9587` | Ten. pr. res. `@0BF517` | Maint. rem. zéro  `@0C489F` | Puls. larg. reset `@0C9CA3` | Dur sil `@0CEED7` | Для сбр. Держ `@0D417B` | Vast. v. reset  `@0D941B` | Przytrz. kasuje `@0DE6FF` | Håll för återst.  `@0E38D7` | Pr.p/reinicializ. `@0E8D6F` |
| после страницы 57 |  |  | Halten löscht `@0B95BB` | Ten. pr. res. `@0BF54B` | Maint. rem. zéro  `@0C48D7` | Puls. larg. reset `@0C9CDB` | Dur sil `@0CEF03` | Для сбр. Держ `@0D41AF` | Vast. v. reset  `@0D944F` | Przytrz. kasuje `@0DE733` | Håll för återst.  `@0E390F` | Pr.p/reinicializ. `@0E8DA7` |
| после страницы 57 |  |  | Halten löscht `@0B95EF` | Ten. pr. res. `@0BF57F` | Maint. rem. zéro  `@0C490F` | Puls. larg. reset `@0C9D13` | Dur sil `@0CEF2F` | Для сбр. Держ `@0D41E3` | Vast. v. reset  `@0D9483` | Przytrz. kasuje `@0DE767` | Håll för återst.  `@0E3947` | Pr.p/reinicializ. `@0E8DDF` |
| после страницы 57 |  |  | Gelöscht  `@0B9623` | Resetta `@0BF5B3` | Effacée `@0C4947` | Reposicionado `@0C9D4B` | Silindi `@0CEF5B` | Обнулить  `@0D4217` | Teruggesteld  `@0D94B7` | UsuniĖto  `@0DE79B` | Återställd  `@0E397F` | Reposto a zero  `@0E8E17` |
| после страницы 57 |  |  | mpg `@0B9650` | mpg `@0BF5DC` | mpg `@0C4970` | mpg `@0C9D7C` | mpg `@0CEF84` | mpg `@0D4244` | mpg `@0D94E8` | mpg `@0DE7C8` | mpg `@0E39AC` | mpg `@0E8E48` |
| после страницы 57 |  |  | mpg  `@0B9685` | mpg  `@0BF611` | mpg  `@0C49A5` | mpg  `@0C9DB1` | mpg  `@0CEFB9` | mpg  `@0D4279` | mpg  `@0D951D` | mpg  `@0DE7FD` | mpg  `@0E39E1` | mpg  `@0E8E7D` |
| страница 33 | '33 |  | Rücksetzen `@0B96AA` | Reset `@0BF636` | Remet. à zéro `@0C49CA` | Resetear `@0C9DD6` | Sıfırla `@0CEFDE` | Сбросить `@0D429E` | Reset `@0D9542` | Zeruj `@0DE822` | återställning `@0E3A06` | Reinicializar `@0E8EA2` |
| страница 33 | '33 |  | Halten löscht `@0B96CA` | Ten. pr. res. `@0BF651` | Maint. rem. zéro `@0C49ED` | Puls.larg.reset `@0C9DF4` | Dur sil `@0CEFFB` | Для сбр. Держ  `@0D42BC` | Vast.v.reset `@0D955D` | Przytrz. kasuje `@0DE83D` | Håll för återst. `@0E3A29` | Pr.p/reinicializ. `@0E8EC5` |
| страница 33 | '33 |  | Ø-Verbrauch `@0B96DF` | Consumo medio `@0BF666` | Consom. moyenne `@0C4A05` | Consumo medio `@0C9E0B` | Ortalama tüketim `@0CF00A` | Средн. pacx. топл. `@0D42D2` | Gem. verbruik `@0D9571` | Średnie zuŻycie `@0DE854` | Medelförbrukn.  `@0E3A41` | Consumo médio  `@0E8EDE` |
| страница 33 | '33 |  | Rücksetzen `@0B9706` | Reset `@0BF68E` | Remet. à zéro `@0C4A2E` | Resetear `@0C9E32` | Sıfırla `@0CF036` | Сбросить `@0D42FE` | Reset `@0D959A` | Zeruj `@0DE87E` | återställning `@0E3A6A` | Reinicializar `@0E8F06` |
| страница 33 | '33 |  | Halten löscht `@0B9726` | Ten. pr. res. `@0BF6A9` | Maint. rem. zéro `@0C4A51` | Puls.larg.reset `@0C9E50` | Dur sil `@0CF053` | Для сбр. Держ  `@0D431C` | Vast.v.reset `@0D95B5` | Przytrz. kasuje `@0DE899` | Håll för återst. `@0E3A8D` | Pr.p/reinicializ. `@0E8F29` |
| страница 33 | '33 |  | Ø-Verbrauch `@0B973B` | Consumo medio `@0BF6BE` | Consom. moyenne `@0C4A69` | Consumo medio `@0C9E67` | Ortalama tüketim `@0CF062` | Средн. pacx. топл. `@0D4332` | Gem. verbruik `@0D95C9` | Średnie zuŻycie `@0DE8B0` | Medelförbrukn.  `@0E3AA5` | Consumo médio  `@0E8F42` |
| страница 33 | '33 |  | Rücksetzen `@0B9762` | Reset `@0BF6E6` | Remet. à zéro `@0C4A92` | Resetear `@0C9E8E` | Sıfırla `@0CF08E` | Сбросить `@0D435E` | Reset `@0D95F2` | Zeruj `@0DE8DA` | återställning `@0E3ACE` | Reinicializar `@0E8F6A` |
| страница 33 | '33 |  | Halten löscht `@0B9782` | Ten. pr. res. `@0BF701` | Maint. rem. zéro `@0C4AB5` | Puls.larg.reset `@0C9EAC` | Dur sil `@0CF0AB` | Для сбр. Держ  `@0D437C` | Vast.v.reset `@0D960D` | Przytrz. kasuje `@0DE8F5` | Håll för återst. `@0E3AF1` | Pr.p/reinicializ. `@0E8F8D` |
| страница 33 | '33 |  | Ø-Verbrauch `@0B9797` | Consumo medio `@0BF716` | Consom. moyenne `@0C4ACD` | Consumo medio `@0C9EC3` | Ortalama tüketim `@0CF0BA` | Средн. pacx. топл. `@0D4392` | Gem. verbruik `@0D9621` | Średnie zuŻycie `@0DE90C` | Medelförbrukn.  `@0E3B09` | Consumo médio  `@0E8FA6` |
| страница 33 | '33 |  | Rücksetzen `@0B97BE` | Reset `@0BF73E` | Remet. à zéro `@0C4AF6` | Resetear `@0C9EEA` | Sıfırla `@0CF0E6` | Сбросить `@0D43BE` | Reset `@0D964A` | Zeruj `@0DE936` | återställning `@0E3B32` | Reinicializar `@0E8FCE` |
| страница 33 | '33 |  | Halten löscht `@0B97DE` | Ten. pr. res. `@0BF759` | Maint. rem. zéro `@0C4B19` | Puls.larg.reset `@0C9F08` | Dur sil `@0CF103` | Для сбр. Держ  `@0D43DC` | Vast.v.reset `@0D9665` | Przytrz. kasuje `@0DE951` | Håll för återst. `@0E3B55` | Pr.p/reinicializ. `@0E8FF1` |
| страница 33 | '33 |  | Ø-Verbrauch `@0B97F3` | Consumo medio `@0BF76E` | Consom. moyenne `@0C4B31` | Consumo medio `@0C9F1F` | Ortalama tüketim `@0CF112` | Средн. pacx. топл. `@0D43F2` | Gem. verbruik `@0D9679` | Średnie zuŻycie `@0DE968` | Medelförbrukn.  `@0E3B6D` | Consumo médio  `@0E900A` |
| страница 33 | '33 |  | Rücksetzen `@0B981A` | Reset `@0BF796` | Remet. à zéro `@0C4B5A` | Resetear `@0C9F46` | Sıfırla `@0CF13E` | Сбросить `@0D441E` | Reset `@0D96A2` | Zeruj `@0DE992` | återställning `@0E3B96` | Reinicializar `@0E9032` |
| страница 33 | '33 |  | Halten löscht `@0B983A` | Ten. pr. res. `@0BF7B1` | Maint. rem. zéro `@0C4B7D` | Puls.larg.reset `@0C9F64` | Dur sil `@0CF15B` | Для сбр. Держ  `@0D443C` | Vast.v.reset `@0D96BD` | Przytrz. kasuje `@0DE9AD` | Håll för återst. `@0E3BB9` | Pr.p/reinicializ. `@0E9055` |
| страница 33 | '33 |  | Ø-Verbrauch `@0B984F` | Consumo medio `@0BF7C6` | Consom. moyenne `@0C4B95` | Consumo medio `@0C9F7B` | Ortalama tüketim `@0CF16A` | Средн. pacx. топл. `@0D4452` | Gem. verbruik `@0D96D1` | Średnie zuŻycie `@0DE9C4` | Medelförbrukn.  `@0E3BD1` | Consumo médio  `@0E906E` |
| страница 33 | '33 |  | Rücksetzen `@0B9876` | Reset `@0BF7EE` | Remet. à zéro `@0C4BBE` | Resetear `@0C9FA2` | Sıfırla `@0CF196` | Сбросить `@0D447E` | Reset `@0D96FA` | Zeruj `@0DE9EE` | återställning `@0E3BFA` | Reinicializar `@0E9096` |
| страница 33 | '33 |  | Ø-Verbrauch `@0B9896` | Consumo medio `@0BF809` | Consom. moyenne `@0C4BE1` | Consumo medio `@0C9FC0` | Ortalama tüketim `@0CF1B3` | Средн. pacx. топл. `@0D449C` | Gem. verbruik `@0D9715` | Średnie zuŻycie `@0DEA09` | Medelförbrukn. `@0E3C1D` | Consumo médio `@0E90B9` |
| страница 33 | '33 |  | gelöscht `@0B98A9` | Resetta `@0BF81E` | Effacée `@0C4BF8` | reposicionado `@0C9FD5` | Silindi `@0CF1CB` | обнулить `@0D44B6` | teruggesteld `@0D972A` | usuniĖto `@0DEA20` | återställd  `@0E3C33` | Reposto a zero `@0E90CE` |
| страница 33 | '33 |  | Rücksetzen `@0B98CE` | Reset `@0BF842` | Remet. à zéro `@0C4C1A` | Resetear `@0C9FFE` | Sıfırla `@0CF1EE` | Сбросить `@0D44DA` | Reset `@0D9752` | Zeruj `@0DEA42` | återställning `@0E3C5A` | Reinicializar `@0E90F6` |
| страница 33 | '33 |  | Halten löscht `@0B98EE` | Ten. pr. res. `@0BF85D` | Maint. rem. zéro `@0C4C3D` | Puls.larg.reset `@0CA01C` | Dur sil `@0CF20B` | Для сбр. Держ  `@0D44F8` | Vast.v.reset `@0D976D` | Przytrz. kasuje `@0DEA5D` | Håll för återst. `@0E3C7D` | Pr.p/reinicializ. `@0E9119` |
| страница 33 | '33 |  | Ø-Geschwind. `@0B9903` | Velocità media `@0BF872` | Vitesse moyenne `@0C4C55` | Velocidad media `@0CA033` | Ortalama hız `@0CF21A` | Средная скорость `@0D450E` | Gem. snelheid `@0D9781` | Śr. prĖdkość `@0DEA74` | Medelhastighet  `@0E3C95` | Velocid. Média `@0E9132` |
| страница 33 | '33 |  | Rücksetzen `@0B992A` | Reset `@0BF89A` | Remet. à zéro `@0C4C7E` | Resetear `@0CA05E` | Sıfırla `@0CF242` | Сбросить `@0D453A` | Reset `@0D97AA` | Zeruj `@0DEA9A` | återställning `@0E3CBE` | Reinicializar `@0E915A` |
| страница 33 | '33 |  | Halten löscht `@0B994A` | Ten. pr. res. `@0BF8B5` | Maint. rem. zéro `@0C4CA1` | Puls.larg.reset `@0CA07C` | Dur sil `@0CF25F` | Для сбр. Держ  `@0D4558` | Vast.v.reset `@0D97C5` | Przytrz. kasuje `@0DEAB5` | Håll för återst. `@0E3CE1` | Pr.p/reinicializ. `@0E917D` |
| страница 33 | '33 |  | Ø-Geschwind. `@0B995F` | Velocità media `@0BF8CA` | Vitesse moyenne `@0C4CB9` | Velocidad media `@0CA093` | Ortalama hız `@0CF26E` | Средная скорость `@0D456E` | Gem. snelheid `@0D97D9` | Śr. prĖdkość `@0DEACC` | Medelhastighet  `@0E3CF9` | Velocid. Média `@0E9196` |
| страница 33 | '33 |  | Rücksetzen `@0B9986` | Reset `@0BF8F2` | Remet. à zéro `@0C4CE2` | Resetear `@0CA0BE` | Sıfırla `@0CF296` | Сбросить `@0D459A` | Reset `@0D9802` | Zeruj `@0DEAF2` | återställning `@0E3D22` | Reinicializar `@0E91BE` |
| страница 33 | '33 |  | Halten löscht `@0B99A6` | Ten. pr. res. `@0BF90D` | Maint. rem. zéro `@0C4D05` | Puls.larg.reset `@0CA0DC` | Dur sil `@0CF2B3` | Для сбр. Держ  `@0D45B8` | Vast.v.reset `@0D981D` | Przytrz. kasuje `@0DEB0D` | Håll för återst. `@0E3D45` | Pr.p/reinicializ. `@0E91E1` |
| страница 33 | '33 |  | Ø-Geschwind. `@0B99BB` | Velocità media `@0BF922` | Vitesse moyenne `@0C4D1D` | Velocidad media `@0CA0F3` | Ortalama hız `@0CF2C2` | Средная скорость `@0D45CE` | Gem. snelheid `@0D9831` | Śr. prĖdkość `@0DEB24` | Medelhastighet  `@0E3D5D` | Velocid. Média `@0E91FA` |
| страница 33 | '33 |  | Rücksetzen `@0B99E2` | Reset `@0BF94A` | Remet. à zéro `@0C4D46` | Resetear `@0CA11E` | Sıfırla `@0CF2EA` | Сбросить `@0D45FA` | Reset `@0D985A` | Zeruj `@0DEB4A` | återställning `@0E3D86` | Reinicializar `@0E9222` |
| страница 33 | '33 |  | Halten löscht `@0B9A02` | Ten. pr. res. `@0BF965` | Maint. rem. zéro `@0C4D69` | Puls.larg.reset `@0CA13C` | Dur sil `@0CF307` | Для сбр. Держ  `@0D4618` | Vast.v.reset `@0D9875` | Przytrz. kasuje `@0DEB65` | Håll för återst. `@0E3DA9` | Pr.p/reinicializ. `@0E9245` |
| страница 33 | '33 |  | Ø-Geschwind. `@0B9A17` | Velocità media `@0BF97A` | Vitesse moyenne `@0C4D81` | Velocidad media `@0CA153` | Ortalama hız `@0CF316` | Средная скорость `@0D462E` | Gem. snelheid `@0D9889` | Śr. prĖdkość `@0DEB7C` | Medelhastighet  `@0E3DC1` | Velocid. Média `@0E925E` |
| страница 33 | '33 |  | Rücksetzen `@0B9A3E` | Reset `@0BF9A2` | Remet. à zéro `@0C4DAA` | Resetear `@0CA17E` | Sıfırla `@0CF33E` | Сбросить `@0D465A` | Reset `@0D98B2` | Zeruj `@0DEBA2` | återställning `@0E3DEA` | Reinicializar `@0E9286` |
| страница 33 | '33 |  | Halten löscht `@0B9A5E` | Ten. pr. res. `@0BF9BD` | Maint. rem. zéro `@0C4DCD` | Puls.larg.reset `@0CA19C` | Dur sil `@0CF35B` | Для сбр. Держ  `@0D4678` | Vast.v.reset `@0D98CD` | Przytrz. kasuje `@0DEBBD` | Håll för återst. `@0E3E0D` | Pr.p/reinicializ. `@0E92A9` |
| страница 33 | '33 |  | Ø-Geschwind. `@0B9A73` | Velocità media `@0BF9D2` | Vitesse moyenne `@0C4DE5` | Velocidad media `@0CA1B3` | Ortalama hız `@0CF36A` | Средная скорость `@0D468E` | Gem. snelheid `@0D98E1` | Śr. prĖdkość `@0DEBD4` | Medelhastighet  `@0E3E25` | Velocid. Média `@0E92C2` |
| страница 33 | '33 |  | Rücksetzen `@0B9A9A` | Reset `@0BF9FA` | Remet. à zéro `@0C4E0E` | Resetear `@0CA1DE` | Sıfırla `@0CF392` | Сбросить `@0D46BA` | Reset `@0D990A` | Zeruj `@0DEBFA` | återställning `@0E3E4E` | Reinicializar `@0E92EA` |
| страница 33 | '33 |  | Ø-Geschwind. `@0B9ABA` | Velocità media `@0BFA15` | Vitesse moyenne `@0C4E31` | Velocidad media `@0CA1FC` | Ortalama hız `@0CF3AF` | Средная скорость `@0D46D8` | Gem. snelheid `@0D9925` | Śr. prĖdkość `@0DEC15` | Medelhastighet `@0E3E71` | Velocid. Média  `@0E930D` |
| страница 33 | '33 |  | gelöscht `@0B9ACE` | Resetta `@0BFA2B` | Effacée `@0C4E48` | reposicionado `@0CA213` | Silindi `@0CF3C3` | обнулить `@0D46F0` | teruggesteld `@0D993A` | usuniĖto `@0DEC29` | återställd  `@0E3E87` | Reposto a zero `@0E9324` |
| после страницы 33 |  |  | mpg `@0B9AF8` | mpg `@0BFA54` | mpg `@0C4E70` | mpg `@0CA240` | mpg `@0CF3EC` | mpg `@0D4718` | mpg `@0D9968` | mpg `@0DEC54` | mpg `@0E3EB4` | mpg `@0E9354` |
| после страницы 33 |  |  | Lautstärke `@0B9B23` | Volume `@0BFA7F` | Volume `@0C4E9B` | Volumen `@0CA26B` | Ses seviyesi `@0CF417` | Громкость `@0D4743` | Volume `@0D9993` | Głośność `@0DEC7F` | Volym `@0E3EDF` | Volume de som `@0E937F` |
| после страницы 33 |  |  | Lautstärke TA `@0B9B4B` | Volume TA `@0BFAA3` | Volume TA `@0C4EBF` | Volumen TA `@0CA28F` | TA ses seviyesi `@0CF43F` | Громкость TA `@0D476B` | Volume TA `@0D99B7` | Głośność TA `@0DECA3` | Volym TA `@0E3F03` | Vol. de som TA `@0E93AB` |
| после страницы 33 |  |  | Laut. Telefon `@0B9B77` | Volume telefono `@0BFACB` | Vol. Téléphone `@0C4EE7` | Volum. telf. `@0CA2B7` | Tel. ses seviyesi `@0CF46B` | Громк. телеф. `@0D4793` | Volume telefoon `@0D99DF` | Głośn. telefonu `@0DECCB` | Telefonvolym `@0E3F27` | Vol.som telef. `@0E93D7` |
| после страницы 33 |  |  | Lautst. Nav. `@0B9BA3` | Volume nav. `@0BFAF7` | Vol. Navigation `@0C4F13` | Volum. nav. `@0CA2DF` | Nav. ses seviyesi `@0CF49B` | Громк.навиг.сист `@0D47BF` | Volume nav. `@0D9A0B` | Głośn. nawig. `@0DECF7` | Volym nav. `@0E3F4F` | Vol.som naveg. `@0E9403` |
| после страницы 33 |  |  | Laut. Sprache `@0B9BCB` | Volume voce `@0BFB1F` | Vol. Com. voc. `@0C4F3F` | Volumen de voz `@0CA307` | Kon. ses sev. `@0CF4CB` | Громк. голоса `@0D47EB` | Volume stem `@0D9A33` | Głośn. dŹwiĖku `@0DED23` | Volym språk `@0E3F77` | Vol. de voz `@0E942F` |
| после страницы 33 |  |  | Audio Mute `@0B9BF7` | Audio muto `@0BFB47` | Couper son `@0C4F6B` | Silencio `@0CA333` | Audio mute `@0CF4F7` | 3вук выключен `@0D4817` | Stilschakeling `@0D9A5B` | Wycisz dŹwiĖk `@0DED4F` | Tyst läge `@0E3F9F` | Sem som `@0E9457` |
| после страницы 33 |  |  | Lautstärke `@0B9C1F` | Volume `@0BFB6F` | Volume `@0C4F93` | Volumen `@0CA357` | Ses seviyesi `@0CF51F` | Громкость `@0D483F` | Volume `@0D9A87` | Głośność `@0DED77` | Volym `@0E3FC3` | Volume de som `@0E947B` |
| после страницы 33 |  |  | Lautstärke TA `@0B9C4F` | Volume TA `@0BFB9B` | Volume TA `@0C4FBF` | Volumen TA `@0CA383` | TA ses seviyesi `@0CF54F` | Громкость TA `@0D486F` | Volume TA `@0D9AB3` | Głośność TA `@0DEDA3` | Volym TA `@0E3FEF` | Vol. de som TA `@0E94AF` |
| после страницы 33 |  |  | Laut. Telefon `@0B9C83` | Volume telefono `@0BFBCB` | Vol. Téléphone `@0C4FEF` | Volum. telf. `@0CA3B3` | Tel. ses seviyesi `@0CF583` | Громк. телеф. `@0D489F` | Volume telefoon `@0D9AE3` | Głośn. telefonu `@0DEDD3` | Telefonvolym `@0E401B` | Vol.som telef. `@0E94E3` |
| после страницы 33 |  |  | Lautst. Nav. `@0B9CB7` | Volume nav. `@0BFBFF` | Vol. Navigation `@0C5023` | Volum. nav. `@0CA3DB` | Nav. ses seviyesi `@0CF5BB` | Громк.навиг.сист `@0D48D3` | Volume nav. `@0D9B17` | Głośn. nawig. `@0DEE07` | Volym nav. `@0E404B` | Vol.som naveg. `@0E9517` |
| после страницы 33 |  |  | Laut. Sprache `@0B9CE7` | Volume voce `@0BFC2F` | Vol. Com. voc. `@0C5057` | Volumen de voz `@0CA413` | Kon. ses sev. `@0CF5F3` | Громк. голоса `@0D4907` | Volume stem `@0D9B47` | Głośn. dŹwiĖku `@0DEE3B` | Volym språk `@0E407B` | Vol. de voz `@0E954B` |
| после страницы 33 |  |  | Audio Mute `@0B9D1B` | Audio muto `@0BFC5F` | Couper son `@0C508B` | Silencio `@0CA447` | Audio mute `@0CF627` | 3вук выключен `@0D493B` | Stilschakeling `@0D9B77` | Wycisz dŹwiĖk `@0DEE6F` | Tyst läge `@0E40AB` | Sem som `@0E957B` |
| после страницы 33 |  |  |  | Antifurto volumetrico `@0B9D4E` | Surveillance intérieur `@0BFC92` | Alarma interior `@0C50BE` | ıç bölme denetimi `@0CA476` | Внутреннее сканирование `@0CF65A` | Interieurscan `@0D496E` | Monitoring wnĖtrza `@0D9BAE` | Inre sökning `@0DEEA2` | ACC `@0E9585` |
| после страницы 33 |  |  |  | Per disattivare premere OK `@0B9D6B` | Pour désactiver, appuyer sur OK `@0BFCB0` | Para desconectar, pulsar "OK" `@0C50D5` | Kapatmak için 'OK' tuşuna basın `@0CA48F` | Для деактивации нажмите 'OK' `@0CF679` | Druk op 'OK' om uit te schakelen `@0D4983` | Monitoring wnĖtrza `@0D9C0A` | Tryck på OK för avaktivering `@0DEEB6` | ACC annuleren `@0E9589` |
| после страницы 33 |  |  |  | Antifurto volumetrico `@0B9DAE` | Surveillance intérieur `@0BFCF6` | Alarma interior `@0C511A` | ıç bölme denetimi `@0CA4D6` | Внутреннее сканирование `@0CF6BE` | Interieurscan `@0D49CA` | Monitoring wnĖtrza `@0D9C66` | Inre sökning `@0DEEFA` | Standby `@0E9597` |
| после страницы 33 |  |  |  | Antifurto volumetrico disattivato `@0B9DCB` | Surveillance intérieure coupée `@0BFD14` | Alarma interior desactivada `@0C5131` | ıç bölme denetimi kapatıldı `@0CA4EF` | Внутреннее сканирование деактивировано `@0CF6DD` | Interieurscan uitgeschakeld `@0D49DF` | Monitoring wnĖtrza aktywny `@0D9C80` | Inre sökning avaktiverad `@0DEF0E` | ACC Uit `@0E959F` |
| после страницы 33 |  |  |  | Antifurto volumetrico `@0B9E12` | Surveillance intérieur `@0BFD5A` | Alarma interior `@0C5172` | ıç bölme denetimi `@0CA532` | Внутреннее сканирование `@0CF72A` | Interieurscan `@0D4A22` |  | Inre sökning `@0DEF4E` | Terugschakelen  `@0E95A7` |
| после страницы 33 |  |  |  | Antifurto volumetrico attivato `@0B9E2F` | Surveillance intérieur activée `@0BFD78` | Alarma interior activada `@0C5189` | ıç bölme denetimi etkin `@0CA54B` | Внутреннее сканирование активировано `@0CF749` | Interieurscan actief `@0D4A37` |  | Inre sökning aktiverad `@0DEF62` | Forward Alert `@0E95B7` |
| страница 57 | '57 |  | Press. pneum. `@0B9E6A` | Pression des pneus `@0BFDB2` | Presión neumáticos `@0C51BE` |  |  | Bandenspanning `@0D4A66` |  | Däcktryck `@0DEF92` | Pressão pneus `@0E421A` |  |
| страница 6E | 6E |  | AUX `@0B9E96` | AUX `@0BFDE2` | AUX `@0C51EE` | AUX `@0CA5AA` | AUX `@0CF7B6` | AUX `@0D4A92` | AUX `@0D9CE2` | AUX `@0DEFBA` | AUX `@0E4246` |  |
| после страницы 6E |  |  | CD  `@0B9EA1` | CD  `@0BFDED` | CD  `@0C51F9` | CD  `@0CA5B5` | CD  `@0CF7C1` | CD  `@0D4A9D` | CD  `@0D9CED` | CD  `@0DEFC5` | CD  `@0E4251` |  |
| после страницы 6E |  |  | AUX `@0B9EA5` | AUX `@0BFDF1` | AUX `@0C51FD` | AUX `@0CA5B9` | AUX `@0CF7C5` | AUX `@0D4AA1` | AUX `@0D9CF1` | AUX `@0DEFC9` | AUX `@0E4255` |  |
| после страницы 6E |  |  |  | Espelli CD  `@0B9EA9` | Ejecter CD  `@0BFDF5` | Expulsar CD `@0C5201` | CD çıkar  `@0CA5BD` | Извлечение CD `@0CF7C9` | Uitwerpen CD  `@0D4AA5` | Wysuwanie CD  `@0D9CF5` | Matar ut CD `@0DEFCD` | A ejectar o CD  `@0E4259` |
| после страницы 6E |  |  |  | Rimuovi CD  `@0B9EB5` | Retirer CD  `@0BFE01` | Extraer CD  `@0C520D` | CD çıkar  `@0CA5C7` | Удалить CD  `@0CF7D7` | Uitnemen CD `@0D4AB3` | Odbierz płytĖ `@0D9D03` | Ta bort CD  `@0DEFD9` | Remova o CD `@0E4269` |
| после страницы 6E |  |  |  | Brano `@0B9EC1` | Titre `@0BFE0D` | Título  `@0C5219` | Şarkı `@0CA5D1` | Трек  `@0CF7E3` | Titel `@0D4ABF` | Tytuł `@0D9D11` | Spår  `@0DEFE5` | Título  `@0E4275` |
| после страницы 6E |  |  |  | ĚErrore meccanico ĜSovrariscalda `@0B9EFA` | Recherche... Introduire CDČChangeur CDČErreur `@0BFE14` | VINĘError mecánico ĜSobrecalenta `@0C5255` | yükle ćCD oku CD kontrol etCD  `@0CA630` | Нечитаемый CD `@0CF863` | ČMech. fout ĘOververhitting ČSle `@0D4AF6` | yta CDĘWczytywanie CD ČCzyta `@0D9D6A` | Överhettning  `@0DF01F` | ĘFalha mecânica ĚSobreaqueciment `@0E42B6` |
| после страницы 6E |  |  |  | CD difettoso ĘCaricamento CD ČL `@0B9F20` | VIN ĚErreur mécanique ČSurchauff `@0BFE44` | ČCD erróneo ČCargando CDČLeyendo `@0C527C` | CD yok  `@0CA65B` | Нет CD  `@0CF871` | CD onleesbaar `@0D4B43` | CDĘSprawdzanie CD ĘCD nieczyteln `@0D9D8A` | Felaktig CD `@0DF02D` | ĘCD com defeito ĘA carregar o CD `@0E42D8` |
| после страницы 6E |  |  | CD ČVerifica CDĚCD non leggibile `@0B9F47` |  |  |  |  | Geen CD `@0D4B51` | Brak CD `@0D9DAD` | Laddar CD `@0DF039` | A ler o CD  `@0E42F9` |  |
| после страницы B2 |  |  | Oil Service `@0B2859` | ĚImposta or `@0BAB0B` | ĖRéglage ho `@0C0A4B` | ĐAjustar re `@0C5E5B` | Saati ayar `@0CB1FB` | ĖУстановить `@0D040F` | ĘKlok inste `@0D56EF` | ĚNastawić z `@0DA94B` | Sätt klock `@0DFC0B` | ĘAcertar re `@0E4EBF` |
| после страницы B2 |  |  | Next Service  `@0B2865` | up/down = cambia `@0BAB25` | up/down = modifier `@0C0A64` | Arriba/abajo=camb. `@0C5E72` | up/down = Değiştir `@0CB211` | вверх/вниз=Измен `@0D0428` | up/down = wijzigen `@0D5707` | up/down = zmiana `@0DA965` | up/down = ändra `@0DFC21` | up/down = alterar `@0E4ED7` |
| после страницы B2 |  | Service Info  `@0B2873` | OK=conferma `@0BAB3D` | OK = Confirmer `@0C0A7E` | OK = confirmar `@0C5E8C` | OK = Onayla `@0CB22B` | OK=пoдтвepдить `@0D0440` | OK=bevestig `@0D5721` | OK = potwier. `@0DA97D` | OK = bekr. `@0DFC38` | OK = confirmar `@0E4EF0` |  |
| после страницы B2 |  |  | not `@0B2881` | ĚImposta or `@0BAB59` | ĘRéglage ho `@0C0A9D` | ĐAjustar re `@0C5EAB` | Saati ayar `@0CB247` | ĖУстановить `@0D045F` | ĘKlok inste `@0D573D` | ĚNastawić z `@0DA99B` | ĎSätt klock `@0DFC53` | ĖAcertar re `@0E4F0F` |
| после страницы B2 |  |  | available `@0B2885` | OK = cambia `@0BAB83` | OK = Modifier `@0C0AC5` | OK = cambiar `@0C5ED2` | OK = Değiştir `@0CB26D` | OK=изменить `@0D0488` | OK=wijzig `@0D5765` | OK = zmiana `@0DA9C5` | OK = ändra `@0DFC78` | OK = alterar `@0E4F38` |
| после страницы B2 |  |  | Service oil `@0B288F` | ĘFavori `@0BBB1E` | Favori `@0C1A62` | ĘFavori `@0C6E6A` | ĐKullan `@0CC1BA` | ĎЛюб. п `@0D141A` | ĐFavor. `@0D669E` | ĐUlubio `@0DB952` | Favori `@0E0C06` | ĘFav. d `@0E5ED2` |
| после страницы B2 |  | now ! `@0B289B` | ĎFavori `@0BBB46` | ĎFavori `@0C1A86` | Favori `@0C6E92` | Favori `@0CC1E2` | ĎФaвopи `@0D143E` | Laatst `@0D66EA` | ĎUlubio `@0DB97A` | ĎSist a `@0E0C2A` | Fav. d `@0E5EFA` |  |
| после страницы B2 |  |  | due `@0B28A1` | ĎUltima `@0BBB6A` | ČDern.  `@0C1AAA` | Último `@0C6EB6` | ĎSon he `@0CC206` | ĎПосл.и `@0D1462` | ćTijd 1 `@0D70F1` | ĐOst. o `@0DB99E` | ČTid &  `@0E1639` | ĐÚltimo `@0E5F1E` |
| после страницы B2 |  |  | days  `@0B28A5` | CD  `@0BC589` | ćHeure  `@0C24D1` | ćHora 1 `@0C78E1` | ćZaman  `@0CCBE1` | ćВремя  `@0D1E65` | ćTijd 2 `@0D7111` | ćCzas 1 `@0DC3B5` | OK = ändra `@0E1667` | Č1° Per `@0E69A5` |
| после страницы B2 |  |  | or  `@0B28AB` | AUX `@0BC58D` | ĎHeure  `@0C2513` | ćHora 2 `@0C7901` | ćZaman  `@0CCC01` | ćВремя  `@0D1E85` | Tijd & `@0D7131` | ćCzas 2 `@0DC3D5` | Tid 1 `@0E1696` | Č2° Per `@0E69C9` |
| после страницы B2 |  |  | day `@0B28AF` | Gebe CD aus `@0BC591` | OK = Modifier `@0C2543` | Hora y `@0C7921` | OK = Değiştir `@0CCC4F` | ĎДата и `@0D1EA5` | OK=wijzig `@0D7163` | ĘGodzin `@0DC3F5` | upp/ner=ändra `@0E16AA` | ČHora e `@0E69ED` |
| после страницы B2 |  | Nav.  `@0B2AE9` | CD entnehmen  `@0BC59D` | Heure 1 `@0C2576` | OK = cambiar `@0C7953` | Zaman 1 `@0CCC82` | OK=измeнить `@0D1ED7` | Tijd 1 `@0D7192` | OK = zmiana `@0DC427` | OK=bekräfta `@0E16BF` | OK = alterar `@0E6A1B` |  |
| после страницы B2 |  |  | TMC `@0B2AEF` | Titel `@0BC5AB` | up/down = Modifier `@0C258C` | Hora 1 `@0C7986` | up/down = Değiştir `@0CCC98` | Время 1 `@0D1F06` | up/down = wijzigen `@0D71A7` | Czas 1 `@0DC456` | Tid 1 `@0E16F2` | up/down = alterar `@0E6A67` |
| после страницы B2 |  | Interior Scan `@0B2DBE` | ČSeeking... ČCD einlegenWechsler - CDČVIN Fehl `@0BC5B2` | OK = Confirmer `@0C25A6` | Arriba/abajo=camb. `@0C799B` | OK = Onayla `@0CCCB2` | ввepx/вн=Изм `@0D1F1C` | OK=bevestig `@0D71C1` | up/down = zmiana `@0DC46B` | upp/ner=ändra `@0E1706` | OK = confirmar `@0E6A80` |  |
| после страницы B2 |  |  | For deactivation press 'OK' `@0B2DD3` | Mech. Fehler ČÜberhitzungČFalsc `@0BC5E4` | Heure 1 `@0C25DA` | OK = finalizar `@0C79B5` | Zaman 1 `@0CCCE6` | OK=подтвердить `@0D1F30` | Tijd 1 `@0D71F2` | OK = zakończ `@0DC483` | OK=bekräfta `@0E171B` | up/down = alterar `@0E6ACF` |
| после страницы B2 |  |  | Interior Scan `@0B2E16` | CD ćLade CDćLese CDCD überprüfe `@0BC607` | up/down = Modifier `@0C25F0` | Hora 1 `@0C79EA` | up/down = Değiştir `@0CCCFC` | Время 1 `@0D1F66` | up/down = wijzigen `@0D7207` | Czas 1 `@0DC4B6` | Tid 1 `@0E174E` | OK = confirmar `@0E6AE8` |
| после страницы B2 |  | Interior Scan deactivated `@0B2E2B` | CD nicht lesbar `@0BC629` | OK = Confirmer `@0C260A` | Arriba/abajo=camb. `@0C79FF` | OK = Onayla `@0CCD16` | ввepx/вн=Изм `@0D1F7C` | OK=bevestig `@0D7221` | up/down = zmiana `@0DC4CB` | upp/ner=ändra `@0E1762` | up/down = alterar `@0E6B37` |  |
| после страницы B2 |  |  | Interior Scan `@0B2E6A` | Keine CD  `@0BC639` | Heure 1 `@0C263E` | OK = finalizar `@0C7A19` | Zaman 1 `@0CCD4A` | OK=подтвердить `@0D1F90` | Tijd 1 `@0D7252` | OK = zakończ `@0DC4E3` | OK=bekräfta `@0E1777` | OK = confirmar `@0E6B50` |
| после страницы B2 |  |  | Interior Scan activated `@0B2E7F` | ČOra e  `@0BD20D` | up/down = Modifier `@0C2654` | Hora 1 `@0C7A4E` | up/down = Değiştir `@0CCD60` | Время 1 `@0D1FC6` | up/down = wijzigen `@0D7267` | Czas 1 `@0DC516` | Tid 1 `@0E17AA` | up/down = alterar `@0E6B9F` |
| после страницы B2 |  | Long OK = `@0B2F01` | OK = cambia `@0BD23B` | OK = Confirmer `@0C266E` | Arriba/abajo=camb. `@0C7A63` | OK = Onayla `@0CCD7A` | ввepx/вн=Изм `@0D1FDC` | OK=bevestig `@0D7281` | up/down = zmiana `@0DC52B` | upp/ner=ändra `@0E17BE` | OK = confirmar `@0E6BB8` |  |
| после страницы B2 |  |  | Reset trip odo `@0B2F10` | Orario 1 `@0BD26A` | Heure 1 `@0C26A2` | OK = finalizar `@0C7A7D` | Zaman 1 `@0CCDAE` | OK=подтвердить `@0D1FF0` | Tijd 1 `@0D72B2` | OK = zakończ `@0DC543` | OK=bekräfta `@0E17D3` | OK = alterar `@0E6BE7` |
| после страницы B2 |  |  | Long OK =  `@0B2F38` | up/down = cambia `@0BD281` | up/down = Modifier `@0C26B8` | Hora 1 `@0C7AB2` | up/down = Değiştir `@0CCDC4` | Время 1 `@0D2026` | up/down = wijzigen `@0D72C7` | Czas 1 `@0DC576` | OK = ändra `@0E17FF` | up/down = alterar `@0E6C33` |
| после страницы B2 |  | Reset trip odo `@0B2F48` | OK = conferma `@0BD299` | OK = Confirmer `@0C26D2` | Arriba/abajo=camb. `@0C7AC7` | OK = Onayla `@0CCDDE` | ввepx/вн=Изм `@0D203C` | OK=bevestig `@0D72E1` | up/down = zmiana `@0DC58B` | Tid 2 `@0E182E` | OK = confirmar `@0E6C4C` |  |
| после страницы B2 |  |  | Hold to reset `@0B2F7B` | Orario 1 `@0BD2CE` | OK = Modifier `@0C26FF` | OK = finalizar `@0C7AE1` | OK = Değiştir `@0CCE0B` | OK=подтвердить `@0D2050` | OK=wijzig `@0D730B` | OK = zakończ `@0DC5A3` | upp/ner=ändra `@0E1842` | up/down = alterar `@0E6C9B` |
| после страницы B2 |  | Hold to reset `@0B2FAF` | up/down = cambia `@0BD2E5` | up/down = Modifier `@0C274A` | OK = cambiar `@0C7B0F` | Zaman 2 `@0CCE3E` | OK=измeнить `@0D207F` | Tijd 2 `@0D733A` | OK = zmiana `@0DC5CF` | OK=bekräfta `@0E1857` | OK = confirmar `@0E6CB4` |  |
| после страницы B2 |  |  | Hold to reset `@0B2FE3` | OK = conferma `@0BD2FD` | OK = Confirmer `@0C2764` | Hora 2 `@0C7B42` | up/down = Değiştir `@0CCE54` | Время 2 `@0D20AE` | up/down = wijzigen `@0D734F` | Czas 2 `@0DC5FE` | Tid 2 `@0E188A` | up/down = alterar `@0E6D03` |
| после страницы B2 |  | Hold to reset `@0B3017` | Orario 1 `@0BD332` | up/down = Modifier `@0C27B2` | Arriba/abajo=camb. `@0C7B57` | OK = Onayla `@0CCE6E` | ввepx/вн=Изм `@0D20C4` | OK=bevestig `@0D7369` | up/down = zmiana `@0DC613` | upp/ner=ändra `@0E189E` | OK = confirmar `@0E6D1C` |  |
| после страницы B2 |  |  | Hold to reset `@0B304B` | up/down = cambia `@0BD349` | OK = Confirmer `@0C27CC` | OK = finalizar `@0C7B71` | Zaman 2 `@0CCEA2` | OK=подтвердить `@0D20D8` | Tijd 2 `@0D739A` | OK = zakończ `@0DC62B` | OK=bekräfta `@0E18B3` | up/down = alterar `@0E6D6B` |
| после страницы B2 |  |  | Reset `@0B307F` | OK = conferma `@0BD361` | up/down = Modifier `@0C281A` | Hora 2 `@0C7BA6` | up/down = Değiştir `@0CCEB8` | Время 2 `@0D210E` | up/down = wijzigen `@0D73AF` | Czas 2 `@0DC65E` | Tid 2 `@0E18E6` | OK = confirmar `@0E6D84` |
| после страницы B2 |  | Hold to reset `@0B30AB` | Orario 1 `@0BD396` | OK = Confirmer `@0C2834` | Arriba/abajo=camb. `@0C7BBB` | OK = Onayla `@0CCED2` | ввepx/вн=Изм `@0D2124` | OK=bevestig `@0D73C9` | up/down = zmiana `@0DC673` | upp/ner=ändra `@0E18FA` | ČHora e Dat `@0E6E05` |  |
| после страницы B2 |  |  | Hold to reset `@0B30DF` | up/down = cambia `@0BD3AD` | up/down = Modifier `@0C2882` | OK = finalizar `@0C7BD5` | Zaman 2 `@0CCF06` | OK=подтвердить `@0D2138` | Tijd 2 `@0D73FA` | OK = zakończ `@0DC68B` | OK=bekräfta `@0E190F` | up/down = alterar `@0E6E19` |
| после страницы B2 |  |  | Hold to reset `@0B3113` | OK = conferma `@0BD3C5` | OK = Confirmer `@0C289C` | Hora 2 `@0C7C0A` | up/down = Değiştir `@0CCF1C` | Время 2 `@0D216E` | up/down = wijzigen `@0D740F` | Czas 2 `@0DC6BE` | Tid 2 `@0E1942` | OK = confirmar `@0E6E32` |
| после страницы B2 |  | Hold to reset `@0B3147` | OK = cambia `@0BD3F3` | ĎHeure & da `@0C2921` | Arriba/abajo=camb. `@0C7C1F` | OK = Onayla `@0CCF36` | ввepx/вн=Изм `@0D2184` | OK=bevestig `@0D7429` | up/down = zmiana `@0DC6D3` | upp/ner=ändra `@0E1956` | ČHora e Dat `@0E6E65` |  |
| после страницы B2 |  |  | Hold to reset `@0B317B` | Orario 2 `@0BD422` | up/down = Modifier `@0C2936` | OK = finalizar `@0C7C39` | Zaman 2 `@0CCF6A` | OK=подтвердить `@0D2198` | Tijd 2 `@0D745A` | OK = zakończ `@0DC6EB` | OK=bekräfta `@0E196B` | up/down = alterar `@0E6E79` |
| после страницы B2 |  |  | Reset `@0B31AF` | up/down = cambia `@0BD439` | OK = Confirmer `@0C2950` | Hora 2 `@0C7C6E` | up/down = Değiştir `@0CCF80` | Время 2 `@0D21CE` | up/down = wijzigen `@0D746F` | Czas 2 `@0DC71E` | ČTid & datu `@0E19E9` | OK = confirmar `@0E6E92` |
| после страницы B2 |  | mpg `@0B31EC` | OK = conferma `@0BD451` | ĎHeure & da `@0C2985` | Arriba/abajo=camb. `@0C7C83` | OK = Onayla `@0CCF9A` | ввepx/вн=Изм `@0D21E4` | OK=bevestig `@0D7489` | up/down = zmiana `@0DC733` | upp/ner=ändra `@0E19FD` | ČHora e Dat `@0E6EC5` |  |
| после страницы B2 |  |  | mpg  `@0B3221` | Orario 2 `@0BD486` | up/down = Modifier `@0C299A` | OK = finalizar `@0C7C9D` | up/down = Değiştir `@0CD02C` | OK=подтвердить `@0D21F8` | ĎTijd & dat `@0D7505` | OK = zakończ `@0DC74B` | OK=bekräfta `@0E1A12` | up/down = alterar `@0E6ED9` |
| после страницы B2 |  | mpg `@0B3614` | up/down = cambia `@0BD49D` | OK = Confirmer `@0C29B4` | ĎHora y fec `@0C7D1D` | OK = Onayla `@0CD046` | ĎДaтa и вpe `@0D2279` | up/down = wijzigen `@0D751A` | ĐGodzina i  `@0DC7CD` | ČTid & datu `@0E1A45` | OK = confirmar `@0E6EF2` |  |
| после страницы B2 |  |  | ćTime 1 `@0B3631` | OK = conferma `@0BD4B5` | ĎHeure & da `@0C29E9` | Arriba/abajo=camb. `@0C7D32` | up/down = Değiştir `@0CD08C` | вверх/вн=Изм `@0D228E` | OK=bevestig `@0D7534` | up/down = zmiana `@0DC7E4` | upp/ner=ändra `@0E1A59` | ČHora e Dat `@0E6F25` |
| после страницы B2 |  |  | ćTime 2 `@0B3651` | Orario 2 `@0BD4EA` | up/down = Modifier `@0C29FE` | OK = finalizar `@0C7D4C` | OK = Onayla `@0CD0A6` | OK=подтвердить `@0D22A2` | ĎTijd & dat `@0D7565` | OK = zakończ `@0DC7FC` | OK=bekräfta `@0E1A6E` | up/down = alterar `@0E6F39` |
| после страницы B2 |  |  | ČTime & `@0B3671` | up/down = cambia `@0BD501` | OK = Confirmer `@0C2A18` | ĎHora y fec `@0C7D81` | up/down = Değiştir `@0CD0EC` | ĎДата и вре `@0D22D5` | up/down = wijzigen `@0D757A` | ĐGodzina i  `@0DC82D` | ČTid & datu `@0E1AA1` | OK = confirmar `@0E6F52` |
| после страницы B2 |  | OK = Change `@0B369F` | OK = conferma `@0BD519` | ĎHeure & da `@0C2A4D` | Arriba/abajo=camb. `@0C7D96` | OK = Onayla `@0CD106` | ввepx/вн=Изм `@0D22EA` | OK=bevestig `@0D7594` | up/down = zmiana `@0DC844` | upp/ner=ändra `@0E1AB5` | ČHora e Dat `@0E6F85` |  |
| после страницы B2 |  |  | Time 1 `@0B36CE` | Orario 2 `@0BD54E` | up/down = Modifier `@0C2A62` | OK = finalizar `@0C7DB0` | up/down = Değiştir `@0CD14C` | OK=подтвердить `@0D22FE` | ĎTijd & dat `@0D75C5` | OK = zakończ `@0DC85C` | OK=bekräfta `@0E1ACA` | up/down = alterar `@0E6F99` |
| после страницы B2 |  | up/down = Change `@0B36E3` | up/down = cambia `@0BD565` | OK = Confirmer `@0C2A7C` | ĎHora y fec `@0C7DE5` | OK = Onayla `@0CD166` | ĎДaтa и вpe `@0D2331` | up/down = wijzigen `@0D75DA` | ĐGodzina i  `@0DC88D` | ČTid & datu `@0E1AFD` | OK = confirmar `@0E6FB2` |  |
| после страницы B2 |  |  | OK = Confirm `@0B36FB` | OK = conferma `@0BD57D` | ĎHeure & da `@0C2AB1` | Arriba/abajo=camb. `@0C7DFA` | up/down = Değiştir `@0CD1AC` | вверх/вн=Изм `@0D2346` | OK=bevestig `@0D75F4` | up/down = zmiana `@0DC8A4` | upp/ner=ändra `@0E1B11` | ČHora e Dat `@0E6FE5` |
| после страницы B2 |  |  | Time 1 `@0B372E` | up/down = cambia `@0BD610` | up/down = Modifier `@0C2AC6` | OK = finalizar `@0C7E14` | OK = Onayla `@0CD1C6` | OK=подтвердить `@0D235A` | ĎTijd & dat `@0D7625` | OK = zakończ `@0DC8BC` | OK=bekräfta `@0E1B26` | up/down = alterar `@0E6FF9` |
| после страницы B2 |  |  | up/down = Change `@0B3743` | OK = conferma `@0BD628` | OK = Confirmer `@0C2AE0` | ĎHora y fec `@0C7E49` | up/down = Değiştir `@0CD20C` | ĎДата и вре `@0D238D` | up/down = wijzigen `@0D763A` | ĐGodzina i  `@0DC8ED` | ČTid & datu `@0E1B59` | OK = confirmar `@0E7012` |
| после страницы B2 |  | OK = Confirm `@0B375B` | up/down = cambia `@0BD670` | ĎHeure & da `@0C2B15` | Arriba/abajo=camb. `@0C7E5E` | OK = Onayla `@0CD226` | ввepx/вн=Изм `@0D23A2` | OK=bevestig `@0D7654` | up/down = zmiana `@0DC904` | upp/ner=ändra `@0E1B6D` | ČHora e Dat `@0E7045` |  |
| после страницы B2 |  |  | Time 1 `@0B378E` | OK = conferma `@0BD688` | up/down = Modifier `@0C2B2A` | OK = finalizar `@0C7E78` | up/down = Değiştir `@0CD26C` | OK=подтвердить `@0D23B6` | ĎTijd & dat `@0D7685` | OK = zakończ `@0DC91C` | OK=bekräfta `@0E1B82` | up/down = alterar `@0E7059` |
| после страницы B2 |  | up/down = Change `@0B37A3` | up/down = cambia `@0BD6D0` | OK = Confirmer `@0C2B44` | ĎHora y fec `@0C7EAD` | OK = Onayla `@0CD286` | ĎДaтa и вpe `@0D23E9` | up/down = wijzigen `@0D769A` | ĐGodzina i  `@0DC94D` | ČTid & datu `@0E1BB5` | OK = confirmar `@0E7072` |  |
| после страницы B2 |  |  | OK = Confirm `@0B37BB` | OK = conferma `@0BD6E8` | ĎHeure & da `@0C2B79` | Arriba/abajo=camb. `@0C7EC2` | up/down = Değiştir `@0CD2CC` | вверх/вн=Изм `@0D23FE` | OK=bevestig `@0D76B4` | up/down = zmiana `@0DC964` | upp/ner=ändra `@0E1BC9` | ČHora e Dat `@0E70A5` |
| после страницы B2 |  |  | Time 1 `@0B37EE` | up/down = cambia `@0BD730` | up/down = Modifier `@0C2B8E` | OK = finalizar `@0C7EDC` | OK = Onayla `@0CD2E6` | OK=подтвердить `@0D2412` | ĎTijd & dat `@0D76E5` | OK = zakończ `@0DC97C` | OK=bekräfta `@0E1BDE` | up/down = alterar `@0E70B9` |
| после страницы B2 |  |  | up/down = Change `@0B3803` | OK = conferma `@0BD748` | OK = Confirmer `@0C2BA8` | ĎHora y fec `@0C7F11` | up/down = Değiştir `@0CD32C` | ĎДата и вре `@0D2445` | up/down = wijzigen `@0D76FA` | ĐGodzina i  `@0DC9AD` | ČTid & datu `@0E1C11` | OK = confirmar `@0E70D2` |
| после страницы B2 |  | OK = Confirm `@0B381B` | up/down = cambia `@0BD790` | ĎHeure & da `@0C2BDD` | Arriba/abajo=camb. `@0C7F26` | OK = Onayla `@0CD346` | ввepx/вн=Изм `@0D245A` | OK=bevestig `@0D7714` | up/down = zmiana `@0DC9C4` | upp/ner=ändra `@0E1C25` | ČHora e Dat `@0E7105` |  |
| после страницы B2 |  |  | OK = Change `@0B3847` | OK = conferma `@0BD7A8` | up/down = Modifier `@0C2BF2` | OK = finalizar `@0C7F40` | up/down = Değiştir `@0CD38C` | OK=подтвердить `@0D246E` | ĎTijd & dat `@0D7745` | OK = zakończ `@0DC9DC` | OK=bekräfta `@0E1C3A` | up/down = alterar `@0E7119` |
| после страницы B2 |  | Time 2 `@0B3876` | up/down = cambia `@0BD7F0` | OK = Confirmer `@0C2C0C` | ĎHora y fec `@0C7F75` | OK = Onayla `@0CD3A6` | ĎДaтa и вpe `@0D24A1` | up/down = wijzigen `@0D775A` | ĐGodzina i  `@0DCA0D` | ČTid & datu `@0E1C6D` | OK = confirmar `@0E7132` |  |
| после страницы B2 |  |  | up/down = Change `@0B388B` | OK = conferma `@0BD808` | ĎHeure & da `@0C2C41` | Arriba/abajo=camb. `@0C7F8A` | up/down = Değiştir `@0CD3EC` | вверх/вн=Изм `@0D24B6` | OK=bevestig `@0D7774` | up/down = zmiana `@0DCA24` | upp/ner=ändra `@0E1C81` | ČHora e Dat `@0E7165` |
| после страницы B2 |  |  | OK = Confirm `@0B38A3` | up/down = cambia `@0BD850` | up/down = Modifier `@0C2C56` | OK = finalizar `@0C7FA4` | OK = Onayla `@0CD406` | OK=подтвердить `@0D24CA` | ĎTijd & dat `@0D77A5` | OK = zakończ `@0DCA3C` | OK=bekräfta `@0E1C96` | up/down = alterar `@0E7179` |
| после страницы B2 |  | Time 2 `@0B38D6` | OK = conferma `@0BD868` | OK = Confirmer `@0C2C70` | ĎHora y fec `@0C7FD9` | Nav.  `@0CD419` | ĎДaтa и вpe `@0D24FD` | up/down = wijzigen `@0D77BA` | ĐGodzina i  `@0DCA6D` | ČTid & datu `@0E1CC9` | OK = confirmar `@0E7192` |  |
| после страницы B2 |  | up/down = Change `@0B38EB` | up/down = cambia `@0BD8B0` | ĎHeure & da `@0C2CA5` | Arriba/abajo=camb. `@0C7FEE` | TMC `@0CD41F` | ввepx/вн=Изм `@0D2512` | OK=bevestig `@0D77D4` | up/down = zmiana `@0DCA84` | upp/ner=ändra `@0E1CDD` | ČHora e Dat `@0E71C5` |  |
| после страницы B2 |  |  | OK = Confirm `@0B3903` | OK = conferma `@0BD8C8` | up/down = Modifier `@0C2CBA` | OK = finalizar `@0C8008` |  | OK=подтвердить `@0D2526` | ĎTijd & dat `@0D7805` | OK = zakończ `@0DCA9C` | OK=bekräfta `@0E1CF2` | up/down = alterar `@0E71D9` |
| после страницы B2 |  | Time 2 `@0B3936` | up/down = cambia `@0BD910` | OK = Confirmer `@0C2CD4` | ĎHora y fec `@0C803D` |  | ĎДaтa и вpe `@0D2559` | up/down = wijzigen `@0D781A` | ĐGodzina i  `@0DCACD` | ČTid & datu `@0E1D25` | OK = confirmar `@0E71F2` |  |
| после страницы B2 |  | up/down = Change `@0B394B` | OK = conferma `@0BD928` | ĎHeure & da `@0C2D09` | Arriba/abajo=camb. `@0C8052` |  | ввepx/вн=Изм `@0D256E` | OK=bevestig `@0D7834` | up/down = zmiana `@0DCAE4` | upp/ner=ändra `@0E1D39` | TMC `@0E720B` |  |
| после страницы B2 |  |  | OK = Confirm `@0B3963` | up/down = cambia `@0BD970` | up/down = Modifier `@0C2D1E` | OK = finalizar `@0C806C` |  | OK=подтвердить `@0D2582` | ĎTijd & dat `@0D7865` | OK = zakończ `@0DCAFC` | OK=bekräfta `@0E1D4E` |  |
| после страницы B2 |  | Time 2 `@0B3996` | OK = conferma `@0BD988` | OK = Confirmer `@0C2D38` | ĎHora y fec `@0C80A1` |  | ĎДaтa и вpe `@0D25B5` | up/down = wijzigen `@0D787A` | ĐGodzina i  `@0DCB2D` | ČTid & datu `@0E1D81` |  |  |
| после страницы B2 |  | up/down = Change `@0B39AB` | up/down = cambia `@0BD9D0` | Nav.  `@0C2D4D` | Arriba/abajo=camb. `@0C80B6` |  | ввepx/вн=Изм `@0D25CA` | OK=bevestig `@0D7894` | up/down = zmiana `@0DCB44` | upp/ner=ändra `@0E1D95` |  |  |
| после страницы B2 |  |  | OK = Confirm `@0B39C3` | OK = conferma `@0BD9E8` | TMC `@0C2D53` | OK = finalizar `@0C80D0` |  | OK=подтвердить `@0D25DE` | ĎTijd & dat `@0D78C5` | OK = zakończ `@0DCB5C` | OK=bekräfta `@0E1DAA` |  |
| после страницы B2 |  | ČTime & Dat `@0B3A41` | Nav.  `@0BD9FD` |  | ĎHora y fec `@0C8105` |  | ĎДaтa и вpe `@0D2611` | up/down = wijzigen `@0D78DA` | ĐGodzina i  `@0DCB8D` | Nav.  `@0E1DBD` |  |  |
| после страницы B2 |  | up/down = Change `@0B3A55` | TMC `@0BDA03` |  | Arriba/abajo=camb. `@0C811A` |  | ввepx/вн=Изм `@0D2626` | OK=bevestig `@0D78F4` | up/down = zmiana `@0DCBA4` | TMC `@0E1DC3` |  |  |
| после страницы B2 |  |  | OK = Confirm `@0B3A6D` |  |  | OK = finalizar `@0C8134` |  | OK=подтвердить `@0D263A` | Nav.  `@0D7905` | OK = zakończ `@0DCBBC` |  |  |
| после страницы B2 |  | ČTime & Dat `@0B3AA1` |  |  | Nav.  `@0C8149` |  | TMC `@0D2655` | TMC `@0D790B` | TMC `@0DCBD5` |  |  |  |

Без пары в других языках (1036):

| Код | Где | Язык | Текст |
|---|---|---|---|
| P0486 | после страницы B0 | EN | Phone `@0AE1E5` |
| P0487 | после страницы B0 | EN | Connected `@0AE1EB` |
| P0488 | после страницы B0 | EN | End call  `@0AE1F5` |
| P0489 | после страницы B0 | EN | Dialling  `@0AE1FF` |
| P0490 | после страницы B0 | EN | Incoming  `@0AE209` |
| P0491 | после страницы B0 | EN | Accept  `@0AE213` |
| P0492 | после страницы B0 | EN | Reject  `@0AE21B` |
| P0493 | после страницы B0 | EN | Not ready `@0AE223` |
| P0494 | после страницы B0 | EN | Number  `@0AE22D` |
| P0495 | после страницы B0 | EN | unobtainable  `@0AE235` |
| P0496 | после страницы B0 | EN | No link to  `@0AE243` |
| P0497 | после страницы B0 | EN | phone `@0AE24F` |
| P0498 | после страницы B0 | EN | Initialising  `@0AE255` |
| P0499 | после страницы B0 | EN | connection  `@0AE263` |
| P0500 | после страницы B0 | EN | busy  `@0AE26F` |
| P0501 | после страницы B0 | EN | VR active `@0AE275` |
| P0502 | после страницы B0 | EN | in phone  `@0AE27F` |
| P0503 | после страницы B0 | EN | Device not  `@0AE289` |
| P0504 | после страницы B0 | EN | supported `@0AE295` |
| P0505 | после страницы B0 | EN | Phone in  `@0AE29F` |
| P0506 | после страницы B0 | EN | private `@0AE2A9` |
| P0507 | после страницы B0 | EN | Audio mute  `@0AE2B1` |
| P0508 | после страницы B0 | EN | Conference  `@0AE2BD` |
| P0509 | после страницы B0 | EN | Voice control `@0AE2C9` |
| P0510 | после страницы B0 | EN | Not allowed `@0AE2D7` |
| P0511 | после страницы B0 | EN | Please speak  `@0AE2E3` |
| P0512 | после страницы B0 | EN | Phone:  `@0AE2F1` |
| P0513 | после страницы B0 | EN | Phone `@0AE2F9` |
| P0514 | после страницы B0 | EN | Phonebook `@0AE2FF` |
| P0515 | после страницы 51 | EN | Seeking...  `@0AEAB5` |
| P0516 | после страницы 51 | EN | Scan  `@0AEAE9` |
| P0517 | после страницы 64 | EN | up/down = Change `@0AF1AE` |
| P0518 | после страницы 64 | EN | OK = Confirm `@0AF1C6` |
| P0519 | после страницы 64 | EN | OK = Change `@0AF205` |
| P0520 | после страницы 64 | EN | cz. n `@0B057F` |
| P0521 | страница 51 | EN | AUX - USB `@0B1436` |
| P0522 | страница 51 | EN | AUX - USB `@0B1463` |
| P0523 | страница 51 | EN | AUX - USB `@0B1493` |
| P0524 | страница 51 | EN | AUX - USB `@0B14C3` |
| P0525 | страница 51 | EN | AUX - USB `@0B14F3` |
| P0526 | страница 51 | EN | AUX - iPod `@0B15D4` |
| P0527 | страница 51 | EN | No files `@0B15E6` |
| P0528 | страница 51 | EN | AUX - iPod `@0B1644` |
| P0529 | страница 51 | EN | No tracks  `@0B1656` |
| P0530 | страница 51 | EN | AUX - iPod `@0B167C` |
| P0531 | страница 51 | EN | Disconnected `@0B168E` |
| P0532 | страница 51 | EN | AUX - iPod `@0B16BF` |
| P0533 | страница 51 | EN | AUX - iPod `@0B16EF` |
| P0534 | страница 51 | EN | AUX - iPod `@0B171F` |
| P0535 | страница 51 | EN | AUX - iPod `@0B174F` |
| P0536 | страница 51 | EN | AUX - iPod `@0B1778` |
| P0537 | страница 51 | EN | Loading Data `@0B178C` |
| P0538 | страница 51 | EN | AUX - iPod `@0B17B6` |
| P0539 | страница 51 | EN | Dimming `@0B17DA` |
| P0540 | страница 51 | EN | Dimming `@0B180A` |
| P0541 | страница 51 | EN | Dimming `@0B183A` |
| P0542 | страница 51 | EN | Dimming `@0B186A` |
| P0543 | страница 51 | EN | Dimming `@0B189A` |
| P0544 | страница 51 | EN | Dimming `@0B18CA` |
| P0545 | страница 51 | EN | Dimming `@0B18FA` |
| P0546 | страница 51 | EN | Dimming `@0B192A` |
| P0547 | страница 51 | EN | Dimming `@0B195A` |
| P0548 | страница 51 | EN | Dimming `@0B198A` |
| P0549 | страница 51 | EN | Dimming `@0B19BA` |
| P0550 | страница 51 | EN | Dimming `@0B19EA` |
| P0551 | страница 51 | EN | Dimming `@0B1A1A` |
| P0552 | страница 51 | EN | Dimming `@0B1A4A` |
| P0553 | страница 51 | EN | Dimming `@0B1A7A` |
| P0554 | страница 51 | EN | Dimming `@0B1AAA` |
| P0555 | страница 51 | EN | Dimming `@0B1ADA` |
| P0556 | страница 51 | EN | Dimming `@0B1B0A` |
| P0557 | страница 51 | EN | Dimming `@0B1B3A` |
| P0558 | страница 51 | EN | Dimming `@0B1B6A` |
| P0559 | страница 51 | EN | Dimming `@0B1B9A` |
| P0560 | после страницы 51 | EN |  ErrorČOverheated ćBad CD ČLoading CD ČReading `@0B1C0A` |
| P0561 | после страницы 57 | EN | Nav.  `@0B2AE9` |
| P0562 | после страницы 57 | EN | TMC `@0B2AEF` |
| P0563 | после страницы 57 | EN | Interior Scan `@0B2DBE` |
| P0564 | после страницы 57 | EN | For deactivation press 'OK' `@0B2DD3` |
| P0565 | после страницы 57 | EN | Interior Scan `@0B2E16` |
| P0566 | после страницы 57 | EN | Interior Scan deactivated `@0B2E2B` |
| P0567 | после страницы 57 | EN | Interior Scan `@0B2E6A` |
| P0568 | после страницы 57 | EN | Interior Scan activated `@0B2E7F` |
| P0569 | страница 57 | EN | Tyre pressure `@0B2EB2` |
| P0570 | страница 6E | EN | AUX `@0B2EDE` |
| P0571 | после страницы 6E | EN | Long OK = `@0B2F01` |
| P0572 | после страницы 6E | EN | Reset trip odo `@0B2F10` |
| P0573 | после страницы 6E | EN | Long OK =  `@0B2F38` |
| P0574 | после страницы 6E | EN | Reset trip odo `@0B2F48` |
| P0575 | после страницы 6E | EN | Hold to reset `@0B2F7B` |
| P0576 | после страницы 6E | EN | Hold to reset `@0B2FAF` |
| P0577 | после страницы 6E | EN | Hold to reset `@0B2FE3` |
| P0578 | после страницы 6E | EN | Hold to reset `@0B3017` |
| P0579 | после страницы 6E | EN | Hold to reset `@0B304B` |
| P0580 | после страницы 6E | EN | Reset `@0B307F` |
| P0581 | после страницы 6E | EN | Hold to reset `@0B30AB` |
| P0582 | после страницы 6E | EN | Hold to reset `@0B30DF` |
| P0583 | после страницы 6E | EN | Hold to reset `@0B3113` |
| P0584 | после страницы 6E | EN | Hold to reset `@0B3147` |
| P0585 | после страницы 6E | EN | Hold to reset `@0B317B` |
| P0586 | после страницы 6E | EN | Reset `@0B31AF` |
| P0587 | после страницы 6E | EN | mpg `@0B31EC` |
| P0588 | после страницы 6E | EN | mpg  `@0B3221` |
| P0589 | страница 33 | EN | Reset `@0B3244` |
| P0590 | страница 33 | EN | Hold to reset `@0B325D` |
| P0591 | страница 33 | EN | Average fuel `@0B3270` |
| P0592 | страница 33 | EN | Reset `@0B3294` |
| P0593 | страница 33 | EN | Hold to reset `@0B32AD` |
| P0594 | страница 33 | EN | Average fuel `@0B32C0` |
| P0595 | страница 33 | EN | Reset `@0B32E4` |
| P0596 | страница 33 | EN | Hold to reset `@0B32FD` |
| P0597 | страница 33 | EN | Average fuel `@0B3310` |
| P0598 | страница 33 | EN | Reset `@0B3334` |
| P0599 | страница 33 | EN | Hold to reset `@0B334D` |
| P0600 | страница 33 | EN | Average fuel `@0B3360` |
| P0601 | страница 33 | EN | Reset `@0B3384` |
| P0602 | страница 33 | EN | Hold to reset `@0B339D` |
| P0603 | страница 33 | EN | Average fuel `@0B33B0` |
| P0604 | страница 33 | EN | Reset `@0B33D4` |
| P0605 | страница 33 | EN | Average fuel `@0B33ED` |
| P0606 | страница 33 | EN | reset `@0B33FF` |
| P0607 | страница 33 | EN | Reset `@0B341C` |
| P0608 | страница 33 | EN | Hold to reset `@0B3435` |
| P0609 | страница 33 | EN | Average speed `@0B3448` |
| P0610 | страница 33 | EN | Reset `@0B3470` |
| P0611 | страница 33 | EN | Hold to reset `@0B3489` |
| P0612 | страница 33 | EN | Average speed `@0B349C` |
| P0613 | страница 33 | EN | Reset `@0B34C4` |
| P0614 | страница 33 | EN | Hold to reset `@0B34DD` |
| P0615 | страница 33 | EN | Average speed `@0B34F0` |
| P0616 | страница 33 | EN | Reset `@0B3518` |
| P0617 | страница 33 | EN | Hold to reset `@0B3531` |
| P0618 | страница 33 | EN | Average speed `@0B3544` |
| P0619 | страница 33 | EN | Reset `@0B356C` |
| P0620 | страница 33 | EN | Hold to reset `@0B3585` |
| P0621 | страница 33 | EN | Average speed `@0B3598` |
| P0622 | страница 33 | EN | Reset `@0B35C0` |
| P0623 | страница 33 | EN | Average speed `@0B35D9` |
| P0624 | страница 33 | EN | reset `@0B35EC` |
| P0625 | после страницы 33 | EN | mpg `@0B3614` |
| P0626 | после страницы 33 | EN | ćTime 1 `@0B3631` |
| P0627 | после страницы 33 | EN | ćTime 2 `@0B3651` |
| P0628 | после страницы 33 | EN | ČTime & `@0B3671` |
| P0629 | после страницы 33 | EN | OK = Change `@0B369F` |
| P0630 | после страницы 33 | EN | Time 1 `@0B36CE` |
| P0631 | после страницы 33 | EN | up/down = Change `@0B36E3` |
| P0632 | после страницы 33 | EN | OK = Confirm `@0B36FB` |
| P0633 | после страницы 33 | EN | Time 1 `@0B372E` |
| P0634 | после страницы 33 | EN | up/down = Change `@0B3743` |
| P0635 | после страницы 33 | EN | OK = Confirm `@0B375B` |
| P0636 | после страницы 33 | EN | Time 1 `@0B378E` |
| P0637 | после страницы 33 | EN | up/down = Change `@0B37A3` |
| P0638 | после страницы 33 | EN | OK = Confirm `@0B37BB` |
| P0639 | после страницы 33 | EN | Time 1 `@0B37EE` |
| P0640 | после страницы 33 | EN | up/down = Change `@0B3803` |
| P0641 | после страницы 33 | EN | OK = Confirm `@0B381B` |
| P0642 | после страницы 33 | EN | OK = Change `@0B3847` |
| P0643 | после страницы 33 | EN | Time 2 `@0B3876` |
| P0644 | после страницы 33 | EN | up/down = Change `@0B388B` |
| P0645 | после страницы 33 | EN | OK = Confirm `@0B38A3` |
| P0646 | после страницы 33 | EN | Time 2 `@0B38D6` |
| P0647 | после страницы 33 | EN | up/down = Change `@0B38EB` |
| P0648 | после страницы 33 | EN | OK = Confirm `@0B3903` |
| P0649 | после страницы 33 | EN | Time 2 `@0B3936` |
| P0650 | после страницы 33 | EN | up/down = Change `@0B394B` |
| P0651 | после страницы 33 | EN | OK = Confirm `@0B3963` |
| P0652 | после страницы 33 | EN | Time 2 `@0B3996` |
| P0653 | после страницы 33 | EN | up/down = Change `@0B39AB` |
| P0654 | после страницы 33 | EN | OK = Confirm `@0B39C3` |
| P0655 | страница 51 | EN | Time & Date `@0B39FC` |
| P0656 | страница 51 | EN | OK = Change `@0B3A11` |
| P0657 | после страницы 51 | EN | ČTime & Dat `@0B3A41` |
| P0658 | после страницы 51 | EN | up/down = Change `@0B3A55` |
| P0659 | после страницы 51 | EN | OK = Confirm `@0B3A6D` |
| P0660 | после страницы 51 | EN | ČTime & Dat `@0B3AA1` |
| P0661 | после страницы 51 | EN | up/down = Change `@0B3AB5` |
| P0662 | после страницы 51 | EN | OK = Confirm `@0B3ACD` |
| P0663 | после страницы 51 | EN | ČTime & Dat `@0B3B01` |
| P0664 | после страницы 51 | EN | up/down = Change `@0B3B15` |
| P0665 | после страницы 51 | EN | OK = Confirm `@0B3B2D` |
| P0666 | после страницы 51 | EN | ČTime & Dat `@0B3B61` |
| P0667 | после страницы 51 | EN | up/down = Change `@0B3B75` |
| P0668 | после страницы 51 | EN | OK = Confirm `@0B3B8D` |
| P0669 | после страницы 51 | EN | ČTime & Dat `@0B3BC1` |
| P0670 | после страницы 51 | EN | up/down = Change `@0B3BD5` |
| P0671 | после страницы 51 | EN | OK = Confirm `@0B3BED` |
| P0672 | после страницы 51 | EN | ČTime & Dat `@0B3C21` |
| P0673 | после страницы 51 | EN | up/down = Change `@0B3C35` |
| P0674 | после страницы 51 | EN | OK = Confirm `@0B3C4D` |
| P0675 | после страницы 51 | EN | ČTime & Dat `@0B3C81` |
| P0676 | после страницы 51 | EN | up/down = Change `@0B3C95` |
| P0677 | после страницы 51 | EN | OK = Confirm `@0B3CAD` |
| P0678 | после страницы 51 | EN | ČTime & Dat `@0B3CE1` |
| P0679 | после страницы 51 | EN | up/down = Change `@0B3CF5` |
| P0680 | после страницы 51 | EN | OK = Confirm `@0B3D0D` |
| P0681 | после страницы 51 | EN | ČTime & Dat `@0B3D41` |
| P0682 | после страницы 51 | EN | up/down = Change `@0B3D55` |
| P0683 | после страницы 51 | EN | OK = Confirm `@0B3D6D` |
| P0684 | после страницы 51 | EN | ČTime & Dat `@0B3DA1` |
| P0685 | после страницы 51 | EN | up/down = Change `@0B3DB5` |
| P0686 | после страницы 51 | EN | OK = Confirm `@0B3DCD` |
| P0687 | после страницы 51 | EN | ČTime & Dat `@0B3E01` |
| P0688 | после страницы 51 | EN | up/down = Change `@0B3E15` |
| P0689 | после страницы 51 | EN | OK = Confirm `@0B3E2D` |
| P0690 | после страницы 51 | EN | Seek... `@0B3E41` |
| P0691 | после страницы 83 | EN | CD  `@0B4311` |
| P0692 | после страницы 83 | EN | Loading `@0B4315` |
| P0693 | после страницы 83 | EN | Reading `@0B431D` |
| P0694 | после страницы 83 | EN | Insert CD `@0B4325` |
| P0695 | после страницы 83 | EN | Ejecting  `@0B432F` |
| P0696 | после страницы 83 | EN | Remove CD `@0B4339` |
| P0697 | после страницы 83 | EN | Track `@0B4343` |
| P0698 | после страницы 83 | EN | Check CD  `@0B434B` |
| P0699 | после страницы 83 | EN | Seek... `@0B4355` |
| P0700 | после страницы 83 | EN | Error `@0B435D` |
| P0701 | после страницы B7 | EN | ACC `@0B4ED1` |
| P0702 | после страницы B7 | EN | ACC override  `@0B4ED5` |
| P0703 | после страницы B7 | EN | Standby `@0B4EE3` |
| P0704 | после страницы B7 | EN | ACC cancelled `@0B4EEB` |
| P0705 | после страницы B7 | EN | Down shift  `@0B4EF9` |
| P0706 | после страницы B7 | EN | Standby `@0B50A1` |
| P0707 | после страницы B7 | EN | Active  `@0B50CD` |
| P0708 | после страницы B7 | EN | ACC `@0B50D9` |
| P0709 | после страницы B7 | EN | ACC override  `@0B50DD` |
| P0710 | после страницы B7 | EN | Standby `@0B50EB` |
| P0711 | после страницы B7 | EN | ACC cancelled `@0B50F3` |
| P0712 | после страницы B7 | EN | Down shift  `@0B5101` |
| P0713 | после страницы B7 | EN | Forward Alert `@0B510D` |
| P0714 | после страницы B7 | EN | ĐCruise `@0B55E4` |
| P0715 | после страницы B7 | EN | Standby `@0B55FB` |
| P0716 | после страницы B7 | EN | ĐCruise `@0B5624` |
| P0717 | после страницы B7 | EN | Active  `@0B563B` |
| P0718 | после страницы B7 | EN | Innenraumüberwachung `@0B56DE` |
| P0719 | после страницы B7 | EN | Zum Abschalten 'OK' drücken `@0B56FA` |
| P0720 | после страницы B7 | EN | Innenraumüberwachung `@0B573E` |
| P0721 | после страницы B7 | EN | Innenraumüberwachung abgeschaltet `@0B575A` |
| P0722 | после страницы B7 | EN | Innenraumüberwachung `@0B57A2` |
| P0723 | после страницы B7 | EN | Innenraumüberwachung aktiv `@0B57BE` |
| P0724 | после страницы B7 | EN | ĎUhr stelle `@0B5847` |
| P0725 | после страницы B7 | EN | up/down = Ändern `@0B585C` |
| P0726 | после страницы B7 | EN | OK = Beenden `@0B5874` |
| P0727 | после страницы B7 | EN | ČUhr stelle `@0B5891` |
| P0728 | после страницы B7 | EN | OK = Ändern `@0B58B5` |
| P0729 | после страницы B7 | EN | ĎZielsp `@0B682A` |
| P0730 | после страницы B7 | EN | ĘZielsp `@0B684E` |
| P0731 | после страницы B7 | EN | ĎLetzte `@0B6876` |
| P0732 | после страницы B7 | EN | ćZeit 1 `@0B7271` |
| P0733 | после страницы B7 | EN | ćZeit 2 `@0B7291` |
| P0734 | после страницы B7 | EN | Zeit & `@0B72B1` |
| P0735 | после страницы B7 | EN | OK = Ändern `@0B72E3` |
| P0736 | после страницы B7 | EN | Zeit 1 `@0B7312` |
| P0737 | после страницы B7 | EN | up/down = Ändern `@0B7327` |
| P0738 | после страницы B7 | EN | OK = Beenden `@0B733F` |
| P0739 | после страницы B7 | EN | Zeit 1 `@0B7372` |
| P0740 | после страницы B7 | EN | up/down = Ändern `@0B7387` |
| P0741 | после страницы B7 | EN | OK = Beenden `@0B739F` |
| P0742 | после страницы B7 | EN | Zeit 1 `@0B73D2` |
| P0743 | после страницы B7 | EN | up/down = Ändern `@0B73E7` |
| P0744 | после страницы B7 | EN | OK = Beenden `@0B73FF` |
| P0745 | после страницы B7 | EN | Zeit 1 `@0B7432` |
| P0746 | после страницы B7 | EN | up/down = Ändern `@0B7447` |
| P0747 | после страницы B7 | EN | OK = Beenden `@0B745F` |
| P0748 | после страницы B7 | EN | OK = Ändern `@0B748B` |
| P0749 | после страницы B7 | EN | Zeit 2 `@0B74BA` |
| P0750 | после страницы B7 | EN | up/down = Ändern `@0B74CF` |
| P0751 | после страницы B7 | EN | OK = Beenden `@0B74E7` |
| P0752 | после страницы B7 | EN | Zeit 2 `@0B751A` |
| P0753 | после страницы B7 | EN | up/down = Ändern `@0B752F` |
| P0754 | после страницы B7 | EN | OK = Beenden `@0B7547` |
| P0755 | после страницы B7 | EN | Zeit 2 `@0B757A` |
| P0756 | после страницы B7 | EN | up/down = Ändern `@0B758F` |
| P0757 | после страницы B7 | EN | OK = Beenden `@0B75A7` |
| P0758 | после страницы B7 | EN | Zeit 2 `@0B75DA` |
| P0759 | после страницы B7 | EN | up/down = Ändern `@0B75EF` |
| P0760 | после страницы B7 | EN | OK = Beenden `@0B7607` |
| P0761 | после страницы B7 | EN | ĎZeit & Dat `@0B7685` |
| P0762 | после страницы B7 | EN | up/down = Ändern `@0B769A` |
| P0763 | после страницы B7 | EN | OK = Beenden `@0B76B2` |
| P0764 | после страницы B7 | EN | ĎZeit & Dat `@0B76E5` |
| P0765 | после страницы B7 | EN | up/down = Ändern `@0B76FA` |
| P0766 | после страницы B7 | EN | OK = Beenden `@0B7712` |
| P0767 | после страницы B7 | EN | ĎZeit & Dat `@0B7745` |
| P0768 | после страницы B7 | EN | up/down = Ändern `@0B775A` |
| P0769 | после страницы B7 | EN | OK = Beenden `@0B7772` |
| P0770 | после страницы B7 | EN | ĎZeit & Dat `@0B77A5` |
| P0771 | после страницы B7 | EN | up/down = Ändern `@0B77BA` |
| P0772 | после страницы B7 | EN | OK = Beenden `@0B77D2` |
| P0773 | после страницы B7 | EN | ĎZeit & Dat `@0B7805` |
| P0774 | после страницы B7 | EN | up/down = Ändern `@0B781A` |
| P0775 | после страницы B7 | EN | OK = Beenden `@0B7832` |
| P0776 | после страницы B7 | EN | ĎZeit & Dat `@0B7865` |
| P0777 | после страницы B7 | EN | up/down = Ändern `@0B787A` |
| P0778 | после страницы B7 | EN | OK = Beenden `@0B7892` |
| P0779 | после страницы B7 | EN | ĎZeit & Dat `@0B78C5` |
| P0780 | после страницы B7 | EN | up/down = Ändern `@0B78DA` |
| P0781 | после страницы B7 | EN | OK = Beenden `@0B78F2` |
| P0782 | после страницы B7 | EN | ĎZeit & Dat `@0B7925` |
| P0783 | после страницы B7 | EN | up/down = Ändern `@0B793A` |
| P0784 | после страницы B7 | EN | OK = Beenden `@0B7952` |
| P0785 | после страницы B7 | EN | ĎZeit & Dat `@0B7985` |
| P0786 | после страницы B7 | EN | up/down = Ändern `@0B799A` |
| P0787 | после страницы B7 | EN | OK = Beenden `@0B79B2` |
| P0788 | после страницы B7 | EN | ĎZeit & Dat `@0B79E5` |
| P0789 | после страницы B7 | EN | up/down = Ändern `@0B79FA` |
| P0790 | после страницы B7 | EN | OK = Beenden `@0B7A12` |
| P0791 | после страницы B7 | EN | ĎZeit & Dat `@0B7A45` |
| P0792 | после страницы B7 | EN | up/down = Ändern `@0B7A5A` |
| P0793 | после страницы B7 | EN | OK = Beenden `@0B7A72` |
| P0794 | после страницы B7 | EN | Nav.  `@0B7A85` |
| P0795 | после страницы B7 | EN | TMC `@0B7A8B` |
| P0796 | страница 57 | DE | Reifendruck `@0B57F2` |
| P0797 | страница 6E | DE | AUX `@0B581A` |
| P0798 | после страницы 6E | DE | ĎUhr stelle `@0B5847` |
| P0799 | после страницы 6E | DE | up/down = Ändern `@0B585C` |
| P0800 | после страницы 6E | DE | OK = Beenden `@0B5874` |
| P0801 | после страницы 6E | DE | ČUhr stelle `@0B5891` |
| P0802 | после страницы 6E | DE | OK = Ändern `@0B58B5` |
| P0803 | страница 51 | IT | AUX - USB `@0BC208` |
| P0804 | страница 51 | IT | Inizializzazione... `@0BC219` |
| P0805 | страница 51 | IT | AUX - USB `@0BC248` |
| P0806 | страница 51 | IT | Non supp. `@0BC259` |
| P0807 | страница 51 | IT | AUX - USB `@0BC280` |
| P0808 | страница 51 | IT | Assenza dati `@0BC291` |
| P0809 | страница 51 | IT | AUX - USB `@0BC2BC` |
| P0810 | страница 51 | IT | Errre lettura `@0BC2CD` |
| P0811 | страница 51 | IT | AUX - USB `@0BC2F8` |
| P0812 | страница 51 | IT | Assenza tracce `@0BC309` |
| P0813 | страница 51 | IT | AUX - USB `@0BC334` |
| P0814 | страница 51 | IT | Disconnesso `@0BC345` |
| P0815 | страница 51 | IT | AUX - USB `@0BC38C` |
| P0816 | страница 51 | IT | Caricamento dati `@0BC39F` |
| P0817 | страница 51 | IT | AUX - iPod `@0BC3CC` |
| P0818 | страница 51 | IT | Inizializzazione...  `@0BC3DE` |
| P0819 | страница 51 | IT | AUX - iPod `@0BC410` |
| P0820 | страница 51 | IT | Non support. `@0BC422` |
| P0821 | страница 51 | IT | AUX - iPod `@0BC44C` |
| P0822 | страница 51 | IT | Assenza dati `@0BC45E` |
| P0823 | страница 51 | IT | AUX - iPod `@0BC488` |
| P0824 | страница 51 | IT | Errore lettura `@0BC49A` |
| P0825 | страница 51 | IT | AUX - iPod `@0BC4C4` |
| P0826 | страница 51 | IT | Assenza tracce `@0BC4D6` |
| P0827 | страница 51 | IT | AUX - iPod `@0BC500` |
| P0828 | страница 51 | IT | Disconnesso  `@0BC512` |
| P0829 | страница 51 | IT | AUX - iPod `@0BC53C` |
| P0830 | страница 51 | IT | Caricamento dati `@0BC550` |
| P0831 | страница 51 | IT | AUX - iPod `@0BC57E` |
| P0832 | после страницы 51 | IT | CD  `@0BC589` |
| P0833 | после страницы 51 | IT | AUX `@0BC58D` |
| P0834 | после страницы 51 | IT | Gebe CD aus `@0BC591` |
| P0835 | после страницы 51 | IT | CD entnehmen  `@0BC59D` |
| P0836 | после страницы 51 | IT | Titel `@0BC5AB` |
| P0837 | после страницы 51 | IT | ČSeeking... ČCD einlegenWechsler - CDČVIN Fehl `@0BC5B2` |
| P0838 | после страницы 51 | IT | Mech. Fehler ČÜberhitzungČFalsc `@0BC5E4` |
| P0839 | после страницы 51 | IT | CD ćLade CDćLese CDCD überprüfe `@0BC607` |
| P0840 | после страницы 51 | IT | CD nicht lesbar `@0BC629` |
| P0841 | после страницы 51 | IT | Keine CD  `@0BC639` |
| P0842 | после страницы B2 | IT | ČOra e  `@0BD20D` |
| P0843 | после страницы B2 | IT | OK = cambia `@0BD23B` |
| P0844 | после страницы B2 | IT | Orario 1 `@0BD26A` |
| P0845 | после страницы B2 | IT | up/down = cambia `@0BD281` |
| P0846 | после страницы B2 | IT | OK = conferma `@0BD299` |
| P0847 | после страницы B2 | IT | Orario 1 `@0BD2CE` |
| P0848 | после страницы B2 | IT | up/down = cambia `@0BD2E5` |
| P0849 | после страницы B2 | IT | OK = conferma `@0BD2FD` |
| P0850 | после страницы B2 | IT | Orario 1 `@0BD332` |
| P0851 | после страницы B2 | IT | up/down = cambia `@0BD349` |
| P0852 | после страницы B2 | IT | OK = conferma `@0BD361` |
| P0853 | после страницы B2 | IT | Orario 1 `@0BD396` |
| P0854 | после страницы B2 | IT | up/down = cambia `@0BD3AD` |
| P0855 | после страницы B2 | IT | OK = conferma `@0BD3C5` |
| P0856 | после страницы B2 | IT | OK = cambia `@0BD3F3` |
| P0857 | после страницы B2 | IT | Orario 2 `@0BD422` |
| P0858 | после страницы B2 | IT | up/down = cambia `@0BD439` |
| P0859 | после страницы B2 | IT | OK = conferma `@0BD451` |
| P0860 | после страницы B2 | IT | Orario 2 `@0BD486` |
| P0861 | после страницы B2 | IT | up/down = cambia `@0BD49D` |
| P0862 | после страницы B2 | IT | OK = conferma `@0BD4B5` |
| P0863 | после страницы B2 | IT | Orario 2 `@0BD4EA` |
| P0864 | после страницы B2 | IT | up/down = cambia `@0BD501` |
| P0865 | после страницы B2 | IT | OK = conferma `@0BD519` |
| P0866 | после страницы B2 | IT | Orario 2 `@0BD54E` |
| P0867 | после страницы B2 | IT | up/down = cambia `@0BD565` |
| P0868 | после страницы B2 | IT | OK = conferma `@0BD57D` |
| P0869 | страница 51 | IT | Ora e data `@0BD5B8` |
| P0870 | страница 51 | IT | OK = cambia `@0BD5CC` |
| P0871 | после страницы 51 | IT | up/down = cambia `@0BD610` |
| P0872 | после страницы 51 | IT | OK = conferma `@0BD628` |
| P0873 | после страницы 51 | IT | up/down = cambia `@0BD670` |
| P0874 | после страницы 51 | IT | OK = conferma `@0BD688` |
| P0875 | после страницы 51 | IT | up/down = cambia `@0BD6D0` |
| P0876 | после страницы 51 | IT | OK = conferma `@0BD6E8` |
| P0877 | после страницы 51 | IT | up/down = cambia `@0BD730` |
| P0878 | после страницы 51 | IT | OK = conferma `@0BD748` |
| P0879 | после страницы 51 | IT | up/down = cambia `@0BD790` |
| P0880 | после страницы 51 | IT | OK = conferma `@0BD7A8` |
| P0881 | после страницы 51 | IT | up/down = cambia `@0BD7F0` |
| P0882 | после страницы 51 | IT | OK = conferma `@0BD808` |
| P0883 | после страницы 51 | IT | up/down = cambia `@0BD850` |
| P0884 | после страницы 51 | IT | OK = conferma `@0BD868` |
| P0885 | после страницы 51 | IT | up/down = cambia `@0BD8B0` |
| P0886 | после страницы 51 | IT | OK = conferma `@0BD8C8` |
| P0887 | после страницы 51 | IT | up/down = cambia `@0BD910` |
| P0888 | после страницы 51 | IT | OK = conferma `@0BD928` |
| P0889 | после страницы 51 | IT | up/down = cambia `@0BD970` |
| P0890 | после страницы 51 | IT | OK = conferma `@0BD988` |
| P0891 | после страницы 51 | IT | up/down = cambia `@0BD9D0` |
| P0892 | после страницы 51 | IT | OK = conferma `@0BD9E8` |
| P0893 | после страницы 51 | IT | Nav.  `@0BD9FD` |
| P0894 | после страницы 51 | IT | TMC `@0BDA03` |
| P0895 | после страницы 51 | IT | Telefono  `@0BDC61` |
| P0896 | после страницы 51 | IT | Connesso  `@0BDC6B` |
| P0897 | после страницы 51 | IT | Fine ch.  `@0BDC75` |
| P0898 | после страницы 51 | IT | Composiz. `@0BDC7F` |
| P0899 | после страницы 51 | IT | In arrivo `@0BDC89` |
| P0900 | после страницы 51 | IT | Accetta `@0BDC93` |
| P0901 | после страницы 51 | IT | Rifiuta `@0BDC9B` |
| P0902 | после страницы 51 | IT | Non pronto  `@0BDCA3` |
| P0903 | после страницы 51 | IT | Numero  `@0BDCAF` |
| P0904 | после страницы 51 | IT | non raggiungibile `@0BDCB7` |
| P0905 | после страницы 51 | IT | Nessun collegamento `@0BDCC9` |
| P0906 | после страницы 51 | IT | al telefono `@0BDCDD` |
| P0907 | после страницы 51 | IT | Inizializzazione  `@0BDCE9` |
| P0908 | после страницы 51 | IT | Collegamento  `@0BDCFB` |
| P0909 | после страницы 51 | IT | è occupato  `@0BDD09` |
| P0910 | после страницы 51 | IT | VR attivo `@0BDD15` |
| P0911 | после страницы 51 | IT | nel telefono  `@0BDD1F` |
| P0912 | после страницы 51 | IT | L'apparecchio non è `@0BDD2D` |
| P0913 | после страницы 51 | IT | supportato  `@0BDD41` |
| P0914 | после страницы 51 | IT | Telefono  `@0BDD4D` |
| P0915 | после страницы 51 | IT | in modalità privata `@0BDD57` |
| P0916 | после страницы 51 | IT | Audio muto  `@0BDD6B` |
| P0917 | после страницы 51 | IT | Conferenza  `@0BDD77` |
| P0918 | после страницы 51 | IT | Comando vocale  `@0BDD83` |
| P0919 | после страницы 51 | IT | Non consentito  `@0BDD93` |
| P0920 | после страницы 51 | IT | Parlare `@0BDDA3` |
| P0921 | после страницы 51 | IT | Telefono: `@0BDDAB` |
| P0922 | после страницы 51 | IT | Il telefono `@0BDDB5` |
| P0923 | страница 57 | ES | Lastik basıncı `@0CA57E` |
| P0924 | страница 57 | TR | Дaвлeниe в шинax `@0CF78A` |
| P0925 | страница 57 | NL | Ciśnienie opon `@0D9CB6` |
| P0926 | страница 51 | PL | AUX - USB `@0DC0E0` |
| P0927 | страница 51 | PL | AUX - USB `@0DC150` |
| P0928 | страница 51 | PL | AUX - iPod `@0DC29C` |
| P0929 | страница 51 | PL | AUX - iPod `@0DC31C` |
| P0930 | после страницы 33 | DE | Antifurto volumetrico `@0B9D4E` |
| P0931 | после страницы 33 | IT | Surveillance intérieur `@0BFC92` |
| P0932 | после страницы 33 | FR | Alarma interior `@0C50BE` |
| P0933 | после страницы 33 | ES | ıç bölme denetimi `@0CA476` |
| P0934 | после страницы 33 | TR | Bнyтpeннee cкaниpoвaниe `@0CF65A` |
| P0935 | после страницы 33 | RU | Interieurscan `@0D496E` |
| P0936 | после страницы 33 | NL | Monitoring wnĖtrza `@0D9BAE` |
| P0937 | после страницы 33 | PL | Inre sökning `@0DEEA2` |
| P0938 | после страницы 33 | SV | Sistema de vigilância interior `@0E40DA` |
| P0939 | после страницы 33 | DE | Per disattivare premere OK `@0B9D6B` |
| P0940 | после страницы 33 | IT | Pour désactiver, appuyer sur OK `@0BFCB0` |
| P0941 | после страницы 33 | FR | Para desconectar, pulsar "OK" `@0C50D5` |
| P0942 | после страницы 33 | ES | Kapatmak için 'OK' tuşuna basın `@0CA48F` |
| P0943 | после страницы 33 | TR | Для дeaктивaции нaжмитe 'OK' `@0CF679` |
| P0944 | после страницы 33 | RU | Druk op 'OK' om uit te schakelen `@0D4983` |
| P0945 | после страницы 33 | NL | Monitoring wnĖtrza `@0D9C0A` |
| P0946 | после страницы 33 | PL | Tryck på OK för avaktivering `@0DEEB6` |
| P0947 | после страницы 33 | SV | Para desligar prima "OK" `@0E4100` |
| P0948 | после страницы 33 | DE | Antifurto volumetrico `@0B9DAE` |
| P0949 | после страницы 33 | IT | Surveillance intérieur `@0BFCF6` |
| P0950 | после страницы 33 | FR | Alarma interior `@0C511A` |
| P0951 | после страницы 33 | ES | ıç bölme denetimi `@0CA4D6` |
| P0952 | после страницы 33 | TR | Bнyтpeннee cкaниpoвaниe `@0CF6BE` |
| P0953 | после страницы 33 | RU | Interieurscan `@0D49CA` |
| P0954 | после страницы 33 | NL | Monitoring wnĖtrza `@0D9C66` |
| P0955 | после страницы 33 | PL | Inre sökning `@0DEEFA` |
| P0956 | после страницы 33 | SV | Sistema de vigilância interior `@0E413E` |
| P0957 | после страницы 33 | DE | Antifurto volumetrico disattivato `@0B9DCB` |
| P0958 | после страницы 33 | IT | Surveillance intérieure coupée `@0BFD14` |
| P0959 | после страницы 33 | FR | Alarma interior desactivada `@0C5131` |
| P0960 | после страницы 33 | ES | ıç bölme denetimi kapatıldı `@0CA4EF` |
| P0961 | после страницы 33 | TR | Bнyтpeннee cкaниpoвaниe дeaктивиpoвaнo `@0CF6DD` |
| P0962 | после страницы 33 | RU | Interieurscan uitgeschakeld `@0D49DF` |
| P0963 | после страницы 33 | NL | Monitoring wnĖtrza aktywny `@0D9C80` |
| P0964 | после страницы 33 | PL | Inre sökning avaktiverad `@0DEF0E` |
| P0965 | после страницы 33 | SV | Sistema de vigilância interior desligado `@0E4164` |
| P0966 | после страницы 33 | DE | Antifurto volumetrico `@0B9E12` |
| P0967 | после страницы 33 | IT | Surveillance intérieur `@0BFD5A` |
| P0968 | после страницы 33 | FR | Alarma interior `@0C5172` |
| P0969 | после страницы 33 | ES | ıç bölme denetimi `@0CA532` |
| P0970 | после страницы 33 | TR | Bнyтpeннee cкaниpoвaниe `@0CF72A` |
| P0971 | после страницы 33 | RU | Interieurscan `@0D4A22` |
| P0972 | после страницы 33 | PL | Inre sökning `@0DEF4E` |
| P0973 | после страницы 33 | SV | Sistema de vigilância interior `@0E41B2` |
| P0974 | после страницы 33 | DE | Antifurto volumetrico attivato `@0B9E2F` |
| P0975 | после страницы 33 | IT | Surveillance intérieur activée `@0BFD78` |
| P0976 | после страницы 33 | FR | Alarma interior activada `@0C5189` |
| P0977 | после страницы 33 | ES | ıç bölme denetimi etkin `@0CA54B` |
| P0978 | после страницы 33 | TR | Bнyтpeннee cкaниpoвaниe aктивиpoвaнo `@0CF749` |
| P0979 | после страницы 33 | RU | Interieurscan actief `@0D4A37` |
| P0980 | после страницы 33 | PL | Inre sökning aktiverad `@0DEF62` |
| P0981 | после страницы 33 | SV | Sistema de vigilância interior ligado `@0E41D8` |
| P0982 | после страницы 6E | DE | Espelli CD  `@0B9EA9` |
| P0983 | после страницы 6E | IT | Ejecter CD  `@0BFDF5` |
| P0984 | после страницы 6E | FR | Expulsar CD `@0C5201` |
| P0985 | после страницы 6E | ES | CD çıkar  `@0CA5BD` |
| P0986 | после страницы 6E | TR | Извлeчeниe CD `@0CF7C9` |
| P0987 | после страницы 6E | RU | Uitwerpen CD  `@0D4AA5` |
| P0988 | после страницы 6E | NL | Wysuwanie CD  `@0D9CF5` |
| P0989 | после страницы 6E | PL | Matar ut CD `@0DEFCD` |
| P0990 | после страницы 6E | SV | A ejectar o CD  `@0E4259` |
| P0991 | после страницы 6E | DE | Rimuovi CD  `@0B9EB5` |
| P0992 | после страницы 6E | IT | Retirer CD  `@0BFE01` |
| P0993 | после страницы 6E | FR | Extraer CD  `@0C520D` |
| P0994 | после страницы 6E | ES | CD çıkar  `@0CA5C7` |
| P0995 | после страницы 6E | TR | Удaлить CD  `@0CF7D7` |
| P0996 | после страницы 6E | RU | Uitnemen CD `@0D4AB3` |
| P0997 | после страницы 6E | NL | Odbierz płytĖ `@0D9D03` |
| P0998 | после страницы 6E | PL | Ta bort CD  `@0DEFD9` |
| P0999 | после страницы 6E | SV | Remova o CD `@0E4269` |
| P1000 | после страницы 6E | DE | Brano `@0B9EC1` |
| P1001 | после страницы 6E | IT | Titre `@0BFE0D` |
| P1002 | после страницы 6E | FR | Título  `@0C5219` |
| P1003 | после страницы 6E | ES | Şarkı `@0CA5D1` |
| P1004 | после страницы 6E | TR | Tpeк  `@0CF7E3` |
| P1005 | после страницы 6E | RU | Titel `@0D4ABF` |
| P1006 | после страницы 6E | NL | Tytuł `@0D9D11` |
| P1007 | после страницы 6E | PL | Spår  `@0DEFE5` |
| P1008 | после страницы 6E | SV | Título  `@0E4275` |
| P1009 | после страницы 6E | DE | ĚErrore meccanico ĜSovrariscalda `@0B9EFA` |
| P1010 | после страницы 6E | IT | Recherche... Introduire CDČChangeur CDČErreur `@0BFE14` |
| P1011 | после страницы 6E | FR | VINĘError mecánico ĜSobrecalenta `@0C5255` |
| P1012 | после страницы 6E | ES | yükle ćCD oku CD kontrol etCD  `@0CA630` |
| P1013 | после страницы 6E | TR | Heчитaeмый CD `@0CF863` |
| P1014 | после страницы 6E | RU | ČMech. fout ĘOververhitting ČSle `@0D4AF6` |
| P1015 | после страницы 6E | NL | yta CDĘWczytywanie CD ČCzyta `@0D9D6A` |
| P1016 | после страницы 6E | PL | Överhettning  `@0DF01F` |
| P1017 | после страницы 6E | SV | ĘFalha mecânica ĚSobreaqueciment `@0E42B6` |
| P1018 | после страницы 6E | DE | CD difettoso ĘCaricamento CD ČL `@0B9F20` |
| P1019 | после страницы 6E | IT | VIN ĚErreur mécanique ČSurchauff `@0BFE44` |
| P1020 | после страницы 6E | FR | ČCD erróneo ČCargando CDČLeyendo `@0C527C` |
| P1021 | после страницы 6E | ES | CD yok  `@0CA65B` |
| P1022 | после страницы 6E | TR | Heт CD  `@0CF871` |
| P1023 | после страницы 6E | RU | CD onleesbaar `@0D4B43` |
| P1024 | после страницы 6E | NL | CDĘSprawdzanie CD ĘCD nieczyteln `@0D9D8A` |
| P1025 | после страницы 6E | PL | Felaktig CD `@0DF02D` |
| P1026 | после страницы 6E | SV | ĘCD com defeito ĘA carregar o CD `@0E42D8` |
| P1027 | после страницы B2 | EN | Oil Service `@0B2859` |
| P1028 | после страницы B2 | DE | ĚImposta or `@0BAB0B` |
| P1029 | после страницы B2 | IT | ĖRéglage ho `@0C0A4B` |
| P1030 | после страницы B2 | FR | ĐAjustar re `@0C5E5B` |
| P1031 | после страницы B2 | ES | Saati ayar `@0CB1FB` |
| P1032 | после страницы B2 | TR | ĖУcтaнoвить `@0D040F` |
| P1033 | после страницы B2 | RU | ĘKlok inste `@0D56EF` |
| P1034 | после страницы B2 | NL | ĚNastawić z `@0DA94B` |
| P1035 | после страницы B2 | PL | Sätt klock `@0DFC0B` |
| P1036 | после страницы B2 | SV | ĘAcertar re `@0E4EBF` |
| P1037 | после страницы B2 | EN | Next Service  `@0B2865` |
| P1038 | после страницы B2 | DE | up/down = cambia `@0BAB25` |
| P1039 | после страницы B2 | IT | up/down = modifier `@0C0A64` |
| P1040 | после страницы B2 | FR | Arriba/abajo=camb. `@0C5E72` |
| P1041 | после страницы B2 | ES | up/down = Değiştir `@0CB211` |
| P1042 | после страницы B2 | TR | ввepx/вниз=Измeн `@0D0428` |
| P1043 | после страницы B2 | RU | up/down = wijzigen `@0D5707` |
| P1044 | после страницы B2 | NL | up/down = zmiana `@0DA965` |
| P1045 | после страницы B2 | PL | up/down = ändra `@0DFC21` |
| P1046 | после страницы B2 | SV | up/down = alterar `@0E4ED7` |
| P1047 | после страницы B2 | EN | not `@0B2881` |
| P1048 | после страницы B2 | DE | ĚImposta or `@0BAB59` |
| P1049 | после страницы B2 | IT | ĘRéglage ho `@0C0A9D` |
| P1050 | после страницы B2 | FR | ĐAjustar re `@0C5EAB` |
| P1051 | после страницы B2 | ES | Saati ayar `@0CB247` |
| P1052 | после страницы B2 | TR | ĖУcтaнoвить `@0D045F` |
| P1053 | после страницы B2 | RU | ĘKlok inste `@0D573D` |
| P1054 | после страницы B2 | NL | ĚNastawić z `@0DA99B` |
| P1055 | после страницы B2 | PL | ĎSätt klock `@0DFC53` |
| P1056 | после страницы B2 | SV | ĖAcertar re `@0E4F0F` |
| P1057 | после страницы B2 | EN | available `@0B2885` |
| P1058 | после страницы B2 | DE | OK = cambia `@0BAB83` |
| P1059 | после страницы B2 | IT | OK = Modifier `@0C0AC5` |
| P1060 | после страницы B2 | FR | OK = cambiar `@0C5ED2` |
| P1061 | после страницы B2 | ES | OK = Değiştir `@0CB26D` |
| P1062 | после страницы B2 | TR | OK=измeнить `@0D0488` |
| P1063 | после страницы B2 | RU | OK=wijzig `@0D5765` |
| P1064 | после страницы B2 | NL | OK = zmiana `@0DA9C5` |
| P1065 | после страницы B2 | PL | OK = ändra `@0DFC78` |
| P1066 | после страницы B2 | SV | OK = alterar `@0E4F38` |
| P1067 | после страницы B2 | EN | Service oil `@0B288F` |
| P1068 | после страницы B2 | DE | ĘFavori `@0BBB1E` |
| P1069 | после страницы B2 | IT | Favori `@0C1A62` |
| P1070 | после страницы B2 | FR | ĘFavori `@0C6E6A` |
| P1071 | после страницы B2 | ES | ĐKullan `@0CC1BA` |
| P1072 | после страницы B2 | TR | ĎЛюб. п `@0D141A` |
| P1073 | после страницы B2 | RU | ĐFavor. `@0D669E` |
| P1074 | после страницы B2 | NL | ĐUlubio `@0DB952` |
| P1075 | после страницы B2 | PL | Favori `@0E0C06` |
| P1076 | после страницы B2 | SV | ĘFav. d `@0E5ED2` |
| P1077 | после страницы B2 | EN | due `@0B28A1` |
| P1078 | после страницы B2 | DE | ĎUltima `@0BBB6A` |
| P1079 | после страницы B2 | IT | ČDern.  `@0C1AAA` |
| P1080 | после страницы B2 | FR | Último `@0C6EB6` |
| P1081 | после страницы B2 | ES | ĎSon he `@0CC206` |
| P1082 | после страницы B2 | TR | ĎПocл.и `@0D1462` |
| P1083 | после страницы B2 | RU | ćTijd 1 `@0D70F1` |
| P1084 | после страницы B2 | NL | ĐOst. o `@0DB99E` |
| P1085 | после страницы B2 | PL | ČTid &  `@0E1639` |
| P1086 | после страницы B2 | SV | ĐÚltimo `@0E5F1E` |
| P1087 | после страницы B2 | EN | days  `@0B28A5` |
| P1088 | после страницы B2 | DE | CD  `@0BC589` |
| P1089 | после страницы B2 | IT | ćHeure  `@0C24D1` |
| P1090 | после страницы B2 | FR | ćHora 1 `@0C78E1` |
| P1091 | после страницы B2 | ES | ćZaman  `@0CCBE1` |
| P1092 | после страницы B2 | TR | ćBpeмя  `@0D1E65` |
| P1093 | после страницы B2 | RU | ćTijd 2 `@0D7111` |
| P1094 | после страницы B2 | NL | ćCzas 1 `@0DC3B5` |
| P1095 | после страницы B2 | PL | OK = ändra `@0E1667` |
| P1096 | после страницы B2 | SV | Č1° Per `@0E69A5` |
| P1097 | после страницы B2 | EN | or  `@0B28AB` |
| P1098 | после страницы B2 | DE | AUX `@0BC58D` |
| P1099 | после страницы B2 | IT | ĎHeure  `@0C2513` |
| P1100 | после страницы B2 | FR | ćHora 2 `@0C7901` |
| P1101 | после страницы B2 | ES | ćZaman  `@0CCC01` |
| P1102 | после страницы B2 | TR | ćBpeмя  `@0D1E85` |
| P1103 | после страницы B2 | RU | Tijd & `@0D7131` |
| P1104 | после страницы B2 | NL | ćCzas 2 `@0DC3D5` |
| P1105 | после страницы B2 | PL | Tid 1 `@0E1696` |
| P1106 | после страницы B2 | SV | Č2° Per `@0E69C9` |
| P1107 | после страницы B2 | EN | day `@0B28AF` |
| P1108 | после страницы B2 | DE | Gebe CD aus `@0BC591` |
| P1109 | после страницы B2 | IT | OK = Modifier `@0C2543` |
| P1110 | после страницы B2 | FR | Hora y `@0C7921` |
| P1111 | после страницы B2 | ES | OK = Değiştir `@0CCC4F` |
| P1112 | после страницы B2 | TR | ĎДaтa и `@0D1EA5` |
| P1113 | после страницы B2 | RU | OK=wijzig `@0D7163` |
| P1114 | после страницы B2 | NL | ĘGodzin `@0DC3F5` |
| P1115 | после страницы B2 | PL | upp/ner=ändra `@0E16AA` |
| P1116 | после страницы B2 | SV | ČHora e `@0E69ED` |
| P1117 | после страницы B2 | EN | TMC `@0B2AEF` |
| P1118 | после страницы B2 | DE | Titel `@0BC5AB` |
| P1119 | после страницы B2 | IT | up/down = Modifier `@0C258C` |
| P1120 | после страницы B2 | FR | Hora 1 `@0C7986` |
| P1121 | после страницы B2 | ES | up/down = Değiştir `@0CCC98` |
| P1122 | после страницы B2 | TR | Bpeмя 1 `@0D1F06` |
| P1123 | после страницы B2 | RU | up/down = wijzigen `@0D71A7` |
| P1124 | после страницы B2 | NL | Czas 1 `@0DC456` |
| P1125 | после страницы B2 | PL | Tid 1 `@0E16F2` |
| P1126 | после страницы B2 | SV | up/down = alterar `@0E6A67` |
| P1127 | после страницы B2 | EN | For deactivation press 'OK' `@0B2DD3` |
| P1128 | после страницы B2 | DE | Mech. Fehler ČÜberhitzungČFalsc `@0BC5E4` |
| P1129 | после страницы B2 | IT | Heure 1 `@0C25DA` |
| P1130 | после страницы B2 | FR | OK = finalizar `@0C79B5` |
| P1131 | после страницы B2 | ES | Zaman 1 `@0CCCE6` |
| P1132 | после страницы B2 | TR | OK=пoдтвepдить `@0D1F30` |
| P1133 | после страницы B2 | RU | Tijd 1 `@0D71F2` |
| P1134 | после страницы B2 | NL | OK = zakończ `@0DC483` |
| P1135 | после страницы B2 | PL | OK=bekräfta `@0E171B` |
| P1136 | после страницы B2 | SV | up/down = alterar `@0E6ACF` |
| P1137 | после страницы B2 | EN | Interior Scan `@0B2E16` |
| P1138 | после страницы B2 | DE | CD ćLade CDćLese CDCD überprüfe `@0BC607` |
| P1139 | после страницы B2 | IT | up/down = Modifier `@0C25F0` |
| P1140 | после страницы B2 | FR | Hora 1 `@0C79EA` |
| P1141 | после страницы B2 | ES | up/down = Değiştir `@0CCCFC` |
| P1142 | после страницы B2 | TR | Bpeмя 1 `@0D1F66` |
| P1143 | после страницы B2 | RU | up/down = wijzigen `@0D7207` |
| P1144 | после страницы B2 | NL | Czas 1 `@0DC4B6` |
| P1145 | после страницы B2 | PL | Tid 1 `@0E174E` |
| P1146 | после страницы B2 | SV | OK = confirmar `@0E6AE8` |
| P1147 | после страницы B2 | EN | Interior Scan `@0B2E6A` |
| P1148 | после страницы B2 | DE | Keine CD  `@0BC639` |
| P1149 | после страницы B2 | IT | Heure 1 `@0C263E` |
| P1150 | после страницы B2 | FR | OK = finalizar `@0C7A19` |
| P1151 | после страницы B2 | ES | Zaman 1 `@0CCD4A` |
| P1152 | после страницы B2 | TR | OK=пoдтвepдить `@0D1F90` |
| P1153 | после страницы B2 | RU | Tijd 1 `@0D7252` |
| P1154 | после страницы B2 | NL | OK = zakończ `@0DC4E3` |
| P1155 | после страницы B2 | PL | OK=bekräfta `@0E1777` |
| P1156 | после страницы B2 | SV | OK = confirmar `@0E6B50` |
| P1157 | после страницы B2 | EN | Interior Scan activated `@0B2E7F` |
| P1158 | после страницы B2 | DE | ČOra e  `@0BD20D` |
| P1159 | после страницы B2 | IT | up/down = Modifier `@0C2654` |
| P1160 | после страницы B2 | FR | Hora 1 `@0C7A4E` |
| P1161 | после страницы B2 | ES | up/down = Değiştir `@0CCD60` |
| P1162 | после страницы B2 | TR | Bpeмя 1 `@0D1FC6` |
| P1163 | после страницы B2 | RU | up/down = wijzigen `@0D7267` |
| P1164 | после страницы B2 | NL | Czas 1 `@0DC516` |
| P1165 | после страницы B2 | PL | Tid 1 `@0E17AA` |
| P1166 | после страницы B2 | SV | up/down = alterar `@0E6B9F` |
| P1167 | после страницы B2 | EN | Reset trip odo `@0B2F10` |
| P1168 | после страницы B2 | DE | Orario 1 `@0BD26A` |
| P1169 | после страницы B2 | IT | Heure 1 `@0C26A2` |
| P1170 | после страницы B2 | FR | OK = finalizar `@0C7A7D` |
| P1171 | после страницы B2 | ES | Zaman 1 `@0CCDAE` |
| P1172 | после страницы B2 | TR | OK=пoдтвepдить `@0D1FF0` |
| P1173 | после страницы B2 | RU | Tijd 1 `@0D72B2` |
| P1174 | после страницы B2 | NL | OK = zakończ `@0DC543` |
| P1175 | после страницы B2 | PL | OK=bekräfta `@0E17D3` |
| P1176 | после страницы B2 | SV | OK = alterar `@0E6BE7` |
| P1177 | после страницы B2 | EN | Long OK =  `@0B2F38` |
| P1178 | после страницы B2 | DE | up/down = cambia `@0BD281` |
| P1179 | после страницы B2 | IT | up/down = Modifier `@0C26B8` |
| P1180 | после страницы B2 | FR | Hora 1 `@0C7AB2` |
| P1181 | после страницы B2 | ES | up/down = Değiştir `@0CCDC4` |
| P1182 | после страницы B2 | TR | Bpeмя 1 `@0D2026` |
| P1183 | после страницы B2 | RU | up/down = wijzigen `@0D72C7` |
| P1184 | после страницы B2 | NL | Czas 1 `@0DC576` |
| P1185 | после страницы B2 | PL | OK = ändra `@0E17FF` |
| P1186 | после страницы B2 | SV | up/down = alterar `@0E6C33` |
| P1187 | после страницы B2 | EN | Hold to reset `@0B2F7B` |
| P1188 | после страницы B2 | DE | Orario 1 `@0BD2CE` |
| P1189 | после страницы B2 | IT | OK = Modifier `@0C26FF` |
| P1190 | после страницы B2 | FR | OK = finalizar `@0C7AE1` |
| P1191 | после страницы B2 | ES | OK = Değiştir `@0CCE0B` |
| P1192 | после страницы B2 | TR | OK=пoдтвepдить `@0D2050` |
| P1193 | после страницы B2 | RU | OK=wijzig `@0D730B` |
| P1194 | после страницы B2 | NL | OK = zakończ `@0DC5A3` |
| P1195 | после страницы B2 | PL | upp/ner=ändra `@0E1842` |
| P1196 | после страницы B2 | SV | up/down = alterar `@0E6C9B` |
| P1197 | после страницы B2 | EN | Hold to reset `@0B2FE3` |
| P1198 | после страницы B2 | DE | OK = conferma `@0BD2FD` |
| P1199 | после страницы B2 | IT | OK = Confirmer `@0C2764` |
| P1200 | после страницы B2 | FR | Hora 2 `@0C7B42` |
| P1201 | после страницы B2 | ES | up/down = Değiştir `@0CCE54` |
| P1202 | после страницы B2 | TR | Bpeмя 2 `@0D20AE` |
| P1203 | после страницы B2 | RU | up/down = wijzigen `@0D734F` |
| P1204 | после страницы B2 | NL | Czas 2 `@0DC5FE` |
| P1205 | после страницы B2 | PL | Tid 2 `@0E188A` |
| P1206 | после страницы B2 | SV | up/down = alterar `@0E6D03` |
| P1207 | после страницы B2 | EN | Hold to reset `@0B304B` |
| P1208 | после страницы B2 | DE | up/down = cambia `@0BD349` |
| P1209 | после страницы B2 | IT | OK = Confirmer `@0C27CC` |
| P1210 | после страницы B2 | FR | OK = finalizar `@0C7B71` |
| P1211 | после страницы B2 | ES | Zaman 2 `@0CCEA2` |
| P1212 | после страницы B2 | TR | OK=пoдтвepдить `@0D20D8` |
| P1213 | после страницы B2 | RU | Tijd 2 `@0D739A` |
| P1214 | после страницы B2 | NL | OK = zakończ `@0DC62B` |
| P1215 | после страницы B2 | PL | OK=bekräfta `@0E18B3` |
| P1216 | после страницы B2 | SV | up/down = alterar `@0E6D6B` |
| P1217 | после страницы B2 | EN | Reset `@0B307F` |
| P1218 | после страницы B2 | DE | OK = conferma `@0BD361` |
| P1219 | после страницы B2 | IT | up/down = Modifier `@0C281A` |
| P1220 | после страницы B2 | FR | Hora 2 `@0C7BA6` |
| P1221 | после страницы B2 | ES | up/down = Değiştir `@0CCEB8` |
| P1222 | после страницы B2 | TR | Bpeмя 2 `@0D210E` |
| P1223 | после страницы B2 | RU | up/down = wijzigen `@0D73AF` |
| P1224 | после страницы B2 | NL | Czas 2 `@0DC65E` |
| P1225 | после страницы B2 | PL | Tid 2 `@0E18E6` |
| P1226 | после страницы B2 | SV | OK = confirmar `@0E6D84` |
| P1227 | после страницы B2 | EN | Hold to reset `@0B30DF` |
| P1228 | после страницы B2 | DE | up/down = cambia `@0BD3AD` |
| P1229 | после страницы B2 | IT | up/down = Modifier `@0C2882` |
| P1230 | после страницы B2 | FR | OK = finalizar `@0C7BD5` |
| P1231 | после страницы B2 | ES | Zaman 2 `@0CCF06` |
| P1232 | после страницы B2 | TR | OK=пoдтвepдить `@0D2138` |
| P1233 | после страницы B2 | RU | Tijd 2 `@0D73FA` |
| P1234 | после страницы B2 | NL | OK = zakończ `@0DC68B` |
| P1235 | после страницы B2 | PL | OK=bekräfta `@0E190F` |
| P1236 | после страницы B2 | SV | up/down = alterar `@0E6E19` |
| P1237 | после страницы B2 | EN | Hold to reset `@0B3113` |
| P1238 | после страницы B2 | DE | OK = conferma `@0BD3C5` |
| P1239 | после страницы B2 | IT | OK = Confirmer `@0C289C` |
| P1240 | после страницы B2 | FR | Hora 2 `@0C7C0A` |
| P1241 | после страницы B2 | ES | up/down = Değiştir `@0CCF1C` |
| P1242 | после страницы B2 | TR | Bpeмя 2 `@0D216E` |
| P1243 | после страницы B2 | RU | up/down = wijzigen `@0D740F` |
| P1244 | после страницы B2 | NL | Czas 2 `@0DC6BE` |
| P1245 | после страницы B2 | PL | Tid 2 `@0E1942` |
| P1246 | после страницы B2 | SV | OK = confirmar `@0E6E32` |
| P1247 | после страницы B2 | EN | Hold to reset `@0B317B` |
| P1248 | после страницы B2 | DE | Orario 2 `@0BD422` |
| P1249 | после страницы B2 | IT | up/down = Modifier `@0C2936` |
| P1250 | после страницы B2 | FR | OK = finalizar `@0C7C39` |
| P1251 | после страницы B2 | ES | Zaman 2 `@0CCF6A` |
| P1252 | после страницы B2 | TR | OK=пoдтвepдить `@0D2198` |
| P1253 | после страницы B2 | RU | Tijd 2 `@0D745A` |
| P1254 | после страницы B2 | NL | OK = zakończ `@0DC6EB` |
| P1255 | после страницы B2 | PL | OK=bekräfta `@0E196B` |
| P1256 | после страницы B2 | SV | up/down = alterar `@0E6E79` |
| P1257 | после страницы B2 | EN | Reset `@0B31AF` |
| P1258 | после страницы B2 | DE | up/down = cambia `@0BD439` |
| P1259 | после страницы B2 | IT | OK = Confirmer `@0C2950` |
| P1260 | после страницы B2 | FR | Hora 2 `@0C7C6E` |
| P1261 | после страницы B2 | ES | up/down = Değiştir `@0CCF80` |
| P1262 | после страницы B2 | TR | Bpeмя 2 `@0D21CE` |
| P1263 | после страницы B2 | RU | up/down = wijzigen `@0D746F` |
| P1264 | после страницы B2 | NL | Czas 2 `@0DC71E` |
| P1265 | после страницы B2 | PL | ČTid & datu `@0E19E9` |
| P1266 | после страницы B2 | SV | OK = confirmar `@0E6E92` |
| P1267 | после страницы B2 | EN | mpg  `@0B3221` |
| P1268 | после страницы B2 | DE | Orario 2 `@0BD486` |
| P1269 | после страницы B2 | IT | up/down = Modifier `@0C299A` |
| P1270 | после страницы B2 | FR | OK = finalizar `@0C7C9D` |
| P1271 | после страницы B2 | ES | up/down = Değiştir `@0CD02C` |
| P1272 | после страницы B2 | TR | OK=пoдтвepдить `@0D21F8` |
| P1273 | после страницы B2 | RU | ĎTijd & dat `@0D7505` |
| P1274 | после страницы B2 | NL | OK = zakończ `@0DC74B` |
| P1275 | после страницы B2 | PL | OK=bekräfta `@0E1A12` |
| P1276 | после страницы B2 | SV | up/down = alterar `@0E6ED9` |
| P1277 | после страницы B2 | EN | ćTime 1 `@0B3631` |
| P1278 | после страницы B2 | DE | OK = conferma `@0BD4B5` |
| P1279 | после страницы B2 | IT | ĎHeure & da `@0C29E9` |
| P1280 | после страницы B2 | FR | Arriba/abajo=camb. `@0C7D32` |
| P1281 | после страницы B2 | ES | up/down = Değiştir `@0CD08C` |
| P1282 | после страницы B2 | TR | ввepx/вн=Изм `@0D228E` |
| P1283 | после страницы B2 | RU | OK=bevestig `@0D7534` |
| P1284 | после страницы B2 | NL | up/down = zmiana `@0DC7E4` |
| P1285 | после страницы B2 | PL | upp/ner=ändra `@0E1A59` |
| P1286 | после страницы B2 | SV | ČHora e Dat `@0E6F25` |
| P1287 | после страницы B2 | EN | ćTime 2 `@0B3651` |
| P1288 | после страницы B2 | DE | Orario 2 `@0BD4EA` |
| P1289 | после страницы B2 | IT | up/down = Modifier `@0C29FE` |
| P1290 | после страницы B2 | FR | OK = finalizar `@0C7D4C` |
| P1291 | после страницы B2 | ES | OK = Onayla `@0CD0A6` |
| P1292 | после страницы B2 | TR | OK=пoдтвepдить `@0D22A2` |
| P1293 | после страницы B2 | RU | ĎTijd & dat `@0D7565` |
| P1294 | после страницы B2 | NL | OK = zakończ `@0DC7FC` |
| P1295 | после страницы B2 | PL | OK=bekräfta `@0E1A6E` |
| P1296 | после страницы B2 | SV | up/down = alterar `@0E6F39` |
| P1297 | после страницы B2 | EN | ČTime & `@0B3671` |
| P1298 | после страницы B2 | DE | up/down = cambia `@0BD501` |
| P1299 | после страницы B2 | IT | OK = Confirmer `@0C2A18` |
| P1300 | после страницы B2 | FR | ĎHora y fec `@0C7D81` |
| P1301 | после страницы B2 | ES | up/down = Değiştir `@0CD0EC` |
| P1302 | после страницы B2 | TR | ĎДaтa и вpe `@0D22D5` |
| P1303 | после страницы B2 | RU | up/down = wijzigen `@0D757A` |
| P1304 | после страницы B2 | NL | ĐGodzina i  `@0DC82D` |
| P1305 | после страницы B2 | PL | ČTid & datu `@0E1AA1` |
| P1306 | после страницы B2 | SV | OK = confirmar `@0E6F52` |
| P1307 | после страницы B2 | EN | Time 1 `@0B36CE` |
| P1308 | после страницы B2 | DE | Orario 2 `@0BD54E` |
| P1309 | после страницы B2 | IT | up/down = Modifier `@0C2A62` |
| P1310 | после страницы B2 | FR | OK = finalizar `@0C7DB0` |
| P1311 | после страницы B2 | ES | up/down = Değiştir `@0CD14C` |
| P1312 | после страницы B2 | TR | OK=пoдтвepдить `@0D22FE` |
| P1313 | после страницы B2 | RU | ĎTijd & dat `@0D75C5` |
| P1314 | после страницы B2 | NL | OK = zakończ `@0DC85C` |
| P1315 | после страницы B2 | PL | OK=bekräfta `@0E1ACA` |
| P1316 | после страницы B2 | SV | up/down = alterar `@0E6F99` |
| P1317 | после страницы B2 | EN | OK = Confirm `@0B36FB` |
| P1318 | после страницы B2 | DE | OK = conferma `@0BD57D` |
| P1319 | после страницы B2 | IT | ĎHeure & da `@0C2AB1` |
| P1320 | после страницы B2 | FR | Arriba/abajo=camb. `@0C7DFA` |
| P1321 | после страницы B2 | ES | up/down = Değiştir `@0CD1AC` |
| P1322 | после страницы B2 | TR | ввepx/вн=Изм `@0D2346` |
| P1323 | после страницы B2 | RU | OK=bevestig `@0D75F4` |
| P1324 | после страницы B2 | NL | up/down = zmiana `@0DC8A4` |
| P1325 | после страницы B2 | PL | upp/ner=ändra `@0E1B11` |
| P1326 | после страницы B2 | SV | ČHora e Dat `@0E6FE5` |
| P1327 | после страницы B2 | EN | Time 1 `@0B372E` |
| P1328 | после страницы B2 | DE | up/down = cambia `@0BD610` |
| P1329 | после страницы B2 | IT | up/down = Modifier `@0C2AC6` |
| P1330 | после страницы B2 | FR | OK = finalizar `@0C7E14` |
| P1331 | после страницы B2 | ES | OK = Onayla `@0CD1C6` |
| P1332 | после страницы B2 | TR | OK=пoдтвepдить `@0D235A` |
| P1333 | после страницы B2 | RU | ĎTijd & dat `@0D7625` |
| P1334 | после страницы B2 | NL | OK = zakończ `@0DC8BC` |
| P1335 | после страницы B2 | PL | OK=bekräfta `@0E1B26` |
| P1336 | после страницы B2 | SV | up/down = alterar `@0E6FF9` |
| P1337 | после страницы B2 | EN | up/down = Change `@0B3743` |
| P1338 | после страницы B2 | DE | OK = conferma `@0BD628` |
| P1339 | после страницы B2 | IT | OK = Confirmer `@0C2AE0` |
| P1340 | после страницы B2 | FR | ĎHora y fec `@0C7E49` |
| P1341 | после страницы B2 | ES | up/down = Değiştir `@0CD20C` |
| P1342 | после страницы B2 | TR | ĎДaтa и вpe `@0D238D` |
| P1343 | после страницы B2 | RU | up/down = wijzigen `@0D763A` |
| P1344 | после страницы B2 | NL | ĐGodzina i  `@0DC8ED` |
| P1345 | после страницы B2 | PL | ČTid & datu `@0E1B59` |
| P1346 | после страницы B2 | SV | OK = confirmar `@0E7012` |
| P1347 | после страницы B2 | EN | Time 1 `@0B378E` |
| P1348 | после страницы B2 | DE | OK = conferma `@0BD688` |
| P1349 | после страницы B2 | IT | up/down = Modifier `@0C2B2A` |
| P1350 | после страницы B2 | FR | OK = finalizar `@0C7E78` |
| P1351 | после страницы B2 | ES | up/down = Değiştir `@0CD26C` |
| P1352 | после страницы B2 | TR | OK=пoдтвepдить `@0D23B6` |
| P1353 | после страницы B2 | RU | ĎTijd & dat `@0D7685` |
| P1354 | после страницы B2 | NL | OK = zakończ `@0DC91C` |
| P1355 | после страницы B2 | PL | OK=bekräfta `@0E1B82` |
| P1356 | после страницы B2 | SV | up/down = alterar `@0E7059` |
| P1357 | после страницы B2 | EN | OK = Confirm `@0B37BB` |
| P1358 | после страницы B2 | DE | OK = conferma `@0BD6E8` |
| P1359 | после страницы B2 | IT | ĎHeure & da `@0C2B79` |
| P1360 | после страницы B2 | FR | Arriba/abajo=camb. `@0C7EC2` |
| P1361 | после страницы B2 | ES | up/down = Değiştir `@0CD2CC` |
| P1362 | после страницы B2 | TR | ввepx/вн=Изм `@0D23FE` |
| P1363 | после страницы B2 | RU | OK=bevestig `@0D76B4` |
| P1364 | после страницы B2 | NL | up/down = zmiana `@0DC964` |
| P1365 | после страницы B2 | PL | upp/ner=ändra `@0E1BC9` |
| P1366 | после страницы B2 | SV | ČHora e Dat `@0E70A5` |
| P1367 | после страницы B2 | EN | Time 1 `@0B37EE` |
| P1368 | после страницы B2 | DE | up/down = cambia `@0BD730` |
| P1369 | после страницы B2 | IT | up/down = Modifier `@0C2B8E` |
| P1370 | после страницы B2 | FR | OK = finalizar `@0C7EDC` |
| P1371 | после страницы B2 | ES | OK = Onayla `@0CD2E6` |
| P1372 | после страницы B2 | TR | OK=пoдтвepдить `@0D2412` |
| P1373 | после страницы B2 | RU | ĎTijd & dat `@0D76E5` |
| P1374 | после страницы B2 | NL | OK = zakończ `@0DC97C` |
| P1375 | после страницы B2 | PL | OK=bekräfta `@0E1BDE` |
| P1376 | после страницы B2 | SV | up/down = alterar `@0E70B9` |
| P1377 | после страницы B2 | EN | up/down = Change `@0B3803` |
| P1378 | после страницы B2 | DE | OK = conferma `@0BD748` |
| P1379 | после страницы B2 | IT | OK = Confirmer `@0C2BA8` |
| P1380 | после страницы B2 | FR | ĎHora y fec `@0C7F11` |
| P1381 | после страницы B2 | ES | up/down = Değiştir `@0CD32C` |
| P1382 | после страницы B2 | TR | ĎДaтa и вpe `@0D2445` |
| P1383 | после страницы B2 | RU | up/down = wijzigen `@0D76FA` |
| P1384 | после страницы B2 | NL | ĐGodzina i  `@0DC9AD` |
| P1385 | после страницы B2 | PL | ČTid & datu `@0E1C11` |
| P1386 | после страницы B2 | SV | OK = confirmar `@0E70D2` |
| P1387 | после страницы B2 | EN | OK = Change `@0B3847` |
| P1388 | после страницы B2 | DE | OK = conferma `@0BD7A8` |
| P1389 | после страницы B2 | IT | up/down = Modifier `@0C2BF2` |
| P1390 | после страницы B2 | FR | OK = finalizar `@0C7F40` |
| P1391 | после страницы B2 | ES | up/down = Değiştir `@0CD38C` |
| P1392 | после страницы B2 | TR | OK=пoдтвepдить `@0D246E` |
| P1393 | после страницы B2 | RU | ĎTijd & dat `@0D7745` |
| P1394 | после страницы B2 | NL | OK = zakończ `@0DC9DC` |
| P1395 | после страницы B2 | PL | OK=bekräfta `@0E1C3A` |
| P1396 | после страницы B2 | SV | up/down = alterar `@0E7119` |
| P1397 | после страницы B2 | EN | up/down = Change `@0B388B` |
| P1398 | после страницы B2 | DE | OK = conferma `@0BD808` |
| P1399 | после страницы B2 | IT | ĎHeure & da `@0C2C41` |
| P1400 | после страницы B2 | FR | Arriba/abajo=camb. `@0C7F8A` |
| P1401 | после страницы B2 | ES | up/down = Değiştir `@0CD3EC` |
| P1402 | после страницы B2 | TR | ввepx/вн=Изм `@0D24B6` |
| P1403 | после страницы B2 | RU | OK=bevestig `@0D7774` |
| P1404 | после страницы B2 | NL | up/down = zmiana `@0DCA24` |
| P1405 | после страницы B2 | PL | upp/ner=ändra `@0E1C81` |
| P1406 | после страницы B2 | SV | ČHora e Dat `@0E7165` |
| P1407 | после страницы B2 | EN | OK = Confirm `@0B38A3` |
| P1408 | после страницы B2 | DE | up/down = cambia `@0BD850` |
| P1409 | после страницы B2 | IT | up/down = Modifier `@0C2C56` |
| P1410 | после страницы B2 | FR | OK = finalizar `@0C7FA4` |
| P1411 | после страницы B2 | ES | OK = Onayla `@0CD406` |
| P1412 | после страницы B2 | TR | OK=пoдтвepдить `@0D24CA` |
| P1413 | после страницы B2 | RU | ĎTijd & dat `@0D77A5` |
| P1414 | после страницы B2 | NL | OK = zakończ `@0DCA3C` |
| P1415 | после страницы B2 | PL | OK=bekräfta `@0E1C96` |
| P1416 | после страницы B2 | SV | up/down = alterar `@0E7179` |
| P1417 | после страницы B2 | EN | OK = Confirm `@0B3903` |
| P1418 | после страницы B2 | DE | OK = conferma `@0BD8C8` |
| P1419 | после страницы B2 | IT | up/down = Modifier `@0C2CBA` |
| P1420 | после страницы B2 | FR | OK = finalizar `@0C8008` |
| P1421 | после страницы B2 | TR | OK=пoдтвepдить `@0D2526` |
| P1422 | после страницы B2 | RU | ĎTijd & dat `@0D7805` |
| P1423 | после страницы B2 | NL | OK = zakończ `@0DCA9C` |
| P1424 | после страницы B2 | PL | OK=bekräfta `@0E1CF2` |
| P1425 | после страницы B2 | SV | up/down = alterar `@0E71D9` |
| P1426 | после страницы B2 | EN | OK = Confirm `@0B3963` |
| P1427 | после страницы B2 | DE | up/down = cambia `@0BD970` |
| P1428 | после страницы B2 | IT | up/down = Modifier `@0C2D1E` |
| P1429 | после страницы B2 | FR | OK = finalizar `@0C806C` |
| P1430 | после страницы B2 | TR | OK=пoдтвepдить `@0D2582` |
| P1431 | после страницы B2 | RU | ĎTijd & dat `@0D7865` |
| P1432 | после страницы B2 | NL | OK = zakończ `@0DCAFC` |
| P1433 | после страницы B2 | PL | OK=bekräfta `@0E1D4E` |
| P1434 | после страницы B2 | EN | OK = Confirm `@0B39C3` |
| P1435 | после страницы B2 | DE | OK = conferma `@0BD9E8` |
| P1436 | после страницы B2 | IT | TMC `@0C2D53` |
| P1437 | после страницы B2 | FR | OK = finalizar `@0C80D0` |
| P1438 | после страницы B2 | TR | OK=пoдтвepдить `@0D25DE` |
| P1439 | после страницы B2 | RU | ĎTijd & dat `@0D78C5` |
| P1440 | после страницы B2 | NL | OK = zakończ `@0DCB5C` |
| P1441 | после страницы B2 | PL | OK=bekräfta `@0E1DAA` |
| P1442 | после страницы B2 | EN | OK = Confirm `@0B3A6D` |
| P1443 | после страницы B2 | FR | OK = finalizar `@0C8134` |
| P1444 | после страницы B2 | TR | OK=пoдтвepдить `@0D263A` |
| P1445 | после страницы B2 | RU | Nav.  `@0D7905` |
| P1446 | после страницы B2 | NL | OK = zakończ `@0DCBBC` |
| P1447 | хвост португальского блока | PT | mpg `@0E9354` |
| P1448 | хвост португальского блока | PT | Volume de som `@0E937F` |
| P1449 | хвост португальского блока | PT | Vol. de som TA `@0E93AB` |
| P1450 | хвост португальского блока | PT | Vol.som telef. `@0E93D7` |
| P1451 | хвост португальского блока | PT | Vol.som naveg. `@0E9403` |
| P1452 | хвост португальского блока | PT | Vol. de voz `@0E942F` |
| P1453 | хвост португальского блока | PT | Sem som `@0E9457` |
| P1454 | хвост португальского блока | PT | Volume de som `@0E947B` |
| P1455 | хвост португальского блока | PT | Vol. de som TA `@0E94AF` |
| P1456 | хвост португальского блока | PT | Vol.som telef. `@0E94E3` |
| P1457 | хвост португальского блока | PT | Vol.som naveg. `@0E9517` |
| P1458 | хвост португальского блока | PT | Vol. de voz `@0E954B` |
| P1459 | хвост португальского блока | PT | Sem som `@0E957B` |
| P1460 | хвост португальского блока | PT | Zoek... `@0F5715` |
| P1461 | хвост португальского блока | PT | Recherche `@0F5BD1` |
| P1462 | хвост португальского блока | PT | MHz `@0F5BFD` |
| P1463 | хвост португальского блока | PT | Seek... `@0F6091` |
| P1464 | хвост португальского блока | PT | Cerca...  `@0F654D` |
| P1465 | хвост португальского блока | PT | KHz `@0F6579` |
| P1466 | хвост португальского блока | PT | MHz `@0F657D` |
| P1467 | хвост португальского блока | PT | Szuka...  `@0F6A11` |
| P1468 | хвост португальского блока | PT | MHz `@0F6A3F` |
| P1469 | хвост португальского блока | PT | procura...  `@0F6ED5` |
| P1470 | хвост португальского блока | PT | MHz `@0F6F03` |
| P1471 | хвост португальского блока | PT | Пoиcк...  `@0F7399` |
| P1472 | хвост португальского блока | PT | MHz `@0F73C5` |
| P1473 | хвост португальского блока | PT | Busca...  `@0F7859` |
| P1474 | хвост португальского блока | PT | MHz `@0F7887` |
| P1475 | хвост португальского блока | PT | Sök...  `@0F7D1D` |
| P1476 | хвост португальского блока | PT | MHz `@0F7D49` |
| P1477 | хвост португальского блока | PT | Ara...  `@0F81DD` |
| P1478 | хвост португальского блока | PT | Speed  `@10A294` |
| P1479 | хвост португальского блока | PT | Standby  `@10A2AA` |
| P1480 | хвост португальского блока | PT | Speed  `@10A2D4` |
| P1481 | хвост португальского блока | PT | Speed  `@10A304` |
| P1482 | хвост португальского блока | PT | ĚGeschw `@10A334` |
| P1483 | хвост португальского блока | PT | Standby  `@10A34E` |
| P1484 | хвост португальского блока | PT | ĚGeschw `@10A378` |
| P1485 | хвост португальского блока | PT | ĚGeschw `@10A3AC` |
| P1486 | хвост португальского блока | PT | ĜLimita `@10A3E0` |
| P1487 | хвост португальского блока | PT | Standby  `@10A3FC` |
| P1488 | хвост португальского блока | PT | ĜLimita `@10A424` |
| P1489 | хвост португальского блока | PT | ĜLimita `@10A45C` |
| P1490 | хвост португальского блока | PT | ĚLimite `@10A494` |
| P1491 | хвост португальского блока | PT | Standby  `@10A4AE` |
| P1492 | хвост португальского блока | PT | ĚLimite `@10A4D8` |
| P1493 | хвост португальского блока | PT | ĚLimite `@10A50C` |
| P1494 | хвост португальского блока | PT | ĜLimita `@10A540` |
| P1495 | хвост португальского блока | PT | Standby  `@10A55C` |
| P1496 | хвост португальского блока | PT | ĜLimita `@10A584` |
| P1497 | хвост португальского блока | PT | ĜLimita `@10A5BC` |
| P1498 | хвост португальского блока | PT | ĘHız sı `@10A5F4` |
| P1499 | хвост португальского блока | PT | Standby  `@10A60C` |
| P1500 | хвост португальского блока | PT | ĘHız sı `@10A634` |
| P1501 | хвост португальского блока | PT | ĘHız sı `@10A668` |
| P1502 | хвост португальского блока | PT | ĚOгpaни `@10A69C` |
| P1503 | хвост португальского блока | PT | Жд.peж `@10A6B6` |
| P1504 | хвост португальского блока | PT | ĚOгpaни `@10A6DC` |
| P1505 | хвост португальского блока | PT | ĚOгpaни `@10A710` |
| P1506 | хвост португальского блока | PT | ĘSnelh. `@10A744` |
| P1507 | хвост португальского блока | PT | Standby  `@10A75C` |
| P1508 | хвост португальского блока | PT | ĘSnelh. `@10A784` |
| P1509 | хвост португальского блока | PT | ĘSnelh. `@10A7B8` |
| P1510 | хвост португальского блока | PT | ĚOgrani `@10A7EC` |
| P1511 | хвост португальского блока | PT | Standby  `@10A806` |
| P1512 | хвост португальского блока | PT | ĚOgrani `@10A830` |
| P1513 | хвост португальского блока | PT | ĚOgrani `@10A864` |
| P1514 | хвост португальского блока | PT | Hastig `@10A898` |
| P1515 | хвост португальского блока | PT | Standby  `@10A8AE` |
| P1516 | хвост португальского блока | PT | Hastig `@10A8D8` |
| P1517 | хвост португальского блока | PT | Hastig `@10A908` |
| P1518 | хвост португальского блока | PT | ĘLimita `@10A938` |
| P1519 | хвост португальского блока | PT | Standby  `@10A950` |
| P1520 | хвост португальского блока | PT | ĘLimita `@10A978` |
| P1521 | хвост португальского блока | PT | ĘLimita `@10A9AC` |

## Страницы AUX / USB / Bluetooth / SD / iPod — по языкам (хвост португальского блока: порядок языков в файле — EN NL FR DE IT PL PT RU ES SV TR) (127)

| Заголовок | EN | DE | IT | FR | ES | TR | RU | NL | PL | SV | PT |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| AUX - USB | Loading Data `@0F86CE` | Lade Daten `@0F90FA` | Loading Data `@0F945E` | Chargem. données `@0F8D86` | Cargando datos `@0FA1FA` | Yükleme verileri `@0FA8BE` | 3агаузка данных  `@0F9E96` | Laden gegevens `@0F8A22` | Wczyt. danych  `@0F97C6` | Laddar data  `@0FA56A` | A carreg. dados  `@0F9B26` |
| AUX - USB | Read error `@0F8712` | Lesefehler `@0F913E` | Errre lettura  `@0F94A2` | Erreur de lecture `@0F8DCE` | Error al leer  `@0FA242` | Okuma hatası `@0FA906` | Ошибка чтения  `@0F9EDE` | Leesfout `@0F8A6A` |  | Läsningsfel  `@0FA5AE` | Erro de leitura  `@0F9B6E` |
| AUX - USB |  |  |  |  |  |  |  |  |  |  |  |
| AUX - USB | Check CD `@0F8786` | Check CD `@0F91B2` | Check CD `@0F951A` | Check CD `@0F8E4A` | Check CD `@0FA2BA` | Check CD `@0FA97A` | Check CD `@0F9F56` | Check CD `@0F8ADA` | Check CD `@0F9886` | Check CD `@0FA622` | Check CD `@0F9BE6` |
| AUX - USB | Seeking... `@0F87C6` | Seeking... `@0F91F2` | Cerca... `@0F955A` | Recherche... `@0F8E8A` | Buscando...  `@0FA2FA` | Arıyor...  `@0FA9BA` | Поиск... `@0F9F96` | Zoeken...  `@0F8B1A` | Wyszukiwanie...  `@0F98C6` | Söker... `@0FA662` | à procura... `@0F9C26` |
| AUX - USB | Scan `@0F880A` | Scan `@0F9236` | Scansione  `@0F959A` | Balayage `@0F8ECE` | Explorar `@0FA33E` | Tara `@0FA9FE` | Поиск  `@0F9FD6` | Scan `@0F8B5E` | Skanowanie `@0F990E` | Skanna `@0FA6A2` | Procurar `@0F9C6A` |
| AUX - USB | Disconnected `@0F8846` | Getrennt `@0F9272` | Disconnesso  `@0F95DE` | Déconnecté `@0F8F0E` | Desconectado `@0FA37E` | Bağlı değil  `@0FAA3A` | Разъединен `@0FA016` | Niet aangesloten `@0F8B9A` |  | Frånkopplad  `@0FA6E2` | Desconect  `@0F9CAA` |
| AUX - USB | Initialising...  `@0F888A` | Initialisiere... `@0F92B2` | Inizializzazione...  `@0F9622` | Etablissement de la  `@0F8F52` | Inicializada `@0FA3C2` | Bağlantıyı `@0FAA7E` | Инициализация  `@0FA05A` | Initialiseren  `@0F8BE2` | Inicjalizacja  `@0F9996` | Initiering `@0FA726` | A inicializar  `@0F9CEE` |
| AUX - USB | Blocked  `@0F88D2` | Blockiert  `@0F92FA` | Bloccato `@0F966E` | Bloqué `@0F8F9E` | Bloqueado  `@0FA406` | Engellendi `@0FAAC2` | Блокиаован `@0FA0A2` | Geblokk. `@0F8C2A` | Zablokowany  `@0F99DE` | Blockerad  `@0FA76A` | Bloqueado  `@0F9D36` |
| AUX - USB | No files `@0F8912` | Keine Dateien  `@0F933E` | Assenza dati `@0F96AE` | Aucune données `@0F8FDE` | No hay archivos  `@0FA44A` | Cihazda dosya  `@0FAB06` | Нет файлов `@0FA0E6` | Geen bestanden `@0F8C6A` | Brak `@0F9A22` | Inga filer `@0FA7AE` | Nao existem  `@0F9D7A` |
| AUX - USB | No tracks  `@0F8952` | Keine Titel  `@0F9386` | Assenza tracce `@0F96F2` | Aucun titre  `@0F9026` | No hay pistas  `@0FA492` | Cihazda hic bir  `@0FAB4E` | Нет дорожек  `@0FA12A` | Geen nummers `@0F8CB2` | Brak `@0F9A5E` | Inga spaar `@0FA7F2` | Nao existem faixas `@0F9DBE` |
| AUX - USB | Not supported  `@0F8996` | Nicht unterstützt  `@0F93CA` | Non supp.  `@0F973A` | Non accepté  `@0F906A` | No soportado `@0FA4DA` | Desteklenmedi  `@0FAB96` | He поддерж.  `@0FA16E` | Niet onderst.  `@0F8CF6` | Nieobsługiw. `@0F9A9A` | Stöds inte `@0FA836` | Funç. desc.  `@0F9E0A` |
| AUX - USB | Invalid file `@0F89DE` | Ungültige Datei  `@0F9416` | File non valido  `@0F977E` | Fichier non valable  `@0F90AE` | Archivo no válido  `@0FA51E` | Geçersiz dosya `@0FABDE` | Неверный файл  `@0FA1B2` | Ongeldig bestand `@0F8D3E` | Nieczytelny plik `@0F9ADE` | Ogiltig fil  `@0FA87A` | Form. Incorrecto `@0F9E4E` |
| USB | No files `@0FADE8` | Keine Dateien  `@0FB640` | Assenza dati `@0FB914` | Aucune données `@0FB370` | No hay archivos  `@0FC42C` | Cihazda dosya  `@0FC9B2` | Нет файлов `@0FC168` | Geen bestanden `@0FB0A8` | Brak `@0FBBDC` | Inga filer `@0FC6F0` | Nao existem  `@0FBE9C` |
| USB | No tracks  `@0FAE24` | Keine Titel  `@0FB680` | Assenza tracce `@0FB954` | Aucun titre  `@0FB3B0` | No hay pistas  `@0FC470` | Cihazda hic bir  `@0FC9FA` | Нет доаожек  `@0FC1A4` | Geen nummers `@0FB0E8` | Brak `@0FBC14` | Inga spaar `@0FC72C` | Nao existem faixas `@0FBEDC` |
| USB | Not supported  `@0FAE60` | Nicht unterstützt  `@0FB6C0` | Non supp.  `@0FB994` | Non accepté  `@0FB3F0` | No soportado `@0FC4B0` | Desteklenmedi  `@0FCA42` | He поддерж.  `@0FC1E4` | Niet onderst.  `@0FB128` | Nieobsługiw. `@0FBC4C` | Stöds inte `@0FC768` | Funç. desc.  `@0FBF20` |
| USB | Invalid file `@0FAEA0` | Ungültige Datei  `@0FB704` | File non valido  `@0FB9D0` | Fichier non valable  `@0FB430` | Archivo no válido  `@0FC4F0` | Geçersiz dosya `@0FCA8A` | Невеаный файл  `@0FC224` | Ongeldig bestand `@0FB168` | Nieczytelny plik `@0FBC8C` | Ogiltig fil  `@0FC7A4` | Form. Incorrecto `@0FBF60` |
| USB | Check CD `@0FAC20` | Check CD `@0FB478` | Check CD `@0FB748` | Check CD `@0FB1AC` | Check CD `@0FC264` | Check CD `@0FC7E4` | Check CD `@0FBFA4` | Check CD `@0FAEE0` | Check CD `@0FBA14` | Check CD `@0FC534` | Check CD `@0FBCD0` |
| USB | Seek...  `@0FAC5C` | Seek...  `@0FB4B4` | Cerca... `@0FB784` | Recherche  `@0FB1E8` | Busca... `@0FC2A0` | Ara... `@0FC820` | Поиск... `@0FBFE0` | Zoek...  `@0FAF1C` | Szuka... `@0FBA50` | Sök... `@0FC570` | procura... `@0FBD0C` |
| USB | Scan `@0FAC98` | Scan `@0FB4F0` | Scansione  `@0FB7C0` | Balayage `@0FB224` | Explorar `@0FC2DC` | Tara `@0FC858` | Поиск  `@0FC01C` | Scan `@0FAF58` | Skanow.  `@0FBA8C` | Skanna `@0FC5A8` | Procurar `@0FBD48` |
| USB |  |  |  |  |  |  |  |  |  |  |  |
| USB | Disconn. `@0FACF8` | Getrennt `@0FB550` | Disconn. `@0FB824` | Déconn.  `@0FB288` | Desconect. `@0FC340` | Bağlı değil  `@0FC8B8` | Разъедин.  `@0FC07C` | N. aangesl.  `@0FAFB8` | Rozł.  `@0FBAF0` | Frånk. `@0FC608` | Desconect  `@0FBDAC` |
| USB | Initialising.. `@0FAD34` | Initialisiere  `@0FB58C` | Inizializzaz.  `@0FB860` | Initialise `@0FB2C4` | Inicializ. `@0FC37C` | Başlatılıyor.  `@0FC8F8` | Инициал. `@0FC0B8` | Initialis. `@0FAFF8` | Inicjal. `@0FBB28` | Init...  `@0FC640` | A inicializar  `@0FBDE8` |
| USB | Blocked  `@0FAD74` | Blockiert  `@0FB5CC` | Bloccato `@0FB8A0` | Bloqué `@0FB300` | Bloqueado  `@0FC3B8` | Engellendi `@0FC938` | Блокиаован `@0FC0F4` | Geblokk. `@0FB034` | Zablokowany  `@0FBB64` | Blockerad  `@0FC67C` | Bloqueado  `@0FBE28` |
| USB | Error  `@0FADB0` | Fehler `@0FB608` | Errore `@0FB8DC` | Erreur `@0FB338` | Error  `@0FC3F4` | Hata `@0FC974` | Ошибка `@0FC130` | Fout `@0FB070` |  | Fel  `@0FC6B8` | Erro `@0FBE64` |
| AUX - BT Audio | Read error  `@0FCAD7` | Lesefehler  `@0FD88B` | Errre lettura `@0FDD0B` | Erreur de lecture `@0FD3EF` | Error al leer `@0FEF63` | Okuma hatası  `@0FF87F` | Ошибка чтения `@0FEAD3` | Leesfout  `@0FCF63` |  | Läsn.fel  `@0FF3F7` | Erro de leitura `@0FE63F` |
| AUX - BT Audio | Searching...  `@0FCB1F` | Suche...  `@0FD8D3` | Ricerca...  `@0FDD57` | Recherche...  `@0FD43F` | Buscando... `@0FEFAF` | Arıyor... `@0FF8CB` | Поиск...  `@0FEB1F` | Zoekt...  `@0FCFAB` | Szukanie... `@0FE1F3` | Söker...  `@0FF43F` | Buscando..  `@0FE68B` |
| AUX - BT Audio | Unsupported device  `@0FCB6B` | Nicht unterstützt `@0FD91B` | Dispos.non support. `@0FDD9F` | Appareil refusé `@0FD48B` | Dispst. no reconoc. `@0FEFF7` | Cih. Desteklenm `@0FF913` | Плеер не поддерж. `@0FEB67` | App. n. onderst. `@0FCFF4` |  | Enheten stöds ej  `@0FF487` | Aparelho s/ suport  `@0FE6D3` |
| AUX - BT Audio | Unable to play  `@0FCBBB` | Abspielfehler `@0FD96B` | Riprod impossibile  `@0FDDEF` | Lecteur impossible  `@0FD4D7` | No puede reprod.  `@0FF047` | Çalınamıyor `@0FF95F` | Проигр.невозможн. `@0FEBB7` | Afsp. n. mogelijk `@0FD043` | Odtw. niemoŻliwe  `@0FE28B` | Kan inte spela  `@0FF4D7` | Reprod. Impossível  `@0FE723` |
| AUX - BT Audio | Player unavailable  `@0FCC07` | Nicht verfügbar `@0FD9B7` | Lettore non disp  `@0FDE3F` | Lecteur non disp. `@0FD527` | Player no dispnbl.  `@0FF097` | Çalar yok `@0FF9A7` | Плеер недоступен  `@0FEC07` | Player n. beschikb. `@0FD093` | Odtw. niedostĖp.  `@0FE2DB` | Spelare ej tillgäng `@0FF523` | Leitor inacessível  `@0FE773` |
| AUX - BT Audio | No player connected `@0FCC57` | Nicht verbunden `@0FDA03` | Lettore non conn. `@0FDE8F` | Aucun lecteur racc. `@0FD577` | Player no conect. `@0FF0E7` | Bağlı çalar yok `@0FF9EF` | Плееа не подключ  `@0FEC57` | Player n. aangesl.  `@0FD0E3` | Brak podł. odtw.  `@0FE32B` | Ingen spelare ansl. `@0FF573` | Leitor desconect  `@0FE7C3` |
| AUX - BT Audio | No active player  `@0FCCA7` | Kein aktives Gerät  `@0FDA4F` | Nessun lett. attivo `@0FDEDF` | Aucun lecteur actif `@0FD5C7` | Player no activado  `@0FF137` | Çalar etk. değil  `@0FFA3B` | Плеер не активир. `@0FECA7` | Geen player actief  `@0FD133` | Brak aktyw. odtw. `@0FE37B` | Ingen spel. aktiv `@0FF5C3` | Leitor inactivo `@0FE813` |
| AUX - BT Audio | Check CD  `@0FCCF7` | Check CD  `@0FDA9F` | Check CD  `@0FDF2F` | Check CD  `@0FD617` | Check CD  `@0FF187` | Check CD  `@0FFA8B` | Check CD  `@0FECF7` | Check CD  `@0FD183` | Check CD  `@0FE3CB` | Check CD  `@0FF613` | Check CD  `@0FE85F` |
| AUX - BT Audio | Seeking...  `@0FCD3F` | Seeking...  `@0FDAE7` | Cerca...  `@0FDF77` | Recherche...  `@0FD65F` | Buscando... `@0FF1CF` | Arıyor... `@0FFAD3` | Поиск...  `@0FED3F` | Zoeken... `@0FD1CB` | Wyszukiwanie... `@0FE413` | Söker...  `@0FF65B` | à procura...  `@0FE8A7` |
| AUX - BT Audio | Scan  `@0FCD87` | Scan  `@0FDB2F` | Scansione `@0FDFBF` | Balayage  `@0FD6AB` | Explorar  `@0FF217` | Tara  `@0FFB1B` | Поиск `@0FED87` | Scan  `@0FD213` | Skanowanie  `@0FE45F` | Skanna  `@0FF6A3` | Procurar  `@0FE8F3` |
| AUX - BT Audio | Connect `@0FCDCB` | Connect `@0FDB73` | Connect `@0FE007` | Connect `@0FD6F3` | Connect `@0FF25F` | Connect `@0FFB5F` | Connect `@0FEDCB` | Connect `@0FD257` | Connect `@0FE4A7` | Connect `@0FF6E7` | Connect `@0FE93B` |
| AUX - BT Audio | Searching `@0FCE0F` | Suche...  `@0FDBB7` | Recherche...  `@0FE04B` | Buscando... `@0FD737` | Arıyor... `@0FF2A3` | Пoиcк...  `@0FFBA3` | Zoekt...  `@0FEE0F` | Zoekt...  `@0FD29B` | Söker...  `@0FE4EB` | Buscando..  `@0FF72B` | Buscando..  `@0FE97F` |
| AUX - BT Audio | Searching `@0FCE57` | Suche...  `@0FDBFF` | Recherche...  `@0FE097` | Buscando... `@0FD77F` | Arıyor... `@0FF2EB` | Пoиcк...  `@0FFBEB` | Zoekt...  `@0FEE57` | Zoekt...  `@0FD2E3` | Söker...  `@0FE533` | Buscando..  `@0FF773` | Buscando..  `@0FE9C7` |
| AUX - BT Audio | Disconnecting `@0FCE9F` | Disconnecting `@0FDC47` | Disconnecting `@0FE0E3` | Disconnecting `@0FD7C7` | Disconnecting `@0FF333` | Disconnecting `@0FFC33` | Disconnecting `@0FEE9F` | Disconnecting `@0FD32B` | Disconnecting `@0FE57B` | Disconnecting `@0FF7BB` | Disconnecting `@0FEA0F` |
| AUX - BT Audio | Remove  `@0FCEEB` | Remove  `@0FDC93` | Remove  `@0FE12F` | Remove  `@0FD813` | Remove  `@0FF37F` | Remove  `@0FFC7F` | Remove  `@0FEEEB` | Remove  `@0FD377` | Remove  `@0FE5C7` | Remove  `@0FF807` | Remove  `@0FEA5B` |
| AUX - BT Audio |  |  |  |  |  |  |  |  |  |  |  |
| BT Audio | No player connected `@1000C9` | Nicht verbunden `@100EA9` | Lettore non conn. `@101359` | Aucun lecteur racc. `@100A11` | Player no conect. `@1025F9` | Bağlı çalar yok `@102F29` | Плееа не подключ  `@10214D` | Player n. aangesl.  `@100561` | Brak podł. odtw.  `@101801` | Ingen spelare ansl. `@102A95` | Leitor desconect  `@101CB9` |
| BT Audio | Check CD  `@0FFCF1` | Check CD `@100AE2` | Check CD `@100F76` | Check CD `@10062A` | Check CD `@10221A` | Check CD `@102B62` | Check CD `@101D7E` | Check CD `@100192` | Check CD `@101426` | Check CD `@1026BE` | Check CD `@1018CA` |
| BT Audio | Seek... `@0FFD31` | Seek... `@100B21` | Cerca...  `@100FB5` | Recherche...  `@100669` | Busca...  `@102259` | Ara...  `@102BA1` | Поиск...  `@101DBD` | Zoek... `@1001D1` | Szuka...  `@101465` | Sök...  `@1026FD` | procura...  `@101909` |
| BT Audio | Scan  `@0FFD71` | Scan  `@100B61` | Scansione `@100FF5` | Balayage  `@1006AD` | Explorar  `@102299` | Tara  `@102BE1` | Поиск `@101DFD` | Scan  `@100211` | Skanow. `@1014A5` | Skanna  `@10273D` | Procurar  `@10194D` |
| BT Audio |  |  |  |  |  |  |  |  |  |  |  |
| BT Audio | Connect `@0FFDDD` | Connect `@100BCD` | Connect `@101065` | Connect `@10071D` | Connect `@102309` | Connect `@102C4D` | Connect `@101E69` | Connect `@10027D` | Connect `@101515` | Connect `@1027AD` | Connect `@1019BD` |
| BT Audio | Searching `@0FFE1D` | Suche...  `@100C0D` | Recherche...  `@1010A5` | Buscando... `@10075D` | Arıyor... `@102349` | Пoиcк...  `@102C8D` | Zoekt...  `@101EA9` | Zoekt...  `@1002BD` | Söker...  `@101555` | Buscando..  `@1027ED` | Buscando..  `@1019FD` |
| BT Audio | Disconnecting `@0FFE5D` | Suche...  `@100C4D` | Recherche...  `@1010E9` | Buscando... `@1007A1` | Arıyor... `@102389` | Пoиcк...  `@102CCD` | Zoekt...  `@101EE9` | Zoekt...  `@1002FD` | Söker...  `@101595` | Buscando..  `@102831` | Buscando..  `@101A41` |
| BT Audio | Disconn.  `@0FFEA1` | Disconnecting `@100C8D` | Disconnecting `@10112D` | Disconnecting `@1007E5` | Disconnecting `@1023C9` | Disconnecting `@102D0D` | Disconnecting `@101F29` | Disconnecting `@10033D` | Disconnecting `@1015D5` | Disconnecting `@102875` | Disconnecting `@101A85` |
| BT Audio | Init... `@0FFEE1` | Getrennt  `@100CD1` | Disconn.  `@101171` | Déconn. `@100829` | Desconect.  `@10240D` | Bağlı değil `@102D51` | Разъедин. `@101F6D` | N. aangesl. `@100381` | Rozł. `@101619` | Frånk.  `@1028B9` | Desconect `@101AC9` |
| BT Audio | Blocked `@0FFF21` | Blockiert `@100D11` | Bloccato  `@1011B1` | Bloqué  `@100869` | Bloqueado `@102451` | Engellendi  `@102D95` | Блокиаован  `@101FAD` | Geblokk.  `@1003C5` | Zablokowany `@101655` | Blockerad `@1028F9` | Bloqueado `@101B09` |
| BT Audio | Read error  `@0FFF61` |  | Errre lettura `@1011F1` | Erreur de lecture `@1008A9` | Error al leer `@102491` | Okuma hatası  `@102DD9` | Ошибка чтения `@101FF1` | Leesfout  `@100405` |  | Läsn.fel  `@102939` | Erro de leitura `@101B49` |
| BT Audio | Searching...  `@0FFFA5` | Suche...  `@100D95` | Ricerca...  `@101235` | Recherche...  `@1008F1` | Buscando... `@1024D5` | Arıyor... `@102E1D` | Поиск...  `@102035` | Zoekt...  `@100445` | Szukanie... `@1016E1` | Söker...  `@102979` | Buscando..  `@101B91` |
| BT Audio | Unsupported device  `@0FFFE9` | Nicht unterstützt `@100DD5` | Dispos.non support. `@101279` | Buscando... `@100935` | Dispst. no reconoc. `@102519` | Cih. Desteklenm `@102E5D` | Плееа не поддеаж. `@102075` | App. n. onderst.  `@100485` |  | Enheten stöds ej  `@1029B9` | Aparelho s/ suport  `@101BD5` |
| BT Audio | Unable to play  `@100035` | Abspielfehler `@100E1D` | Riprod impossibile  `@1012C5` | Lecteur impossible  `@100979` | No puede reprod.  `@102565` | Çalınamıyor `@102EA5` | Паоига.невозможн. `@1020BD` | Afsp. n. mogelijk `@1004CD` | Odtw. niemoŻliwe  `@101771` | Kan inte spela  `@102A01` | Reprod. Impossível  `@101C21` |
| BT Audio | Player unavailable  `@10007D` | Nicht verfügbar `@100E61` | Lettore non disp  `@101311` | Lecteur non disp.  `@1009C6` | Player no dispnbl.  `@1025AD` | Çalar yok `@102EE9` | Плеер недоступен  `@102105` | Player n. beschikb. `@100515` | Odtw. niedostĖp.  `@1017B9` | Spelare ej tillgäng `@102A49` | Leitor inacessível  `@101C6D` |
| BT Audio | No player `@100115` | Kein Gerät  `@100EF1` | Lett. ass.  `@1013A1` | Aucun lect. `@100A5D` | No player `@102641` | Çalar yok `@102F71` | Нет плеер.  `@102195` | No player `@1005AD` | Brak odtw.  `@101849` | Ingen spel. `@102AE1` | Leitor? `@101D01` |
| BT Audio | Error `@100155` | Fehler  `@100F35` | Errore  `@1013E5` | Erreur  `@100AA1` | Error `@102681` | Hata  `@102FB1` | Ошибка  `@1021D9` | Fout  `@1005ED` |  | Fel `@102B25` | Erro  `@101D41` |
| SD card | Check SD `@102FEC` | SD überprüfen  `@1038CC` | Verifica SD  `@103BC4` | Contrôler SD `@1035C0` | Comprobación de SD `@1047C8` | SD kontrol et  `@104DB4` | Проверить SD `@1044DC` | Controleren SD `@1032D0` | Sprawdzanie SD `@103EC4` | Kontrollera SD `@104AD0` | Controle o SD  `@1041D0` |
| SD card | Removed  `@10302C` | Entfernt `@103910` | Espulso  `@103C08` | Supprimé `@103604` | Retirar  `@104810` | Çıkarıldı  `@104DF8` | Изъята `@104520` | Verwijderd `@103314` | UsuniĖto `@103F08` | Raderad  `@104B14` | Cartão remov `@104214` |
| SD card | Initialising...  `@10306C` | Initialisiere... `@103950` | Inizializzazione...  `@103C48` | Initialisation...  `@103644` | Inicializando... `@104850` | Başlatılıyor...  `@104E38` | Инициализация... `@10455C` | Initialiseren  `@103354` | Inicjalizacja... `@103F48` | Initierar... `@104B54` | A inicializar  `@104258` |
| SD card | Not supported  `@1030B4` | Nicht unterstützt  `@103998` | Non support. `@103C94` | Non accepté  `@10368C` | No soportado `@104898` | Desteklenmedi  `@104E80` | He поддерж.  `@1045A4` | Niet onderst.  `@103398` | Nieobsługiw. `@103F90` | Stöds inte `@104B98` | Função desconhec `@10429C` |
| SD card | No files `@1030F8` | Keine Dateien  `@1039E0` | Assenza dati `@103CD8` | Aucunes données  `@1036D0` | No hay archivos  `@1048DC` | Dosya yok  `@104EC4` | Нет файлов `@1045E8` | Geen bestanden `@1033DC` | Brak plików  `@103FD4` | Inga filer `@104BD8` | Arquivo não existe `@1042E4` |
| SD card | Read error `@103138` | Lesefehler `@103A24` | Errore lettura `@103D1C` | Erreur de lecture  `@103718` | Error al leer  `@104924` | Okuma hatası `@104F04` | Ошибка чтения  `@104628` | Leesfout `@103420` |  | Läsningsfel  `@104C18` | Erro de leitura  `@10432C` |
| SD card | No tracks  `@103178` | Keine Titel  `@103A64` | Assenza tracce `@103D60` | Aucun titre  `@103760` | No hay pistas  `@104968` | Parça yok  `@104F48` | Нет дорожек  `@10466C` | Geen nummers `@103460` | Brak ścieŻek `@104064` | Inga spår  `@104C5C` | Nenhum título  `@104374` |
| SD card | Invalid file `@1031B8` | Ungültige Datei  `@103AA8` | File non valido  `@103DA4` | Fichier non valable  `@1037A4` | Archivo no válido  `@1049AC` | Geçersiz dosya `@104F88` | Неверный файл  `@1046B0` | Ongeldig bestand `@1034A4` | Nieczytelny plik `@1040A8` | Ogiltig fil  `@104C9C` | Form. Incorrecto `@1043B8` |
| SD card |  |  |  |  |  |  |  |  |  |  |  |
| SD card | Seeking... `@103228` | Seeking... `@103B1C` | Cerca... `@103E18` | Recherche... `@10381C` | Buscando...  `@104A20` | Arıyor...  `@104FF8` | Поиск... `@104720` | Zoeken...  `@103518` | Wyszukiwanie...  `@10411C` | Söker... `@104D0C` | à procura...   `@10442C` |
| SD card | Scan `@103268` | Scan `@103B5C` | Scansione  `@103E58` | Balayage `@103860` | Explorar `@104A64` | Tara `@105038` | Поиск  `@104760` | Scan `@103558` | Skanowanie `@104164` | Skanna `@104D4C` | Procurar `@104470` |
| SD card |  |  |  |  |  |  |  |  |  |  |  |
| SD card | Check SD `@1050A0` | SD überprüfen  `@1059AC` | Verifica SD  `@105CB4` | Contrôler SD `@105694` | Comprobación de SD `@1068D8` | SD kontrol et  `@106ED8` | Проверить SD `@1065E4` | Controleren SD `@105394` | Sprawdzanie SD `@105FBC` | Kontrollera SD `@106BE8` | Controle o SD  `@1062CC` |
| SD card | Removed  `@1050E0` | Entfernt `@1059F0` | Espulso  `@105CF8` | Supprimé `@1056D8` | Retirar  `@106920` | Çıkarıldı  `@106F1C` | Изъята `@106628` | Verwijderd `@1053D8` | UsuniĖto `@106000` | Raderad  `@106C2C` | Cartão remov `@106310` |
| SD card | Initialising...  `@105120` | Initialisiere... `@105A30` | Inizializzaz.  `@105D38` | Initialisation `@105718` | Inicializando  `@106960` | Başlatılıyor...  `@106F5C` | Инициализ. `@106664` | Initialiseren  `@105418` | Inicjalizacja  `@106040` | Initierar... `@106C6C` | A inicializar  `@106354` |
| SD card | Not supported  `@105168` | Nicht unterstützt  `@105A78` | Non support. `@105D7C` | Non accepté  `@10575C` | No soportado `@1069A4` | Desteklenmedi  `@106FA4` | He поддерж.  `@1066A4` | Niet onderst.  `@10545C` | Nieobsługiw. `@106084` | Stöds inte `@106CB0` | Função desconhec `@106398` |
| SD card | No files `@1051AC` | Keine Dateien  `@105AC0` | Assenza dati `@105DC0` | Aucunes données  `@1057A0` | No hay archivos  `@1069E8` | Dosya yok  `@106FE8` | Нет файлов `@1066E8` | Geen bestanden `@1054A0` | Brak plików  `@1060C8` | Inga filer `@106CF0` | Arquivo não existe `@1063E0` |
| SD card | Read error `@1051EC` | Lesefehler `@105B04` | Errore lettura `@105E04` | Erreur de lecture  `@1057E8` | Error al leer  `@106A30` | Okuma hatası `@107028` | Ошибка чтения  `@106728` | Leesfout `@1054E4` |  | Läsningsfel  `@106D30` | Erro de leitura  `@106428` |
| SD card | No tracks  `@10522C` | Keine Titel  `@105B44` | Assenza tracce `@105E48` | Aucun titre  `@105830` | No hay pistas  `@106A74` | Parça yok  `@10706C` | Нет доаожек  `@10676C` | Geen nummers `@105524` | Brak ścieŻek `@106158` | Inga spår  `@106D74` | Nenhum título  `@106470` |
| SD card | Invalid file `@10526C` | Ungültige Datei  `@105B88` | File non valido  `@105E8C` | Fichier non valable  `@105874` | Archivo no válido  `@106AB8` | Geçersiz dosya `@1070AC` | Невеаный файл  `@1067B0` | Ongeldig bestand `@105568` | Nieczytelny plik `@10619C` | Ogiltig fil  `@106DB4` | Form. Incorrecto `@1064B4` |
| SD card | Seek...  `@1052B0` | Seek...  `@105BD0` | Cerca... `@105ED4` | Recherche... `@1058C0` | Busca... `@106B00` | Ara... `@1070F0` | Поиск... `@1067F4` | Zoek...  `@1055B0` | Szuka... `@1061E4` | Sök... `@106DF8` | procura... `@1064FC` |
| SD card | Scan `@1052F0` | Scan `@105C10` | Scansione  `@105F14` | Balayage `@105904` | Explorar `@106B40` | Tara `@10712C` | Поиск  `@106834` | Scan `@1055F0` | Skanow.  `@106224` | Skanna `@106E34` | Procurar `@10653C` |
| SD card |  |  |  |  |  |  |  |  |  |  |  |
| SD card | Error  `@105358` | Fehler `@105C78` | Errore `@105F80` | Erreur `@105970` | Error  `@106BAC` | Hata `@107194` | Ошибка `@10689C` | Fout `@105658` |  | Fel  `@106E9C` | Erro `@1065A8` |
| AUX - iPod | Loading Data  `@1071D3` | Lade Daten  `@107F27` | Caricamento dati  `@10838F` | Chargem. données  `@107AA7` | Cargando datos  `@10956F` | Yükleme verileri  `@109E3F` | 3агрузка данных `@10910F` | Laden gegevens  `@107633` | Wczytywanie danych  `@10880B` | Laddar data `@1099EF` | A carregar os dados `@108C87` |
| AUX - iPod | Disconnected  `@10721B` | Getrennt  `@107F6B` | Disconnesso `@1083DB` | Déconnecté  `@107AF3` | Desconectado  `@1095B7` | Bağlı değil `@109E8B` | Разъединен  `@109157` | Niet aangesloten  `@10767B` |  | Frånkopplad `@109A33` | Desconect `@108CD3` |
| AUX - iPod | Initialising... `@107263` | Initialisiere...  `@107FAF` | Inizializzazione... `@10841F` | Initialisation... `@107B37` | Inicializando...  `@1095FF` | Başlatılıyor... `@109ECF` | Инициализация...  `@10919B` | Initialiseren `@1076C7` | Inicjalizacja...  `@10889B` | Initierar...  `@109A77` | A inicializar `@108D17` |
| AUX - iPod | Blocked `@1072AB` | Blockiert `@107FFB` | Bloccato  `@10846B` | Bloqué  `@107B83` | Bloqueado `@10964B` | Engellendi  `@109F17` | Блокирован  `@1091E7` | Geblokkeerd `@10770F` | Zablokowany `@1088E7` | Blockerad `@109ABF` | Bloqueado `@108D5F` |
| AUX - iPod | Invalid file  `@1072EB` | Ungültige Datei `@10803F` | File non valido `@1084AF` | Fichier non valable `@107BC3` | Archivo no válido `@10968F` | Geçersiz dosya  `@109F5B` | Неверный файл `@10922B` | Ongeldig bestand  `@107753` | Nieczytelny plik  `@10892B` | Ogiltig fil `@109B03` | Form. Incorrecto  `@108DA3` |
| AUX - iPod | Not supported `@107333` | Nicht unterstützt `@108087` | Non support.  `@1084F7` | Non accepté `@107C0F` | No soportado  `@1096DB` | Desteklenmedi `@109FA3` | He поддерж. `@109273` | Niet onderst. `@10779F` | Nieobsługiw.  `@108977` | Stöds inte  `@109B47` | Função desconhec  `@108DEF` |
| AUX - iPod | No files  `@10737B` | Keine Dateien `@1080D3` | Assenza dati  `@10853F` | Aucunes données `@107C53` | No hay archivos `@109723` | Dosya yok `@109FEB` | Нет файлов  `@1092B7` | Geen bestanden  `@1077E7` | Brak plików `@1089BF` | Inga filer  `@109B8B` | Arquivo não existe  `@108E3B` |
| AUX - iPod | Read error  `@1073BF` | Lesefehler  `@10811B` | Errore lettura  `@108587` | Erreur de lecture `@107C9B` | Error al leer `@10976B` | Okuma hatası  `@10A02F` | Ошибка чтения `@1092FB` | Leesfout  `@10782F` |  | Läsningsfel `@109BCF` | Erro de leitura `@108E87` |
| AUX - iPod | No tracks `@107403` | Keine Titel `@10815F` | Assenza tracce  `@1085CF` | Aucun titre `@107CE7` | No hay pistas `@1097B3` | Parça yok `@10A077` | Нет дорожек `@109343` | Geen nummers  `@107873` | Brak ścieŻek  `@108A4F` | Inga spår `@109C13` | Nenhum título `@108ECF` |
| AUX - iPod | Seeking...  `@107447` | Seeking...  `@1081A3` | Cerca...  `@108617` | Recherche...  `@107D2B` | Buscando... `@1097FB` | Arıyor... `@10A0BB` | Поиск...  `@109387` | Zoeken... `@1078BB` | Wyszukiwanie... `@108A97` | Söker...  `@109C57` | à procura...  `@108F17` |
| AUX - iPod | Scan  `@10748B` | Scan  `@1081E7` | Scansione `@10865B` | Balayage  `@107D73` | Explorar  `@10983F` | Tara  `@10A0FF` | Поиск `@1093CB` | Scan  `@1078FF` | Skanowanie  `@108ADF` | Skanna  `@109C9B` | Procurar  `@108F5F` |
| iPod | Disconn.  `@1074C5` | Getrennt  `@108221` | Disconn.  `@108699` | Déconn. `@107DB1` | Desconect.  `@10987D` | Bağlı değil `@10A139` | Разъедин. `@109405` | N. aangesl. `@107939` | Rozł. `@108B1D` | Frånk.  `@109CD5` | Desconect `@108F9D` |
| iPod | Initialising..  `@107501` | Initialisiere `@10825D` | Inizializzaz. `@1086D5` | Initialise  `@107DED` | Inicializ.  `@1098BD` | Başlatılıyor. `@10A179` | Инициал.  `@109441` | Initialis.  `@107979` | Inicjal.  `@108B55` | Init... `@109D11` | A inicializar `@108FD9` |
| iPod | Blocked `@107545` | Blockiert `@10829D` | Bloccato  `@108715` | Bloqué  `@107E2D` | Bloqueado `@1098FD` | Engellendi  `@10A1B9` | Блокиров. `@10947D` | Geblokk.  `@1079B9` | Zablok. `@108B91` | Block.  `@109D4D` | Bloqueado `@109019` |
| iPod | Error `@107581` | Fehler  `@1082D9` | Errore  `@108751` | Erreur  `@107E69` | Error `@109939` | Hata  `@10A1F9` | Ошибка  `@1094B9` | Fout  `@1079F5` |  | Fel `@109D89` | Erro  `@109055` |
| iPod | Seek... `@1075B9` | Seek... `@108315` | Cerca...  `@10878D` | Recherche...  `@107EA5` | Busca...  `@109971` | Ara...  `@10A231` | Поиск...  `@1094F5` | Zoek... `@107A2D` | Szuka...  `@108C05` | Sök...  `@109DC1` | procura...  `@10908D` |
| iPod | Scan  `@1075F5` | Scan  `@108351` | Scansione `@1087C9` | Balayage  `@107EE5` | Explorar  `@1099AD` | Tara  `@10A26D` | Поиск `@109531` | Scan  `@107A69` | Skanowanie  `@108C41` | Skanna  `@109DFD` | Procurar  `@1090CD` |
| ACC |  | ACC `@0EA4F5` | ACC `@0EACAD` | ACC `@0E9D39` | ACC `@0ECBA1` | ACC `@0EDB09` | АКК `@0EC3D9` | ACC `@0E9585` | ACC `@0EB461` | ACC `@0ED361` | ACC `@0EBC19` |
| ACC |  | ACCübersteuert  `@0EA4F9` | Esclus. ACC `@0EACB1` | ACC neutralisé  `@0E9D3D` | Resumir ACC `@0ECBA5` | ACC aşırı kum.  `@0EDB0D` | Игнориров. АКК  `@0EC3DD` | ACC annuleren `@0E9589` | ACC zawieszony  `@0EB465` | Ignorera ACC  `@0ED365` | ACC ignorado  `@0EBC1D` |
| ACC |  | Standby `@0EA509` | Standby `@0EACBD` | Standby `@0E9D4D` | Standby `@0ECBB1` | Standby `@0EDB1D` | Жд.реж  `@0EC3ED` | Standby `@0E9597` | Standby `@0EB475` | Standby `@0ED373` | Std-by  `@0EBC2B` |
| ACC |  | ACC aus `@0EA511` | ACC spento `@0EACC5` | ACC neutralisé  `@0E9D55` | ACC desactivado `@0ECBB9` | ACC aşırı kum.  `@0EDB25` | Перерегул.АКК `@0EC3F5` | ACC Uit `@0E959F` | ACC zawieszony  `@0EB47D` | Ignorera ACC  `@0ED37B` | Anular ACC  `@0EBC33` |
| ACC |  | Runterschalten  `@0EA519` | Scalare marcia  `@0EACD0` | Rétrograder `@0E9D65` | Reducir marcha  `@0ECBC9` | Vites küçült  `@0EDB35` | Перек.на низ.пер  `@0EC403` | Terugschakelen  `@0E95A7` | Zredukuj bieg `@0EB48D` | Växla ner `@0ED389` | Reduz. mudança  `@0EBC3F` |
| ACC |  | Forward Alert `@0EA529` | Forward Alert `@0EACE0` | Forward Alert `@0E9D71` | Forward Alert `@0ECBD9` | Forward Alert `@0EDB43` | Опасн. сближ. `@0EC415` | Forward Alert `@0E95B7` | Forward Alert `@0EB49B` | Forward Alert `@0ED393` | Forward Alert `@0EBC4F` |
| ACC |  | ěGeschw `@0EAA4C` | ĐCruise `@0EB204` | ĖLimite `@0EA294` | ěCtrl.  `@0ED0FC` | Hız sa `@0EE064` | ĐКруиз  `@0EC938` | ĐCruise `@0E9AD8` | Standby `@0EB9CD` | ĎFarthå `@0ED8B4` | ĚContro `@0EC170` |
| ACC |  | Standby `@0EAA67` | Standby `@0EB21B` | Standby `@0EA2AD` | Standby `@0ED117` | Standby  `@0EE07A` | Жд.реж  `@0EC94F` | Standby `@0E9AEF` | aktywny `@0EBA09` | Standby `@0ED8C9` | Standby  `@0EC18A` |
| ACC |  | ěGeschw `@0EAA90` | ĐCruise `@0EB244` | ĖLimite `@0EA2D8` | ěCtrl.  `@0ED140` | Hız sa `@0EE0A4` | ĐКруиз  `@0EC978` | ĐCruise `@0E9B18` |  | ĎFarthå `@0ED8F4` | ĚContro `@0EC1B4` |
| ACC |  | Aktiv `@0EAAAB` | Attivo  `@0EB25B` | Actif `@0EA2F1` | Activo  `@0ED15B` | Etkin  `@0EE0BA` | Активир.  `@0EC98F` | Actief  `@0E9B2F` |  | Aktiv `@0ED909` | Activo `@0EC1CE` |
| ACC без ограничителя |  | ACC `@0EAAB5` | ACC `@0EB265` | ACC `@0EA2F9` | ACC `@0ED165` | ACC `@0EE0C5` | АКК `@0EC99D` | ACC `@0E9B39` | ACC `@0EBA15` | ACC `@0ED911` | ACC `@0EC1D9` |
| ACC без ограничителя |  | ACCübersteuert  `@0EAAB9` | Esclus. ACC `@0EB269` | ACC neutralisé  `@0EA2FD` | Resumir ACC `@0ED169` | ACC aşırı kum.  `@0EE0C9` | Игнориров. АКК  `@0EC9A1` | ACC annuleren `@0E9B3D` | ACC zawieszony  `@0EBA19` | Ignorera ACC  `@0ED915` | ACC ignorado  `@0EC1DD` |
| ACC без ограничителя |  | Standby `@0EAAC9` | Standby `@0EB275` | Standby `@0EA30D` | Standby `@0ED175` | Standby `@0EE0D9` | Жд.реж  `@0EC9B1` | Standby `@0E9B4B` | Standby `@0EBA29` | Standby `@0ED923` | Std-by  `@0EC1EB` |
| ACC без ограничителя |  | ACC aus `@0EAAD1` | Esclus. ACC `@0EB27D` | ACC neutralisé  `@0EA315` | Resumir ACC `@0ED17D` | ACC aşırı kum.  `@0EE0E1` | Перерегул.АКК `@0EC9B9` | ACC annuleren `@0E9B53` | ACC zawieszony  `@0EBA31` | Ignorera ACC  `@0ED92B` | Anular ACC  `@0EC1F3` |
| ACC без ограничителя |  | Runterschalten  `@0EAAD9` | Scalare marcia `@0EB289` | Rétrograder `@0EA325` | Reducir marcha `@0ED189` | Vites küçült  `@0EE0F1` | Перек.на низ.пер  `@0EC9C7` | Terugschakelen `@0E9B61` | Zredukuj bieg `@0EBA41` | Växla ner `@0ED939` | Reduz. mudança  `@0EC1FF` |
| ACC без ограничителя |  | Standby `@0EAC79` | Standby `@0EB429` | Standby `@0EA4C1` | Standby `@0ED329` | Standby `@0EE291` | Жд.реж  `@0ECB69` | Standby `@0E9D01` | Standby `@0EBBE1` | Standby `@0EDAD5` | Standby `@0EC3A1` |
| ACC без ограничителя |  | Aktiv `@0EACA5` | Attivo  `@0EB455` | Actif `@0EA4ED` | Activo  `@0ED355` | Etkin `@0EE2BD` | Активир.  `@0ECB95` | Actief  `@0E9D2D` | aktywny `@0EBC0D` | Aktiv `@0EDB01` | Activo  `@0EC3CD` |
| CD |  | CD  `@0EFA09` | CD  `@0F05A5` | CD  `@0EEE61` | CD  `@0F3439` | CD  `@0F4B81` | CD  `@0F2895` | CD  `@0EE2C5` | CD  `@0F1149` | CD  `@0F3FE1` | CD  `@0F1CED` |
| CD |  | Lade  `@0EFA0D` | Caric.  `@0F05A9` | Chargem.  `@0EEE65` | Cargando  `@0F343D` | Yükle `@0F4B85` | 3агрузка  `@0F2899` | Laden `@0EE2C9` | Wczytyw.  `@0F114D` | Laddar  `@0F3FE5` | A carregar  `@0F1CF1` |
| CD |  | Lese  `@0EFA13` | Lettura `@0F05B1` | Lecture `@0EEE6F` | Leyendo `@0F3447` | Oku `@0F4B8B` | Чтение  `@0F28A3` | Lezen `@0EE2CF` | Czytanie  `@0F1157` | Läser `@0F3FED` | A ler `@0F1CFD` |
| CD |  | Einlegen  `@0EFA19` | Inser. CD `@0F05B9` | Intr. CD  `@0EEE77` | Introd. CD  `@0F344F` | CD tak  `@0F4B8F` | Встав. CD `@0F28AB` | Plaats.CD `@0EE2D5` | Wkładanie `@0F1161` | Mata in CD  `@0F3FF3` | Introd. CD  `@0F1D03` |
| CD |  | Ausgabe `@0EFA23` | Espelli `@0F05C3` | Ejecter `@0EEE81` | Expulsión `@0F345B` | Çıkar `@0F4B97` | Извлеч. `@0F28B5` | Uitwerpen `@0EE2DF` | Wysuwanie `@0F116B` | Matar ut  `@0F3FFF` | A ejectar `@0F1D0F` |
| CD |  | Entnehmen `@0EFA2B` | Rimuovi CD  `@0F05CB` | Retirer CD  `@0EEE89` | Extr. CD  `@0F3465` | CD çıkar  `@0F4B9D` | Удал. CD  `@0F28BD` | Uitnem.CD `@0EE2E9` | Odbiór  `@0F1175` | Ta bort CD  `@0F4009` | Rem. CD `@0F1D19` |
| CD |  | Titel `@0EFA35` | Brano `@0F05D7` | Titre `@0EEE95` | Título  `@0F346F` | Şarkı `@0F4BA7` | Трек  `@0F28C7` | Titel `@0EE2F3` | Tytuł `@0F117D` | Spår  `@0F4015` | Título  `@0F1D21` |
| CD |  | CD prüfen `@0EFA3D` | Verifica CD `@0F05DF` | Contr. CD `@0EEE9D` | Compb. CD `@0F3479` | CD kontrol  `@0F4BAF` | Провер.CD `@0F28CF` | Control.CD  `@0EE2FB` | Spraw. CD `@0F1185` | Kolla CD  `@0F401D` | Contr. CD `@0F1D2B` |
| CD |  | Seek... `@0EFA47` | Cerca...  `@0F05EB` | Recherche...  `@0EEEA7` | Busca...  `@0F3483` | Ara...  `@0F4BBB` | Поиск...  `@0F28D9` | Zoek... `@0EE307` | Szuka...  `@0F118F` | Sök...  `@0F4027` | procura...  `@0F1D35` |
| CD |  | Fehler  `@0EFA4F` | Errore  `@0F05F5` | Erreur  `@0EEEB5` | Error `@0F348D` | Hata  `@0F4BC3` | Ошибка  `@0F28E3` | Fout  `@0EE30F` |  | Fel `@0F402F` | Erro  `@0F1D41` |

