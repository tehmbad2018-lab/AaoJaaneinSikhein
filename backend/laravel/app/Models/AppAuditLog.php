<?php

namespace App\\Models;

use Illuminate\\Database\\Eloquent\\Model;

use Illuminate\\Database\\Eloquent\\Relations\\BelongsTo;

class AppAuditLog extends Model
{
    protected $fillable = ['app_project_id', 'actor_id', 'action', 'entity_type', 'entity_id', 'metadata'];

    protected function casts(): array { return ['metadata' => 'array']; }
    public function project(): BelongsTo { return $this->belongsTo(AppProject::class, 'app_project_id'); }
    public function actor(): BelongsTo { return $this->belongsTo(User::class, 'actor_id'); }
}
