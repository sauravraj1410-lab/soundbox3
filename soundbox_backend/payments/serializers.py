from decimal import Decimal

from rest_framework import serializers

from .models import Transaction


class PaymentCreateSerializer(serializers.ModelSerializer):
    class Meta:
        model = Transaction
        fields = ("id", "amount", "sender_name", "message_text", "created_at")
        read_only_fields = ("id", "created_at")
        extra_kwargs = {
            "sender_name": {"required": False, "allow_blank": True},
            "message_text": {"required": False, "allow_blank": True},
        }

    def validate_amount(self, value: Decimal) -> Decimal:
        if value <= 0:
            raise serializers.ValidationError("Amount must be greater than zero.")
        return value
