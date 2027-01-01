<?php

namespace App\\Models;

use Illuminate\\Database\\Eloquent\\Model;

use Illuminate\\Database\\Eloquent\\Relations\\BelongsTo;
use Illuminate\\Database\\Eloquent\\Relations\\HasMany;

class AppScreen extends Model
{
    protected $fillable = ['app_project_id', 'title', 'intro', 'position', 'is_home'];

    protected function casts(): array { return ['is_home' => 'boolean']; }
    public function project(): BelongsTo { return $this->belongsTo(AppProject::class, 'app_project_id'); }
    public function blocks(): HasMany { return $this->hasMany(AppContentBlock::class, 'app_screen_id')->orderBy('position'); }
}
