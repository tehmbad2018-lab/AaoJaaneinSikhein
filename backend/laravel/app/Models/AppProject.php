<?php

namespace App\\Models;

use Illuminate\\Database\\Eloquent\\Model;

use Illuminate\\Database\\Eloquent\\Relations\\BelongsTo;
use Illuminate\\Database\\Eloquent\\Relations\\HasMany;

class AppProject extends Model
{
    protected $fillable = ['owner_id', 'name', 'category', 'theme', 'navigation_style'];

    public function owner(): BelongsTo { return $this->belongsTo(User::class, 'owner_id'); }
    public function memberships(): HasMany { return $this->hasMany(AppMembership::class); }
    public function screens(): HasMany { return $this->hasMany(AppScreen::class)->orderBy('position'); }
    public function entries(): HasMany { return $this->hasMany(AppFormEntry::class); }
    public function auditLogs(): HasMany { return $this->hasMany(AppAuditLog::class); }
}
