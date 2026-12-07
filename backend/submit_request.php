<?php
require_once __DIR__ . '/helpers.php';
try {
    $u = require_role('staff_requester'); [$t,$p,$c,$m,$f] = request_fields(true);
    $s = db()->prepare("INSERT INTO print_requests(requester_id,document_title,page_count,copies,print_mode,file_path,status) VALUES(?,?,?,?,?,?,'pending')");
    $s->execute([$u['user_id'],$t,$p,$c,$m,$f]); json_out(true, 'Print request submitted', ['request_id' => db()->lastInsertId()]);
} catch (Throwable $e) { fail_server($e); }
