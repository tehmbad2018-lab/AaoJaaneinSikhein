<?php

namespace App\\Models;

use Illuminate\\Database\\Eloquent\\Model;

use Illuminate\\Database\\Eloquent\\Relations\\BelongsTo;
use Illuminate\\Database\\Eloquent\\Relations\\HasMany;

class AppContentBlock extends Model
{
    protected $fillable = ['app_screen_id', 'title', 'type', 'body', 'settings', 'position'];

    protected function casts(): array { return ['settings' => 'array']; }
    public function screen(): BelongsTo { return $this->belongsTo(AppScreen::class, 'app_screen_id'); }
    public function entries(): HasMany { return $this->hasMany(AppFormEntry::class, 'app_content_block_id'); }
}
