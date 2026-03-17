from django.db import models


class Transaction(models.Model):
    amount = models.DecimalField(max_digits=12, decimal_places=2)
    sender_name = models.CharField(max_length=255, blank=True)
    message_text = models.TextField(blank=True)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ["-created_at"]

    def __str__(self) -> str:
        sender = self.sender_name or "Unknown sender"
        return f"{sender} - {self.amount}"
