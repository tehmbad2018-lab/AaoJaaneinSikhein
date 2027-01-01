<?php

use App\Http\Controllers\Api\AppEntryController;
use App\Http\Controllers\Api\AppProjectController;
use App\Http\Controllers\Api\AuthController;
use Illuminate\Support\Facades\Route;

Route::prefix('v1')->group(function () {
    Route::post('/auth/login', [AuthController::class, 'login'])
        ->middleware('throttle:5,1');

    Route::middleware('auth:sanctum')->group(function () {
        Route::get('/auth/me', [AuthController::class, 'me']);
        Route::post('/auth/logout', [AuthController::class, 'logout']);

        Route::get('/apps', [AppProjectController::class, 'index']);
        Route::post('/apps', [AppProjectController::class, 'store'])
            ->middleware('throttle:20,1');

        Route::prefix('/apps/{app}')->group(function () {
            Route::middleware('app.role:viewer')->group(function () {
                Route::get('/', [AppProjectController::class, 'show']);
                Route::get('/entries', [AppEntryController::class, 'index']);
            });

            Route::middleware('app.role:operator')->group(function () {
                Route::post('/entries', [AppEntryController::class, 'store']);
                Route::patch('/entries/{entry}', [AppEntryController::class, 'update']);
            });

            Route::delete('/entries/{entry}', [AppEntryController::class, 'destroy'])
                ->middleware('app.role:admin');
        });
    });
});
