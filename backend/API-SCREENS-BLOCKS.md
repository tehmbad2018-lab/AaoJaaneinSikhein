# Universal App Builder API — Screen and Block Management

All endpoints below are relative to `/api/v1` and require a valid Sanctum bearer token.

## Permissions

| Role | Read app and entries | Create/update entries | Manage screens and content blocks | Delete entries |
|---|---:|---:|---:|---:|
| Viewer | Yes | No | No | No |
| Operator | Yes | Yes | No | No |
| Admin | Yes | Yes | Yes | Yes |

The app owner is treated as Admin by the `app.role` middleware. Membership roles are checked on the server. A resource ID from another app is not accepted: screen and block queries are scoped to the requested app.

## Screen endpoints — Admin only

- `POST /apps/{app}/screens`
- `PATCH /apps/{app}/screens/{screen}`
- `DELETE /apps/{app}/screens/{screen}`

Create payload:

```json
{
  "title": "Lessons",
  "intro": "Study material and activities",
  "position": 0,
  "is_home": true
}
```

Setting `is_home` to true clears the home flag from other screens in the same app within a database transaction.

## Content block endpoints — Admin only

- `POST /apps/{app}/screens/{screen}/blocks`
- `PATCH /apps/{app}/blocks/{block}`
- `DELETE /apps/{app}/blocks/{block}`

Create payload:

```json
{
  "title": "Introduction",
  "type": "lesson",
  "body": "Lesson text goes here.",
  "settings": {
    "language": "hi-en"
  },
  "position": 0
}
```

Allowed block types: `text`, `lesson`, `list`, `callout`, `quiz`, `form`, `table`.

## Operational safeguards

- Validation is performed server-side; unknown block types and invalid positions are rejected.
- Every screen/block create, update, and delete writes an audit-log record.
- Deleting a screen or block cascades to its child records according to the migration foreign keys. Review this behavior before production use.
- Use HTTPS in any remotely accessible deployment. Keep Sanctum tokens out of browser localStorage, app exports, source code, and logs.
- These endpoints are source code only until copied into a real Laravel 12 installation, configured with its own database, migrated, and tested. Do not use for real user data before integration and security tests pass.
