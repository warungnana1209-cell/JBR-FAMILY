import * as admin from "firebase-admin";
import { onDocumentCreated } from "firebase-functions/v2/firestore";
import { onCall, HttpsError } from "firebase-functions/v2/https";

admin.initializeApp();
const db = admin.firestore();

export const onGroupMessageCreated = onDocumentCreated(
  "groups/{groupId}/messages/{messageId}",
  async (event) => {
    const snap = event.data;
    if (!snap) return;

    const msg = snap.data();
    const groupId = event.params.groupId;
    const messageId = event.params.messageId;
    const senderId: string = msg.senderId ?? "";
    const senderName: string = msg.senderName ?? "Member";
    const type: string = msg.type ?? "text";

    const preview =
      type === "image"
        ? "Mengirim foto"
        : type === "voice"
          ? "Mengirim voice note"
          : type === "view_once"
            ? "Foto sekali lihat"
            : String(msg.text ?? "").slice(0, 120);

    const usersSnap = await db.collection("users").get();
    const tokens: string[] = [];
    const batch = db.batch();

    usersSnap.forEach((doc) => {
      const uid = doc.id;
      if (uid === senderId) return;
      const data = doc.data();
      if (data.mutedGroups && data.mutedGroups[groupId] === true) return;

      const notifRef = db.collection("notifications").doc();
      batch.set(notifRef, {
        recipientId: uid,
        groupId,
        messageId,
        senderName,
        type,
        preview,
        read: false,
        createdAt: admin.firestore.FieldValue.serverTimestamp(),
      });

      if (typeof data.fcmToken === "string" && data.fcmToken.length > 0) {
        tokens.push(data.fcmToken);
      }
    });

    await batch.commit();

    if (tokens.length > 0) {
      await admin.messaging().sendEachForMulticast({
        tokens,
        notification: {
          title: `${senderName} • JBR Family`,
          body: preview,
        },
        data: {
          groupId,
          messageId,
          senderName,
          type,
        },
        android: {
          collapseKey: `jbr_group_${groupId}`,
          priority: "high",
          notification: {
            channelId: "jbr_family_messages",
            tag: `jbr_group_${groupId}`,
          },
        },
      });
    }
  }
);

export const claimViewOnceUrl = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Autentikasi anonim diperlukan.");
  }

  const uid = request.auth.uid;
  const { groupId = "jbr_main", messageId } = request.data ?? {};
  if (!messageId || typeof messageId !== "string") {
    throw new HttpsError("invalid-argument", "messageId wajib diisi.");
  }

  const msgRef = db
    .collection("groups")
    .doc(groupId)
    .collection("messages")
    .doc(messageId);

  const storagePath = await db.runTransaction(async (tx) => {
    const snap = await tx.get(msgRef);
    if (!snap.exists) {
      throw new HttpsError("not-found", "Pesan tidak ditemukan.");
    }
    const data = snap.data()!;
    if (data.viewOnce !== true) {
      throw new HttpsError("failed-precondition", "Bukan pesan sekali lihat.");
    }
    const viewedBy: string[] = Array.isArray(data.viewedBy) ? data.viewedBy : [];
    if (viewedBy.includes(uid)) {
      throw new HttpsError("permission-denied", "Foto sekali lihat sudah dibuka.");
    }

    tx.update(msgRef, {
      viewedBy: admin.firestore.FieldValue.arrayUnion(uid),
    });
    return data.storagePath as string | undefined;
  });

  if (!storagePath) {
    throw new HttpsError("not-found", "Media tidak tersedia.");
  }

  const file = admin.storage().bucket().file(storagePath);
  const [signedUrl] = await file.getSignedUrl({
    action: "read",
    expires: Date.now() + 60 * 1000, // URL berumur pendek (60 detik)
  });

  return { url: signedUrl, expiresInSeconds: 60 };
});

export const adminAuditAction = onCall(async (request) => {
  if (!request.auth || request.auth.token.admin !== true) {
    throw new HttpsError("permission-denied", "Hanya admin terverifikasi.");
  }

  const { action, targetId, reason = "" } = request.data ?? {};
  if (!action || !targetId) {
    throw new HttpsError("invalid-argument", "action dan targetId wajib diisi.");
  }

  await db.collection("adminLogs").add({
    adminId: request.auth.uid,
    action: String(action),
    targetId: String(targetId),
    reason: String(reason),
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  return { ok: true };
});
