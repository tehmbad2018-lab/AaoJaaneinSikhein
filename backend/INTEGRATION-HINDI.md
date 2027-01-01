# Laravel overlay integration notes

## 1. Sanctum on the User model

In the newly generated Laravel project's existing app/Models/User.php, preserve the current model and add the Sanctum trait import:

    use Laravel\\Sanctum\\HasApiTokens;

Then add HasApiTokens to the model's existing trait list. For example, if it currently uses HasFactory and Notifiable, it should use all three. Do not replace the entire User model with a guessed template.

## 2. Register the role middleware

In Laravel 12, open bootstrap/app.php. Inside the existing withMiddleware callback, add this alias while preserving other middleware:

    $middleware->alias([
        'app.role' => \\App\\Http\\Middleware\\EnsureAppRole::class,
    ]);

## 3. Add the API route file

Run php artisan install:api in the fresh Laravel project. Copy this repository's backend/laravel/routes/api.php to the generated project's routes/api.php. Check bootstrap/app.php still includes the API route file in withRouting (the installer normally configures it).

## 4. Copy the overlay

Copy these folders/files into the new Laravel project, preserving their relative paths:

- backend/laravel/app/Models/App*.php
- backend/laravel/app/Http/Middleware/EnsureAppRole.php
- backend/laravel/app/Http/Controllers/Api/
- backend/laravel/database/migrations/
- backend/laravel/routes/api.php

## 5. API endpoints

All paths are under /api/v1.

| Method | Path | Authentication / role |
|---|---|---|
| POST | /auth/login | Public, throttled |
| GET | /auth/me | Sanctum |
| POST | /auth/logout | Sanctum |
| GET | /apps | Sanctum |
| POST | /apps | Sanctum, owner becomes Admin |
| GET | /apps/{app} | Viewer or higher |
| GET | /apps/{app}/entries | Viewer or higher |
| POST | /apps/{app}/entries | Operator or Admin |
| PATCH | /apps/{app}/entries/{entry} | Operator or Admin |
| DELETE | /apps/{app}/entries/{entry} | Admin only |\n| POST | /apps/{app}/screens | Admin only |\n| PATCH | /apps/{app}/screens/{screen} | Admin only |\n| DELETE | /apps/{app}/screens/{screen} | Admin only |\n| POST | /apps/{app}/screens/{screen}/blocks | Admin only |\n| PATCH | /apps/{app}/blocks/{block} | Admin only |\n| DELETE | /apps/{app}/blocks/{block} | Admin only |

Login returns a Sanctum bearer token once. Keep it in an appropriately protected client credential store; never put it in localStorage, app JSON export, source code or logs. Logout revokes the current token.

## 6. Before first run

- Configure a new database in .env; do not use JANSETU's existing database.
- Ensure the default Laravel users migration runs before the Builder migration.
- Create an initial user through a trusted local/admin provisioning method. Public registration is intentionally not provided in this first pass.
- Run php artisan migrate.
- Run php artisan route:list --path=api and inspect routes.
- Screen and block management endpoints are implemented in AppStructureController; their IDs are scoped to the selected app. See backend/API-SCREENS-BLOCKS.md for request examples.\n- Add automated feature tests for login, role boundaries, cross-app data isolation, screen/block CRUD, audit logs and validation before any public deployment.

## Security and implementation status

This is a source overlay, not a complete Laravel application. It has not been installed with Composer, migrated against a real database, or executed in a Laravel runtime in this repository. Do not expose it publicly or store real records until those checks and tests pass. HTTPS and secure token storage are mandatory.
