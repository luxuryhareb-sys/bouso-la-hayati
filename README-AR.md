# بوصلة حياتي — مشروع Android

مشروع Android Studio لتشغيل تطبيق بوصلة حياتي داخل WebView محلي.

## معلومات التطبيق
- الاسم: بوصلة حياتي
- الحزمة: `com.bousola.hayati`
- الحد الأدنى: Android 6.0 (API 23)
- الواجهة: HTML داخل `app/src/main/assets/index.html`
- التخزين: LocalStorage داخل WebView

## بناء APK
يمكن تشغيل سير العمل من GitHub Actions عبر تبويب Actions ثم Build Android APK. بعد نجاح البناء نزّل Artifact باسم BousolaHayati-debug-apk.

## ملاحظات
- هذا APK تجريبي Debug وليس إصداراً موقعاً للنشر التجاري.
- المزامنة السحابية وتكامل Gemini API غير مدمجين حالياً.
- وظائف الكلام قد تعتمد على دعم WebView وخدمات الصوت المثبتة على الجهاز.
- ملف HTML الحالي يشير إلى Tailwind CDN وخط Google Fonts، لذلك تحميل هذه الموارد يتطلب اتصالاً بالإنترنت ما لم تُستبدل بموارد محلية.
