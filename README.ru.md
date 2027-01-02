<div align="center">

<img src="patches/src/main/resources/gboard/appicon/ic_gboardsamsung_dark.png" width="96" height="96" alt="Gboard ASR" />

# Gboard ASR

**Офлайн и облачный голосовой ввод (GigaAM, TinyASR, ElevenLabs, Deepgram, Groq) + офлайн-озвучка TTS (RuVoice/Silero v5, Piper) + словарь Яндекса (YDIC) + все патчи GboardSamsung**

[English](README.md) · **Русский**

<p>
  <a href="https://github.com/ElectroUndead/Gboard-ASR/releases/latest"><img src="https://img.shields.io/github/v/release/ElectroUndead/Gboard-ASR?style=flat-square&label=release&color=00ACC1" alt="Последний релиз" /></a>
  <a href="https://boosty.to/electroundead"><img src="https://img.shields.io/badge/Поддержать-Boosty-F15F2C?style=flat-square" alt="Boosty" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ElectroUndead/Gboard-ASR?style=flat-square&color=green" alt="GPL-3.0" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR&amp;name=Gboard%20ASR"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

</div>

---

**Gboard ASR** — это набор Morphe-патчей для Gboard (`18.8.3`, `arm64-v8a`), который добавляет быстрое офлайн и облачное распознавание речи (ASR), встроенную офлайн-озвучку текста (TTS), внешний офлайн-словарь YDIC и полный набор доработок `GboardSamsung` в стиле Samsung One UI и Keys Cafe. Работает без root-прав.

## Скриншоты

<p align="center">
  <img src="docs/screenshots/dictation-panel.png" width="200" alt="Панель диктовки" />
  <img src="docs/screenshots/gesture-swipe-send.png" width="200" alt="Свайп влево от Готово для отправки сообщения" />
  <img src="docs/screenshots/dictation-one-hand.png" width="200" alt="Одноручная панель Liquid Glass" />
  <img src="docs/screenshots/panel-gesture-zone.png" width="200" alt="Настраиваемая зона жестов" />
</p>
<p align="center">
  <img src="docs/screenshots/panel-gestures.png" width="200" alt="Вкладка жестов панели" />
  <img src="docs/screenshots/voice-settings.png" width="200" alt="Настройки Gboard ASR" />
  <img src="docs/screenshots/tinyasr-packs.png" width="200" alt="Языки и пакеты TinyASR" />
  <img src="docs/screenshots/voice-modules.png" width="200" alt="Управление и дополнения" />
</p>
<p align="center">
  <img src="docs/screenshots/tts-studio.png" width="200" alt="Студия озвучки TTS" />
  <img src="docs/screenshots/tts-voices.png" width="200" alt="Офлайн-голоса TTS (RuVoice и Piper)" />
  <img src="docs/screenshots/patches-settings.png" width="200" alt="Патчи GboardSamsung" />
  <img src="docs/screenshots/themes-glass.png" width="200" alt="Glass, Themes & Look" />
</p>

## Установка через Morphe Manager

Нажмите кнопку ниже, чтобы добавить источник **Gboard ASR** в **Morphe Manager** в один клик (для бета-канала `dev` включите тумблер **Предрелизные патчи** в карточке источника):

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR&amp;name=Gboard%20ASR"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

Или добавьте этот источник вручную в **Morphe Manager**, чтобы пропатчить свой APK файл Gboard:

```text
https://raw.githubusercontent.com/ElectroUndead/Gboard-ASR/main/patches-bundle.json
```

