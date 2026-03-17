#!/usr/bin/env python3
# Test SMS Payment Parser Logic
import re
import sys
import os

# Add Android parser logic simulation
class PaymentParser:
    def __init__(self):
        self.amount_patterns = [
            re.compile(r"""(?i)(?:rs\.?|inr|₹)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)"""),
            re.compile(r"""(?i)([0-9][0-9,]*(?:\.[0-9]{1,2})?)\s*(?:rs\.?|inr|₹)"""),
        ]
        
        self.positive_keywords = [
            "credited", "credit", "received", "received from", 
            "deposited", "payment received"
        ]
        
        self.negative_keywords = [
            "debited", "sent", "withdrawn", "spent", 
            "failed", "reversed", "declined"
        ]

    def parse(self, sender, message_text):
        cleaned_message = message_text.strip()
        if not cleaned_message:
            return None

        lowered = cleaned_message.lower()
        if (any(keyword in lowered for keyword in self.negative_keywords) and 
            not any(keyword in lowered for keyword in self.positive_keywords)):
            return None

        if not any(keyword in lowered for keyword in self.positive_keywords):
            return None

        # Extract amount
        for pattern in self.amount_patterns:
            match = pattern.search(cleaned_message)
            if match:
                raw_amount = match.group(1).replace(',', "")
                try:
                    amount = f"{float(raw_amount):.2f}".rstrip('0').rstrip('.')
                    return {
                        'amount': amount,
                        'sender': sender or "SMS",
                        'message': cleaned_message
                    }
                except ValueError:
                    continue
        
        return None

def test_sms_parser():
    parser = PaymentParser()
    
    test_cases = [
        ("HDFC Bank", "Rs.500 credited via UPI"),
        ("ICICI", "INR 120 received from customer"),
        ("SBI", "₹850 received from customer via UPI"),
        ("PayTM", "Amount debited: Rs.200"),  # Should be ignored
        ("Bank", "Rs.1000 spent at merchant"),  # Should be ignored
        ("UPI-123", "₹1500.75 credited to your account"),
        ("Unknown", "You got Rs.750.50"),
    ]
    
    print("🧪 Testing SMS Payment Parser")
    print("=" * 50)
    
    for sender, message in test_cases:
        result = parser.parse(sender, message)
        if result:
            print(f"✅ {sender}: '{message}'")
            print(f"   💰 Amount: ₹{result['amount']}")
            print(f"   📱 Sender: {result['sender']}")
        else:
            print(f"❌ {sender}: '{message}' (ignored)")
        print()

if __name__ == "__main__":
    test_sms_parser()
