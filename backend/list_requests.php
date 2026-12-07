<?php
require_once __DIR__ . '/helpers.php';
try {
    $u = authenticate();
    $sql = 'SELECT p.*, u.full_name AS requester_name FROM print_requests p JOIN users u ON u.user_id=p.requester_id WHERE p.deleted_at IS NULL';
    $args = [];
    if ($u['role'] === 'staff_requester') { $sql .= ' AND p.requester_id=?'; $args[] = $u['user_id']; }
    $sql .= ' ORDER BY p.created_at DESC';
    $s = db()->prepare($sql); $s->execute($args); json_out(true, 'Requests loaded', ['requests' => $s->fetchAll()]);
} catch (Throwable $e) { fail_server($e); }
