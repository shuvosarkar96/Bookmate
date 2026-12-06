import { describe, test, before, beforeEach, after } from "node:test";
import { readFileSync } from "node:fs";
import { initializeTestEnvironment, assertFails, assertSucceeds } from "@firebase/rules-unit-testing";
import { doc, getDoc, getDocs, collection, setDoc, updateDoc, deleteDoc, writeBatch, Timestamp } from "firebase/firestore";

const days = (n) => Timestamp.fromMillis(Date.now() + n * 86400000);

describe("firestore.rules", () => {
  let env;
  const as = (uid) => env.authenticatedContext(uid).firestore();
  const anon = () => env.unauthenticatedContext().firestore();
  const userDoc = (role, name) => ({ role, name, favoriteGenres: [], onboardingDone: true });

  // Redeeming = one batched write: mark the code used and create or extend the subscription.
  const redeem = (uid, code, endInDays, extra = {}) => {
    const db = as(uid);
    const batch = writeBatch(db);
    batch.update(doc(db, "redeemCodes/" + code), { status: "used", usedBy: uid, usedAt: Timestamp.now() });
    batch.set(doc(db, "subscriptions/" + uid), {
      userId: uid, startedBy: "code", status: "active", codeId: code,
      startDate: Timestamp.now(), endDate: days(endInDays), updatedAt: Timestamp.now(), ...extra,
    });
    return batch.commit();
  };

  before(async () => {
    env = await initializeTestEnvironment({
      projectId: "demo-bookmate",
      firestore: { rules: readFileSync(new URL("../firestore.rules", import.meta.url), "utf8") },
    });
  });

  after(async () => { await env.cleanup(); });

  beforeEach(async () => {
    await env.clearFirestore();
    await env.withSecurityRulesDisabled(async (ctx) => {
      const db = ctx.firestore();
      await setDoc(doc(db, "users/admin1"), userDoc("admin", "Admin"));
      for (const u of ["m1", "m2", "sub1", "exp1", "stat1"]) {
        await setDoc(doc(db, "users/" + u), userDoc("member", u));
      }
      await setDoc(doc(db, "books/free1"), { title: "Free book", accessType: "free" });
      await setDoc(doc(db, "books/prem1"), { title: "Premium book", accessType: "premium" });
      for (const b of ["free1", "prem1"]) {
        await setDoc(doc(db, "books/" + b + "/chapters/c1"), { title: "Ch 1", text: "text" });
        await setDoc(doc(db, "books/" + b + "/extras/summary"), { text: "summary" });
      }
      await setDoc(doc(db, "subscriptions/sub1"), { userId: "sub1", startedBy: "member", status: "active", endDate: days(10) });
      await setDoc(doc(db, "subscriptions/exp1"), { userId: "exp1", startedBy: "member", status: "active", endDate: days(-1) });
      await setDoc(doc(db, "subscriptions/stat1"), { userId: "stat1", startedBy: "member", status: "expired", endDate: days(10) });
      await setDoc(doc(db, "users/m1/notifications/n1"), { type: "subscription_ending", endDate: days(3), createdAt: days(0), read: false });
      await setDoc(doc(db, "users/m1/readingProgress/free1"), { chapterIndex: 0 });
      await setDoc(doc(db, "users/m1/savedBooks/free1"), { bookId: "free1" });
      await setDoc(doc(db, "config/plan"), { name: "Bookmate Premium", price: 5000 });
      const code = (forUid, extra = {}) => ({ forUid, status: "unused", periodDays: 30, expiresAt: days(30), ...extra });
      await setDoc(doc(db, "redeemCodes/CODE_OK"), code("m1"));
      await setDoc(doc(db, "redeemCodes/CODE_M2"), code("m2"));
      await setDoc(doc(db, "redeemCodes/CODE_SUB1"), code("sub1"));
      await setDoc(doc(db, "redeemCodes/CODE_USED"), code("m1", { status: "used", usedBy: "m1" }));
      await setDoc(doc(db, "redeemCodes/CODE_OLD"), code("m1", { expiresAt: days(-1) }));
      await setDoc(doc(db, "codeRequests/m2"), { userId: "m2", status: "done", createdAt: days(-2) });
      await setDoc(doc(db, "codeRequests/exp1"), { userId: "exp1", status: "pending", createdAt: days(-1) });
    });
  });

  describe("signed-out user", () => {
    test("cannot read a book", async () => { await assertFails(getDoc(doc(anon(), "books/free1"))); });
    test("cannot read a user profile", async () => { await assertFails(getDoc(doc(anon(), "users/m1"))); });
    test("cannot read config", async () => { await assertFails(getDoc(doc(anon(), "config/plan"))); });
  });

  describe("books", () => {
    test("Member can read a book", async () => { await assertSucceeds(getDoc(doc(as("m1"), "books/prem1"))); });
    test("Member cannot create a book", async () => {
      await assertFails(setDoc(doc(as("m1"), "books/new1"), { title: "X", accessType: "free" }));
    });
    test("Member cannot edit a book", async () => {
      await assertFails(updateDoc(doc(as("m1"), "books/free1"), { title: "Hacked" }));
    });
    test("Member cannot delete a book", async () => { await assertFails(deleteDoc(doc(as("m1"), "books/free1"))); });
    test("Admin can create a book", async () => {
      await assertSucceeds(setDoc(doc(as("admin1"), "books/new1"), { title: "X", accessType: "free" }));
    });
  });

  describe("chapters and extras (text access)", () => {
    test("Member can read a free chapter", async () => { await assertSucceeds(getDoc(doc(as("m1"), "books/free1/chapters/c1"))); });
    test("Member can read free-book extras", async () => { await assertSucceeds(getDoc(doc(as("m1"), "books/free1/extras/summary"))); });
    test("Member without subscription cannot read a premium chapter", async () => {
      await assertFails(getDoc(doc(as("m1"), "books/prem1/chapters/c1")));
    });
    test("Member without subscription cannot read premium extras", async () => {
      await assertFails(getDoc(doc(as("m1"), "books/prem1/extras/summary")));
    });
    test("Member with active subscription can read a premium chapter", async () => {
      await assertSucceeds(getDoc(doc(as("sub1"), "books/prem1/chapters/c1")));
    });
    test("Member with active subscription can read premium extras", async () => {
      await assertSucceeds(getDoc(doc(as("sub1"), "books/prem1/extras/summary")));
    });
    test("Member with expired end date cannot read a premium chapter", async () => {
      await assertFails(getDoc(doc(as("exp1"), "books/prem1/chapters/c1")));
    });
    test("Member with status 'expired' cannot read a premium chapter", async () => {
      await assertFails(getDoc(doc(as("stat1"), "books/prem1/chapters/c1")));
    });
    test("Admin can read a premium chapter", async () => { await assertSucceeds(getDoc(doc(as("admin1"), "books/prem1/chapters/c1"))); });
    test("Member cannot write a chapter", async () => {
      await assertFails(setDoc(doc(as("sub1"), "books/free1/chapters/c2"), { title: "X", text: "y" }));
    });
    test("Member cannot write extras", async () => {
      await assertFails(setDoc(doc(as("sub1"), "books/free1/extras/summary"), { text: "hacked" }));
    });
    test("Admin can write a chapter", async () => {
      await assertSucceeds(setDoc(doc(as("admin1"), "books/free1/chapters/c2"), { title: "X", text: "y" }));
    });
  });

  describe("subscriptions", () => {
    test("Member can read own subscription", async () => { await assertSucceeds(getDoc(doc(as("sub1"), "subscriptions/sub1"))); });
    test("Member cannot read another subscription", async () => { await assertFails(getDoc(doc(as("m1"), "subscriptions/sub1"))); });
    test("Admin can read any subscription", async () => { await assertSucceeds(getDoc(doc(as("admin1"), "subscriptions/sub1"))); });
    test("Member cannot create own subscription without a code (old demo write)", async () => {
      await assertFails(setDoc(doc(as("m1"), "subscriptions/m1"),
        { userId: "m1", startedBy: "member", status: "active", endDate: days(30) }));
    });
    test("Member can redeem own unused code", async () => { await assertSucceeds(redeem("m1", "CODE_OK", 30)); });
    test("Member cannot redeem a code bound to another account", async () => { await assertFails(redeem("m1", "CODE_M2", 30)); });
    test("Member cannot redeem a code that is already used", async () => { await assertFails(redeem("m1", "CODE_USED", 30)); });
    test("Member cannot redeem an expired code", async () => { await assertFails(redeem("m1", "CODE_OLD", 30)); });
    test("Member cannot write a subscription without marking the code used", async () => {
      await assertFails(setDoc(doc(as("m1"), "subscriptions/m1"),
        { userId: "m1", startedBy: "code", status: "active", codeId: "CODE_OK", endDate: days(30) }));
    });
    test("Member cannot get longer than the code period", async () => { await assertFails(redeem("m1", "CODE_OK", 60)); });
    test("Member with an active subscription can renew by code", async () => { await assertSucceeds(redeem("sub1", "CODE_SUB1", 40)); });
    // Cancel: a Member may end their own active subscription, but never extend it.
    const cancel = (uid, extra = {}) => updateDoc(doc(as(uid), "subscriptions/" + uid),
      { status: "ended", endDate: Timestamp.now(), updatedAt: Timestamp.now(), ...extra });
    test("Member can cancel own active subscription", async () => { await assertSucceeds(cancel("sub1")); });
    test("Member cannot cancel and extend the end date at once", async () => { await assertFails(cancel("sub1", { endDate: days(60) })); });
    test("Member cannot change other fields while cancelling", async () => { await assertFails(cancel("sub1", { startedBy: "admin" })); });
    test("Member cannot cancel another Member subscription", async () => {
      await assertFails(updateDoc(doc(as("m1"), "subscriptions/sub1"), { status: "ended", endDate: Timestamp.now(), updatedAt: Timestamp.now() }));
    });
    test("Member cannot switch a subscription back to active without a code", async () => {
      await assertFails(updateDoc(doc(as("stat1"), "subscriptions/stat1"), { status: "active", endDate: days(30), updatedAt: Timestamp.now() }));
    });
    test("After cancelling, Member cannot read a premium chapter", async () => {
      await assertSucceeds(cancel("sub1"));
      await assertFails(getDoc(doc(as("sub1"), "books/prem1/chapters/c1")));
    });
    test("After cancelling, Member can subscribe again with a new code", async () => {
      await assertSucceeds(cancel("sub1"));
      await assertSucceeds(redeem("sub1", "CODE_SUB1", 30));
    });
    test("Member cannot write another user's subscription", async () => {
      await assertFails(setDoc(doc(as("m1"), "subscriptions/m2"),
        { userId: "m2", startedBy: "code", status: "active", codeId: "CODE_OK", endDate: days(30) }));
    });
    test("Member cannot mark a code redemption as startedBy admin", async () => {
      await assertFails(redeem("m1", "CODE_OK", 30, { startedBy: "admin" }));
    });
    test("Admin can write any subscription", async () => {
      await assertSucceeds(setDoc(doc(as("admin1"), "subscriptions/m2"),
        { userId: "m2", startedBy: "admin", status: "active", endDate: days(90) }));
    });
  });

  describe("redeem codes", () => {
    test("Member can read a code bound to own account", async () => { await assertSucceeds(getDoc(doc(as("m1"), "redeemCodes/CODE_OK"))); });
    test("Member cannot read a code bound to another account", async () => { await assertFails(getDoc(doc(as("m1"), "redeemCodes/CODE_M2"))); });
    test("Member cannot read a code that does not exist", async () => { await assertFails(getDoc(doc(as("m1"), "redeemCodes/NOPE"))); });
    test("Member cannot list codes", async () => { await assertFails(getDocs(collection(as("m1"), "redeemCodes"))); });
    test("Admin can list codes", async () => { await assertSucceeds(getDocs(collection(as("admin1"), "redeemCodes"))); });
    test("Admin can create a code", async () => {
      await assertSucceeds(setDoc(doc(as("admin1"), "redeemCodes/NEW1"), { forUid: "m1", status: "unused", periodDays: 30, expiresAt: days(30) }));
    });
    test("Member cannot create a code", async () => {
      await assertFails(setDoc(doc(as("m1"), "redeemCodes/NEW1"), { forUid: "m1", status: "unused", periodDays: 30, expiresAt: days(30) }));
    });
    test("Member cannot mark a code used without the subscription write", async () => {
      await assertFails(updateDoc(doc(as("m1"), "redeemCodes/CODE_OK"), { status: "used", usedBy: "m1", usedAt: Timestamp.now() }));
    });
    test("Member cannot change other code fields while redeeming", async () => {
      const db = as("m1");
      const batch = writeBatch(db);
      batch.update(doc(db, "redeemCodes/CODE_OK"), { status: "used", usedBy: "m1", usedAt: Timestamp.now(), periodDays: 365 });
      batch.set(doc(db, "subscriptions/m1"), { userId: "m1", startedBy: "code", status: "active", codeId: "CODE_OK", startDate: Timestamp.now(), endDate: days(30) });
      await assertFails(batch.commit());
    });
  });

  describe("code requests", () => {
    const pending = (uid) => ({ userId: uid, status: "pending", createdAt: Timestamp.now() });
    test("Member can create own request", async () => { await assertSucceeds(setDoc(doc(as("m1"), "codeRequests/m1"), pending("m1"))); });
    test("Member cannot create a request for another account", async () => { await assertFails(setDoc(doc(as("m1"), "codeRequests/sub1"), pending("sub1"))); });
    test("Member cannot create a request that is already done", async () => {
      await assertFails(setDoc(doc(as("m1"), "codeRequests/m1"), { ...pending("m1"), status: "done" }));
    });
    test("Member cannot read another request", async () => { await assertFails(getDoc(doc(as("m1"), "codeRequests/m2"))); });
    test("Admin can read and finish a request", async () => {
      await assertSucceeds(getDoc(doc(as("admin1"), "codeRequests/exp1")));
      await assertSucceeds(updateDoc(doc(as("admin1"), "codeRequests/exp1"), { status: "done" }));
    });
    test("Member cannot change own pending request", async () => {
      await assertFails(updateDoc(doc(as("exp1"), "codeRequests/exp1"), { status: "done" }));
    });
    test("Member can ask again after the request was done", async () => {
      await assertSucceeds(updateDoc(doc(as("m2"), "codeRequests/m2"), { status: "pending", createdAt: Timestamp.now() }));
    });
  });

  describe("users", () => {
    test("owner can read own profile", async () => { await assertSucceeds(getDoc(doc(as("m1"), "users/m1"))); });
    test("Member cannot read another profile", async () => { await assertFails(getDoc(doc(as("m1"), "users/m2"))); });
    test("Admin can read any profile", async () => { await assertSucceeds(getDoc(doc(as("admin1"), "users/m1"))); });
    test("owner can update own name", async () => { await assertSucceeds(updateDoc(doc(as("m1"), "users/m1"), { name: "New name" })); });
    test("owner cannot change own role", async () => { await assertFails(updateDoc(doc(as("m1"), "users/m1"), { role: "admin" })); });
    test("owner cannot change role together with name", async () => {
      await assertFails(updateDoc(doc(as("m1"), "users/m1"), { name: "X", role: "admin" }));
    });
    test("another Member cannot update a profile", async () => { await assertFails(updateDoc(doc(as("m2"), "users/m1"), { name: "X" })); });
    test("new user can create own profile as member", async () => {
      await assertSucceeds(setDoc(doc(as("new1"), "users/new1"), userDoc("member", "New")));
    });
    test("new user cannot create own profile as admin", async () => {
      await assertFails(setDoc(doc(as("new1"), "users/new1"), userDoc("admin", "New")));
    });
    test("owner cannot delete own profile", async () => { await assertFails(deleteDoc(doc(as("m1"), "users/m1"))); });
  });

  describe("notifications", () => {
    test("owner can read own notification", async () => { await assertSucceeds(getDoc(doc(as("m1"), "users/m1/notifications/n1"))); });
    test("another Member cannot read it", async () => { await assertFails(getDoc(doc(as("m2"), "users/m1/notifications/n1"))); });
    test("owner can mark it read", async () => { await assertSucceeds(updateDoc(doc(as("m1"), "users/m1/notifications/n1"), { read: true })); });
    test("owner cannot change another field", async () => {
      await assertFails(updateDoc(doc(as("m1"), "users/m1/notifications/n1"), { type: "subscription_ended" }));
    });
    test("owner can delete own notification", async () => { await assertSucceeds(deleteDoc(doc(as("m1"), "users/m1/notifications/n1"))); });
    test("owner can create own notification", async () => {
      await assertSucceeds(setDoc(doc(as("m1"), "users/m1/notifications/n2"),
        { type: "subscription_ended", endDate: days(-1), createdAt: days(0), read: false }));
    });
    test("another Member cannot create a notification for someone else", async () => {
      await assertFails(setDoc(doc(as("m2"), "users/m1/notifications/n3"),
        { type: "subscription_ended", endDate: days(-1), createdAt: days(0), read: false }));
    });
    test("Admin can create a notification for a Member", async () => {
      await assertSucceeds(setDoc(doc(as("admin1"), "users/m1/notifications/n4"),
        { type: "subscription_ending", endDate: days(3), createdAt: days(0), read: false }));
    });
  });

  describe("reading progress and saved books", () => {
    test("owner can write own progress", async () => {
      await assertSucceeds(setDoc(doc(as("m1"), "users/m1/readingProgress/prem1"), { chapterIndex: 2 }));
    });
    test("another Member cannot read progress", async () => { await assertFails(getDoc(doc(as("m2"), "users/m1/readingProgress/free1"))); });
    test("another Member cannot write saved books", async () => {
      await assertFails(setDoc(doc(as("m2"), "users/m1/savedBooks/prem1"), { bookId: "prem1" }));
    });
    test("owner can read own saved books", async () => { await assertSucceeds(getDoc(doc(as("m1"), "users/m1/savedBooks/free1"))); });
  });

  describe("config", () => {
    test("Member can read config", async () => { await assertSucceeds(getDoc(doc(as("m1"), "config/plan"))); });
    test("Member cannot write config", async () => { await assertFails(updateDoc(doc(as("m1"), "config/plan"), { price: 1 })); });
    test("Admin can write config", async () => { await assertSucceeds(updateDoc(doc(as("admin1"), "config/plan"), { price: 6000 })); });
  });
});