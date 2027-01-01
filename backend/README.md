# Universal App Builder — Laravel API foundation

यह folder मौजूदा Android ऐप से अलग, स्वतंत्र Laravel backend की शुरुआती source files रखता है। इसे सीधे JANSETU project में न डालें।

## चुना गया आधार

- Laravel 12
- PHP 8.2+
- MySQL 8+
- Laravel Sanctum token authentication
- सभी API routes पर authentication और app membership/role validation

## महत्वपूर्ण स्थिति

यह अभी Laravel overlay / foundation है, पूरा runnable Laravel project नहीं। Repository में Laravel framework skeleton, vendor dependencies, वास्तविक login controller, API controllers, automated tests या deployment configuration अभी शामिल नहीं हैं। इनकी जाँच और निर्माण अगले चरणों में होगा। इस अवस्था में इसे सार्वजनिक या कार्यालय डेटा के लिए deploy न करें।

## नया स्वतंत्र प्रोजेक्ट तैयार करना

अपने कंप्यूटर पर अलग folder चुनें, उदाहरण के लिए D:\Universal-App-Builder-Backend। JANSETU के folder को न बदलें।

    composer create-project laravel/laravel:^12.0 Universal-App-Builder-Backend
    cd Universal-App-Builder-Backend
    php artisan install:api

php artisan install:api Sanctum और API routing की Laravel 12 व्यवस्था तैयार करता है। इसके बाद इस repository के backend/laravel/ में रखी फाइलों को उनके समान relative paths पर Laravel project में कॉपी करें।

## डेटाबेस

1. MySQL में नया database बनाएँ, उदाहरण: universal_app_builder।
2. Laravel project की .env में DB_CONNECTION, DB_HOST, DB_PORT, DB_DATABASE, DB_USERNAME सेट करें।
3. .env को GitHub पर commit न करें।
4. इस overlay की migration को database/migrations/ में कॉपी करने के बाद चलाएँ:

    php artisan migrate

Migration Laravel के मौजूदा users table को संदर्भित करती है। पहले Laravel की default users migration मौजूद होनी चाहिए।

## डेटा मॉडल

- app_projects: ऐप का मालिक और सेटिंग्स
- app_memberships: ऐप के सदस्य और उनकी भूमिका
- app_screens: ऐप की स्क्रीनें और क्रम
- app_content_blocks: स्क्रीन के कंटेंट ब्लॉक
- app_form_entries: ऐप-विशिष्ट फॉर्म रिकॉर्ड
- app_audit_logs: रिकॉर्ड गतिविधि का न्यूनतम ऑडिट इतिहास

हर रिकॉर्ड app project से जुड़ा है। API controllers को प्रत्येक अनुरोध पर project membership और role जाँचना होगा; केवल client द्वारा भेजे app ID पर भरोसा नहीं करना है।

## भूमिका नीति

- admin: ऐप सेटिंग, सदस्य/भूमिका और सभी रिकॉर्ड पर पूर्ण नियंत्रण
- operator: ऐप डेटा देखना, बनाना और संपादित करना; हटाना नहीं
- viewer: केवल पढ़ना

सुरक्षा वास्तविक middleware/controller में enforce होगी, UI में बटन छिपाने से नहीं।

## Middleware पंजीकरण

Laravel 12 के bootstrap/app.php में API middleware alias जोड़ें। मौजूदा withMiddleware callback के भीतर:

    $middleware->alias([
        'app.role' => \\App\\Http\\Middleware\\EnsureAppRole::class,
    ]);

API route में पहले auth:sanctum और फिर न्यूनतम भूमिका लगाएँ। उदाहरण के लिए, पढ़ने के लिए viewer, लिखने के लिए operator और delete/role-management के लिए admin। Middleware app owner को admin मानता है और बाकी उपयोगकर्ताओं की app_memberships जाँचता है। यह middleware अभी routes से जोड़ा नहीं गया है; API controllers/routes बनाते समय इसे लागू करना होगा।

## आगे का क्रम

1. Models और relationships.
2. Sanctum login/logout और authenticated /api/me.
3. Membership-aware authorization middleware / policies.
4. App, screen, block और entry API controllers.
5. Validation, audit logging, rate limits और feature tests.
6. Builder localStorage के लिए export/import fallback रखते हुए API sync adapter.
7. HTTPS hosting, backup/restore और deployment.

किसी वास्तविक उपयोगकर्ता का पासवर्ड, API token या database secret चैट या source file में न भेजें।
