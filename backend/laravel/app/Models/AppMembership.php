<?php

namespace App\\Models;

use Illuminate\\Database\\Eloquent\\Model;

use Illuminate\\Database\\Eloquent\\Relations\\BelongsTo;

class AppMembership extends Model
{
    protected $fillable = ['app_project_id', 'user_id', 'role'];

    public function project(): BelongsTo { return $this->belongsTo(AppProject::class, 'app_project_id'); }
    public function user(): BelongsTo { return $this->belongsTo(User::class); }
}
