<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\AppAuditLog;
use App\Models\AppContentBlock;
use App\Models\AppProject;
use App\Models\AppScreen;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\Rule;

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
        $record = $app->screens()->whereKey($screen)->withCount([
            'blocks as blocks_with_entries_count' => fn ($query) => $query->whereHas('entries'),
        ])->firstOrFail();
        if ($record->blocks_with_entries_count > 0) {
            return response()->json([
                'message' => 'This screen contains saved form records. Archive or move those records before deleting the screen.',
            ], 409);
        }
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
        if ($record->entries()->exists()) {
            return response()->json([
                'message' => 'This block contains saved form records. It cannot be deleted until those records are safely archived or moved.',
            ], 409);
        }
        DB::transaction(function () use ($record, $app, $request) {
            $id = $record->id;
            $record->delete();
            $this->audit($request, $app, 'block.deleted', 'block', $id);
        });
        return response()->json(['message' => 'Block deleted.']);
    }

    /**
     * Non-destructive structure sync. Omitted remote screens/blocks are retained;
     * form entries are never deleted by this operation.
     */
    public function syncStructure(Request $request, AppProject $app): JsonResponse
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:160'],
            'category' => ['nullable', 'string', 'max:60'],
            'theme' => ['required', Rule::in(['ocean', 'sunset', 'forest', 'royal'])],
            'navigation_style' => ['required', Rule::in(['bottom', 'side', 'none'])],
            'screens' => ['required', 'array', 'min:1', 'max:40'],
            'screens.*.client_key' => ['required', 'string', 'max:100', 'distinct'],
            'screens.*.server_id' => ['nullable', 'integer', 'min:1'],
            'screens.*.title' => ['required', 'string', 'max:160'],
            'screens.*.intro' => ['nullable', 'string', 'max:10000'],
            'screens.*.position' => ['required', 'integer', 'min:0'],
            'screens.*.is_home' => ['sometimes', 'boolean'],
            'screens.*.blocks' => ['sometimes', 'array', 'max:100'],
            'screens.*.blocks.*.client_key' => ['required', 'string', 'max:100', 'distinct'],
            'screens.*.blocks.*.server_id' => ['nullable', 'integer', 'min:1'],
            'screens.*.blocks.*.title' => ['required', 'string', 'max:160'],
            'screens.*.blocks.*.type' => ['required', Rule::in(['text', 'lesson', 'list', 'callout', 'quiz', 'form', 'table'])],
            'screens.*.blocks.*.body' => ['nullable', 'string', 'max:100000'],
            'screens.*.blocks.*.position' => ['required', 'integer', 'min:0'],
            'screens.*.blocks.*.settings' => ['sometimes', 'nullable', 'array'],
        ]);

        $result = DB::transaction(function () use ($request, $app, $data) {
            // Serialize syncs for the same app to avoid overlapping structure writes.
            $app = AppProject::query()->whereKey($app->id)->lockForUpdate()->firstOrFail();
            $app->update([
                'name' => $data['name'],
                'category' => $data['category'] ?? 'other',
                'theme' => $data['theme'],
                'navigation_style' => $data['navigation_style'],
            ]);

            $homeId = null;
            $syncMap = ['screens' => [], 'blocks' => []];
            foreach ($data['screens'] as $screenData) {
                $blocks = $screenData['blocks'] ?? [];
                unset($screenData['blocks']);
                $serverId = $screenData['server_id'] ?? null;
                $clientKey = $screenData['client_key'];
                unset($screenData['server_id'], $screenData['client_key']);

                if ($serverId) {
                    $screen = $app->screens()->whereKey($serverId)->firstOrFail();
                    $screen->update($screenData);
                } else {
                    $screen = $app->screens()->create($screenData);
                }
                if (!empty($screenData['is_home'])) $homeId = $screen->id;
                $syncMap['screens'][$clientKey] = $screen->id;

                foreach ($blocks as $blockData) {
                    $blockServerId = $blockData['server_id'] ?? null;
                    $blockClientKey = $blockData['client_key'];
                    unset($blockData['server_id'], $blockData['client_key']);
                    if ($blockServerId) {
                        $block = AppContentBlock::whereKey($blockServerId)
                            ->whereHas('screen', fn ($q) => $q->where('app_project_id', $app->id))
                            ->firstOrFail();
                        if ($block->type !== ($blockData['type'] ?? $block->type)
                            && $block->entries()->exists()) {
                            abort(422, 'A block with saved form entries cannot change type.');
                        }
                        $block->update(['app_screen_id' => $screen->id] + $blockData);
                    } else {
                        $block = $screen->blocks()->create($blockData);
                    }
                    $syncMap['blocks'][$blockClientKey] = $block->id;
                }
            }

            if ($homeId) {
                $app->screens()->where('id', '!=', $homeId)->update(['is_home' => false]);
                $app->screens()->whereKey($homeId)->update(['is_home' => true]);
            }

            AppAuditLog::create([
                'app_project_id' => $app->id,
                'actor_id' => $request->user()->id,
                'action' => 'structure.synced',
                'entity_type' => 'app_project',
                'entity_id' => $app->id,
                'metadata' => [
                    'submitted_screens' => count($data['screens']),
                    'source' => 'builder_non_destructive_sync',
                    'deletions' => false,
                ],
            ]);

            return ['project' => $app->fresh()->load('screens.blocks'), 'sync_map' => $syncMap];
        });

        return response()->json(['data' => $result['project'], 'sync_map' => $result['sync_map'], 'message' => 'Structure synced; omitted records were retained.']);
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
