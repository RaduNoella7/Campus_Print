<?php
// API output must remain JSON even when PHP reports a warning. Keep diagnostics
// in the host's PHP error log instead of mixing HTML into the response body.
ini_set('display_errors', '0');
ini_set('log_errors', '1');
ob_start();
require_once __DIR__ . '/config.php';

function db(): PDO {
    static $pdo = null;
    if ($pdo === null) {
        $pdo = new PDO('mysql:host=' . DB_HOST . ';dbname=' . DB_NAME . ';charset=utf8mb4', DB_USER, DB_PASS,
            [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION, PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC]);
    }
    return $pdo;
}

function json_out(bool $success, string $message, array $data = [], int $code = 200): never {
    if (ob_get_level() > 0) ob_clean();
    http_response_code($code);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode(array_merge(['success' => $success, 'message' => $message], $data));
    exit;
}

function authenticate(): array {
    $username = $_POST['username'] ?? '';
    $password = $_POST['password'] ?? '';
    if ($username === '' || $password === '') json_out(false, 'Invalid username or password', [], 401);
    $stmt = db()->prepare('SELECT * FROM users WHERE username = ?');
    $stmt->execute([$username]);
    $user = $stmt->fetch();
    if (!$user || !password_verify($password, $user['password_hash'])) json_out(false, 'Invalid username or password', [], 401);
    return $user;
}

function require_role(string $role): array {
    $user = authenticate();
    if ($user['role'] !== $role) json_out(false, $role === 'print_operator' ? 'Requesters cannot change job status' : 'Forbidden', [], 403);
    return $user;
}

function fail_server(Throwable $e): never {
    error_log($e->getMessage());
    json_out(false, 'Server error', [], 500);
}

function request_fields(bool $needPdf): array {
    $title = trim($_POST['document_title'] ?? '');
    $pages = filter_var($_POST['page_count'] ?? null, FILTER_VALIDATE_INT);
    $copies = filter_var($_POST['copies'] ?? null, FILTER_VALIDATE_INT);
    $mode = $_POST['print_mode'] ?? '';
    if ($title === '' || $pages === false || $pages < 1 || $copies === false || $copies < 1 || !in_array($mode, ['black_and_white', 'colour'], true)) {
        json_out(false, 'Enter a title, positive page and copy counts, and a valid print mode', [], 400);
    }
    $path = null;
    $f = $_FILES['pdf'] ?? null;
    $uploadError = is_array($f) ? (int)($f['error'] ?? UPLOAD_ERR_NO_FILE) : UPLOAD_ERR_NO_FILE;
    if ($uploadError !== UPLOAD_ERR_NO_FILE) {
        if ($uploadError !== UPLOAD_ERR_OK) {
            $message = match ($uploadError) {
                UPLOAD_ERR_INI_SIZE, UPLOAD_ERR_FORM_SIZE => 'This PDF exceeds the server upload limit. Try a smaller PDF or increase the PHP upload limits.',
                UPLOAD_ERR_PARTIAL => 'The PDF upload was interrupted. Please choose the file again.',
                UPLOAD_ERR_NO_TMP_DIR, UPLOAD_ERR_CANT_WRITE => 'The server could not store the uploaded PDF. Contact the administrator.',
                default => 'The PDF upload failed. Please choose the file again.',
            };
            json_out(false, $message, [], $uploadError === UPLOAD_ERR_INI_SIZE || $uploadError === UPLOAD_ERR_FORM_SIZE ? 413 : 400);
        }

        $tmp = (string)($f['tmp_name'] ?? '');
        $fileName = (string)($f['name'] ?? '');
        $size = (int)($f['size'] ?? 0);
        if ($tmp === '' || !is_uploaded_file($tmp)) json_out(false, 'The uploaded PDF could not be read. Please choose it again.', [], 400);
        if ($size > 10 * 1024 * 1024) json_out(false, 'Choose a PDF no larger than 10 MB.', [], 413);
        if (strtolower(pathinfo($fileName, PATHINFO_EXTENSION)) !== 'pdf') json_out(false, 'Choose a file with a .pdf extension.', [], 400);

        $mime = (new finfo(FILEINFO_MIME_TYPE))->file($tmp);
        $handle = fopen($tmp, 'rb');
        $head = $handle === false ? false : fread($handle, 5);
        if ($handle !== false) fclose($handle);
        if ($mime !== 'application/pdf' || $head !== '%PDF-') json_out(false, 'The selected file is not a valid PDF.', [], 400);

        $uploadDir = __DIR__ . '/uploads';
        if (!is_dir($uploadDir) || !is_writable($uploadDir)) json_out(false, 'PDF storage is unavailable. Contact the administrator.', [], 500);
        $name = bin2hex(random_bytes(16)) . '.pdf';
        if (!move_uploaded_file($tmp, $uploadDir . '/' . $name)) json_out(false, 'The server could not save this PDF. Contact the administrator.', [], 500);
        $path = 'uploads/' . $name;
    } elseif ($needPdf) json_out(false, 'A PDF file is required.', [], 400);
    return [$title, $pages, $copies, $mode, $path];
}

function request_by_id(int $id): array {
    $s = db()->prepare('SELECT * FROM print_requests WHERE request_id = ?');
    $s->execute([$id]);
    $r = $s->fetch();
    if (!$r) json_out(false, 'Request not found', [], 404);
    return $r;
}
