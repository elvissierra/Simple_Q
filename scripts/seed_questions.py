#!/usr/bin/env python3
"""
Seed Firestore with the question bank and schedule daily questions.

Requirements:
    pip install firebase-admin

Usage:
    1. Download your Firebase service account key from:
       Firebase Console → Project Settings → Service accounts → Generate new private key
    2. Save it as 'serviceAccountKey.json' in this directory
    3. Run: python seed_questions.py

This script will:
    - Upload all questions to the 'questions' collection
    - Schedule daily questions for the next 90 days
"""

import json
import os
from datetime import date, timedelta

import firebase_admin
from firebase_admin import credentials, firestore

SERVICE_ACCOUNT_PATH = os.path.join(os.path.dirname(__file__), "serviceAccountKey.json")
QUESTIONS_JSON_PATH = os.path.join(
    os.path.dirname(__file__),
    "..", "app", "src", "main", "assets", "questions.json"
)


def main():
    if not os.path.exists(SERVICE_ACCOUNT_PATH):
        print("ERROR: serviceAccountKey.json not found.")
        print("Download it from Firebase Console → Project Settings → Service accounts")
        return

    cred = credentials.Certificate(SERVICE_ACCOUNT_PATH)
    firebase_admin.initialize_app(cred)
    db = firestore.client()

    with open(QUESTIONS_JSON_PATH, "r") as f:
        questions = json.load(f)

    print(f"Uploading {len(questions)} questions...")
    question_ids = []
    batch = db.batch()
    for i, q in enumerate(questions):
        ref = db.collection("questions").document()
        batch.set(ref, q)
        question_ids.append(ref.id)
        if (i + 1) % 500 == 0:
            batch.commit()
            batch = db.batch()
    batch.commit()
    print(f"Uploaded {len(question_ids)} questions.")

    print("Scheduling daily questions for the next 90 days...")
    today = date.today()
    batch = db.batch()
    for day_offset in range(90):
        target_date = today + timedelta(days=day_offset)
        date_str = target_date.isoformat()
        # Deterministic rotation through question bank
        question_index = (today.toordinal() + day_offset) % len(question_ids)
        question_id = question_ids[question_index]
        ref = db.collection("daily_schedule").document(date_str)
        batch.set(ref, {"questionId": question_id}, merge=True)
    batch.commit()
    print("Done. Daily questions scheduled for the next 90 days.")


if __name__ == "__main__":
    main()
