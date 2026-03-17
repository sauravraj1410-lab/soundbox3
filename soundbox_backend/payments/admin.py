from django.contrib import admin

from .models import Transaction


@admin.register(Transaction)
class TransactionAdmin(admin.ModelAdmin):
    list_display = ("id", "amount", "sender_name", "created_at")
    list_filter = ("created_at",)
    search_fields = ("sender_name", "message_text")
    ordering = ("-created_at",)
