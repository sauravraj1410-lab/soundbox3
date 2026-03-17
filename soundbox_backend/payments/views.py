from decimal import Decimal
import logging

from django.conf import settings
from rest_framework import status
from rest_framework.response import Response
from rest_framework.views import APIView

from .serializers import PaymentCreateSerializer

logger = logging.getLogger("payments")


def format_amount(amount: Decimal) -> str:
    value = format(amount.quantize(Decimal("0.01")), "f").rstrip("0").rstrip(".")
    return f"₹{value}"


class PaymentCreateAPIView(APIView):
    authentication_classes = []
    permission_classes = []

    def post(self, request, *args, **kwargs):
        api_key = request.headers.get("X-API-KEY", "")
        if api_key != settings.API_KEY:
            logger.warning(
                "Rejected request with invalid API key. ip=%s sender=%s",
                request.META.get("REMOTE_ADDR"),
                request.data.get("sender_name", ""),
            )
            return Response(
                {"status": "error", "detail": "Forbidden"},
                status=status.HTTP_403_FORBIDDEN,
            )

        logger.info(
            "Incoming payment request: ip=%s sender=%s amount=%s message=%s",
            request.META.get("REMOTE_ADDR"),
            request.data.get("sender_name", ""),
            request.data.get("amount", ""),
            request.data.get("message_text", ""),
        )

        serializer = PaymentCreateSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        transaction = serializer.save()

        announcement = f"{format_amount(transaction.amount)} received"
        logger.info(
            "Stored payment transaction id=%s announcement=%s",
            transaction.pk,
            announcement,
        )

        return Response(
            {"status": "success", "announcement": announcement},
            status=status.HTTP_200_OK,
        )
