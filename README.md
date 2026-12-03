# app-icons

[![License: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

مكتبة Java صغيرة تكتب ملفات أيقونة البرنامج كلها **من رسم واحد**، وتحمّلها على نوافذ JavaFX.
كل برنامج يحتفظ برسمه فقط؛ كتابة `.ico` و `.icns` وصور PNG تُكتب مرة واحدة هنا بدل نسخها في كل مشروع.

- **وقت تعديل الأيقونة** (`com.hamza.icons`): ترسم كل مقاس مستقلًا ثم تكتب ملف Windows ‏(`.ico`)،
  وملف macOS ‏(`.icns`)، وصورة Linux، وصور نوافذ البرنامج.
- **وقت التشغيل** (`com.hamza.icons.fx`): تضع الأيقونة بكل مقاساتها على النافذة والحوارات.
- **من SVG** (`com.hamza.icons.svg`): لمن أيقونته ملف SVG لا رسم بالكود، كتطبيقات الويب؛ بلا متصفح.
- تحتاج المكتبة Java 21 فأحدث ووحدة `java.desktop` من الـJDK. تحميل أيقونات النوافذ يحتاج JavaFX،
  وقراءة SVG تحتاج JSVG.

## تحويل SVG من سطر الأوامر

نزّل [ملف CLI للإصدار v0.10.7](https://github.com/MohamedSalah-13/app-icons/releases/download/v0.10.7/app-icons-0.10.7-cli.jar)، ثم شغّله باستخدام Java 21 فأحدث:

```shell
java -jar app-icons-0.10.7-cli.jar logo.svg output
```

للبناء من المصدر، شغّل `mvn verify` من جذر المشروع. ستجد الملف في `target/app-icons-0.10.7-cli.jar`.

يحمل ملف الـCLI مكتبة JSVG معه. ينشئ الأمر داخل `output` ملفّي `app.ico` و`app.icns`،
وصورة `app.png` بمقاس 512، وسبع صور داخل `png/` بأسماء مثل `icon-16.png` و`icon-256.png`.
يطبع مسار كل ملف بعد نجاح الكتابة. يعرض الخيار `--help` طريقة الاستخدام.

يقارن التوليد محتوى كل ملف بالبايت ويكتب الملفات الناقصة أو المختلفة فقط،
فتحتفظ الملفات المطابقة بمواعيد تعديلها. يظل الـCLI يطبع مسارات جميع المخرجات عند النجاح.

يمكن أن تكون المخرجات بجوار المدخلات. إذا طابق أحد مسارات الإخراج
ملف الـSVG أو قالب الـmanifest أو صورة محلية يقرأها الرسم، يتوقف التوليد و`--check` برسالة
تذكر المسارين قبل كتابة أي ملفات. اختر مجلد إخراج آخر أو غيّر اسم المصدر وحدّث مرجعه في الرسم.

### أيقونات Android من سطر الأوامر

بعد تنزيل ملف الـCLI، مرّر مجلد موارد Android نفسه كمجلد الإخراج:

```shell
java -jar app-icons-0.10.7-cli.jar --android --foreground mark.svg --background-color "#17324d" logo.svg app/src/main/res
java -jar app-icons-0.10.7-cli.jar --check --android --foreground mark.svg --background-color "#17324d" logo.svg app/src/main/res
```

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

### أيقونات PWA

بعد تنزيل ملف الـCLI، شغّل الأمر التالي لتوليد أيقونات الويب وملف الـmanifest في مجلد النشر.

```shell
java -jar app-icons-0.10.7-cli.jar --pwa "My App.svg" public
```

| المخرجات داخل `public` | الاستخدام |
|---|---|
| `icon-192.png` و`icon-512.png` | أيقونتان بالشفافية الأصلية |
| `maskable-192.png` و`maskable-512.png` | خلفية بيضاء معتمة والشعار بالكامل داخل دائرة القص الآمنة |
| `apple-touch-icon.png` | أيقونة شاشة iOS الرئيسية بمقاس 180×180 وخلفية بيضاء |
| `manifest.webmanifest` | اسم التطبيق من اسم ملف SVG، ووضع العرض `standalone`، ومسارات نسبية للأيقونات |

ضع الملفات بجوار صفحة بدء التطبيق. يشير `start_url` و`scope` إلى مجلد الـmanifest نفسه (`./`)،
فيدعم النشر تحت مسار فرعي. أضف الوسمين التاليين داخل `<head>` في صفحة البدء:

```html
<link rel="manifest" href="./manifest.webmanifest">
<link rel="apple-touch-icon" sizes="180x180" href="./apple-touch-icon.png">
```

### تخصيص قالب PWA وخلفية الأيقونات

يقبل `--pwa` خيارين مستقلين. يقرأ `--manifest-template` ملف JSON بترميز UTF-8.
مثال لملف `config/app.webmanifest`:

```json
{
  "name": "صندوق البريد",
  "short_name": "البريد",
  "theme_color": "#17324d",
  "shortcuts": [{"name": "الوارد", "url": "./inbox"}]
}
```

```shell
java -jar app-icons-0.10.7-cli.jar --pwa --manifest-template config/app.webmanifest --background-color "#17324d" logo.svg public
java -jar app-icons-0.10.7-cli.jar --check --pwa --manifest-template config/app.webmanifest --background-color "#17324d" logo.svg public
```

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

```shell
java -jar app-icons-0.10.7-cli.jar --preview logo.svg output
```

افتح `output/preview.html` مباشرة في المتصفح. الصور مضمّنة في الصفحة، وتظهر الأيقونة الصغيرة
بمقاسي 16 و32 بكسل، ونسخة Apple touch بمقاس 180، وأيقونة maskable بمقاس 192 بقصّ دائري وآخر مربع مستدير.
يولّد `--preview` بمفرده صفحة المعاينة فقط. أضف `--pwa` لكتابة ملفات الويب معها،
أو `--background-color "#17324d"` لمعاينة لون الخلفية. يقارن `--check --preview` الصفحة بالمحتوى المتوقع.

يعرض `--android --preview` الأيقونة العادية، والطبقة الأمامية فوق لون
الخلفية بقصّ دائري ومربّع مستدير. تقدر تظهر أو تخفي دائرة المنطقة الآمنة بقطر 66dp من الصفحة.
استخدم نفس خيارات `--foreground` والخلفية مع `--check` لفحص موارد Android والمعاينة معًا.
عند الجمع مع `--pwa`، تظهر أيقونات Android والويب في صفحة واحدة.

### إعدادات المشروع من ملف JSON

يدعم الإصدار `v0.10.7` الخيار `--config`. احفظ الإعدادات في Git، مثلًا في
`config/icons.json`. المسارات النسبية الخمسة (`input` و`output` و`foreground` و`monochrome`
و`manifest-template`) تبدأ من مجلد ملف الإعدادات. تظل مراجع الصور داخل كل SVG نسبية لمجلد الرسم نفسه.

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

استخدم ملف الـCLI المنزّل مع نفس الإعدادات للتوليد والفحص والتنظيف.

```shell
java -jar app-icons-0.10.7-cli.jar --config config/icons.json
java -jar app-icons-0.10.7-cli.jar --check --config config/icons.json
java -jar app-icons-0.10.7-cli.jar --clean --config config/icons.json
```

الحقلان `input` و`output` مطلوبان. تقبل `pwa` و`android` و`preview` قيمًا منطقية وافتراضها
`false`. تستخدم خيارات اللون والقالب وطبقات Android نفس شروط سطر الأوامر وقيمه الافتراضية.
مع `--config` توضع خيارات التوليد داخل الملف، وتختار `--check` أو `--clean` وقت التشغيل.

### فحص الملفات في CI

استخدم ملف الـCLI المنزّل لفحص المخرجات المحفوظة في مشروعك.

```shell
# أيقونات سطح المكتب
java -jar app-icons-0.10.7-cli.jar --check logo.svg output

# أيقونات الويب وملف manifest.webmanifest
java -jar app-icons-0.10.7-cli.jar --check --pwa "My App.svg" public
```

يقارن `--check` محتوى كل ملف متوقع بايتًا ببايت، ويتحقق من المخرجات القديمة المسجّلة. يقرأ الملفات الموجودة
ويترك محتواها ومواعيد تعديلها كما هي، حتى لو كان مجلد الإخراج نفسه مفقودًا.
كود الخروج `0` يعني التطابق. عند وجود فروق يطبع `MISSING` أو `DIFFERENT` أو `STALE` مع مسار كل ملف ويخرج
بالكود `1`. أخطاء القراءة أو الرسم تفشل أيضًا بالكود `1`، وصيغة الأمر غير الصحيحة ترجع `2`.

يحفظ التوليد في مجلد الإخراج سجلًا اسمه `.app-icons-generated` فيه المسارات النسبية وبصمة SHA-256
للملفات التي كتبها. احفظه في Git مع الأيقونات حتى يستطيع CI اكتشاف المخرجات القديمة بعد checkout.
يعتمد السجل على مجلد الإخراج؛ استخدم مجلدًا مستقلًا لكل مجموعة أيقونات تُولَّد بخيارات مستقلة.
في المجلدات القديمة يبدأ التتبّع عند أول كتابة أو تغيير لكل ملف. الملف الموجود مسبقًا والمطابق تمامًا
يحتفظ بملكيته الأصلية، والملفات الإضافية خارج السجل يتجاهلها الفحص والتنظيف.

مثلًا، بعد إلغاء `--monochrome`، يعرض `--android --check` ملفات الطبقة القديمة بعلامة `STALE`.
التوليد العادي يحتفظ بها في السجل وعلى القرص. لتحديث الأيقونات وإزالة المخرجات القديمة، شغّل الأمر التالي:

```shell
java -jar app-icons-0.10.7-cli.jar --android --clean logo.svg app/src/main/res
```

يحذف `--clean` الملفات المسجّلة التي ما زالت تطابق بصمتها فقط. إذا صادف ملفًا قديمًا معدّلًا أو مستخدمًا
كمدخل، يتوقف ويذكر مساره. يمكنك نقل الملف المعدّل إلى اسم آخر للاحتفاظ به ثم إعادة الأمر.
الخياران `--clean` و`--check` يُستخدمان في أمرين منفصلين.

في جذر المستودع الذي تحفظ فيه المخرجات، أضف القواعد التالية إلى `.gitattributes` حتى تحتفظ
الملفات النصية المولّدة بنهايات أسطر LF بعد Git checkout، بما في ذلك على Windows مع `core.autocrlf=true`.

```gitattributes
*.webmanifest text eol=lf
.app-icons-generated text eol=lf
preview.html text eol=lf
**/res/mipmap-anydpi-v26/ic_launcher.xml text eol=lf
**/res/drawable/ic_launcher_background.xml text eol=lf
```

إذا كنت تكتب موارد Android في مجلد اسمه غير `res`، عدّل المسارين ليتوافقا معه.
للملفات المتتبّعة مسبقًا، نفّذ مثلًا `git add --renormalize -- app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml app/src/main/res/drawable/ic_launcher_background.xml`
واحفظ التغيير مع `.gitattributes`.

## الاستخدام

`pom.xml`:

```xml
<repositories>
    <!-- قبل JitPack دائمًا: انظر الملاحظة أسفل المقطع -->
    <repository>
        <id>central</id>
        <url>https://repo.maven.apache.org/maven2</url>
        <snapshots>
            <enabled>false</enabled>
        </snapshots>
    </repository>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.MohamedSalah-13</groupId>
    <artifactId>app-icons</artifactId>
    <version>v0.10.7</version>
</dependency>
```

**لا تحذف `central` من المقطع.** مستودعات المشروع تُسأل قبل Maven Central الموروث، فلو ذُكر `jitpack.io` وحده
لسأله Maven أولًا عن كل مكتبة في المشروع. و JitPack يردّ على بعض ما ليس عنده بملف فارغ بدل 404 (مثل
`xml-apis:xml-apis-ext`)، فيُحفظ جار فارغ ويفشل البناء بـ `zip file is empty` على أي جهاز مستودعه المحلي فارغ،
وأولها خادم CI. يعمل على جهازك لأن الجار السليم محفوظ عندك من قبل.

عند استخدام Java Modules، أضف إلى `module-info.java` السطر `requires com.hamza.icons;`.
إذا استعملت `SvgDrawing` فأضف أيضًا `requires com.github.weisj.jsvg;` وضع JSVG على
الـmodule path وقت الترجمة والتشغيل. وإذا استعملت `AppIcons` فأضف `requires javafx.graphics;`
أو وحدة JavaFX تتيحها لتطبيقك مثل `javafx.controls`.

### 1. الرسم وكتابة الملفات

ملف واحد في المشروع، مثلًا `packaging/AppIcon.java`، فيه الرسم فقط:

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

يُشغَّل يدويًا عند تعديل الأيقونة فقط، من جذر المشروع، والملفات الناتجة تُحفظ في المستودع:

```
java -cp "%USERPROFILE%\.m2\repository\com\github\MohamedSalah-13\app-icons\v0.10.7\app-icons-v0.10.7.jar" packaging\AppIcon.java .
```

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

```java
private static final AppIcons ICONS = AppIcons.load(Main.class::getResourceAsStream, "/img/icon-%d.png");

ICONS.applyTo(stage);                 // النافذة الرئيسية
ICONS.applyTo(dialog.getDialogPane().getScene().getWindow());   // الحوار لا يرث أيقونة مالكه
ICONS.largest();                      // أكبر صورة، لنافذة «حول البرنامج»
```

`Main.class::getResourceAsStream` تُكتب في البرنامج نفسه، فتقرأ موارده حتى من وحدة (module) لا تفتح
حزمة الصور. المقاس الذي لا يوجد ملفه يُسجَّل تحذيرًا ويُتجاوز، فلا يتعطل تشغيل البرنامج بسبب أيقونة.

### 3. أيقونة تطبيق Android

من الرسم نفسه، داخل مجلد `res` للتطبيق (تطبيق Flutter مثلًا):

```java
String res = "android/app/src/main/res";
IconSet.of(icon)                                      // الأيقونة كاملة: العلامة على خلفيتها
        .androidLauncher(res)                         // ما قبل Android 8
        .androidAdaptive(res, mark, TOP, BOTTOM)      // Android 8 فأحدث
        .write(appRoot);
```

- `androidLauncher` يكتب الأيقونة كاملة بمقاس 48dp في الكثافات الخمس: `mipmap-<density>/ic_launcher.png`.
- `androidAdaptive` يكتب الأيقونة المتكيفة التي يقصّها المشغّل بشكله (دائرة أو مربع مستدير):
  العلامة وحدها `mipmap-<density>/ic_launcher_foreground.png`، والخلفية `drawable/ic_launcher_background.xml`
  (لون واحد، أو لونان من الأعلى إلى الأسفل)، والملف الذي يجمعهما `mipmap-anydpi-v26/ic_launcher.xml`.
- `mark` رسم ثانٍ: **العلامة بلا خلفية** على مربع شفاف 108dp. المشغّل يعرض الوسط 72 وقد يقصّه إلى دائرة قطرها 66،
  فتبقى العلامة داخل الـ 66 الوسطى. لو رُسمت الخلفية داخل الصورة لظهرت زواياها داخل القصّ.
- العلامة نفسها تُعطى أيضًا كطبقة monochrome، وهي التي يلوّنها المشغّل ذو السمات بحسب شكلها فقط.
- الاسم دائمًا `ic_launcher`، وهو ما يتوقعه Android و Flutter.

### 4. الرسم من ملف SVG

لتطبيق ويب أيقونته ملف SVG: الملف نفسه هو الرسم، وكل مقاس يُرسم منه مباشرة، بلا Playwright ولا متصفح.

```java
IconSet.of(SvgDrawing.of(Path.of("src/main/resources/static/icons/app.svg")))
        .png("src/main/resources/static/icons/app-192.png", 192)
        .png("src/main/resources/static/icons/app-512.png", 512)
        .ico("src/main/resources/static/favicon.ico", 16, 32, 48)
        .write(projectRoot);
```

- `SvgDrawing.of(String)` يأخذ نص SVG مباشرة، وهو المناسب حين تختلف الصيغ: أيقونة بزوايا مستديرة، وأخرى
  maskable تملأ المربع كله، وثالثة لـ iOS. كل صيغة نص SVG و `IconSet` خاص بها.
- يُفضَّل أن يحمل الملف `viewBox` مربعًا؛ ما يرسمه داخله يملأ الأيقونة في كل مقاس.
- تُقرأ الصور المشار إليها بمسار نسبي في `<image href="images/mark.png">`
  أو `xlink:href` من مجلد ملف SVG. احتفظ بالصور مع الرسم في Git حتى يجدها CI. إذا غابت صورة،
  يتوقف التوليد و`--check` برسالة تتضمن اسمها. ينطبق هذا على الـCLI و`SvgDrawing.of(Path)`.
  إذا كان مرجع الصورة مسارًا مطلقًا أو رابط شبكة، يذكر الخطأ ملف الـSVG وقيمة `href` قبل كتابة المخرجات.
  استخدم مسارًا نسبيًا أو ضمّن الصورة داخل الرسم باستخدام `data:`.
- **هذا الجزء وحده يحتاج مكتبة أخرى**، تُضاف في مشروعك بجوار app-icons:

```xml
<dependency>
    <groupId>com.github.weisj</groupId>
    <artifactId>jsvg</artifactId>
    <version>2.2.0</version>
</dependency>
```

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

## الرخصة

المكتبة مرخّصة بموجب [Apache License 2.0](LICENSE): يمكنك استخدامها ونسخها وتعديلها وتوزيعها، في المشاريع
المفتوحة والتجارية، بشرط إرفاق نص الرخصة وملف [NOTICE](NOTICE) مع أي نسخة توزّعها، والإشارة إلى الملفات التي عدّلتها.
