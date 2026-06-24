/**
 * Cloud Function: assign tomorrow's daily question at midnight UTC.
 *
 * Deploy with: firebase deploy --only functions
 *
 * This runs daily and rotates through the question bank deterministically.
 * The seed script handles the initial 90-day schedule; this function
 * keeps it rolling indefinitely.
 */

const { onSchedule } = require("firebase-functions/v2/scheduler");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");

initializeApp();

exports.assignDailyQuestion = onSchedule("0 0 * * *", async () => {
  const db = getFirestore();

  const tomorrow = new Date();
  tomorrow.setUTCDate(tomorrow.getUTCDate() + 1);
  const dateStr = tomorrow.toISOString().split("T")[0];

  // Check if already scheduled
  const existing = await db.collection("daily_schedule").doc(dateStr).get();
  if (existing.exists) {
    console.log(`Question for ${dateStr} already scheduled.`);
    return;
  }

  // Get all question IDs
  const snapshot = await db.collection("questions").get();
  const questionIds = snapshot.docs.map((doc) => doc.id);
  if (questionIds.length === 0) {
    console.error("No questions found in Firestore.");
    return;
  }

  // Deterministic selection: days since epoch % count
  const epoch = new Date("2024-01-01");
  const daysSinceEpoch = Math.floor((tomorrow - epoch) / (1000 * 60 * 60 * 24));
  const index = daysSinceEpoch % questionIds.length;
  const questionId = questionIds[index];

  await db.collection("daily_schedule").doc(dateStr).set({ questionId });
  console.log(`Scheduled question ${questionId} for ${dateStr}`);
});
