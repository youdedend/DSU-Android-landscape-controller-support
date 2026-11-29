# DSU Landscape 3.0 — نسخة أفقية + دعم يد التحكم (Bluetooth و OTG)

نسخة معدّلة من [AndroidDSU](https://github.com/PlayXboxtion963/AndroidDSU) تعمل بالوضع الأفقي،
وتستقبل الإدخال من يد تحكم حقيقية موصولة **بلوتوث** أو **كيبل OTG/USB**، وترسله إلى المحاكي
عبر بروتوكول DSU (Cemuhook) على المنفذ 26760.

## ما الجديد في هذه النسخة

- **واجهة أفقية كاملة**: أزرار الأكتاف أعلى الشاشة، الأسهم (D-Pad) أسفل اليسار، أزرار A/B/X/Y
  أسفل اليمين، وصف الأزرار (PS / L3 / R3 / Op / Sh / LOCK) بأعلى الوسط.
- **دعم يد التحكم عبر البلوتوث وعبر OTG في نفس الوقت** — أندرويد يمرّر الاثنين بنفس الطريقة،
  لذلك يعملان بدون أي إعداد إضافي أو صلاحيات.
- **العصي التحليلية** بحساسية ميتة دائرية، والزنادات التحليلية (L2/R2)، وأسهم الـ Hat.
- **التعرّف على اليد أثناء التشغيل**: توصيلها أو فصلها يظهر فورًا في شريط الحالة
  (`USB/OTG: …` أو `Bluetooth: …`).
- **أزرار الشاشة تضيء** عند الضغط على اليد (تأكيد بصري).
- **خيار تبديل A/B و X/Y** (تخطيط نينتندو) من قائمة الخيارات، ويُحفظ.
- **ملء الشاشة الأفقية** (بدون شريط حالة أو شريط تنقّل يزاحم الأزرار).
- **إبلاغ المحاكي بنوع الاتصال** (USB أو Bluetooth) داخل بيانات الفتحة.
- **تثبيت جانبي**: معرّف التطبيق مختلف، فيمكن تثبيت هذه النسخة بجانب AndroidDSU الأصلية.
- كل مزايا النسخة الأصلية موجودة: كل أزرار DSU، الجيروسكوب/مقياس التسارع، الاهتزاز، لوحة اللمس،
  تعديل نص الأزرار، ضبط الحساسية، واجهة عربية/إنجليزية (واجهة التطبيق إنجليزية/صينية كما في الأصل).

## التثبيت

1. نزّل ملف `DSU-Landscape-*.apk` من هذه الصفحة.
2. فعّل "التثبيت من مصادر غير معروفة" ثم ثبّت الملف.
3. المتطلبات: أندرويد 5.0 أو أحدث، ونفس شبكة الواي فاي مع الكمبيوتر.

> الملف موقّع بمفتاح debug (لا يوجد توقيع للنشر على المتجر). إن رفض النظام التثبيت، احذف أي نسخة
> سابقة من هذا التطبيق ثم أعد المحاولة.

## طريقة الاستخدام

1. وصّل يد التحكم:
   - **بلوتوث:** اقرنها من إعدادات أندرويد أولًا.
   - **OTG:** وصّلها عبر محوّل USB-C، وستظهر مباشرة.
2. افتح التطبيق — سيظهر عنوان IP في الشريط العلوي.
3. في المحاكي (Cemu / Dolphin / yuzu / Ryujinx) أضف مصدر DSU بنفس الـ IP والمنفذ **26760**.
4. عند اتصال المحاكي تتحول أيقونة السحابة إلى "متصل".

## خريطة الأزرار

| يد التحكم | DSU | زر الشاشة |
| --- | --- | --- |
| A | A / Cross | A |
| B | B / Circle | B |
| X | X / Square | X |
| Y | Y / Triangle | Y |
| LB / L1 | L1 | L1 |
| RB / R1 | R1 | R1 |
| LT / L2 (≥ 45 %) | L2 | L2 |
| RT / R2 (≥ 45 %) | R2 | R2 |
| ضغط العصا اليسرى/اليمنى | L3 / R3 | L3 / R3 |
| Start | Option | Op |
| Back / Select | Share | Sh |
| Guide / PS | PS | PS |
| الأسهم / Hat | D-Pad | الأسهم |
| العصا اليسرى/اليمنى | العصا اليسرى/اليمنى | — |

## ملاحظات

- بيانات الحركة (الجيروسكوب والتسارع) تبقى من **الهاتف**، لأن أندرويد لا يوفّر واجهة عامة
  لقراءة حساسات يد التحكم.
- الاهتزاز القادم من المحاكي يهزّ **الهاتف** (ميزة النسخة الأصلية) وليس اليد.
- تمييز `USB/OTG` عن `Bluetooth` في شريط الحالة اجتهادي (وجود جهاز USB HID)، ولا يؤثر على الإدخال.
- لتشغيل الوضع العمودي أيضًا: غيّر `android:screenOrientation` في المانيفست إلى `fullSensor`.

---

# English

Landscape build of AndroidDSU that accepts a real gamepad over **Bluetooth or USB/OTG** and
streams it to Cemu / Dolphin / yuzu / Ryujinx through the Cemuhook (DSU) protocol on port 26760.

Highlights: landscape pad layout, Bluetooth + OTG input through a single code path, analog sticks
with radial dead zone, analog triggers, hat d-pad, hot-plug detection with a status line, on-screen
button highlighting, Nintendo A/B · X/Y swap, immersive full screen, USB/Bluetooth connection type
reported to the emulator, installs side by side with the original app.

Install the `DSU-Landscape-*.apk` below (Android 5.0+, debug-signed), connect the pad, then add a
DSU motion source in your emulator pointing at the IP shown in the toolbar, port 26760.

Motion data still comes from the phone's gyro/accelerometer; pad rumble is not supported (the phone
vibrates instead). Licensed MIT, based on PlayXboxtion963/AndroidDSU.
