# DSU Landscape 3.4 — الجيروسكوب يتبع اتجاه الشاشة

نسخة أفقية من [AndroidDSU](https://github.com/PlayXboxtion963/AndroidDSU) تدعم يد تحكم حقيقية
عبر **البلوتوث** أو **كيبل OTG/USB**، وترسل الإدخال إلى المحاكي ببروتوكول DSU على المنفذ 26760.

## ما تم إصلاحه في 3.4

- **حركة الجيروسكوب والمسرّع كانت مثبتة على وضع الهاتف العمودي.** أندرويد لا يدوّر محاور
  الحسّاسات مع الواجهة أبدًا: المحور X هو "يمين الهاتف" و Y هو "أعلى الهاتف" كما هو مطبوع
  على الجهاز، لذلك كان الميل يبدو صحيحًا في الوضع العمودي ومُدوّرًا 90° في الوضع الأفقي.
- **الآن يتم تدوير كل قراءة حسّاس حسب دوران الشاشة الفعلي** قبل تحويلها إلى بروتوكول DSU:

  | دوران الشاشة | التحويل (x, y) |
  | --- | --- |
  | 0° (عمودي) | `x, y` بدون تغيير |
  | 90° | `-y, x` |
  | 180° | `-x, -y` |
  | 270° | `y, -x` |

  المحور z (الخارج من الشاشة) لا يتغيّر لأن الدوران داخل مستوى الشاشة. النتيجة: نفس
  الإحساس بالحركة في الوضع العمودي والأفقي، و"أعلى الشاشة" هو المرجع دائمًا.
- التبديل بين الاتجاهين الأفقيين (90° ↔ 270°) يُلتقط فورًا دون إعادة تشغيل التطبيق.
- **إعدادان جديدان في ⚙ → محاور الحركة:**
  - **التدوير مع اتجاه الشاشة** (مفعّل افتراضيًا) — إطفاؤه يعيد السلوك القديم (محاور عمودية ثابتة).
  - **عكس اتجاه الوضع الأفقي** — إن ظهرت الحركة معكوسة على جهازك (بعض الأجهزة تبلّغ عن 90°
    بدل 270°)، شغّله.
  - سطر **دوران الشاشة الحالي** يعرض الزاوية التي يراها التطبيق لتسهيل الضبط.

## التثبيت

1. نزّل `DSU-Landscape-v3.4.apk` من هذه الصفحة.
2. ثبّته فوق النسخة السابقة مباشرة (نفس معرّف التطبيق، موقّع بمفتاح debug، أندرويد 5.0+).
3. من ⚙ → **محاور الحركة** تأكد أن "التدوير مع اتجاه الشاشة" مفعّل، ثم اختبر الميل في الوضع الأفقي.

## ملاحظات

- البيانات الحركية من **الهاتف** (جيروسكوب/تسارع)، لا من اليد.
- إن كانت الحركة معكوسة في اتجاه واحد فقط، استخدم مفتاح "عكس اتجاه الوضع الأفقي".
- لا تغيير على الأزرار أو التخطيطات أو الوضع العمودي المُصلَح في 3.3.

---

# English — 3.4

**The gyroscope and accelerometer now follow the screen orientation.**

Android never rotates the sensor axes with the UI: device X is always "right" and device Y
"up" *as printed on the phone*. The DSU mapping therefore felt perfect in portrait but looked
rotated by 90° in landscape. Every sample is now remapped with the current display rotation
before the DSU conversion:

| Screen rotation | Remap (x, y) |
| --- | --- |
| 0° (portrait) | `x, y` |
| 90° | `-y, x` |
| 180° | `-x, -y` |
| 270° | `y, -x` |

`z` (out of the screen) is unchanged by an in-plane rotation. Top of the screen is always the
reference, so motion feels identical in portrait and landscape, and flipping between the two
landscape directions is picked up without restarting the app.

New options in ⚙ → *Motion axes*:

* **Rotate with the screen** (on by default) — turn it off to restore the old fixed portrait axes.
* **Invert landscape direction** — for devices that report 90° where others report 270°.
* A **current screen rotation** line shows the angle the app is using, to make the switch easy to
  reason about.

Install `DSU-Landscape-v3.4.apk` (Android 5.0+, debug-signed). No layout or button changes from
3.3. MIT licensed, based on PlayXboxtion963/AndroidDSU.
