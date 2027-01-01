<?php

use Illuminate\\Database\\Migrations\\Migration;
use Illuminate\\Database\\Schema\\Blueprint;
use Illuminate\\Support\\Facades\\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('app_projects', function (Blueprint $table) {
            $table->id();
            $table->foreignId('owner_id')->constrained('users')->cascadeOnDelete();
            $table->string('name', 160);
            $table->string('category', 60)->default('other');
            $table->string('theme', 30)->default('ocean');
            $table->string('navigation_style', 20)->default('bottom');
            $table->timestamps();
            $table->index(['owner_id', 'updated_at']);
        });

        Schema::create('app_memberships', function (Blueprint $table) {
            $table->id();
            $table->foreignId('app_project_id')->constrained('app_projects')->cascadeOnDelete();
            $table->foreignId('user_id')->constrained('users')->cascadeOnDelete();
            $table->string('role', 20)->default('viewer');
            $table->timestamps();
            $table->unique(['app_project_id', 'user_id']);
            $table->index(['user_id', 'role']);
        });

        Schema::create('app_screens', function (Blueprint $table) {
            $table->id();
            $table->foreignId('app_project_id')->constrained('app_projects')->cascadeOnDelete();
            $table->string('title', 160);
            $table->text('intro')->nullable();
            $table->unsignedInteger('position')->default(0);
            $table->boolean('is_home')->default(false);
            $table->timestamps();
            $table->index(['app_project_id', 'position']);
        });

        Schema::create('app_content_blocks', function (Blueprint $table) {
            $table->id();
            $table->foreignId('app_screen_id')->constrained('app_screens')->cascadeOnDelete();
            $table->string('title', 160);
            $table->string('type', 30)->default('text');
            $table->longText('body')->nullable();
            $table->json('settings')->nullable();
            $table->unsignedInteger('position')->default(0);
            $table->timestamps();
            $table->index(['app_screen_id', 'position']);
        });

        Schema::create('app_form_entries', function (Blueprint $table) {
            $table->id();
            $table->foreignId('app_project_id')->constrained('app_projects')->cascadeOnDelete();
            $table->foreignId('app_content_block_id')->constrained('app_content_blocks')->cascadeOnDelete();
            $table->foreignId('submitted_by')->nullable()->constrained('users')->nullOnDelete();
            $table->json('values');
            $table->timestamps();
            $table->index(['app_project_id', 'app_content_block_id', 'created_at'], 'app_entries_project_block_created_idx');
        });

        Schema::create('app_audit_logs', function (Blueprint $table) {
            $table->id();
            $table->foreignId('app_project_id')->constrained('app_projects')->cascadeOnDelete();
            $table->foreignId('actor_id')->nullable()->constrained('users')->nullOnDelete();
            $table->string('action', 40);
            $table->string('entity_type', 40);
            $table->unsignedBigInteger('entity_id')->nullable();
            $table->json('metadata')->nullable();
            $table->timestamps();
            $table->index(['app_project_id', 'created_at']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('app_audit_logs');
        Schema::dropIfExists('app_form_entries');
        Schema::dropIfExists('app_content_blocks');
        Schema::dropIfExists('app_screens');
        Schema::dropIfExists('app_memberships');
        Schema::dropIfExists('app_projects');
    }
};
