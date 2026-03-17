#!/usr/bin/env python
import os
import django

os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'soundbox_backend.settings')
django.setup()

from payments.models import Transaction

print(f'Total transactions: {Transaction.objects.count()}')
for t in Transaction.objects.all():
    print(f'ID: {t.id}, Amount: ₹{t.amount}, Sender: {t.sender_name}, Message: {t.message_text[:50]}...')
