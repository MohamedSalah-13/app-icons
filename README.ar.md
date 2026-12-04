# app-icons

[![Maven Central](https://img.shields.io/maven-central/v/io.github.mohamedsalah-13/app-icons)](https://central.sonatype.com/artifact/io.github.mohamedsalah-13/app-icons)
[![CI](https://github.com/MohamedSalah-13/app-icons/actions/workflows/ci.yml/badge.svg)](https://github.com/MohamedSalah-13/app-icons/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
[![License: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

[English](README.md) | **العربية**

<div dir="rtl">

مكتبة Java صغيرة تكتب ملفات أيقونة البرنامج كلها **من رسم واحد**، وتحمّلها على نوافذ JavaFX.
كل برنامج يحتفظ برسمه فقط؛ كتابة `.ico` و `.icns` وصور PNG تُكتب مرة واحدة هنا بدل نسخها في كل مشروع.

- **وقت تعديل الأيقونة** (`com.hamza.icons`): ترسم كل مقاس مستقلًا ثم تكتب ملف Windows ‏(`.ico`)،
  وملف macOS ‏(`.icns`)، وصورة Linux، وصور نوافذ البرنامج.
- **وقت التشغيل** (`com.hamza.icons.fx`): تضع الأيقونة بكل مقاساتها على النافذة والحوارات.
- **من SVG** (`com.hamza.icons.svg`): لمن أيقونته ملف SVG لا رسم بالكود، كتطبيقات الويب؛ بلا متصفح.
- تحتاج المكتبة Java 21 فأحدث ووحدة `java.desktop` من الـJDK. تحميل أيقونات النوافذ يحتاج JavaFX،
  وقراءة SVG تحتاج JSVG.

<img src="docs/screenshots/en/01-web-preview.png" alt="صفحة المعاينة التي يولّدها --pwa --preview: الأيقونة بمقاسي 16 و32، وأيقونة Apple touch، وأيقونة maskable بقصّ دائري ومربع مستدير" width="800">

## ما الجديد

**0.14.0**
- GitHub Action يفحص الأيقونات المحفوظة في CI أو يولّدها: انظر قسم "فحص الملفات بـ GitHub Action". يشغّل ملف الـCLI
  الخاص بإصداره بعد التحقق من بصمته، ويجد Java 21 على أجهزة GitHub دون `actions/setup-java`.
- صارت قواعد `.gitattributes` في قسم "فحص الملفات في CI" تشمل `Contents.json` في أيقونة iOS، فبدونها يحوّل
  checkout على Windows نهايات أسطره إلى CRLF ويعدّه `--check` مختلفًا.

**0.13.0**
- يكتب `--ios` مجلد أيقونة تطبيق Xcode لتطبيق iOS، أو لمجلد `ios` في تطبيق Flutter: `AppIcon-1024.png` على خلفية معتمة،
  و`Contents.json` الذي يشير إليه. وفي المكتبة يأتي الشيء نفسه من `IconSet.iosAppIcon`.
- يرفض `--ios` مجلد إخراج لا ينتهي اسمه بـ`.appiconset`، ويذكر ملفات الأيقونة القديمة التي سيحذّر منها Xcode.

## تحويل SVG من سطر الأوامر

نزّل [ملف CLI للإصدار v0.14.0](https://github.com/MohamedSalah-13/app-icons/releases/download/v0.14.0/app-icons-0.14.0-cli.jar)، ثم شغّله باستخدام Java 21 فأحدث:

<div dir="ltr">

```shell
java -jar app-icons-0.14.0-cli.jar logo.svg output
```

</div>

للبناء من المصدر، شغّل `mvn verify` من جذر المشروع. ستجد الملف في `target/app-icons-0.14.0-cli.jar`.

يحمل ملف الـCLI مكتبة JSVG معه. ينشئ الأمر داخل `output` ملفّي `app.ico` و`app.icns`،
وصورة `app.png` بمقاس 512، وسبع صور داخل `png/` بأسماء مثل `icon-16.png` و`icon-256.png`.
يطبع مسار كل ملف بعد نجاح الكتابة. يعرض الخيار `--help` طريقة الاستخدام، ويطبع `--version` رقم الإصدار.

يقارن التوليد محتوى كل ملف بالبايت ويكتب الملفات الناقصة أو المختلفة فقط،
فتحتفظ الملفات المطابقة بمواعيد تعديلها. يظل الـCLI يطبع مسارات جميع المخرجات عند النجاح.

يمكن أن تكون المخرجات بجوار المدخلات. إذا طابق أحد مسارات الإخراج
ملف الـSVG أو قالب الـmanifest أو صورة محلية يقرأها الرسم، يتوقف التوليد و`--check` برسالة
تذكر المسارين قبل كتابة أي ملفات. اختر مجلد إخراج آخر أو غيّر اسم المصدر وحدّث مرجعه في الرسم.

### أيقونات Android من سطر الأوامر

بعد تنزيل ملف الـCLI، مرّر مجلد موارد Android نفسه كمجلد الإخراج:

<div dir="ltr">

```shell
java -jar app-icons-0.14.0-cli.jar --android --foreground mark.svg --background-color "#17324d" logo.svg app/src/main/res
java -jar app-icons-0.14.0-cli.jar --check --android --foreground mark.svg --background-color "#17324d" logo.svg app/src/main/res
```

</div>

يرسم `logo.svg` الأيقونة العادية في خمس كثافات من `mdpi` إلى `xxxhdpi`. يرسم `mark.svg` الطبقة الأمامية
للأيقونة التكيفية، ويُكتب لون خلفيتها في `drawable/ic_launcher_background.xml`. عند حذف `--foreground`
يُستخدم الرسم الرئيسي للطبقة الأمامية أيضًا، ولون الخلفية الافتراضي أبيض. تُقرأ الصور النسبية لكل SVG من مجلده.
يخرج `--check` بالكود `1` إذا اختلف ملف أو غاب، ويترك المخرجات كما هي.

أضف `--monochrome mark-mono.svg` مع `--android` لتوليد طبقة مستقلة لأيقونة الثيم.
ارسم الشعار على خلفية شفافة في مساحة 108×108 مثل الطبقة الأمامية، مع إبقاء الشعار داخل المنطقة الآمنة.
يولّد الخيار ملفات `ic_launcher_monochrome.png` في الكثافات الخمس ويربطها بالأيقونة التكيفية.
عند حذف الخيار تستخدم الأيقونة التكيفية طبقة `--foreground`. أضف نفس الخيار مع `--check` لفحص ملفات الطبقة،
ومع `--preview` لمشاهدة شكلها بألوان ثيم تجريبية.

يفحص `--android` أيضًا أسماء الموارد قبل التوليد أو المقارنة.
مثلًا، وجود `mipmap-mdpi/ic_launcher.webp` يتعارض مع `mipmap-mdpi/ic_launcher.png` المولّد،
وكذلك تعريف المورد نفسه في `values-mdpi`. يعامل الفحص `mdpi` و`mdpi-v4` و`160dpi` كإعداد واحد،
كما يفعل AAPT2، ويسمح بموارد لها إعداد مختلف مثل `mdpi-v5` أو `night-mdpi`. يذكر التشخيص اسم المورد والمسارين المتعارضين.

### أيقونات iOS من سطر الأوامر

بعد تنزيل ملف الـCLI، مرّر مجلد أيقونة التطبيق داخل الـasset catalog كمجلد الإخراج، مثل
`ios/Runner/Assets.xcassets/AppIcon.appiconset` في تطبيق Flutter:

<div dir="ltr">

```shell
java -jar app-icons-0.14.0-cli.jar --ios --background-color "#17324d" logo.svg ios/Runner/Assets.xcassets/AppIcon.appiconset
java -jar app-icons-0.14.0-cli.jar --check --ios --background-color "#17324d" logo.svg ios/Runner/Assets.xcassets/AppIcon.appiconset
```

</div>

يكتب الأمر ملفين: `AppIcon-1024.png`، وهو الرسم كاملًا بمقاس 1024×1024 على لون الخلفية (الأبيض افتراضيًا)،
و`Contents.json` الذي يشير إليه. يولّد Xcode 14 وما بعده كل المقاسات الأخرى من هذه الصورة الواحدة. الصورة بلا شفافية،
لأن App Store يرفض أيقونة تطبيق فيها شفافية، ويدوّر iOS زواياها بنفسه، لذا ارسم الأيقونة لتملأ المربع.

يجب أن ينتهي اسم مجلد الإخراج بـ`.appiconset`، ويعمل `--ios` وحده دون `--android` أو `--pwa` أو `--preview`،
لأن Xcode يحذّر من أي ملف آخر داخل المجلد. يُستبدل `Contents.json`، فلا تعود المقاسات المنفصلة التي كانت تسردها
الأيقونة القديمة مستخدمة، مثل `Icon-App-20x20@1x.png` في Flutter. يذكر الأمر كل ملف منها بعد الكتابة؛ احذفها
ليختفي تحذير Xcode.

### أيقونات PWA

بعد تنزيل ملف الـCLI، شغّل الأمر التالي لتوليد أيقونات الويب وملف الـmanifest في مجلد النشر.

<div dir="ltr">

```shell
java -jar app-icons-0.14.0-cli.jar --pwa "My App.svg" public
```

</div>

| المخرجات داخل `public` | الاستخدام |
|---|---|
| `icon-192.png` و`icon-512.png` | أيقونتان بالشفافية الأصلية |
| `maskable-192.png` و`maskable-512.png` | خلفية بيضاء معتمة والشعار بالكامل داخل دائرة القص الآمنة |
| `favicon.ico` | أيقونة تبويب المتصفح بمقاسات 16 و32 و48 بكسل، بالشفافية الأصلية |
| `apple-touch-icon.png` | أيقونة شاشة iOS الرئيسية بمقاس 180×180 وخلفية بيضاء |
| `manifest.webmanifest` | اسم التطبيق من اسم ملف SVG، ووضع العرض `standalone`، ومسارات نسبية للأيقونات |

ضع الملفات بجوار صفحة بدء التطبيق. يشير `start_url` و`scope` إلى مجلد الـmanifest نفسه (`./`)،
فيدعم النشر تحت مسار فرعي. أضف الوسوم الثلاثة التالية داخل `<head>` في صفحة البدء:

<div dir="ltr">

```html
<link rel="manifest" href="./manifest.webmanifest">
<link rel="icon" href="./favicon.ico">
<link rel="apple-touch-icon" sizes="180x180" href="./apple-touch-icon.png">
```

</div>

تطلب المتصفحات أيضًا `/favicon.ico` من جذر الموقع دون أي وسم، لذا ضع الملفات في الجذر إن أمكن.
إذا كان في مجلد المخرجات ملف `favicon.ico` من قبل، فسيُستبدل مثل باقي المخرجات.

### تخصيص قالب PWA وخلفية الأيقونات

يقبل `--pwa` خيارين مستقلين. يقرأ `--manifest-template` ملف JSON بترميز UTF-8.
مثال لملف `config/app.webmanifest`:

<div dir="ltr">

```json
{
  "name": "صندوق البريد",
  "short_name": "البريد",
  "theme_color": "#17324d",
  "shortcuts": [{"name": "الوارد", "url": "./inbox"}]
}
```

</div>

<div dir="ltr">

```shell
java -jar app-icons-0.14.0-cli.jar --pwa --manifest-template config/app.webmanifest --background-color "#17324d" logo.svg public
java -jar app-icons-0.14.0-cli.jar --check --pwa --manifest-template config/app.webmanifest --background-color "#17324d" logo.svg public
```

</div>

احتفظ بالقالب كملف مصدر مستقل عن المخرجات. يستبدل المولّد مصفوفة `icons` في المستوى الأعلى، ويحافظ على بقية
حقول القالب، بما فيها أيقونات `shortcuts`، ويضيف القيم الافتراضية للحقول الناقصة. تُفسَّر الروابط النسبية
في المتصفح نسبةً إلى مكان نشر `manifest.webmanifest`.

يفحص التوليد و`--check` أنواع الحقول المعروفة قبل كتابة المخرجات أو مقارنتها.
مثلًا، يتوقع `name` و`start_url` نصًا، ويتوقع `shortcuts` مصفوفة من الكائنات. إذا كانت قيمة
`url` في أول اختصار رقمًا، يفشل الأمر بكود `1` وتذكر الرسالة `shortcuts[0].url` والنوع المتوقع `string`.
تُحفظ الحقول المخصصة بقيمها، حتى داخل الاختصارات وأيقوناتها.
يلزم وجود الحقلين النصيّين `name` و`url` في كل اختصار.
إذا غاب رابط الاختصار الثاني مثلًا، يذكر الخطأ `shortcuts[1].url` في التوليد والفحص.

يقبل `--background-color` لونًا معتمًا بصيغة `#RRGGBB` لخلفية أيقونات maskable وApple touch.
اللون الافتراضي أبيض، وتحتفظ الأيقونات العادية بالشفافية الأصلية. إذا حدّد القالب `background_color`
تُحفظ قيمته في الـmanifest، وإلا يكتب المولّد لون خلفية الأيقونات في هذا الحقل.

### معاينة الأيقونة محليًا

يولّد `--preview` ملف `preview.html` داخل مجلد الإخراج:

<div dir="ltr">

```shell
java -jar app-icons-0.14.0-cli.jar --preview logo.svg output
```

</div>

افتح `output/preview.html` مباشرة في المتصفح. الصور مضمّنة في الصفحة، وتظهر الأيقونة الصغيرة
بمقاسي 16 و32 بكسل، ونسخة Apple touch بمقاس 180، وأيقونة maskable بمقاس 192 بقصّ دائري وآخر مربع مستدير.
يولّد `--preview` بمفرده صفحة المعاينة فقط. أضف `--pwa` لكتابة ملفات الويب معها،
أو `--background-color "#17324d"` لمعاينة لون الخلفية. يقارن `--check --preview` الصفحة بالمحتوى المتوقع.

يعرض `--android --preview` الأيقونة العادية، والطبقة الأمامية فوق لون
الخلفية بقصّ دائري ومربّع مستدير. تقدر تظهر أو تخفي دائرة المنطقة الآمنة بقطر 66dp من الصفحة.
استخدم نفس خيارات `--foreground` والخلفية مع `--check` لفحص موارد Android والمعاينة معًا.
عند الجمع مع `--pwa`، تظهر أيقونات Android والويب في صفحة واحدة.

<img src="docs/screenshots/en/02-android-preview.png" alt="صفحة معاينة Android التي يولّدها --android --preview: الأيقونة العادية، والأيقونة التكيّفية بقصّ دائري ومربع مستدير مع المنطقة الآمنة، والأيقونة الملوّنة بالثيم" width="800">

### إعدادات المشروع من ملف JSON

يدعم الإصدار `v0.10.7` الخيار `--config`. احفظ الإعدادات في Git، مثلًا في
`config/icons.json`. المسارات النسبية الخمسة (`input` و`output` و`foreground` و`monochrome`
و`manifest-template`) تبدأ من مجلد ملف الإعدادات. تظل مراجع الصور داخل كل SVG نسبية لمجلد الرسم نفسه.

<div dir="ltr">

```json
{
  "input": "../art/logo.svg",
  "output": "../public/icons",
  "pwa": true,
  "preview": true,
  "manifest-template": "base.webmanifest",
  "background-color": "#17324d"
}
```

</div>

استخدم ملف الـCLI المنزّل مع نفس الإعدادات للتوليد والفحص والتنظيف.

<div dir="ltr">

```shell
java -jar app-icons-0.14.0-cli.jar --config config/icons.json
java -jar app-icons-0.14.0-cli.jar --check --config config/icons.json
java -jar app-icons-0.14.0-cli.jar --clean --config config/icons.json
```

</div>

الحقلان `input` و`output` مطلوبان. تقبل `pwa` و`android` و`ios` و`preview` قيمًا منطقية وافتراضها
`false`. تستخدم خيارات اللون والقالب وطبقات Android نفس شروط سطر الأوامر وقيمه الافتراضية.
مع `--config` توضع خيارات التوليد داخل الملف، وتختار `--check` أو `--clean` وقت التشغيل.

### فحص الملفات في CI

استخدم ملف الـCLI المنزّل لفحص المخرجات المحفوظة في مشروعك.

<div dir="ltr">

```shell
# أيقونات سطح المكتب
java -jar app-icons-0.14.0-cli.jar --check logo.svg output

# أيقونات الويب وملف manifest.webmanifest
java -jar app-icons-0.14.0-cli.jar --check --pwa "My App.svg" public
```

</div>

يقارن `--check` محتوى كل ملف متوقع بايتًا ببايت، ويتحقق من المخرجات القديمة المسجّلة. يقرأ الملفات الموجودة
ويترك محتواها ومواعيد تعديلها كما هي، حتى لو كان مجلد الإخراج نفسه مفقودًا.
كود الخروج `0` يعني التطابق. عند وجود فروق يطبع `MISSING` أو `DIFFERENT` أو `STALE` مع مسار كل ملف ويخرج
بالكود `1`. أخطاء القراءة أو الرسم تفشل أيضًا بالكود `1`، وصيغة الأمر غير الصحيحة ترجع `2`.

يحفظ التوليد في مجلد الإخراج سجلًا اسمه `.app-icons-generated` فيه المسارات النسبية وبصمة SHA-256
للملفات التي كتبها. احفظه في Git مع الأيقونات حتى يستطيع CI اكتشاف المخرجات القديمة بعد checkout.
يعتمد السجل على مجلد الإخراج؛ استخدم مجلدًا مستقلًا لكل مجموعة أيقونات تُولَّد بخيارات مستقلة.
في المجلدات القديمة يبدأ التتبّع عند أول كتابة أو تغيير لكل ملف. الملف الموجود مسبقًا والمطابق تمامًا
يحتفظ بملكيته الأصلية، والملفات الإضافية خارج السجل يتجاهلها الفحص والتنظيف.

أثناء الكتابة يمسك التوليد قفلًا من نظام التشغيل على ملف صغير في مجلد الملفات المؤقتة، اسمه مأخوذ من مجلد الإخراج.
إذا بدأ تشغيل ثانٍ على المجلد نفسه في الوقت نفسه، يتوقف فورًا قبل أن يلمس أي ملف، برسالة تذكر رقم العملية الأخرى.
نظام التشغيل يحرر القفل عند انتهاء العملية، فالتشغيل الذي يُوقف فجأة لا يمنع التشغيل التالي. الإصدارات السابقة كانت
تضع الملف `.app-icons-write.lock` في مجلد الإخراج نفسه؛ إذا بقي هناك من تشغيل انقطع، احذفه.

مثلًا، بعد إلغاء `--monochrome`، يعرض `--android --check` ملفات الطبقة القديمة بعلامة `STALE`.
التوليد العادي يحتفظ بها في السجل وعلى القرص. لتحديث الأيقونات وإزالة المخرجات القديمة، شغّل الأمر التالي:

<div dir="ltr">

```shell
java -jar app-icons-0.14.0-cli.jar --android --clean logo.svg app/src/main/res
```

</div>

يحذف `--clean` الملفات المسجّلة التي ما زالت تطابق بصمتها فقط. إذا صادف ملفًا قديمًا معدّلًا أو مستخدمًا
كمدخل، يتوقف ويذكر مساره. يمكنك نقل الملف المعدّل إلى اسم آخر للاحتفاظ به ثم إعادة الأمر.
الخياران `--clean` و`--check` يُستخدمان في أمرين منفصلين.

في جذر المستودع الذي تحفظ فيه المخرجات، أضف القواعد التالية إلى `.gitattributes` حتى تحتفظ
الملفات النصية المولّدة بنهايات أسطر LF بعد Git checkout، بما في ذلك على Windows مع `core.autocrlf=true`.

<div dir="ltr">

```gitattributes
*.webmanifest text eol=lf
.app-icons-generated text eol=lf
preview.html text eol=lf
**/res/mipmap-anydpi-v26/ic_launcher.xml text eol=lf
**/res/drawable/ic_launcher_background.xml text eol=lf
**/*.appiconset/Contents.json text eol=lf
```

</div>

إذا كنت تكتب موارد Android في مجلد اسمه غير `res`، عدّل المسارين ليتوافقا معه.
للملفات المتتبّعة مسبقًا، نفّذ مثلًا `git add --renormalize -- app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml app/src/main/res/drawable/ic_launcher_background.xml`
واحفظ التغيير مع `.gitattributes`.

### فحص الملفات بـ GitHub Action

الإصدارات من v0.14.0 فما بعد تعمل أيضًا كـ GitHub Action. ينزّل ملف الـCLI الخاص بإصداره، ويتحقق منه بملف
`.sha256` المنشور معه، ثم يشغّله. يحتاج الـCLI إلى Java 21 أو أحدث: أجهزة GitHub (runners) فيها هذا الإصدار
حتى لو كانت Java الافتراضية فيها أقدم. على الأجهزة الأخرى أضف قبله `actions/setup-java` مع `java-version: '21'`.

<div dir="ltr">

```yaml
steps:
  - uses: actions/checkout@v7
  - uses: MohamedSalah-13/app-icons@v0.14.0
    with:
      input: art/logo.svg
      output: public
      pwa: true
```

</div>

تتبع المدخلات خيارات سطر الأوامر: `input` و`output`، و`true` لأي من `pwa` و`android` و`ios` و`preview`،
و`background-color` و`foreground` و`monochrome` و`manifest-template`. تبدأ المسارات من مجلد العمل (workspace).
مع ملف الإعدادات ضع `config` وحده، واترك إعدادات التوليد داخل الملف:

<div dir="ltr">

```yaml
  - uses: MohamedSalah-13/app-icons@v0.14.0
    with:
      config: config/icons.json
```

</div>

القيمة الافتراضية لـ`mode` هي `check`، فيشغّل `--check` ويُفشل الخطوة عند أي ملف `MISSING` أو `DIFFERENT` أو `STALE`،
ويظهر كل منها في السجل (log). `mode: generate` يكتب الأيقونات، و`mode: clean` يكتبها ويحذف المخرجات القديمة كما يفعل
`--clean`. يشغّل `version` إصدارًا آخر مثل `0.13.0`، ويشغّل `jar` ملف CLI من مجلد العمل بدل تنزيله.

## الاستخدام

المكتبة منشورة على Maven Central، فلا تحتاج أي مستودع إضافي. في `pom.xml`:

<div dir="ltr">

```xml
<dependency>
    <groupId>io.github.mohamedsalah-13</groupId>
    <artifactId>app-icons</artifactId>
    <version>0.14.0</version>
</dependency>
```

</div>

وفي Gradle:

<div dir="ltr">

```kotlin
implementation("io.github.mohamedsalah-13:app-icons:0.14.0")
```

</div>

أول إصدار على Maven Central هو `0.11.1`. الإصدارات السابقة حتى `v0.11.0` متاحة من JitPack فقط بالإحداثيات القديمة
`com.github.MohamedSalah-13:app-icons:<tag>`.

عند استخدام Java Modules، أضف إلى `module-info.java` السطر `requires com.hamza.icons;`.
إذا استعملت `SvgDrawing` فأضف أيضًا `requires com.github.weisj.jsvg;` وضع JSVG على
الـmodule path وقت الترجمة والتشغيل. وإذا استعملت `AppIcons` فأضف `requires javafx.graphics;`
أو وحدة JavaFX تتيحها لتطبيقك مثل `javafx.controls`.

### 1. الرسم وكتابة الملفات

ملف واحد في المشروع، مثلًا `packaging/AppIcon.java`، فيه الرسم فقط:

<div dir="ltr">

```java
import com.hamza.icons.IconDrawing;
import com.hamza.icons.IconSet;

public class AppIcon {
    public static void main(String[] args) throws Exception {
        IconSet.of(IconDrawing.grid(256, AppIcon::draw))
                .ico("packaging/app.ico")                       // مشغّل Windows والمثبّت
                .icns("packaging/app.icns")                     // تطبيق macOS
                .png("packaging/app.png", 512)                  // حزمة Linux
                .pngs("src/main/resources/img/icon-%d.png")     // نوافذ البرنامج
                .write(java.nio.file.Path.of(args.length > 0 ? args[0] : "."))
                .forEach(file -> System.out.println("wrote " + file));
    }

    /** الرسم على شبكة 256؛ size هو المقاس الفعلي بالبكسل، وبه يُقرَّر ما يُحذف من التفاصيل. */
    static void draw(java.awt.Graphics2D g, int size) {
        boolean tiny = size <= 24;
        g.setColor(new java.awt.Color(0x1D4ED8));
        g.fill(new java.awt.geom.RoundRectangle2D.Double(8, 8, 240, 240, 64, 64));
        if (!tiny) {
            // التفاصيل التي تتحول إلى ضبابية في المقاسات الصغيرة
        }
    }
}
```

</div>

يُشغَّل يدويًا عند تعديل الأيقونة فقط، من جذر المشروع، والملفات الناتجة تُحفظ في المستودع:

<div dir="ltr">

```
java -cp "%USERPROFILE%\.m2\repository\io\github\mohamedsalah-13\app-icons\0.14.0\app-icons-0.14.0.jar" packaging\AppIcon.java .
```

</div>

الجار موجود في هذا المسار بعد أي بناء Maven للمشروع.

- `IconDrawing.grid(256, ...)` للرسم بإحداثيات ثابتة أيًّا كان المقاس. بدونها يستلم الرسم إحداثيات
  البكسل مباشرة، وهذا ما يحتاجه رسم يريد خطوطًا على حدود البكسل في المقاسات الصغيرة.
- لبرنامج له أكثر من أيقونة (عميل وخادم مثلًا): `IconSet` لكل رسم.
- `ico(path, 16, 32, 48, 256)` لاختيار المقاسات، و `pngs(pattern, 16, 32)` كذلك.
- مسارات الملفات نسبية إلى مجلد `write(root)`. يجهّز البرنامج كل الملفات أولًا، ثم يستبدل كل ملف
  بإعادة تسمية ذرّية على نظام الملفات. إذا فشل استبدال ملف، يحاول استرجاع الملفات السابقة وحذف
  الملفات الجديدة. ينطبق الاسترجاع على الأخطاء أثناء التشغيل؛ انقطاع الكهرباء أو إنهاء العملية
  أثناء الاستبدال قد يترك بعض الملفات محدّثة.

### 2. أيقونة النافذة

<div dir="ltr">

```java
private static final AppIcons ICONS = AppIcons.load(Main.class::getResourceAsStream, "/img/icon-%d.png");

ICONS.applyTo(stage);                 // النافذة الرئيسية
ICONS.applyTo(dialog.getDialogPane().getScene().getWindow());   // الحوار لا يرث أيقونة مالكه
ICONS.largest();                      // أكبر صورة، لنافذة «حول البرنامج»
```

</div>

`Main.class::getResourceAsStream` تُكتب في البرنامج نفسه، فتقرأ موارده حتى من وحدة (module) لا تفتح
حزمة الصور. المقاس الذي لا يوجد ملفه يُسجَّل تحذيرًا ويُتجاوز، فلا يتعطل تشغيل البرنامج بسبب أيقونة.

### 3. أيقونة تطبيق Android وiOS

من الرسم نفسه، داخل مجلد `res` للتطبيق (تطبيق Flutter مثلًا):

<div dir="ltr">

```java
String res = "android/app/src/main/res";
IconSet.of(icon)                                      // الأيقونة كاملة: العلامة على خلفيتها
        .androidLauncher(res)                         // ما قبل Android 8
        .androidAdaptive(res, mark, TOP, BOTTOM)      // Android 8 فأحدث
        .write(appRoot);
```

</div>

- `androidLauncher` يكتب الأيقونة كاملة بمقاس 48dp في الكثافات الخمس: `mipmap-<density>/ic_launcher.png`.
- `androidAdaptive` يكتب الأيقونة المتكيفة التي يقصّها المشغّل بشكله (دائرة أو مربع مستدير):
  العلامة وحدها `mipmap-<density>/ic_launcher_foreground.png`، والخلفية `drawable/ic_launcher_background.xml`
  (لون واحد، أو لونان من الأعلى إلى الأسفل)، والملف الذي يجمعهما `mipmap-anydpi-v26/ic_launcher.xml`.
- `mark` رسم ثانٍ: **العلامة بلا خلفية** على مربع شفاف 108dp. المشغّل يعرض الوسط 72 وقد يقصّه إلى دائرة قطرها 66،
  فتبقى العلامة داخل الـ 66 الوسطى. لو رُسمت الخلفية داخل الصورة لظهرت زواياها داخل القصّ.
- العلامة نفسها تُعطى أيضًا كطبقة monochrome، وهي التي يلوّنها المشغّل ذو السمات بحسب شكلها فقط.
- الاسم دائمًا `ic_launcher`، وهو ما يتوقعه Android و Flutter.

وأيقونة تطبيق iOS تُكتب في مجلد أيقونة التطبيق داخل الـasset catalog:

<div dir="ltr">

```java
IconSet.of(icon)
        .iosAppIcon("ios/Runner/Assets.xcassets/AppIcon.appiconset", BACKGROUND)
        .write(appRoot);
```

</div>

- `iosAppIcon` يكتب `AppIcon-1024.png`، وهو الأيقونة كاملة بمقاس 1024 بكسل بلا شفافية، و`Contents.json` الذي يشير
  إليها. يولّد Xcode 14 وما بعده المقاسات الأخرى. دون لون، تكون الخلفية بيضاء.

### 4. الرسم من ملف SVG

لتطبيق ويب أيقونته ملف SVG: الملف نفسه هو الرسم، وكل مقاس يُرسم منه مباشرة، بلا Playwright ولا متصفح.

<div dir="ltr">

```java
IconSet.of(SvgDrawing.of(Path.of("src/main/resources/static/icons/app.svg")))
        .png("src/main/resources/static/icons/app-192.png", 192)
        .png("src/main/resources/static/icons/app-512.png", 512)
        .ico("src/main/resources/static/favicon.ico", 16, 32, 48)
        .write(projectRoot);
```

</div>

- `SvgDrawing.of(String)` يأخذ نص SVG مباشرة، وهو المناسب حين تختلف الصيغ: أيقونة بزوايا مستديرة، وأخرى
  maskable تملأ المربع كله، وثالثة لـ iOS. كل صيغة نص SVG و `IconSet` خاص بها.
- يُفضَّل أن يحمل الملف `viewBox` مربعًا؛ ما يرسمه داخله يملأ الأيقونة في كل مقاس.
- تُقرأ الصور المشار إليها بمسار نسبي في `<image href="images/mark.png">`
  أو `xlink:href` من مجلد ملف SVG. احتفظ بالصور مع الرسم في Git حتى يجدها CI. إذا غابت صورة،
  يتوقف التوليد و`--check` برسالة تتضمن اسمها. ينطبق هذا على الـCLI و`SvgDrawing.of(Path)`.
  إذا كان مرجع الصورة مسارًا مطلقًا أو رابط شبكة، يذكر الخطأ ملف الـSVG وقيمة `href` قبل كتابة المخرجات.
  استخدم مسارًا نسبيًا أو ضمّن الصورة داخل الرسم باستخدام `data:`.
- **هذا الجزء وحده يحتاج مكتبة أخرى**، تُضاف في مشروعك بجوار app-icons:

<div dir="ltr">

```xml
<dependency>
    <groupId>com.github.weisj</groupId>
    <artifactId>jsvg</artifactId>
    <version>2.2.0</version>
</dependency>
```

</div>

  ومع التشغيل بـ `java -cp` يُضاف جارها إلى المسار بجوار جار app-icons. من لا يستخدم `SvgDrawing` لا يحتاجها.
- الناتج لا يطابق لقطة المتصفح بايت ببايت: محرّك الرسم مختلف، فتختلف بكسلات التنعيم على الحواف. في أيقونتين
  حقيقيتين قورنتا بلقطات Chromium كان متوسط الفرق أقل من درجة لون واحدة من 255 في المقاسات 180 فأكبر، ونحو
  ثلاث درجات في مقاس 32 حيث الحواف أغلب الصورة.

## ما الذي يُكتب

| الملف | المقاسات | الصيغة |
|---|---|---|
| `.ico` | 16، 20، 24، 32، 40، 48، 64، 96، 128، 256 | 256 بصيغة PNG، والباقي Bitmap ‏32 بت |
| `.icns` | 32، 64، 128، 256، 512، 1024 | PNG تحت الأنواع `ic11` `ic12` `ic07` `ic08` `ic09` `ic10` |
| `pngs` | 16، 24، 32، 48، 64، 128، 256 | PNG شفاف |

- مقاسات `.ico` هي ما يطلبه Explorer وشريط المهام والاختصار من تكبير 100% إلى 250%.
- المقاسات الأصغر من 256 تُخزَّن Bitmap لأن كل أداة تتعامل مع الأيقونات تقرؤها (Inno Setup ومترجم
  الموارد منها)، بينما PNG داخل `.ico` لا يضمنه إلا Windows نفسه. لذلك الملف أكبر: نحو 150 كيلوبايت.
- لمن يحتاج تحكمًا أدق: `Ico.encode(frames, pngFrom)` و `Icns.encode(drawing)` يعيدان البايتات مباشرة.

## نشر إصدار جديد على GitHub

حدّث رقم المشروع في `pom.xml` وروابط الإصدار في هذا الدليل، واحفظ التعديلات في Git. ضع وسمًا
بصيغة `v<version>` على الـcommit المراد نشره وارفع الوسم إلى GitHub. مثلًا، إذا كان رقم المشروع
`1.2.3`، استخدم `git tag -a v1.2.3 -m "App Icons v1.2.3"` ثم `git push origin v1.2.3`.

يتحقق الـCI من تطابق الوسم مع رقم المشروع، ويشغّل اختبارات Maven وفحوص Windows وLinux وmacOS.
عند نجاحها ينشر ملف الـCLI الذي اجتاز الاختبارات ومعه ملف بصمة بالاسم نفسه وامتداد `.sha256`.
للتحقق من التنزيل على Linux، ضع الملفين في مجلد واحد وشغّل مثلًا `sha256sum -c app-icons-1.2.3-cli.jar.sha256`.
يستخدم الـGitHub Action عند هذا الوسم الملف نفسه، فيعمل `uses: MohamedSalah-13/app-icons@v1.2.3` بعد نشر الإصدار.

وفي الوقت نفسه يوقّع الـCI المكتبة وينشرها على Maven Central، مستخدمًا الـsecrets `CENTRAL_USERNAME` و`CENTRAL_PASSWORD`
(token من Central Portal) و`MAVEN_GPG_KEY` و`MAVEN_GPG_PASSPHRASE`. الإصدار المنشور على Central لا يُحذف ولا يُستبدل.
كل دفع إلى `main` يجرّب التوقيع دون نشر، فيظهر أي خلل في المفتاح قبل وضع الوسم.

عند تحديث روابط الإصدار، حدّث الملفين `README.md` و`README.ar.md` معًا.

## الرخصة

المكتبة مرخّصة بموجب [Apache License 2.0](LICENSE): يمكنك استخدامها ونسخها وتعديلها وتوزيعها، في المشاريع
المفتوحة والتجارية، بشرط إرفاق نص الرخصة وملف [NOTICE](NOTICE) مع أي نسخة توزّعها، والإشارة إلى الملفات التي عدّلتها.

</div>
