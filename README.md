x# Lost and Found Map App — SIT305 Task 9.1P

## Overview
This is an Android mobile application built for Task 9.1P of SIT305. 
It extends the Lost & Found app from Task 7.1P by integrating Google Maps 
and geo features, allowing users to post lost or found items with real 
location data and view them on an interactive map.

---

## Features
- **Create Adverts** — Users can post lost or found items with a title, 
  description, date, and location
- **Google Places Autocomplete** — Tap the location field to search and 
  select any address with autocomplete suggestions
- **GPS Current Location** — Tap "GET CURRENT LOCATION" to automatically 
  detect and fill in the user's current coordinates
- **Interactive Map** — View all lost and found items as pins on a 
  Google Map
- **Radius-Based Filter** — Enter a distance in km to show only items 
  within that radius of the user's current location
- **SQLite Database** — All adverts are stored locally including latitude 
  and longitude coordinates

---

## Tech Stack
- **Language:** Java
- **Platform:** Android (Minimum SDK: API 24)
- **Database:** SQLite (via SQLiteOpenHelper)
- **Maps:** Google Maps SDK for Android
- **Location:** Google Play Services - FusedLocationProviderClient
- **Places:** Google Places API (Autocomplete)

---
