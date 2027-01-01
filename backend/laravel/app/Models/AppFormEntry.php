<?php

namespace App\\Models;

use Illuminate\\Database\\Eloquent\\Model;

use Illuminate\\Database\\Eloquent\\Relations\\BelongsTo;

class AppFormEntry extends Model
{
    protected $fillable = ['app_project_id', 'app_content_block_id', 'submitted_by', 'values'];

    protected function casts(): array { return ['values' => 'array']; }
    public function project(): BelongsTo { return $this->belongsTo(AppProject::class, 'app_project_id'); }
    public function block(): BelongsTo { return $this->belongsTo(AppContentBlock::class, 'app_content_block_id'); }
    public function submitter(): BelongsTo { return $this->belongsTo(User::class, 'submitted_by'); }
}
