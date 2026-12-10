# راهنمای کار روی MusicGardClient

این راهنما برای کل مخزن است. فرمان‌ها را از ریشهٔ پروژه و با `./gradlew` اجرا کنید. نام ریشه در Gradle همچنان `Auxio` است.

## ساختار کد

- `app/src/main/java/org/oxycblt/auxio/`: رابط کاربری، تنظیمات و پخش. برای تغییر رفتار پخش از `playback/` و برای تغییر یک صفحه از بستهٔ همان قابلیت، مثل `home/` یا `search/`، شروع کنید. منابع رابط کاربری در `app/src/main/res/` هستند.
- `musikr/src/main/java/org/oxycblt/musikr/`: خواندن فایل‌ها، تفسیر تگ‌ها، ساخت کتابخانهٔ موسیقی و کش. تست‌ها زیر `musikr/src/test/java/` با همان ساختار بسته قرار دارند.
- `media/` یک ساخت مستقل Gradle برای Media3 و یک زیرماژول Git است. `musikr/src/main/cpp/` کد بومی و اسکریپت ساخت TagLib را دارد؛ خود `taglib/` نیز زیرماژول است.

## راه‌اندازی

1. پس از کلون، `git submodule update --init --recursive` را اجرا کنید. از نسخه‌های ثبت‌شده در مخزن استفاده کنید.
2. برای Gradle از JDK 21 شرکت JetBrains استفاده کنید. نسخه‌های SDK و NDK در `build.gradle` ریشه مشخص شده‌اند؛ هنگام نگارش، SDK هدف ۳۷ و NDK برابر `28.2.13676358` است. برای ساخت بومی، Ninja و CMake لازم‌اند؛ اسکریپت TagLib در نبود CMake روی PATH، نسخهٔ `3.22.1` را در SDK جست‌وجو می‌کند.
3. مسیر واقعی SDK را با `sdk.dir` در `local.properties` ریشه تنظیم کنید. برای همگام‌سازی Android Studio همین مقدار را در `media/local.properties` هم بنویسید؛ در غیر این صورت ماژول FFmpeg ممکن است حتی با وجود NDK نصب‌شده خطای «SDK location not found» بدهد. این دو فایل محلی‌اند.
4. پلاگین‌ها و وابستگی‌های Gradle را از `https://maven.myket.ir/` بگیرید. مخزن جداگانه به ماژول‌ها اضافه نکنید؛ پروژه از `FAIL_ON_PROJECT_REPOS` استفاده می‌کند. اتصال به میزبان مایکت باید مستقیم باشد. اگر برای میزبان دیگری پروکسی لازم است، آن را محلی تنظیم کنید و آدرس یا اعتبارنامهٔ پروکسی را در مخزن ننویسید. در این محیط، فهرست آرشیوهای SDK مایکت در `../sdk-archives.csv` است.

## ساخت و تست

| هدف | فرمان از ریشه |
| --- | --- |
| ساخت APK دیباگ | `./gradlew :app:assembleDebug` |
| اجرای تست‌های واحد کتابخانه | `./gradlew :musikr:testDebugUnitTest` |
| اجرای یک تست مرتبط با تغییر | `./gradlew :musikr:testDebugUnitTest --tests 'org.oxycblt.musikr.tag.interpret.NamingTest'` |
| بررسی قالب‌بندی | `./gradlew spotlessCheck` |
| بررسی Android Lint | `./gradlew :app:lintDebug :musikr:lintDebug` |
| ساخت و بررسی کامل پروژه | `./gradlew build` |

ابتدا تست مرتبط با تغییر را اجرا کنید. برای مثال، اگر منطق تفسیر تگ تغییر کرده، تست همان رفتار را در بستهٔ `tag/` اضافه یا اصلاح کنید. APK دیباگ در `app/build/outputs/apk/debug/app-debug.apk` قرار می‌گیرد. اگر در زمان ساخت حافظه کم آمد، ابتدا `./gradlew build --max-workers=1` را امتحان کنید.

## قراردادهای تغییر

- مطابق `.github/CONTRIBUTING.md`، کد جدید اندروید را با Kotlin بنویسید؛ استثنای مستند، مؤلفهٔ رابط کاربری است که از پروژهٔ دیگری وارد می‌شود. وابستگی‌ها باید با انتشار در F-Droid سازگار باشند.
- قالب Kotlin با ktfmt و قالب C++ با `eclipse-cdt.xml` تعریف شده است. Spotless سرآیندها را نیز با `NOTICE` تطبیق می‌دهد. بعد از `./gradlew spotlessApply` تفاوت‌ها را بازبینی کنید تا تغییر قالب‌بندی نامرتبط وارد نشود.
- برای تغییر عمدی یک زیرماژول، ابتدا کامیت آن را در مخزن قابل‌دسترسی منتشر کنید و سپس اشاره‌گر زیرماژول را در پروژهٔ اصلی ثبت کنید. پوشه‌های تولیدشده مانند `musikr/src/main/cpp/taglib/pkg/`، خروجی‌های ساخت و تنظیمات محلی SDK را کامیت نکنید.
