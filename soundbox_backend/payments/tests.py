from django.test import override_settings
from rest_framework.test import APITestCase

from .models import Transaction


@override_settings(API_KEY="test-api-key")
class PaymentApiTests(APITestCase):
    endpoint = "/api/payment/"

    def test_rejects_invalid_api_key(self) -> None:
        response = self.client.post(
            self.endpoint,
            {"amount": 500, "sender_name": "UPI", "message_text": "Rs.500 credited via UPI"},
            format="json",
        )

        self.assertEqual(response.status_code, 403)
        self.assertEqual(Transaction.objects.count(), 0)

    def test_creates_transaction_and_returns_announcement(self) -> None:
        response = self.client.post(
            self.endpoint,
            {"amount": 500, "sender_name": "UPI", "message_text": "Rs.500 credited via UPI"},
            format="json",
            HTTP_X_API_KEY="test-api-key",
        )

        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.data["status"], "success")
        self.assertEqual(response.data["announcement"], "₹500 received")
        self.assertEqual(Transaction.objects.count(), 1)

    def test_message_text_is_optional(self) -> None:
        response = self.client.post(
            self.endpoint,
            {"amount": "120.50", "sender_name": "BANK"},
            format="json",
            HTTP_X_API_KEY="test-api-key",
        )

        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.data["announcement"], "₹120.5 received")