Собранные бандлы патчей `.mpp` приложены к каждому [релизу на GitHub](https://github.com/ElectroUndead/Gboard-ASR/releases). Готовые APK в этом репозитории не размещаются.

| Режим сборки | Имя пакета | Как устанавливается |
| :--- | :--- | :--- |
| **Клон (`Package Rename`)** | `gboardsamsung.com.google.android.inputmethod.latin` | Ставится рядом с обычным Gboard как отдельная клавиатура (по умолчанию с патчами GboardSamsung). |
| **Standalone-клон (`Standalone Package Rename`)** | `gboardasr.com.google.android.inputmethod.latin` | Ставится рядом с обычным Gboard без патчей GboardSamsung. |
| **Поверх стока (без патча переименования)** | `com.google.android.inputmethod.latin` | Сохраняет штатное имя пакета (требует предварительного удаления обычного Gboard). |

### Модульный конструктор патчей Gboard ASR (добавлено поверх GboardSamsung)

Все патчи Gboard ASR разделены на независимые модули и не зависят от патчей GboardSamsung, поэтому их можно комбинировать как угодно или ставить прямо на чистый Gboard:
- **`GigaAM-Dev & Cloud Voice`**: офлайн и облачный голосовой ввод (ASR) + встроенная офлайн-озвучка TTS (RuVoice/Silero v5 и Sherpa-ONNX Piper); опция `offline_engines` позволяет выбрать, какие ASR-движки вшить в APK (`GigaAM + TinyASR`, только `GigaAM`, только `TinyASR` или `Cloud only` без нативных ASR `.so`).
- **`Voice Spacebar Trigger`**: диктовка удержанием правого края пробела и скрытие штатного микрофона в шапке.
- **`External YDIC Dictionary`**: офлайн словарь `.ydic` с подсказками и автозаменой (работает независимо от голоса).
- **`Per-app keyboard language`**: автоматическое переключение на выбранный язык клавиатуры отдельно для каждого приложения.
- **`iOS Emoji`**: отображение эмодзи Apple Color Emoji в пикере, клавишах и подсказках (переключается в настройках).
- **`iOS Keyboard Sounds`**: встроенный пак звуков iOS (работает и с Samsung Custom Key Sounds, и отдельно на чистом Gboard).
- **`Disable telemetry & federated learning`** и **`Remove promotional banners`**: отключение телеметрии / фонового обучения и удаление промо баннеров внутри Gboard.
- **`Standalone Package Rename`** (выключен по умолчанию): клонирование чистого Gboard без патчей GboardSamsung.

---

## Голосовой ввод, словарь и дополнения

Настраивается в разделе **Настройки Gboard ASR -> Gboard ASR Patches** (показываются только установленные модули):

### Офлайн распознавание речи (работает без интернета)
Модели скачиваются прямо из настроек клавиатуры, чтобы сам APK оставался лёгким:
- **GigaAM Multilingual v2 (GGUF, 21 язык + автоопределение, сама ставит знаки препинания и заглавные буквы):**
  - `Q4_K_M` (~445 МБ): лучший выбор для большинства телефонов, быстро работает и экономит оперативную память.
  - `Q8_0` (~795 МБ): максимальная точность, подходит для телефонов с 12+ ГБ ОЗУ.
  - Языки: автоопределение, русский, английский, казахский, кыргызский, узбекский, белорусский, таджикский, туркменский, азербайджанский, армянский, грузинский, башкирский, татарский, немецкий, французский, испанский, итальянский, нидерландский, польский, португальский, румынский.
- **GigaAM-Dev и GigaAM-Dev 10K (GGUF):** офлайн модели под русский язык на базе `transcribe.cpp`.
- **TinyASR (~32–36 МБ):** очень лёгкий и быстрый офлайн-движок (`dkaraush/tinyasr@1aeee83`, v0.2.0 / TZF8) со стримингом текста, **43 языковыми пакетами** (**38 официальных** из `TelegramMessenger/TinyASR` по умолчанию, включая отдельный **English HQ** `en.tzf` с ~25% меньшим числом ошибок + **5 авторских** в отдельной группе: `RU + IT v2` от `alesha-pro`, `RU + KK`, `RU + KK (цифры)`, `RU + KY` и `RU + UZ` от `ElectroUndead` с улучшенной пунктуацией и заглавными), поиском, фильтрами по регионам и кэшированием каталога.
- **Общая папка `/sdcard/GigaAM`:** скачанные модели сохраняются на телефоне и не пропадают при переустановке или обновлении клавиатуры.

### Офлайн-озвучивание текста (TTS) и чтение экрана
Встроенный синтез речи со скачиванием голосов по запросу и фоновым воспроизведением:
- **RuVoice (Silero TTS v5, 48 кГц):** 5 естественных русских голосов (`Ксения`, `Бая`, `Ксения 2`, `Айдар`, `Евгений`) с расстановкой ударений и восстановлением «ё» на встроенном ONNX Runtime.
- **Sherpa-ONNX (Piper VITS INT8):** 7 голосовых пакетов для русского (`Ирина`, `Дмитрий`, `Руслан`, `Денис`), украинского (`uk_multi`, 3 голоса) и английского (`Lessac`, `Amy`).
- **Системная интеграция:** выбор в качестве системного TTS-движка Android, пункт **`Озвучить (Gboard)`** в меню выделенного текста и плитка быстрых настроек шторки, автостоп по `AudioFocus` и плитки панели инструментов (**«Озвучить»**, **«TTS Studio»**, **«Gboard Patches»**) с быстрым Material 3 меню.
- **Чтение длинных страниц и фон:** foreground-сервис `mediaPlayback` с `WakeLock` и чтение экрана по запросу через Спецвозможности (без фонового логирования событий; до `150 000` символов / `8 000` узлов; экспорт в `.m4a` до `25 000` символов).

### Облачные провайдеры (по своим API ключам)
- **ElevenLabs Scribe v2**, **Deepgram Nova-3** и **Groq Whisper v3 Turbo**.
- Встроенная проверка соединения (пинг) для всех добавленных ключей.
- В любой момент можно переключиться обратно на штатный голос Google.

### Панель диктовки и слепые жесты модалки

Нажмите иконку карандаша (`✎`) или удерживайте фон панели, чтобы открыть **встроенный редактор с 4 вкладками** прямо поверх клавиатуры с живым превью:

- **Настраиваемые кнопки (`Кнопки`):** 2 ряда (до **6 кнопок в каждом**) из **17 действий** (`Выделить`, `Копировать`, `Вставить`, `Стереть`, `Очистить всё`, `Язык`, `Движок`, `В поле / В окно`, `Перенос строки`, `Отправить`, `Точка / Запятая`, `Удалить слово`, `Одна рука`, `Отмена`, `Готово`, `Настройки`, `Озвучить`). После очистки появляется полоса **`Вернуть ↩`** на **5 секунд**.
- **Встроенные переключатели:** нажатие на чип **движка** или **языка** в шапке открывает плавающую полосу выбора (`GigaAM`, `TinyASR`, `ElevenLabs`, `Deepgram`, `Groq` и языки) без скачка высоты панели; прямо в шапке переключаются режим (`Стрим` / `По кнопке`) и цель (`↑ В поле` / `↓ В окно`).
- **Режим одной руки и живой ресайз (`Блоки`):** прикрепление слева/справа с боковой панелью (на всю ширину, перенос стороны, размер и блоки), **верхняя ручка** для высоты и **боковая ручка** для ширины (при `≥92%` разворачивается на весь экран), плавные ползунки ширины (`70–100%`), высоты (`75–135%`) и отступа снизу (`0–64 dp`), **4 индикатора записи** (`Капсула`, `Строка`, `Кромка`, `Кнопка`) и переключатели блоков (`Верхняя строка`, `Статус`, `Волна`, `Таймер`, `Ряд инструментов`, `По высоте клав.`).
- **Пресеты и оформление (`Стиль`):** 4 готовых пресета (`Стандарт`, `Минимализм`, `Редактор`, `Одна рука`), 3 стиля поверхности (`Карточка`, `Жидкое стекло`, `Капсула`), 3 вида кнопок (`Авто`, `Текст`, `Иконки`) и 6 акцентов (`В тон темы`, `Красный`, `Синий`, `Изумруд`, `Фиолетовый`, `Янтарный`), с синхронизированным с темой таймером.

#### Слепые жесты модалки (`Жесты`)
Управляйте диктовкой, не глядя на кнопки — каждый слот, режим области и поведение настраиваются прямо во встроенном редакторе:

<table>
  <thead>
    <tr>
      <th align="center" width="292">Демо</th>
      <th align="left" width="175">Жест / Параметр</th>
      <th align="left">По умолчанию / Детали</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td rowspan="9" align="center" valign="middle" width="292">
        <img src="docs/screenshots/gestures-demo.webp" width="268" alt="Демонстрация слепых жестов панели диктовки Gboard ASR" />
      </td>
      <td><code>← Свайп влево</code></td>
      <td><strong>Готово</strong> (завершить и вставить)</td>
    </tr>
    <tr>
      <td><code>→ Свайп вправо</code></td>
      <td><strong>Стереть слово</strong></td>
    </tr>
    <tr>
      <td><code>↑ Свайп вверх</code></td>
      <td>Выкл</td>
    </tr>
    <tr>
      <td><code>↓ Свайп вниз</code></td>
      <td><strong>Отмена (закрыть)</strong></td>
    </tr>
    <tr>
      <td><code>● Тап</code></td>
      <td><strong>Пауза / Продолжить</strong></td>
    </tr>
    <tr>
      <td><code>◉ Долгий тап</code></td>
      <td>Выкл</td>
    </tr>
    <tr>
      <td><strong>Режимы области</strong></td>
      <td><strong><code>Центр + от Готово</code></strong> (по центру волны или строго влево от <code>Готово</code>) · <strong><code>Своя зона</code></strong> (перетаскиваемый и растягиваемый за угол прямоугольник, <strong>Тест жестов</strong>, видимая или скрытая рамка, клики вне зоны и при выключенном <code>Тап</code> проходят свободно)</td>
    </tr>
    <tr>
      <td><strong>15 действий</strong></td>
      <td><code>Готово</code>, <code>Готово + Отправить</code>, <code>Пауза / Продолжить</code>, <code>Стереть слово</code>, <code>Отменить очистку</code>, <code>Стереть диктовку</code>, <code>Очистить всё поле</code>, <code>Отмена (закрыть)</code>, <code>Копировать</code>, <code>Вставить</code>, <code>Перенос строки</code>, <code>Сменить язык</code>, <code>Сменить движок</code>, <code>В поле / В окно</code>, <code>Озвучить (TTS)</code> или <code>Выкл</code></td>
    </tr>
    <tr>
      <td><strong>Защита и отклик</strong></td>
      <td>Живая капсула направления · <strong>возврат пальца для отмены</strong> · защита жеста «Назад» (<code>16 dp</code>) · порог <code>28–40 dp</code> / <code>26%</code> ширины · кулдаун <code>260 мс</code> · защита при открытии <code>220 мс</code> · сброс жестов в один тап</td>
    </tr>
  </tbody>
</table>

### Управление диктовкой и удобства
- **Два режима диктовки:** **По кнопке «Готово»** (удобнее для крупной `Multilingual v2` и облачных сервисов) и **Стриминг** (текст печатается по ходу речи: `-> В поле` без дублирования фраз или `-> В окно` предпросмотра); таймер модалки синхронизирован с цветом активной темы.
- **Чувствительность микрофона (`Высокая` / `Авто` / `Низкая`):** адаптивный детектор речи и безопасное усиление для тихих микрофонов (тишину не усиливает, чтобы модели не додумывали слова).
- **Диктовка по правому краю пробела:** зажмите правую часть пробела и говорите, отпустите, и текст сразу вставится.
- **Плитка GigaAM в панели инструментов:** короткое нажатие открывает полные настройки, удержание открывает быстрое меню смены режима и движка.
- Можно скрыть стандартный значок микрофона в шапке, включить автокопирование каждой фразы в буфер обмена, смотреть историю диктовок, сохранять все настройки и ключи в JSON-файл и полностью сбрасывать настройки мода в один тап (скачанные модели сохраняются).
- Вырезаны назойливые промо баннеры и телеметрия внутри Gboard.

### Внешний офлайн словарь Яндекса (YDIC)
- Подсказки слов и автозамена опечаток по пробелу из большого русского словаря `yandex_max_ru.ydic` (~52 МБ). Чтобы отменить замену, достаточно нажать Backspace.
- Можно скрыть стандартные подсказки Gboard, пока активен словарь YDIC (ярлыки верхней панели при этом не пропадают).
- **Как подключить:** скачайте `yandex_max_ru.ydic` в папку `/sdcard/GigaAM/` или `/sdcard/Download/` (клавиатура найдёт его сама) либо выберите вручную через **Gboard ASR Patches -> Дополнения и словарь -> Выбрать .ydic**.

---

## Возможности GboardSamsung (One UI и Keys Cafe)

Настраивается в разделе **Настройки Gboard ASR -> Патчи**:

- **Эффекты и звуки в стиле Keys Cafe:** 8 эффектов подсветки фона и 6 эффектов подсветки клавиш со своими цветами (работают и вместе с Liquid Glass), встроенные звуки в стиле iOS, импорт любых `.zip` паков со звуками, повтор звука и вибрации при удержании `Delete` и 6 плавных анимаций подсказок.
- **Жесты пробела Samsung и 2D курсор:** свайп по пробелу для переключения языков (3 режима), удержание пробела для 2D курсора во все стороны с затемняющей вуалью (во встроенном переводчике работает без затемнения), поиск выделенного текста в браузере с выбором браузера и отключаемые шевроны `< Русский >`.
- **Темы и внешний вид:** чистая чёрная AMOLED тема (`#000000` до самого низа экрана) с сохранением акцентов Material You, матовое стекло (Frosted Glass и Liquid Glass) с живым размытием и опцией плотной сетки клавиш, импорт ZIP тем (в том числе из Rboard), форма клавиш, скругление панели, размер эмодзи, разделённая клавиатура, от 3 до 8 иконок на верхней панели с круглыми подложками и скрытие клавиатуры свайпом вниз.
- **Буфер обмена как в Samsung:** сохраняет скопированный текст цельным блоком (не режет сообщение на отдельные карточки со ссылками и телефонами), плавная очистка в один тап с мгновенным обновлением списка, плавающий Backspace прямо в буфере и увеличенный лимит хранения.
- **Полезные инструменты:** текстовые ярлыки с учётом регистра, клавиша Enter вместо отправки в чатах WhatsApp, кнопка автозаполнения паролей (Bitwarden, Google, Samsung Pass), калькулятор прямо в строке подсказок, быстрые действия по долгому нажатию, режим инкогнито, инструменты письма ИИ, проверка грамматики, Bluetooth микрофон, полный бэкап настроек и общий сброс всех патчей в один тап.

---

## Сборка из исходников

```powershell
# Собрать единый бандл патчей Morphe (.mpp)
.\gradlew.bat :patches:buildAndroid

# Прогнать тесты голосового модуля
.\gradlew.bat :extensions:voice:test

# Пропатчить и подписать APK локально
powershell -ExecutionPolicy Bypass -File .\scripts\build-apk.ps1
```

---

## Автор и поддержка

Автор мода GigaAM / Gboard ASR: **ElectroUndead**

- **Репозиторий GitHub:** https://github.com/ElectroUndead/Gboard-ASR
- **Профиль GitHub:** https://github.com/ElectroUndead
- **Boosty:** https://boosty.to/electroundead
- **Профиль на 4PDA:** https://4pda.to/forum/index.php?showuser=1951052

## Благодарности и лицензия

- Основано на проектах [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung) и [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches).
- Офлайн-модели речи работают на базе [GigaAM](https://huggingface.co/ai-babai/gigaam-multilingual-v2-gguf), `transcribe.cpp`, [TelegramMessenger/TinyASR](https://huggingface.co/TelegramMessenger/TinyASR), [dkaraush/tinyasr](https://github.com/dkaraush/tinyasr), [alesha-pro/TinyASR-RU-IT](https://huggingface.co/alesha-pro/TinyASR-RU-IT) и пакетов [ElectroUndead TinyASR](https://huggingface.co/ElectroUndead) (`ru-kk`, `ru-ky`, `ru-uz`).
- Офлайн-TTS работает на базе **Silero TTS v5 (RuVoice)**, [k2-fsa/sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) (Piper VITS INT8) и ONNX Runtime.
- Распространяется по лицензии [GPL-3.0](LICENSE).
