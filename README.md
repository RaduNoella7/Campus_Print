# Campus Print Centre

## Project tree

```text
backend/ (PHP JSON API and uploads protection)
android/ (Android Studio Java/XML application)
database.sql
erd.png
README.md
TESTING.md
```

## Setup and deployment

1. Create an AwardSpace account at AwardSpace, add a free subdomain or connect your public domain, then create a MySQL database in the control panel. Record the database name, username, password, and database host. AwardSpace's database host is usually a server hostname rather than `localhost`; find the exact value in the database details/control panel.
2. Open phpMyAdmin from the hosting control panel, choose the new database, and import the root `database.sql` file. The SQL includes the two requested accounts and tables. If you regenerate the seed password hashes with `backend/seed_hashes.php`, replace the corresponding hashes in database.sql before importing.
3. Copy `backend/config.example.php` to `backend/config.php` and fill in the database host, name, user, and password from your hosting panel. Upload the backend PHP files and the configured `config.php` into the domain's `/api` folder using the file manager or FTP. Never commit `config.php` to GitHub. Make sure `/api/uploads` exists and is writable by PHP. Keep `uploads/.htaccess` in place so PDF files are served only through the API.
4. In Android Studio, open the project root (the folder containing this README). The completed Android app is included as the `printcentre` module from `/android/app`, so the backend, database files, documentation, and Android source are visible in the same project. Select the `printcentre` run configuration (not the separate starter `app` module) and run it on an emulator with internet access. The API URL in `android/app/src/main/java/com/example/printcentre/Config.java` is currently `http://campusapp.atwebpages.com/api/`. Change it to your deployed API domain and `/api/` path if you deployed the PHP backend elsewhere. Keep the trailing slash because the app adds endpoint filenames to this URL.
5. To build an APK from the project root, run `gradlew.bat :printcentre:assembleDebug` or select **Build > Build Bundle(s) / APK(s) > Build APK(s)** in Android Studio after selecting the `printcentre` module. The debug APK appears at `android/app/build/outputs/apk/debug/app-debug.apk`.

## Troubleshooting

- **Cleartext HTTP blocked:** use the HTTPS site URL where supported. For HTTP only, set `usesCleartextTraffic="true"` as described above.
- **Upload size limits:** PHP or the hosting provider may cap uploads below 10 MB. Check `upload_max_filesize` and `post_max_size`; both need to permit the PDF plus multipart fields.
- **HTTP 500:** check hosting PHP error logs, confirm PDO MySQL is enabled, verify every value in `config.php`, and confirm `uploads/` is writable.
- **Emulator has no internet:** check the emulator's network connection and retry. The app displays a connection message when it cannot reach the API.

## Demo accounts

- Requester: `requester1` / `Requester@123`
- Operator: `operator1` / `Operator@123`

The domain and database credentials are the only deployment configuration placeholders. Password hashes can be regenerated locally with `php backend/seed_hashes.php 'password'`.
