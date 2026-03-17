# UPI Soundbox System

This repository contains a complete two-part soundbox system:

- `soundbox_backend/`: Django + Django REST Framework API for storing incoming payment transactions
- `soundbox_android/`: Kotlin Android app that detects payment SMS messages, sends them to the backend, and announces the amount with Text-To-Speech

## Features

### Backend

- API endpoint: `POST /api/payment/`
- API-key protection using `X-API-KEY`
- Transaction storage with SQLite in development
- PostgreSQL-ready production configuration
- Django admin support for reviewing all transactions
- Console logging for each incoming payment request

### Android app

- Detects SMS messages that look like UPI or bank credit alerts
- Extracts payment amounts using regex and keyword filtering
- Sends transactions to the backend API
- Announces the amount in English or Hindi
- Optional loud mode that temporarily raises speaker volume to maximum
- Works in the background using an SMS `BroadcastReceiver`, short-lived foreground service, and `WakeLock`
- Stores local transaction history using Room

## Project structure

```text
soundbox/
├── README.md
├── .gitignore
├── soundbox_backend/
│   ├── .env
│   ├── .env.example
│   ├── Procfile
│   ├── manage.py
│   ├── requirements.txt
│   ├── runtime.txt
│   ├── payments/
│   └── soundbox_backend/
└── soundbox_android/
    ├── build.gradle.kts
    ├── gradle.properties
    ├── settings.gradle.kts
    └── app/
```

## Django backend setup

### 1. Create and activate a virtual environment

Windows PowerShell:

```powershell
cd soundbox_backend
python -m venv .venv
.venv\Scripts\Activate.ps1
```

Linux/macOS:

```bash
cd soundbox_backend
python3 -m venv .venv
source .venv/bin/activate
```

### 2. Install dependencies

```bash
pip install -r requirements.txt
```

### 3. Review environment variables

Development defaults are already included in `soundbox_backend/.env`.

```env
SECRET_KEY=django-secret-key-change-this
DEBUG=True
ALLOWED_HOSTS=127.0.0.1,localhost
API_KEY=sk_soundbox_secure_123456
```

For PostgreSQL in production, extend that file or your platform environment variables with:

```env
DEBUG=False
DB_ENGINE=postgresql
DB_NAME=soundbox
DB_USER=soundbox
DB_PASSWORD=change-me
DB_HOST=localhost
DB_PORT=5432
```

### 4. Apply migrations

```bash
python manage.py migrate
```

### 5. Create an admin user

```bash
python manage.py createsuperuser
```

### 6. Run the development server

```bash
python manage.py runserver
```

The API will be available at `http://127.0.0.1:8000/api/payment/`.

### 7. Open Django admin

Go to `http://127.0.0.1:8000/admin/` and log in with your superuser account.

## API contract

### Endpoint

`POST /api/payment/`

### Headers

```http
Content-Type: application/json
X-API-KEY: sk_soundbox_secure_123456
```

### Request example

```json
{
  "amount": 500,
  "sender_name": "UPI",
  "message_text": "Rs.500 credited via UPI"
}
```

### Success response

```json
{
  "status": "success",
  "announcement": "₹500 received"
}
```

### Forbidden response

```json
{
  "status": "error",
  "detail": "Forbidden"
}
```

### Test with curl

```bash
curl -X POST http://127.0.0.1:8000/api/payment/ \
  -H "X-API-KEY: sk_soundbox_secure_123456" \
  -H "Content-Type: application/json" \
  -d "{\"amount\":500,\"sender_name\":\"UPI\",\"message_text\":\"Rs.500 credited via UPI\"}"
```

## Android app setup

### Requirements

- Android Studio
- Android SDK 34
- A real Android phone or emulator with SMS capability

### 1. Open the Android project

Open `soundbox_android/` in Android Studio.

This repository includes Gradle build files but does not include a generated Gradle wrapper JAR. If you want command-line builds, generate the wrapper once with a local Gradle installation:

