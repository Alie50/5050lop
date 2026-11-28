# Circuit Wiring Simulator - تطبيق محاكاة الدوائر الكهربائية

تطبيق أندرويد لمحاكاة الدوائر الكهربائية (مشابه لتطبيق Circuit Wiring Simulator) مع جميع المحتويات، **بدون تسجيل دخول** و**بدون مدفوعات**.

## مميزات التطبيق

- ✅ واجهة رسومية intuitive لرسم الدوائر الكهربائية
- ✅ إضافة مكونات: بطارية، مقاومة، لمبة LED، مفتاح، تأريض، سلك
- ✅ توصيل المكونات بالأسلاك عبر السحب والإفلات
- ✅ محاكاة تدفق التيار (إضاءة اللمبات عند إكمال الدائرة)
- ✅ حفظ الدائرة كملف JSON وتحميلها لاحقاً
- ✅ دعم orientations (عمودي/أفقي)
- ✅ بدون تسجيل دخول، بدون مدفوعات، مجاني بالكامل

## هيكل المشروع

```
CircuitWiringSimulator/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/circuitwiringsimulator/
│   │   │   ├── MainActivity.kt       # النشاط الرئيسي
│   │   │   ├── AboutActivity.kt      # شاشة عن التطبيق
│   │   │   ├── CircuitView.kt        # العرض الرئيسي للرسم والمحاكاة
│   │   │   └── Component.kt          # نماذج البيانات (المكونات والأسلاك)
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   └── activity_about.xml
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   ├── colors.xml
│   │   │   │   └── themes.xml
│   │   │   ├── drawable/
│   │   │   │   ├── ic_launcher.xml
│   │   │   │   ├── ic_launcher_foreground.xml
│   │   │   │   └── canvas_border.xml
│   │   │   └── AndroidManifest.xml
│   │   ├── build.gradle.kts
│   │   └── proguard-rules.pro
│   ├── build.gradle.kts
│   └── ...
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew                         # سكريبت البناء (نظام لينكس/ماك)
├── gradlew.bat                     # سكريبت البناء (ويندوز)
├── gradle/wrapper/
│   └── gradle-wrapper.properties
├── .devcontainer/
│   ├── devcontainer.json           # إعدادات GitHub Codespaces
│   ├── Dockerfile                  # صورة Docker مع Android SDK
│   └── setup-android.sh            # سكريبت الإعداد الأولي
└── README.md
```

## كيفية البناء والتشغيل عبر GitHub Codespaces

### الخطوة 1: رفع المشروع إلى GitHub

```bash
cd CircuitWiringSimulator
git init
git add .
git commit -m "Initial commit: Circuit Wiring Simulator"
git branch -M main
git remote add origin https://github.com/USERNAME/CircuitWiringSimulator.git
git push -u origin main
```

### الخطوة 2: فتح المشروع في GitHub Codespaces

1. اذهب إلى مستودع المشروع على GitHub
2. اضغط على زر **"Code"** → اختر **"Codespaces"** → **"Create codespace on main"**
3. سيبدأ Codespaces في تثبيت Android SDK وجاهزة البيئة تلقائياً

### الخطوة 3: بناء ملف APK

فيorne Terminal داخل Codespace، شغّل الأمر التالي:

```bash
cd /workspaces/CircuitWiringSimulator
./gradlew assembleDebug
```

سيتم إنشاء ملف APK في المسار التالي:

```
app/build/outputs/apk/debug/app-debug.apk
```

### الخطوة 4: تثبيت واختبار APK

1. حمل ملف `app-debug.apk` إلى هاتفك الأندرويد
2. فعّل "التثبيت من مصادر غير معروفة" في إعدادات الهاتف
3. افتح ملف APK وثبّت التطبيق
4. جرّب التطبيق:
   - أضف بطارية ومقاومة ومصباح LED من لوحة المكونات اليمنى
   - وصلهم بأسلاك عبر وضع "توصيل أسلاك"
   - اضغط "تشغيل المحاكاة" لرؤية الضوء يضيء

## اختبار العمل (هل يعمل أم لا)

بعد البناء عبر Codespaces:

| الفحص | الحالة |
|------|--------|
| تجميع الكود (Compile) | ✅ يجب أن ينجح دون أخطاء |
| إنشاء ملف APK | ✅ يُنشأ في `app/build/outputs/apk/debug/` |
| تثبيت على جهاز أندرويد | ✅ يتطلب تمكين التثبيت من مصادر غير معروفة |
| إضافة مكونات | ✅ تعمل عبر أزرار اللوحة اليمنى |
| توصيل أسلاك | ✅ يعمل عبر وضع "توصيل أسلاك" |
| محاكاة التيار | ✅ اللمبة تضيء عند إغلاق الدائرة |
| حفظ/تحميل الدائرة | ✅ يعمل كملف JSON في مجلد التنزيلات |

## المتطلبات

- **minSdk**: 24 (Android 7.0 Nougat وما فوق)
- **targetSdk**: 34 (Android 14)
- **Java**: 17 (مضمن في Codespace Dockerfile)
- **Android SDK**: الإصدار 34

## ملاحظات هامة

- التطبيق **لا يتطلب اتصالاً بالإنترنت**
- التطبيق **لا يحتوي على تسجيل دخول أو حسابات**
- التطبيق **مجاني بالكامل** ولا يحتوي على مدفوعات
- الحفظ والتحميل يستخدم تخزين الهاتف المحلي (مجلد Downloads)

## استكشاف الأخطاء

إذا واجهت مشاكل في البناء:

1. تأكد من قبول تراخيص Android SDK:
   ```bash
   yes | sdkmanager --licenses
   ```

2. تأكد من تثبيت Java 17:
   ```bash
   java -version
   ```

3. نظّف المشروع وأعد البناء:
   ```bash
   ./gradlew clean
   ./gradlew assembleDebug
   ```

## الترخيص

هذا المشروع مفتوح المصدر ومجاني للاستخدام والاست modification.
