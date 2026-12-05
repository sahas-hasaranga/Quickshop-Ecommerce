# QuickShop E-Commerce App (Android + Node.js Fastify & SQLite Backend)

A full-stack mobile e-commerce application built with **Java (Android)** and a fast **Node.js + Fastify + SQLite (WAL mode)** REST API backend.

## App Screenshots

<p align="center">
  <img src="images/WhatsApp%20Image%202026-12-05%20at%2012.48.09.jpeg" width="220" alt="QuickShop Screenshot 1" />
  <img src="images/WhatsApp%20Image%202026-12-05%20at%2012.48.09%20(1).jpeg" width="220" alt="QuickShop Screenshot 2" />
  <img src="images/WhatsApp%20Image%202026-12-05%20at%2012.48.10.jpeg" width="220" alt="QuickShop Screenshot 3" />
  <img src="images/WhatsApp%20Image%202026-12-05%20at%2012.48.12.jpeg" width="220" alt="QuickShop Screenshot 4" />
  <img src="images/WhatsApp%20Image%202026-12-05%20at%2012.48.15.jpeg" width="220" alt="QuickShop Screenshot 5" />
  <img src="images/WhatsApp%20Image%202026-12-05%20at%2012.48.17.jpeg" width="220" alt="QuickShop Screenshot 6" />
  <img src="images/WhatsApp%20Image%202026-12-05%20at%2012.48.21.jpeg" width="220" alt="QuickShop Screenshot 7" />
</p>

## Features
- **Authentication:** Real JWT + bcrypt Sign In, Create Account (Register), and Profile Management.
- **Storefront:** 16+ products across 6 categories (Electronics, Fashion, Footwear, Groceries, Beauty & Care, Home Living) with real product photos loaded via Glide, live search, category filtering, and Wishlist.
- **Cart & Checkout:** Quantity stepper, promo codes (`SAVE15`, `QUICK50`), Standard & Express delivery, **Cash on Delivery (COD)**, and **Bank Transfer** with reference number validation.
- **Orders & Live Tracking:** Order history, visual tracking timeline (`Processing → Packed → Out for Delivery → Delivered`), and real-time in-app notifications.
- **Seller Hub:** Revenue & order metrics, Add New Product, and one-tap Order Status updates synced with the SQLite database.

## Project Structure
- `app/` — Android application (Java, Material Components, Glide, Gson)
- `backend/` — Node.js 24 + Fastify + native SQLite (`node:sqlite`, WAL mode) REST API & product photo hosting

## Running the Backend
```bash
cd backend
npm install
npm start
```
Server runs on `http://localhost:3000` (health check: `GET /api/health`).

## Running the Android App on a USB Device
```bash
adb reverse tcp:3000 tcp:3000
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
