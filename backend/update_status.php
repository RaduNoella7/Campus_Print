<?php
require_once __DIR__ . '/helpers.php';
try {
    $u=authenticate(); if ($u['role'] !== 'print_operator') json_out(false,'Requesters cannot change job status',[],403);
    $id=(int)($_POST['request_id']??0); $next=$_POST['status']??''; $r=request_by_id($id);
    $valid=(($r['status']==='pending' && $next==='in_progress') || ($r['status']==='in_progress' && $next==='ready'));
    if (!$valid || $r['deleted_at'] !== null) json_out(false,'Invalid status change',[],400);
    $s=db()->prepare('UPDATE print_requests SET status=? WHERE request_id=?'); $s->execute([$next,$id]); json_out(true,'Status updated');
} catch (Throwable $e) { fail_server($e); }
