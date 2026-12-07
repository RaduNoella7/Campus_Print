<?php
require_once __DIR__ . '/helpers.php';
try {
    $u=require_role('staff_requester'); $id=(int)($_POST['request_id']??0); $r=request_by_id($id);
    if ((int)$r['requester_id'] !== (int)$u['user_id']) json_out(false,'Forbidden',[],403);
    if ($r['status'] !== 'pending' || $r['deleted_at'] !== null) json_out(false,'Only active pending requests can be cancelled',[],400);
    $s=db()->prepare('UPDATE print_requests SET deleted_at=NOW() WHERE request_id=?'); $s->execute([$id]); json_out(true,'Request cancelled');
} catch (Throwable $e) { fail_server($e); }
