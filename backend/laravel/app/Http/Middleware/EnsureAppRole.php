<?php

namespace App\Http\Middleware;

use App\Models\AppProject;
use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class EnsureAppRole
{
    private const LEVELS = [
        'viewer' => 1,
        'operator' => 2,
        'admin' => 3,
    ];

    public function handle(Request $request, Closure $next, string $minimumRole = 'viewer'): Response
    {
        $projectId = $request->route('app');

        if ($projectId instanceof AppProject) {
            $project = $projectId;
        } else {
            $project = AppProject::query()->find($projectId);
        }

        $user = $request->user();

        if (!$project || !$user) {
            abort(404);
        }

        $actualRole = (int) $project->owner_id === (int) $user->id
            ? 'admin'
            : $project->memberships()
                ->where('user_id', $user->id)
                ->value('role');

        if (!isset(self::LEVELS[$actualRole]) ||
            !isset(self::LEVELS[$minimumRole]) ||
            self::LEVELS[$actualRole] < self::LEVELS[$minimumRole]) {
            abort(404);
        }

        $request->attributes->set('currentAppProject', $project);
        $request->attributes->set('currentAppRole', $actualRole);

        return $next($request);
    }
}
