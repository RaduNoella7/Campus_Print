<?php
require_once __DIR__ . '/helpers.php';
try {
    require_role('print_operator'); $name=trim($_POST['full_name']??''); $username=trim($_POST['new_username']??''); $password=$_POST['new_password']??'';
    if ($name==='' || $username==='' || strlen($password)<6) json_out(false,'Enter a name and username; password must be at least 6 characters',[],400);
    $s=db()->prepare('INSERT INTO users(full_name,username,password_hash,role) VALUES(?,?,?,\'staff_requester\')');
    try { $s->execute([$name,$username,password_hash($password,PASSWORD_BCRYPT)]); }
    catch (PDOException $e) { if ($e->getCode()==='23000') json_out(false,'Username already exists',[],400); throw $e; }
    json_out(true,'Staff requester registered');
} catch (Throwable $e) { fail_server($e); }
