<?php
require_once __DIR__ . '/helpers.php';
try {
    $u = require_role('staff_requester'); $id = (int)($_POST['request_id'] ?? 0); $r = request_by_id($id);
    if ((int)$r['requester_id'] !== (int)$u['user_id']) json_out(false, 'Forbidden', [], 403);
    if ($r['status'] !== 'pending' || $r['deleted_at'] !== null) json_out(false, 'Only active pending requests can be edited', [], 400);
    [$t,$p,$c,$m,$f] = request_fields(false); $f = $f ?? $r['file_path'];
    $s=db()->prepare('UPDATE print_requests SET document_title=?,page_count=?,copies=?,print_mode=?,file_path=? WHERE request_id=?');
    $s->execute([$t,$p,$c,$m,$f,$id]); json_out(true,'Request updated');
} catch (Throwable $e) { fail_server($e); }
