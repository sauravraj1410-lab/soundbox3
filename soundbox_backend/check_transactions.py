from payments.models import Transaction

print(f'Total transactions: {Transaction.objects.count()}')
for t in Transaction.objects.all():
    print(f'ID: {t.id}, Amount: ₹{t.amount}, Sender: {t.sender_name}, Created: {t.created_at}')
