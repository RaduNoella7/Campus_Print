<?php
require_once __DIR__ . '/helpers.php';
try {
    $u=authenticate(); $id=(int)($_POST['request_id']??0); $r=request_by_id($id);
    if ($u['role']==='staff_requester' && (int)$r['requester_id'] !== (int)$u['user_id']) json_out(false,'Forbidden',[],403);
    $file=__DIR__ . '/' . $r['file_path']; if (!is_file($file)) json_out(false,'PDF not found',[],404);
    header('Content-Type: application/pdf'); header('Content-Disposition: attachment; filename="request-' . $id . '.pdf"'); header('Content-Length: ' . filesize($file)); readfile($file); exit;
} catch (Throwable $e) { fail_server($e); }