```bash
cd soundbox_android
gradle wrapper
```

### 2. Let Gradle sync

The app uses:

- Material Components
- Retrofit
- Room
- Kotlin coroutines
- Android lifecycle components

### 3. Install the app

Run the `app` module on a device or emulator from Android Studio.

### 4. Configure the backend in the app

From the main screen:

1. Enter the backend base URL.
2. Enter the API key.
3. Save backend settings.
4. Grant SMS and notification permissions.
5. Turn `Soundbox ON/OFF` to ON.

Use these backend URLs:

- Android emulator to local Django server: `http://10.0.2.2:8000/`
- Physical phone to local Django server: `http://<your-computer-lan-ip>:8000/`
- Production backend: `https://your-domain.example/`

### 5. Test SMS flow

Example SMS patterns the app recognizes:

- `Rs.500 credited via UPI`
- `INR 120 received`
- `₹850 received from customer via UPI`

When a matching SMS arrives, the app will:

1. Parse the amount.
2. Start a foreground service.
3. POST the transaction to the backend.
4. Save the event in local history.
5. Announce the amount loudly with TTS.

## Permissions used by the Android app

- `RECEIVE_SMS`
- `READ_SMS`
- `INTERNET`
- `FOREGROUND_SERVICE`
- `FOREGROUND_SERVICE_DATA_SYNC`
- `WAKE_LOCK`
- `POST_NOTIFICATIONS`
- `MODIFY_AUDIO_SETTINGS`

## Backend deployment

The backend is ready to deploy anywhere that can run Django and Gunicorn.

### Common production commands

```bash
python manage.py migrate
python manage.py collectstatic --noinput
gunicorn soundbox_backend.wsgi:application
```

For all production deployments:

- Set `DEBUG=False`
- Set a strong `SECRET_KEY`
- Set `ALLOWED_HOSTS` to your real domain names
- Use PostgreSQL by setting `DB_ENGINE=postgresql`
- Serve the site over HTTPS

### Render

- Root directory: `soundbox_backend`
- Build command:

```bash
pip install -r requirements.txt && python manage.py collectstatic --noinput && python manage.py migrate
```

- Start command:

```bash
gunicorn soundbox_backend.wsgi:application --bind 0.0.0.0:$PORT
```

### Railway

- Root directory: `soundbox_backend`
- Install command:

```bash
pip install -r requirements.txt
```

- Start command:

```bash
gunicorn soundbox_backend.wsgi:application --bind 0.0.0.0:$PORT
```

- Run migrations during deploy or with a release command:

```bash
python manage.py migrate
python manage.py collectstatic --noinput
```

### PythonAnywhere

1. Create a new Python web app.
2. Point the web app to the `soundbox_backend` directory.
3. Create a virtualenv and install requirements.
4. Set environment variables in PythonAnywhere or load them from `.env`.
5. Run:

```bash
python manage.py migrate
python manage.py collectstatic --noinput
```

6. Update the WSGI file to import:

```python
from soundbox_backend.wsgi import application
```

### AWS

You can deploy the backend on EC2, Elastic Beanstalk, ECS, or App Runner.

Recommended production stack:

- Django app on Gunicorn
- Nginx or ALB in front
- PostgreSQL on RDS
- HTTPS via ACM or your reverse proxy

Typical EC2 workflow:

```bash
pip install -r requirements.txt
python manage.py migrate
python manage.py collectstatic --noinput
gunicorn soundbox_backend.wsgi:application --bind 0.0.0.0:8000
```

## Notes

- The backend accepts `message_text` as optional so the provided `curl` example still works.
- The Android app announces backend-confirmed messages in English and uses localized Hindi speech for Hindi mode.
- The SMS parser intentionally ignores common debit keywords such as `debited`, `sent`, and `withdrawn`.
- If the backend is unreachable, the Android app still keeps a local history entry and falls back to a local announcement string.
- For Play Store distribution, review Google Play SMS/Call Log policy before publishing an SMS-reading app.
