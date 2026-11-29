# DSU Landscape 3.3 — إصلاح الوضع العمودي

نسخة أفقية من [AndroidDSU](https://github.com/PlayXboxtion963/AndroidDSU) تدعم يد تحكم حقيقية
عبر **البلوتوث** أو **كيبل OTG/USB**، وترسل الإدخال إلى المحاكي ببروتوكول DSU على المنفذ 26760.

## ما تم إصلاحه في 3.3

- **الوضع العمودي (Portrait) كان مكسورًا**: عند التبديل من الإعدادات إلى "عمودي" كانت الشاشة
  تُظهر الشريط العلوي فقط في منتصف الشاشة وبقية الأزرار مختفية (كما في اللقطة التي أرسلتها).
  السبب أن تخطيط النسخة الأصلية يعتمد على صفوف بأوزان داخل `Toolbar` ارتفاعه `wrap_content`
  وبداخله `RelativeLayout` بارتفاع `match_parent`، فكان الشريط يتمدد ليأخذ كامل الشاشة وتُضغط
  بقية الأزرار إلى ارتفاع صفر.
- **أُعيد بناء تخطيط الوضع العمودي بالكامل** بنفس المعرّفات وبنفس أسلوب التخطيط الأفقي:
  - الشريط العلوي (IP + حالة اليد + ⋮ + ⚙) بارتفاع ثابت.
  - صف أزرار الأكتاف أعلى الشاشة: L1 / L2 / R1 / R2.
  - الأسهم أسفل اليسار، وأزرار A/B/X/Y أسفل اليمين.
  - صف النظام أسفل الشاشة: PS / L3 / R3 / OP / SH / LOCK.
  - العصا الافتراضية ولوحة اللمس (اختياري، من الإعدادات) في منتصف الشاشة.
- لا تغيير على الوضع الأفقي: زر الخيارات ⋮ والإعدادات ⚙، تبديل الاتجاه، الحساسية،
  والواجهة العربية كلها كما هي في 3.2.

## التثبيت

1. نزّل `DSU-Landscape-v3.3.apk` من هذه الصفحة.
2. ثبّته فوق النسخة السابقة مباشرة (نفس معرّف التطبيق، موقّع بمفتاح debug، أندرويد 5.0+).
3. من ⚙ → **اتجاه الشاشة** اختر: أفقي (موصى به) / عمودي / تلقائي.

## ملاحظات

- البيانات الحركية من **الهاتف** (جيروسكوب/تسارع).
- تغيير الاتجاه يعيد تشغيل خادم DSU؛ أعد الاتصال من المحاكي إن لزم.
- إن ظهر شريط أسود رفيع أعلى الشاشة بعد التبديل، اسحب من الحافة أو أعد فتح التطبيق
  ليُعاد تفعيل ملء الشاشة تلقائيًا.

---

# English — 3.3

**Fixed portrait mode.** Switching to *Portrait* in Settings left the screen almost empty: the
toolbar was stretched to the full height and every button collapsed. The upstream portrait layout
stacked weighted `wrap_content` rows inside a `wrap_content` Toolbar whose child `RelativeLayout`
used `match_parent`.

The portrait layout has been **rebuilt** with the same view ids and the same explicit-height
structure as the landscape layout:

* fixed-height toolbar (IP, controller status, ⋮ Options, ⚙ Settings)
* shoulder row on top: L1 / L2 / R1 / R2
* d-pad bottom-left, A/B/X/Y bottom-right
* system row along the bottom: PS / L3 / R3 / OP / SH / LOCK
* optional virtual sticks / touch pad in the middle (from Settings)

Nothing else changed from 3.2: on-screen Options and Settings buttons, orientation switch, gains,
Arabic UI.

Install `DSU-Landscape-v3.3.apk` (Android 5.0+, debug-signed) and pick the orientation in
⚙ → *Screen orientation*. Motion comes from the phone's sensors; MIT licensed, based on
PlayXboxtion963/AndroidDSU.
