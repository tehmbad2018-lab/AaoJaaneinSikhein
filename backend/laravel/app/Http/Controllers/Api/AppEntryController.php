<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\AppAuditLog;
use App\Models\AppContentBlock;
use App\Models\AppFormEntry;
use Illuminate\Http\Request;

class AppEntryController extends Controller
{
    public function index(Request $request)
    {
        $project = $request->attributes->get('currentAppProject');
        $entries = AppFormEntry::query()
            ->where('app_project_id', $project->id)
            ->latest()
            ->paginate(50);

        return response()->json($entries);
    }

    public function store(Request $request)
    {
        $project = $request->attributes->get('currentAppProject');
        $data = $request->validate([
            'app_content_block_id' => ['required', 'integer', 'exists:app_content_blocks,id'],
            'values' => ['required', 'array', 'max:100'],
        ]);

        $block = AppContentBlock::query()
            ->whereKey($data['app_content_block_id'])
            ->whereHas('screen', fn ($query) => $query->where('app_project_id', $project->id))
            ->firstOrFail();

        abort_unless($block->type === 'form', 422, 'यह कंटेंट ब्लॉक फॉर्म नहीं है।');

        $entry = AppFormEntry::create([
            'app_project_id' => $project->id,
            'app_content_block_id' => $block->id,
            'submitted_by' => $request->user()->id,
            'values' => $data['values'],
        ]);

        AppAuditLog::create([
            'app_project_id' => $project->id,
            'actor_id' => $request->user()->id,
            'action' => 'created',
            'entity_type' => 'form_entry',
            'entity_id' => $entry->id,
        ]);

        return response()->json(['data' => $entry], 201);
    }

    public function update(Request $request, int $entry)
    {
        $project = $request->attributes->get('currentAppProject');
        $record = AppFormEntry::query()
            ->where('app_project_id', $project->id)
            ->findOrFail($entry);

        $data = $request->validate(['values' => ['required', 'array', 'max:100']]);
        $record->update(['values' => $data['values']]);

        AppAuditLog::create([
            'app_project_id' => $project->id,
            'actor_id' => $request->user()->id,
            'action' => 'updated',
            'entity_type' => 'form_entry',
            'entity_id' => $record->id,
        ]);

        return response()->json(['data' => $record->fresh()], 200);
    }

    public function destroy(Request $request, int $entry)
    {
        $project = $request->attributes->get('currentAppProject');
        $record = AppFormEntry::query()
            ->where('app_project_id', $project->id)
            ->findOrFail($entry);

        AppAuditLog::create([
            'app_project_id' => $project->id,
            'actor_id' => $request->user()->id,
            'action' => 'deleted',
            'entity_type' => 'form_entry',
            'entity_id' => $record->id,
        ]);

        $record->delete();

        return response()->noContent();
    }
}
