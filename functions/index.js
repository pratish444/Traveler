const functions = require("firebase-functions");
const admin = require("firebase-admin");
const nodemailer = require("nodemailer");
const cors = require("cors")({ origin: true });

admin.initializeApp();
const db = admin.firestore();

// ============================
// EMAIL CONFIG (GMAIL)
// ============================
// 🔴 MUST use Gmail App Password
const transporter = nodemailer.createTransport({
  service: "gmail",
  auth: {
    user: "pratishk444@gmail.com",
    pass: "Pratish@kumar444",
  },
});

// ============================
// UTILS
// ============================
function generateOTP() {
  return Math.floor(100000 + Math.random() * 900000).toString();
}

// ============================================
// Cloud Function 1: Send OTP Email
// ============================================
exports.sendOTPEmail = functions.https.onCall(async (data) => {
  try {
    const { email } = data;

    if (!email) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "Email is required"
      );
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "Invalid email format"
      );
    }

    const otp = generateOTP();
    const expiresAt = admin.firestore.Timestamp.fromDate(
      new Date(Date.now() + 10 * 60 * 1000) // 10 min
    );

    await db.collection("otp_codes").doc(email).set({
      otp,
      email,
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      expiresAt,
      verified: false,
      attempts: 0,
    });

    await transporter.sendMail({
      from: "Traveler App pratishk444@gmail.com",
      to: email,
      subject: "Your Traveler App OTP Code",
      html: `
        <h2>Traveler App OTP</h2>
        <p>Your OTP code is:</p>
        <h1>${otp}</h1>
        <p>This code expires in 10 minutes.</p>
      `,
    });

    return {
      success: true,
      message: "OTP sent successfully",
    };
  } catch (error) {
    console.error("sendOTPEmail error:", error);
    throw new functions.https.HttpsError(
      "internal",
      error.message || "Failed to send OTP"
    );
  }
});

// ============================================
// Cloud Function 2: Verify OTP
// ============================================
exports.verifyOTP = functions.https.onCall(async (data) => {
  try {
    const { email, otp } = data;

    if (!email || !otp) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "Email and OTP required"
      );
    }

    const docRef = db.collection("otp_codes").doc(email);
    const snapshot = await docRef.get();

    if (!snapshot.exists) {
      throw new functions.https.HttpsError(
        "not-found",
        "OTP not found"
      );
    }

    const otpData = snapshot.data();

    if (otpData.verified) {
      throw new functions.https.HttpsError(
        "failed-precondition",
        "OTP already used"
      );
    }

    if (Date.now() > otpData.expiresAt.toMillis()) {
      throw new functions.https.HttpsError(
        "deadline-exceeded",
        "OTP expired"
      );
    }

    if (otpData.attempts >= 3) {
      throw new functions.https.HttpsError(
        "resource-exhausted",
        "Too many attempts"
      );
    }

    if (otpData.otp !== otp) {
      await docRef.update({
        attempts: admin.firestore.FieldValue.increment(1),
      });

      throw new functions.https.HttpsError(
        "invalid-argument",
        "Invalid OTP"
      );
    }

    await docRef.update({
      verified: true,
      verifiedAt: admin.firestore.FieldValue.serverTimestamp(),
    });

    // Create user if not exists
    const usersRef = db.collection("users");
    const userQuery = await usersRef.where("email", "==", email).limit(1).get();

    let userId;
    if (userQuery.empty) {
      const newUser = await usersRef.add({
        email,
        createdAt: admin.firestore.FieldValue.serverTimestamp(),
      });
      userId = newUser.id;
    } else {
      userId = userQuery.docs[0].id;
    }

    return {
      success: true,
      userId,
      email,
    };
  } catch (error) {
    console.error("verifyOTP error:", error);
    throw error;
  }
});

// ============================================
// Cloud Function 3: Resend OTP
// ============================================
exports.resendOTP = functions.https.onCall(async (data) => {
  try {
    const { email } = data;

    if (!email) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "Email required"
      );
    }

    const docRef = db.collection("otp_codes").doc(email);
    const snapshot = await docRef.get();

    if (snapshot.exists) {
      const data = snapshot.data();
      if (data.createdAt) {
        const elapsed = Date.now() - data.createdAt.toMillis();
        if (elapsed < 60000) {
          throw new functions.https.HttpsError(
            "resource-exhausted",
            "Please wait before requesting another OTP"
          );
        }
      }
    }

    const otp = generateOTP();
    const expiresAt = admin.firestore.Timestamp.fromDate(
      new Date(Date.now() + 10 * 60 * 1000)
    );

    await docRef.set({
      otp,
      email,
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      expiresAt,
      verified: false,
      attempts: 0,
    });

    await transporter.sendMail({
      from: "Traveler App pratishk444@gmail.com",
      to: email,
      subject: "Your New Traveler OTP",
      html: `
        <h2>Your new OTP</h2>
        <h1>${otp}</h1>
        <p>Valid for 10 minutes</p>
      `,
    });

    return {
      success: true,
      message: "OTP resent",
    };
  } catch (error) {
    console.error("resendOTP error:", error);
    throw error;
  }
});
