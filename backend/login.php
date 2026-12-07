<?php
require_once __DIR__ . '/helpers.php';
try { $u = authenticate(); unset($u['password_hash']); json_out(true, 'Login successful', $u); }
catch (Throwable $e) { fail_server($e); }
