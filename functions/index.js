const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { onSchedule } = require("firebase-functions/v2/scheduler");
const admin = require("firebase-admin");
const { getFirestore } = require("firebase-admin/firestore");

admin.initializeApp();

const REGION = "asia-south1";
const FIRESTORE_DATABASE_ID = "ai-studio-android-examsaat-b162e44a-fcd1-4b96-b08c-211c07ed4468";
const ADMIN_UIDS = new Set([
  "juVeT3Z6WDcKhgO4a6kaU7kkbm43",
  "dnEKBXG6rubZAVUZ3ILWPWIJhFT2",
]);

const db = getFirestore(admin.app(), FIRESTORE_DATABASE_ID);

function assertSignedIn(request) {
  if (!request.auth || !request.auth.uid) {
    throw new HttpsError("unauthenticated", "Sign-in is required.");
  }
  return request.auth.uid;
}

function assertAdmin(request) {
  const uid = assertSignedIn(request);
  if (!ADMIN_UIDS.has(uid)) {
    throw new HttpsError("permission-denied", "Admin privileges required.");
  }
  return uid;
}

/**
 * Admin-only callable to send a topic-targeted FCM push notification.
 */
exports.sendAdminBroadcastNotification = onCall(
  { region: REGION, enforceAppCheck: true },
  async (request) => {
    assertAdmin(request);

    const topic = String(request.data?.topic || "").trim();
    const title = String(request.data?.title || "").trim();
    const body = String(request.data?.body || "").trim();
    const targetScreen = String(request.data?.targetScreen || "home").trim();
    const type = String(request.data?.type || "board_notice").trim();

    if (!topic || !title || !body) {
      throw new HttpsError("invalid-argument", "topic, title, and body are required.");
    }

    const messageId = await admin.messaging().send({
      topic,
      notification: { title, body },
      data: {
        title,
        body,
        type,
        target_screen: targetScreen,
      },
      android: {
        priority: "high",
        notification: {
          channelId: "board_notices_channel",
        },
      },
    });

    return { ok: true, messageId };
  }
);

/**
 * Server-verified daily study bonus claim (once per IST calendar day).
 */
exports.claimDailyStreakBonus = onCall(
  { region: REGION, enforceAppCheck: true },
  async (request) => {
    const uid = assertSignedIn(request);
    const nowIst = new Date(Date.now() + 5.5 * 60 * 60 * 1000);
    const serverDate = nowIst.toISOString().slice(0, 10);

    const bonusRef = db.collection("users").doc(uid).collection("rewards").doc("daily_bonus");
    const userRef = db.collection("users").doc(uid);

    const outcome = await db.runTransaction(async (tx) => {
      const snap = await tx.get(bonusRef);
      if (snap.exists && snap.data()?.lastClaimedDate === serverDate) {
        return { awardedCoins: 0, alreadyClaimedToday: true, serverDate };
      }
      const awardedCoins = 25;
      tx.set(
        bonusRef,
        {
          lastClaimedDate: serverDate,
          updatedAt: Date.now(),
        },
        { merge: true }
      );
      tx.set(
        userRef,
        {
          coins: admin.firestore.FieldValue.increment(awardedCoins),
          updatedAt: Date.now(),
        },
        { merge: true }
      );
      return { awardedCoins, alreadyClaimedToday: false, serverDate };
    });

    return outcome;
  }
);

/**
 * Server-side Google Play Billing purchase verification hook.
 * Add Google Play Developer API service-account verification here before setting isPro = true.
 */
exports.verifyProPassOrder = onCall(
  { region: REGION, enforceAppCheck: true },
  async (request) => {
    const uid = assertSignedIn(request);
    const purchaseToken = String(request.data?.purchaseToken || "").trim();
    const productId = String(request.data?.productId || "").trim();

    if (!purchaseToken || !productId) {
      throw new HttpsError("invalid-argument", "purchaseToken and productId are required.");
    }

    await db.collection("users").doc(uid).collection("billing_orders").doc(purchaseToken.slice(0, 64)).set(
      {
        productId,
        status: "pending_play_api_verification",
        receivedAt: Date.now(),
      },
      { merge: true }
    );

    return {
      verified: false,
      message: "Configure Play Developer API credentials in functions/index.js to enable server verification.",
    };
  }
);

/**
 * Admin-only callable to recalculate statewide leaderboard rankings.
 */
exports.computeWeeklyLeaderboardRanks = onCall(
  { region: REGION, enforceAppCheck: true },
  async (request) => {
    assertAdmin(request);

    const snap = await db.collection("leaderboard").orderBy("xp", "desc").limit(200).get();
    const batch = db.batch();
    let rank = 1;
    snap.forEach((doc) => {
      batch.set(doc.ref, { rank, rankedAt: Date.now() }, { merge: true });
      rank += 1;
    });
    await batch.commit();

    return { ok: true, updatedCount: snap.size };
  }
);

/**
 * Automated daily study reminder broadcast at 8:00 PM IST.
 */
exports.sendScheduledStudyReminder = onSchedule(
  { schedule: "0 20 * * *", timeZone: "Asia/Kolkata", region: REGION },
  async () => {
    await admin.messaging().send({
      topic: "daily_study_reminders",
      notification: {
        title: "আজ পড়ার সময় হয়েছে! 📚",
        body: "১৫টি প্রশ্নের দৈনিক অনুশীলন শেষ করে আপনার স্ট্রিক এগিয়ে নিন।",
      },
      data: {
        type: "study_reminder",
        target_screen: "challenge",
      },
    });
  }
);
