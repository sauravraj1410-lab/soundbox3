from django.contrib import admin
from django.urls import include, path
from django.http import JsonResponse

def api_root(request):
    return JsonResponse({
        "message": "UPI Soundbox API is running",
        "endpoints": {
            "payments": "/api/payment/",
            "admin": "/admin/"
        },
        "status": "active"
    })

urlpatterns = [
    path("", api_root, name="api_root"),
    path("admin/", admin.site.urls),
    path("api/", include("payments.urls")),
]
