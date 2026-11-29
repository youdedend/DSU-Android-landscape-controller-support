# DSU Landscape 3.2 — زر الخيارات وزر الإعدادات ظاهران دائمًا

نسخة أفقية من [AndroidDSU](https://github.com/PlayXboxtion963/AndroidDSU) تدعم يد تحكم حقيقية
عبر **البلوتوث** أو **كيبل OTG/USB**، وترسل الإدخال إلى المحاكي ببروتوكول DSU على المنفذ 26760.

## ما تم إصلاحه في 3.2

- **زر الخيارات (⋮) وزر الإعدادات (⚙) أصبحا ظاهرين وثابتين** أعلى يمين الشريط العلوي،
  بحجم كبير وأسلوب نفس أزرار اللعبة — بدلًا من أيقونات القائمة الصغيرة التي كانت تُقتطع
  عند حافة الشاشة في الوضع الأفقي (كما في لقطة الشاشة التي أرسلتها).
- زر **⋮** يفتح نفس قائمة الخيارات القديمة: الحساسية، العصا الافتراضية، لوحة اللمس،
  تعديل نص الأزرار، تبديل A/B و X/Y، حول.
- زر **⚙** يفتح شاشة الإعدادات مباشرة.
- تحسين ألوان قائمة الخيارات (نص داكن/فاتح مناسب) في الوضعين الليلي والنهاري.
- لم تُحذف أي ميزة من 3.1: شاشة الإعدادات، تبديل الاتجاه (أفقي/عمودي/تلقائي)،
  الحساسية، إظهار/إخفاء العصا ولوحة اللمس، والواجهة العربية.

## التثبيت

1. نزّل `DSU-Landscape-v3.2.apk` من هذه الصفحة.
2. ثبّته (موقّع بمفتاح debug، أندرويد 5.0+). يمكن تثبيته فوق النسخة السابقة مباشرة
   (نفس معرّف التطبيق `com.plawyue.wiimotedsu.landscape`)، أو بجانب AndroidDSU الأصلية.
3. وصّل اليد (بلوتوث بعد الإقران، أو OTG مباشرة)، ثم أضف مصدر DSU في المحاكي
   بنفس عنوان IP الظاهر في الشريط العلوي والمنفذ **26760**.

## ملاحظات

- بيانات الحركة من **الهاتف** (جيروسكوب/تسارع)، لأن حساسات اليد غير متاحة عبر واجهات أندرويد العامة.
- الاهتزاز من المحاكي يهزّ الهاتف وليس اليد.
- عند تغيير اتجاه الشاشة يعاد تشغيل خادم DSU؛ أعد الاتصال من المحاكي إن لزم.

---

# English — 3.2

**Fixed:** the options (⋮) and settings (⚙) buttons are now real, full-size buttons in the top-right
corner of the toolbar. Previously they were toolbar overflow icons that got clipped at the screen
edge in landscape, so the options menu looked hidden/unusable.

* **⋮ Options** opens the same list as before: sensitivity, virtual joystick, touch pad, edit
  button text, A/B · X/Y swap, about.
* **⚙ Settings** opens the settings screen directly.
* Popup menu colours now adapt to day and night themes.
* Nothing from 3.1 was removed: settings screen, landscape/portrait/automatic orientation switch,
  motion gains, remembered joystick/touch-pad toggles, Arabic UI (plus English and Chinese).

Install `DSU-Landscape-v3.2.apk` (Android 5.0+, debug-signed), connect the pad over Bluetooth or
USB/OTG, then add a DSU motion source in Cemu / Dolphin / yuzu / Ryujinx at the IP shown in the
toolbar, port 26760. Motion comes from the phone's sensors; MIT licensed, based on
PlayXboxtion963/AndroidDSU.
