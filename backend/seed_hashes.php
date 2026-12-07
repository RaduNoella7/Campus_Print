<?php
// Run from a private terminal: php seed_hashes.php 'your password'
$password = $argv[1] ?? 'replace-this-password';
echo password_hash($password, PASSWORD_BCRYPT) . PHP_EOL;
