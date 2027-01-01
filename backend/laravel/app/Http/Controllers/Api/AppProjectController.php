<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\AppAuditLog;
use App\Models\AppProject;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class AppProjectController extends Controller
{
    public function index(Request $request)
    {
        $user = $request->user();

        $projects = AppProject::query()
            ->where('owner_id', $user->id)
            ->orWhereHas('memberships', fn ($query) => $query->where('user_id', $user->id))
            ->withCount('screens')
            ->latest('updated_at')
            ->get();

        return response()->json(['data' => $projects]);
    }

    public function store(Request $request)
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:160'],
            'category' => ['nullable', 'string', 'max:60'],
            'theme' => ['nullable', 'in:ocean,sunset,forest,royal'],
            'navigation_style' => ['nullable', 'in:bottom,side,none'],
        ]);

        $project = AppProject::create([
            'owner_id' => $request->user()->id,
            'name' => $data['name'],
            'category' => $data['category'] ?? 'other',
            'theme' => $data['theme'] ?? 'ocean',
            'navigation_style' => $data['navigation_style'] ?? 'bottom',
        ]);

        return response()->json(['data' => $project], 201);
    }

    public function storeWithStructure(Request $request)
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:160'],
            'category' => ['nullable', 'string', 'max:60'],
            'theme' => ['nullable', 'in:ocean,sunset,forest,royal'],
            'navigation_style' => ['nullable', 'in:bottom,side,none'],
            'screens' => ['required', 'array', 'min:1', 'max:40'],
            'screens.*.title' => ['required', 'string', 'max:160'],
            'screens.*.intro' => ['nullable', 'string', 'max:10000'],
            'screens.*.position' => ['required', 'integer', 'min:0'],
            'screens.*.is_home' => ['sometimes', 'boolean'],
            'screens.*.blocks' => ['sometimes', 'array', 'max:100'],
            'screens.*.blocks.*.title' => ['required', 'string', 'max:160'],
            'screens.*.blocks.*.type' => ['required', 'in:text,lesson,list,callout,quiz,form,table'],
            'screens.*.blocks.*.body' => ['nullable', 'string', 'max:100000'],
            'screens.*.blocks.*.position' => ['required', 'integer', 'min:0'],
            'screens.*.blocks.*.settings' => ['sometimes', 'nullable', 'array'],
        ]);

        $project = DB::transaction(function () use ($request, $data) {
            $project = AppProject::create([
                'owner_id' => $request->user()->id,
                'name' => $data['name'],
                'category' => $data['category'] ?? 'other',
                'theme' => $data['theme'] ?? 'ocean',
                'navigation_style' => $data['navigation_style'] ?? 'bottom',
            ]);

            foreach ($data['screens'] as $screenData) {
                $blocks = $screenData['blocks'] ?? [];
                unset($screenData['blocks']);
                $screen = $project->screens()->create($screenData);
                foreach ($blocks as $blockData) {
                    $screen->blocks()->create($blockData);
                }
            }

            AppAuditLog::create([
                'app_project_id' => $project->id,
                'actor_id' => $request->user()->id,
                'action' => 'created',
                'entity_type' => 'app_project',
                'entity_id' => $project->id,
                'metadata' => [
                    'screen_count' => count($data['screens']),
                    'block_count' => collect($data['screens'])->sum(
                        fn (array $screen) => count($screen['blocks'] ?? [])
                    ),
                    'source' => 'builder_atomic_publish',
                ],
            ]);

            return $project->load('screens.blocks');
        });

        return response()->json(['data' => $project], 201);
    }

    public function show(Request $request)
    {
        $project = $request->attributes->get('currentAppProject');
        $project->load(['screens.blocks']);

        return response()->json([
            'data' => $project,
            'role' => $request->attributes->get('currentAppRole'),
        ]);
    }
}
