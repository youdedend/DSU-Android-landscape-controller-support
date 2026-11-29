# DSU Landscape 3.1 — إعدادات + تبديل الاتجاه (أفقي / عمودي)

نسخة أفقية من [AndroidDSU](https://github.com/PlayXboxtion963/AndroidDSU) تدعم يد تحكم حقيقية
عبر **البلوتوث** أو **كيبل OTG/USB**، وترسل الإدخال إلى المحاكي ببروتوكول DSU على المنفذ 26760.

## الجديد في 3.1

- **شاشة إعدادات حقيقية** تُفتح من أيقونة الترس (⚙) في الشريط العلوي:
  - **اتجاه الشاشة**: أفقي / عمودي / تلقائي (يتبع دوران الجهاز) — يُطبَّق فورًا ويُحفظ.
  - حالة يد التحكم المتصلة (الاسم أو "لا توجد يد متصلة").
  - تبديل **A/B و X/Y** (تخطيط نينتندو).
  - **حساسية الجيروسكوب** و**مقياس التسارع** بشرائح تمرير (0.0 – 10.0).
  - إظهار/إخفاء **العصا الافتراضية** و**لوحة اللمس** — ويُحفظ الاختيار بين التشغيلات.
- **ترجمة عربية كاملة** للواجهة (تظهر تلقائيًا إذا كانت لغة الجهاز عربية) بجانب الإنجليزية والصينية.
- خيارات القائمة القديمة (الحساسية/العصا/لوحة اللمس) ما زالت تعمل، وأصبحت تُخزَّن أيضًا.

## التثبيت

1. نزّل `DSU-Landscape-v3.1.apk` من هذه الصفحة.
2. فعّل "التثبيت من مصادر غير معروفة" ثم ثبّت الملف (موقّع بمفتاح debug، والمتطلبات: أندرويد 5.0+).
3. ثبّت بجانب AndroidDSU الأصلية إن أردت (معرّف التطبيق مختلف).

## الاستخدام السريع

1. وصّل اليد: بلوتوث (بعد الإقران من إعدادات أندرويد) أو OTG (تظهر مباشرة).
2. افتح التطبيق، وستجد عنوان IP في الشريط العلوي.
3. في Cemu / Dolphin / yuzu / Ryujinx أضف مصدر DSU بنفس IP والمنفذ **26760**.
4. عند تغيير الاتجاه من الإعدادات قد يلزم إعادة الاتصال من المحاكي (يعاد تشغيل خادم DSU).

## ملاحظات

- بيانات الحركة من **الهاتف** (الجيروسكوب/التسارع)، لأن حساسات اليد غير متاحة عبر واجهات أندرويد العامة.
- الاهتزاز من المحاكي يهزّ الهاتف وليس اليد.
- تمييز `USB/OTG` و`Bluetooth` في الشريط العلوي اجتهادي ولا يؤثر على الإدخال.

---

# English — 3.1

**New:** a real Settings screen (gear icon in the toolbar) with a runtime orientation switch
(landscape / portrait / automatic), controller status and Nintendo A/B · X/Y swap, gyroscope and
accelerometer gain sliders, and remembered toggles for the virtual joystick and touch pad.
Plus a full Arabic UI translation next to English and Chinese.

Install `DSU-Landscape-v3.1.apk` (Android 5.0+, debug-signed, installs side by side with the
original app), connect the pad over Bluetooth or USB/OTG, then add a DSU motion source in your
emulator pointing at the IP shown in the toolbar, port 26760. Changing the orientation restarts
the DSU server, so reconnect if needed.

Motion still comes from the phone's sensors; MIT licensed, based on PlayXboxtion963/AndroidDSU.
