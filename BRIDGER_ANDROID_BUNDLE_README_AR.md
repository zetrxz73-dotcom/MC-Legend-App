# حزمة دمج Bridger مع MineHub — المرحلة الأولى

هذه الحزمة تضيف طبقة أولية لإنشاء ملف Bedrock بصيغة `.mcworld` من داخل محرك Bridger، مع ضبط بيانات Hardcore في `level.dat`.

## ما الذي تضيفه؟

- جسر JNI اسمه `BridgerNative.cpp`.
- واجهة Kotlin اسمها `BridgerEngine.kt`، وتُرجع أرشيف `.mcworld` أو تحفظه إلى URI من Android Storage Access Framework.
- إعداد CMake منفصل لـ Android.
- استخدام تنفيذ تسلسلي لـ `parallel_for` في هذه المرحلة لتجنب اعتماد TBB.
- ملف vcpkg خاص باعتمادات Android.
- سكربت توليد موارد Bridger المضمّنة باستخدام مترجم المضيف، قبل بدء بناء NDK.
- Workflow جديد مستقل لبناء Debug APK على GitHub Actions بمعمارية `arm64-v8a`.

## حدود المرحلة الأولى

- هذه النسخة تنشئ عالمًا تجريبيًا مسطحًا مع منصة حجرية 16×16 وتفعّل علم Hardcore في `level.dat`.
- لم نربط زر الإنشاء في `WorldCreatorScreen` بعد؛ نحتاج مراجعة الشاشة الحالية لإضافة زر اختيار ملف `.mcworld` وربطه بطريقة آمنة.
- لا تنشئ هذه المرحلة تضاريس الجزر أو الغابات أو الكهوف أو الممالك. هذه تحتاج مولّد تضاريس منفصلًا.
- بناء APK لا يثبت وحده أن Minecraft طبّق قواعد الموت الدائم. يجب فتح العالم في Minecraft Bedrock واختبار الموت فعليًا.
- لم يتم إجراء بناء Android فعلي داخل بيئة إعداد الحزمة؛ GitHub Actions سيكشف توافق المكتبات وواجهات المصدر، ثم نصلح أي خطأ من سجل البناء.

## التثبيت عبر Termux

بعد تنزيل ZIP إلى مجلد التنزيلات وفك ضغطه، ادخل إلى مجلد الحزمة ثم نفّذ:

```bash
bash scripts/install_into_project.sh "$HOME/MC-Legend-App" "$HOME/bridger-source/bridger-master"
```

السكربت:
- يتحقق من وجود تعديلات Hardcore في نسخة Bridger المحلية.
- ينسخ وحدات Bridger المطلوبة فقط ويحافظ على مصدر Bridger الأصلي.
- ينشئ نسخة احتياطية مؤرخة من `app/build.gradle.kts` قبل تحديثه.
- يتوقف بدل استبدال أي ملف دمج موجود مسبقًا.
- لا ينفذ أي أمر Git ولا يرفع الملفات.

## الفحص قبل الرفع

من مجلد التطبيق:

```bash
cd "$HOME/MC-Legend-App"
git diff --check
git status --short
```

بعد مراجعة قائمة الملفات فقط، يمكن رفع التعديلات يدويًا بموافقتك. لا يحتوي أي سكربت في الحزمة على `git add` أو `git commit` أو `git push`.

## واجهة Kotlin المتاحة

```kotlin
val engine = BridgerEngine(context)
val bytes = engine.createHardcoreWorld(config)
```

للتصدير إلى URI تم اختياره عبر SAF:

```kotlin
engine.exportHardcoreWorld(config, contentResolver, destinationUri)
```

يجب استدعاء التصدير من coroutine بسبب استخدام `Dispatchers.IO`.

## ملاحظة إصدار Minecraft

يستخدم الجسر إصدار Bedrock المثبّت في بيانات Bridger المضمّنة حاليًا. يجب مطابقة إصدار Minecraft الفعلي على الجهاز قبل اعتماد المنتج.
