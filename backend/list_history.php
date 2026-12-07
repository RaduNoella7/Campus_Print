<?php
require_once __DIR__ . '/helpers.php';
try { require_role('print_operator'); $s=db()->query("SELECT p.request_id,p.requester_id,p.document_title,p.page_count,p.copies,p.print_mode,p.file_path,'Cancelled' AS status,p.created_at,p.deleted_at,u.full_name AS requester_name FROM print_requests p JOIN users u ON u.user_id=p.requester_id WHERE p.deleted_at IS NOT NULL ORDER BY p.deleted_at DESC"); json_out(true,'History loaded',['requests'=>$s->fetchAll()]); }
catch (Throwable $e) { fail_server($e); }
