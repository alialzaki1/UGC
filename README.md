# UGC — University Grade Calculator | حاسبة الدرجات الجامعية

تطبيق أندرويد أصلي (**Kotlin + Jetpack Compose + Material 3**) لإدارة المواد الجامعية وتقسيم الدرجات، وحساب الدرجة النهائية والمتبقي للنجاح (الافتراضي `60%` وقابل للتخصيص لكل مادة)، مع دعم كامل للغتين **العربية (RTL)** و**الإنجليزية (LTR)** والمظهر الداكن/الفاتح.

A native Android app built with **Kotlin + Jetpack Compose + Material 3** for managing university courses, entering weighted grade breakdowns, projecting final grades, and calculating how much you need to pass (default `60%`, customizable per course), with full **Arabic (RTL)** / **English (LTR)** bilingual UI and Dark Mode.

## الميزات | Features
- **المواد وتقسيم الدرجات (Courses & Breakdown):** إضافة/تعديل/حذف المواد مع الساعات المعتمدة، رمز المادة، لون البطاقة، وقالب سريع (`اختبارات 15% + واجبات 15% + نصفي 30% + نهائي 40%`).
- **حساب المتبقي للنجاح (Remaining-to-Pass Tracker):** شريط تقدم مع مؤشر واضح عند درجة النجاح، وتوضيح الدرجة الخام المطلوبة بالضبط إذا بقي تقييم واحد فقط (مثل الامتحان النهائي).
- **إدخال الدرجات بأي مقياس ومجموعات التقييم (Any-Scale Input & Groups):** مثل `17 / 20` تُحوّل تلقائياً لوزنها من المئة، مع توزيع **بالتساوي** أو **حسب الدرجة العظمى**.
- **الدرجات الإضافية (Bonus / Extra Credit):** تُضاف فوق الـ `100%` دون التأثير على الأوزان الأساسية.
- **حاسبة الدرجة المستهدفة (Target Grade Calculator):** أزرار سريعة (`60%`–`95%`) مع شريط تمرير تفاعلي.
- **حاسبة المعدل الفصلي والتراكمي (Semester & Cumulative GPA):** التبديل بين **المتوقع النهائي** و**المحصّل فقط**، وإدخال المعدل والساعات السابقة، وسلّم تقديرات **4.0 قابل للتعديل**.
- **ثنائي اللغة ومظهر داكن (Bilingual & Dark Mode):** تبديل فوري بين العربية والإنجليزية وبين الوضع الفاتح والداكن أو التلقائي.
- **حفظ محلي بالكامل (Offline Local Storage):** تخزين محلي بصيغة JSON مع نسخة احتياطية دون حاجة لإنترنت أو حساب.

## المتطلبات والبناء | Requirements & Build
- JDK 17+ (tested on OpenJDK 21)
- Android SDK `compileSdk = 35`, `minSdk = 24`, `targetSdk = 35`
- Gradle 8.8 (wrapper included)

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

سيكون ملف APK الناتج في:
```
app/build/outputs/apk/debug/app-debug.apk
```

يمكنك أيضاً فتح المجلد مباشرة في **Android Studio** والضغط على **Run**.

## هيكل المشروع | Project Structure
- `app/src/main/java/com/ugc/app/model/Models.kt` — النماذج وسلّم التقديرات الافتراضي
- `app/src/main/java/com/ugc/app/calc/GradeCalculator.kt` — محرك الحسابات (المواد، البونص، الهدف، المعدل)
- `app/src/main/java/com/ugc/app/data/` — التخزين المحلي JSON والبيانات التجريبية
- `app/src/main/java/com/ugc/app/i18n/Strings.kt` — الترجمة العربية والإنجليزية
- `app/src/main/java/com/ugc/app/ui/` — الشاشات، المكونات، الثيم، و`UgcViewModel`
- `app/src/test/java/com/ugc/app/GradeCalculatorTest.kt` — اختبارات الوحدة
