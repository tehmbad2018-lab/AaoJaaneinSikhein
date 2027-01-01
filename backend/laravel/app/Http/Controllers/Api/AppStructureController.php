<?php

namespace App\\Http\\Controllers\\Api;

use App\\Http\\Controllers\\Controller;
use App\\Models\\AppAuditLog;
use App\\Models\\AppContentBlock;
use App\\Models\\AppProject;
use App\\Models\\AppScreen;
use Illuminate\\Http\\JsonResponse;
use Illuminate\\Http\\Request;
use Illuminate\\Support\\Facades\\DB;
use Illuminate\\Validation\\Rule;

class AppStructureController extends Controller
{
    public function storeScreen(Request $request, AppProject $app): JsonResponse
    {
        $data = $request->validate([
            'title' => ['required', 'string', 'max:160'],
            'intro' => ['nullable', 'string', 'max:10000'],
            'position' => ['sometimes', 'integer', 'min:0'],
            'is_home' => ['sometimes', 'boolean'],
        ]);

        $screen = DB::transaction(function () use ($app, $data, $request) {
            if (!empty($data['is_home'])) {
                $app->screens()->update(['is_home' => false]);
            }
            $screen = $app->screens()->create($data);
            $this->audit($request, $app, 'screen.created', 'screen', $screen->id);
            return $screen->load('blocks');
        });

        return response()->json(['data' => $screen], 201);
    }

    public function updateScreen(Request $request, AppProject $app, int $screen): JsonResponse
    {
        $record = $app->screens()->whereKey($screen)->firstOrFail();
        $data = $request->validate([
            'title' => ['sometimes', 'required', 'string', 'max:160'],
            'intro' => ['sometimes', 'nullable', 'string', 'max:10000'],
            'position' => ['sometimes', 'integer', 'min:0'],
            'is_home' => ['sometimes', 'boolean'],
        ]);

        DB::transaction(function () use ($app, $record, $data, $request) {
            if (!empty($data['is_home'])) {
                $app->screens()->where('id', '!=', $record->id)->update(['is_home' => false]);
            }
            $record->update($data);
            $this->audit($request, $app, 'screen.updated', 'screen', $record->id);
        });

        return response()->json(['data' => $record->fresh('blocks')]);
    }

    public function destroyScreen(Request $request, AppProject $app, int $screen): JsonResponse
    {
        $record = $app->screens()->whereKey($screen)->firstOrFail();
        DB::transaction(function () use ($record, $app, $request) {
            $id = $record->id;
            $record->delete();
            $this->audit($request, $app, 'screen.deleted', 'screen', $id);
        });
        return response()->json(['message' => 'Screen deleted.']);
    }

    public function storeBlock(Request $request, AppProject $app, int $screen): JsonResponse
    {
        $parent = $app->screens()->whereKey($screen)->firstOrFail();
        $data = $request->validate([
            'title' => ['required', 'string', 'max:160'],
            'type' => ['required', 'string', Rule::in(['text', 'lesson', 'list', 'callout', 'quiz', 'form', 'table'])],
            'body' => ['nullable', 'string', 'max:100000'],
            'settings' => ['sometimes', 'nullable', 'array'],
            'position' => ['sometimes', 'integer', 'min:0'],
        ]);
        $block = DB::transaction(function () use ($parent, $data, $request, $app) {
            $block = $parent->blocks()->create($data);
            $this->audit($request, $app, 'block.created', 'block', $block->id);
            return $block;
        });
        return response()->json(['data' => $block], 201);
    }

    public function updateBlock(Request $request, AppProject $app, int $block): JsonResponse
    {
        $record = AppContentBlock::whereKey($block)
            ->whereHas('screen', fn ($query) => $query->where('app_project_id', $app->id))
            ->firstOrFail();
        $data = $request->validate([
            'title' => ['sometimes', 'required', 'string', 'max:160'],
            'type' => ['sometimes', 'required', 'string', Rule::in(['text', 'lesson', 'list', 'callout', 'quiz', 'form', 'table'])],
            'body' => ['sometimes', 'nullable', 'string', 'max:100000'],
            'settings' => ['sometimes', 'nullable', 'array'],
            'position' => ['sometimes', 'integer', 'min:0'],
        ]);
        $record->update($data);
        $this->audit($request, $app, 'block.updated', 'block', $record->id);
        return response()->json(['data' => $record->fresh()]);
    }

    public function destroyBlock(Request $request, AppProject $app, int $block): JsonResponse
    {
        $record = AppContentBlock::whereKey($block)
            ->whereHas('screen', fn ($query) => $query->where('app_project_id', $app->id))
            ->firstOrFail();
        DB::transaction(function () use ($record, $app, $request) {
            $id = $record->id;
            $record->delete();
            $this->audit($request, $app, 'block.deleted', 'block', $id);
        });
        return response()->json(['message' => 'Block deleted.']);
    }

    private function audit(Request $request, AppProject $app, string $action, string $type, int $id): void
    {
        AppAuditLog::create([
            'app_project_id' => $app->id,
            'actor_id' => $request->user()->id,
            'action' => $action,
            'entity_type' => $type,
            'entity_id' => $id,
        ]);
    }
}
