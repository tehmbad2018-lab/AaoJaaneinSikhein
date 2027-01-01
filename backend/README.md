# Universal App Builder — Laravel API foundation

यह folder मौजूदा Android ऐप से अलग, स्वतंत्र Laravel backend की source files रखता है। इसे JANSETU project या उसके database में न डालें।

## चुना गया आधार

- Laravel 12
- PHP 8.2+
- MySQL 8+
- Laravel Sanctum token authentication
- सभी protected API routes पर authentication और app membership/role validation

## वर्तमान स्थिति

यह अभी Laravel overlay / foundation है, पूरा runnable Laravel project नहीं। इसमें migration, models, controllers, middleware और API routes का source है। Laravel framework skeleton, vendor dependencies, configured database, runtime feature tests और deployment configuration अभी तैयार/verify नहीं हैं। इस अवस्था में इसे सार्वजनिक या कार्यालय डेटा के लिए deploy न करें।

## नया स्वतंत्र प्रोजेक्ट

Windows पर الگ folder بنائیں، उदाहरण:

```powershell
cd D:\
composer create-project laravel/laravel:^12.0 Universal-App-Builder-Backend
cd D:\Universal-App-Builder-Backend
php artisan install:api
```

इसके बाद इस repository के `backend/laravel/` में रखी फाइलों को Laravel project में समान relative paths पर कॉपी करें:
- `app/Models/`
- `app/Http/Controllers/Api/`
- `app/Http/Middleware/`
- `routes/api.php` (मौजूदा API routes को जाँचकर merge करें, सीधे overwrite न करें)
- `database/migrations/`

## आवश्यक Laravel integration

1. Laravel के मौजूदा `app/Models/User.php` में `Laravel\Sanctum\HasApiTokens` trait जोड़ें। मौजूदा traits और code सुरक्षित रखें।
2. Laravel 12 के `bootstrap/app.php` में मौजूदा `withMiddleware` callback के अंदर alias register करें:

```php
$middleware->alias([
    'app.role' => \\App\\Http\\Middleware\\EnsureAppRole::class,
]);
```

3. `routes/api.php` में इस overlay के routes merge करें। ये routes `auth:sanctum` और `app.role:viewer/operator/admin` का उपयोग करते हैं।
4. `composer.json` में Sanctum dependency `php artisan install:api` से सुनिश्चित करें।
5. API route prefix और middleware registration को `php artisan route:list --path=api` से जाँचें।

## अलग डेटाबेस

1. MySQL में नया database बनाएँ: `universal_app_builder`।
2. केवल नए Laravel project की `.env` में database settings डालें।
3. `.env` को GitHub पर commit न करें।
4. Laravel की default users migration और overlay migration उपलब्ध होने पर:

```powershell
php artisan migrate
```

यह migration Laravel के `users` table को संदर्भित करती है। JANSETU का database न चुनें।

## भूमिकाएँ

- **admin:** ऐप संरचना और रिकॉर्ड प्रबंधन।
- **operator:** रिकॉर्ड देखना, बनाना और संपादित करना।
- **viewer:** केवल पढ़ना।

भूमिका backend middleware में लागू होती है; केवल UI में बटन छिपाना सुरक्षा नहीं है। App owner को admin माना जाता है। अन्य उपयोगकर्ताओं के लिए `app_memberships` में भूमिका आवश्यक है।

## सुरक्षा और परीक्षण की शर्तें

- अभी सार्वजनिक user registration endpoint नहीं है। पहला admin account trusted local provisioning से बनाना होगा।
- API token को localStorage, exported JSON, source code या logs में न रखें।
- HTTPS के बिना वास्तविक उपयोग न करें।
- Public deployment से पहले login, role restrictions, cross-app isolation, form-entry ownership, audit logging, migration और backup/restore के automated tests आवश्यक हैं।
- Structure sync non-destructive upsert है: भेजे गए screens/blocks create/update होते हैं; omit किए गए remote records delete नहीं होते। Local images और local form entries अभी sync नहीं होते।
- Saved form entries वाले blocks/screens को API delete endpoints से हटाने पर HTTP 409 मिलता है; इस safeguard का runtime integration test अभी बाकी है।

## आगे का क्रम

1. Fresh Laravel project में overlay integration.
2. Sanctum और middleware alias setup.
3. Migration और route registration verification.
4. Automated feature tests: login, role, cross-app isolation, CRUD, audit.
5. Builder sync के end-to-end tests.
6. HTTPS hosting, backups और deployment review.

किसी वास्तविक उपयोगकर्ता का पासवर्ड, API token या database secret चैट या source file में न भेजें।
